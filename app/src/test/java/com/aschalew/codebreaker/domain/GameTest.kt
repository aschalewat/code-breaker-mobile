package com.aschalew.codebreaker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private val secret = Code.parse("red,green,blue,yellow")
    private val miss = Code.parse("gray,gray,gray,gray")

    @Test fun newGame_isInProgressAndHidesSecret() {
        val game = Game(secret)
        assertEquals(GameStatus.IN_PROGRESS, game.status)
        assertNull(game.secret)
        assertEquals(10, game.attemptsRemaining)
    }

    @Test fun correctGuess_winsAndRevealsSecret() {
        val game = Game(secret).submit(secret)
        assertEquals(GameStatus.WON, game.status)
        assertEquals(secret, game.secret)
        assertTrue(game.isOver)
    }

    @Test fun playerGetsExactlyTenGuesses() {
        var game = Game(secret)
        repeat(9) { game = game.submit(miss) }
        assertFalse(game.isOver)
        game = game.submit(miss)
        assertEquals(GameStatus.LOST, game.status)
        assertEquals(10, game.attemptsUsed)
        assertNotNull(game.secret)
    }

    @Test fun winOnLastAttempt_isAWin() {
        var game = Game(secret)
        repeat(9) { game = game.submit(miss) }
        assertEquals(GameStatus.WON, game.submit(secret).status)
    }

    @Test(expected = IllegalStateException::class)
    fun submitAfterGameOver_throws() {
        Game(secret).submit(secret).submit(miss)
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroAttempts_rejected() {
        Game(secret, maxAttempts = 0)
    }
}
