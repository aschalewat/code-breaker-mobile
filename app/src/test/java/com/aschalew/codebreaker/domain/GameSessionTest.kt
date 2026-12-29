package com.aschalew.codebreaker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameSessionTest {
    private val secret = Code.parse("red,green,blue,yellow")

    private fun session() = GameSession(Game(secret))

    private fun GameSession.fill(code: String): GameSession =
        Code.parse(code).pegs.fold(this) { s, p -> s.pick(p) }

    @Test fun submit_needsCompleteDraft() {
        val s = session().pick(PegColour.RED)
        assertFalse(s.canSubmit)
        assertSame(s, s.submit())
    }

    @Test fun submit_scoresClearsDraftAndCountsWin() {
        val s = session().fill("red,green,blue,yellow").submit()
        assertEquals(GameStatus.WON, s.game.status)
        assertTrue(s.draft.isEmpty)
        assertEquals(1, s.wins)
        assertEquals(0, s.losses)
        assertTrue(s.game.turns.single().feedback.isWin)
    }

    @Test fun tenMisses_countAsLossAndLockInput() {
        var s = session()
        repeat(Game.MAX_ATTEMPTS) { s = s.fill("gray,gray,gray,gray").submit() }
        assertEquals(1, s.losses)
        assertTrue(s.pick(PegColour.RED).draft.isEmpty)
    }

    @Test fun newGame_resetsBoardButKeepsScore() {
        val won = session().fill("red,green,blue,yellow").submit()
        val next = won.newGame(Random(1))
        assertEquals(GameStatus.IN_PROGRESS, next.game.status)
        assertEquals(0, next.game.attemptsUsed)
        assertEquals(1, next.wins)
    }

    @Test fun removeSlot_clearAndUndo_noOpsReturnSameInstance() {
        val empty = session()
        assertSame(empty, empty.removeSlot(0))
        assertSame(empty, empty.clear())
        val one = empty.pick(PegColour.RED)
        assertTrue(one.removeSlot(0).draft.isEmpty)
        assertTrue(one.clear().draft.isEmpty)
        assertTrue(one.undo().draft.isEmpty)
    }
}
