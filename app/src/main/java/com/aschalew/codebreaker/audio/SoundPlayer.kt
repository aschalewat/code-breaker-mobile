package com.aschalew.codebreaker.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Plays [SoundEvent]s. */
interface SoundPlayer {
    fun play(event: SoundEvent)
    fun release()
}

/** A note: frequency in Hz (0 = silence), duration in ms. */
data class Note(val hz: Double, val ms: Int)

/** Pure PCM synthesis, kept separate from Android so it is unit-testable. */
object Synth {
    const val SAMPLE_RATE = 22050

    fun notes(event: SoundEvent): List<Note> = when (event) {
        SoundEvent.PEG_PLACE -> listOf(Note(660.0, 60))
        SoundEvent.PEG_REMOVE -> listOf(Note(440.0, 60))
        SoundEvent.SUBMIT -> listOf(Note(520.0, 70), Note(780.0, 90))
        SoundEvent.PIN_EXACT -> listOf(Note(1040.0, 70))
        SoundEvent.PIN_MISPLACED -> listOf(Note(740.0, 70))
        SoundEvent.PIN_NONE -> listOf(Note(180.0, 70))
        SoundEvent.WIN -> listOf(Note(523.0, 120), Note(659.0, 120), Note(784.0, 120), Note(1047.0, 280))
        SoundEvent.LOSE -> listOf(Note(392.0, 180), Note(330.0, 180), Note(262.0, 180), Note(196.0, 400))
        SoundEvent.NEW_GAME -> listOf(Note(392.0, 70), Note(523.0, 90))
    }

    /** Renders notes to 16-bit mono PCM with a short attack/decay envelope to avoid clicks. */
    fun render(notes: List<Note>, volume: Double = 0.5): ShortArray {
        val out = ArrayList<Short>()
        for (note in notes) {
            val n = SAMPLE_RATE * note.ms / 1000
            for (i in 0 until n) {
                val t = i.toDouble() / SAMPLE_RATE
                val attack = minOf(1.0, i / (SAMPLE_RATE * 0.005))
                val decay = exp(-3.0 * i / n)
                val s = if (note.hz <= 0) 0.0 else sin(2 * PI * note.hz * t) * attack * decay * volume
                out.add((s * Short.MAX_VALUE).toInt().toShort())
            }
        }
        return out.toShortArray()
    }
}

/** Plays synthesised tones through [AudioTrack]; no audio asset files are needed. */
class SynthSoundPlayer : SoundPlayer {
    private val pcm = SoundEvent.entries.associateWith { Synth.render(Synth.notes(it)) }
    private val tracks = mutableListOf<AudioTrack>()

    override fun play(event: SoundEvent) {
        val data = pcm.getValue(event)
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(Synth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(data.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(data, 0, data.size)
            track.setNotificationMarkerPosition(data.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack) = free(t)
                override fun onPeriodicNotification(t: AudioTrack) = Unit
            })
            synchronized(tracks) { tracks.add(track) }
            track.play()
        } catch (e: IllegalStateException) {
            // Audio is optional; never crash the game because a track could not be created.
        } catch (e: UnsupportedOperationException) {
        }
    }

    private fun free(track: AudioTrack) {
        synchronized(tracks) { tracks.remove(track) }
        track.release()
    }

    override fun release() {
        synchronized(tracks) { tracks.forEach { it.release() }; tracks.clear() }
    }
}
