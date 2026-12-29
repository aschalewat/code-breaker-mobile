package com.aschalew.codebreaker.domain

import kotlin.random.Random

enum class GameStatus { IN_PROGRESS, WON, LOST }

/** One submitted guess together with its feedback. */
data class Turn(val guess: Code, val feedback: Feedback)

/** Immutable state of a single game: a hidden code and a limited number of guesses. */
data class Game(
    private val secretCode: Code,
    val maxAttempts: Int = MAX_ATTEMPTS,
    val turns: List<Turn> = emptyList(),
) {
    init {
        require(maxAttempts >= 1) { "maxAttempts must be at least 1" }
    }

    val status: GameStatus
        get() = when {
            turns.lastOrNull()?.feedback?.isWin == true -> GameStatus.WON
            turns.size >= maxAttempts -> GameStatus.LOST
            else -> GameStatus.IN_PROGRESS
        }

    val isOver: Boolean get() = status != GameStatus.IN_PROGRESS
    val attemptsUsed: Int get() = turns.size
    val attemptsRemaining: Int get() = maxAttempts - turns.size

    /** The secret is only revealed once the game has ended. */
    val secret: Code? get() = if (isOver) secretCode else null

    /** Scores a guess and returns the updated game. */
    fun submit(guess: Code): Game {
        check(!isOver) { "The game is already over" }
        return copy(turns = turns + Turn(guess, FeedbackEvaluator.evaluate(secretCode, guess)))
    }

    companion object {
        const val MAX_ATTEMPTS = 10

        fun start(random: Random): Game = Game(Code.random(random))
    }
}
