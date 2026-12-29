package com.aschalew.codebreaker.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SynthTest {
    @Test fun everyEventHasNotes() {
        SoundEvent.entries.forEach { assertTrue(it.name, Synth.notes(it).isNotEmpty()) }
    }

    @Test fun render_lengthMatchesDuration() {
        val pcm = Synth.render(listOf(Note(440.0, 100)))
        assertEquals(Synth.SAMPLE_RATE / 10, pcm.size)
    }

    @Test fun render_startsAndEndsQuietToAvoidClicks() {
        val pcm = Synth.render(listOf(Note(440.0, 100)))
        assertEquals(0, pcm.first().toInt())
        assertTrue(kotlin.math.abs(pcm.last().toInt()) < 3000)
    }

    @Test fun render_silenceIsZero() {
        assertTrue(Synth.render(listOf(Note(0.0, 20))).all { it.toInt() == 0 })
    }
}
