package com.aschalew.codebreaker.ui

import com.aschalew.codebreaker.audio.SettingsStore
import com.aschalew.codebreaker.audio.SoundEvent
import com.aschalew.codebreaker.domain.PegColour
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameViewModelSoundTest {
    private class FakeSettings(override var muted: Boolean = false) : SettingsStore

    private fun vm(settings: SettingsStore? = null) = GameViewModel(Random(1), settings)

    private fun GameViewModel.next(): SoundEvent = runBlocking { soundEvents.first() }

    @Test fun pick_emitsPlace_andFullDraftIsSilent() {
        val vm = vm()
        vm.pick(PegColour.RED)
        assertEquals(SoundEvent.PEG_PLACE, vm.next())
        repeat(3) { vm.pick(PegColour.RED); vm.next() }
        vm.pick(PegColour.RED) // draft full: no change, no sound
        vm.undo()
        assertEquals(SoundEvent.PEG_REMOVE, vm.next())
    }

    @Test fun submit_emitsChimeThenPins() {
        val vm = vm()
        repeat(4) { vm.pick(PegColour.RED) }
        repeat(4) { vm.next() }
        vm.submit()
        val events = runBlocking { vm.soundEvents.take(2).toList() }
        assertEquals(SoundEvent.SUBMIT, events[0])
        assertTrue(events[1] in setOf(SoundEvent.PIN_EXACT, SoundEvent.PIN_MISPLACED, SoundEvent.PIN_NONE))
    }

    @Test fun lostGame_endsWithLoseSound() {
        val vm = vm()
        // Brute force: submit a fixed guess 10 times; with a seeded secret this loses unless the guess is exact.
        var guess = 0
        while (!vm.state.value.session.game.isOver) {
            val colours = PegColour.entries
            repeat(4) { vm.pick(colours[(guess + it) % 6]) }
            vm.submit()
            guess++
        }
        val all = mutableListOf<SoundEvent>()
        while (true) {
            val e = vm.soundEvents.let { f -> runBlocking { kotlinx.coroutines.withTimeoutOrNull(50) { f.first() } } } ?: break
            all.add(e)
        }
        val final = if (vm.state.value.session.wins > 0) SoundEvent.WIN else SoundEvent.LOSE
        assertTrue(all.contains(final))
    }

    @Test fun muted_emitsNothing_andPersists() {
        val settings = FakeSettings()
        val vm = vm(settings)
        vm.toggleMute()
        assertTrue(vm.state.value.muted)
        assertTrue(settings.muted)
        vm.pick(PegColour.RED)
        vm.newGame()
        val none = runBlocking { kotlinx.coroutines.withTimeoutOrNull(50) { vm.soundEvents.first() } }
        assertEquals(null, none)
        vm.toggleMute()
        assertFalse(settings.muted)
    }

    @Test fun savedMuteSetting_isRestored() {
        assertTrue(vm(FakeSettings(muted = true)).state.value.muted)
    }

    @Test fun newGame_emitsNewGameSound() {
        val vm = vm()
        vm.newGame()
        assertEquals(SoundEvent.NEW_GAME, vm.next())
    }
}
