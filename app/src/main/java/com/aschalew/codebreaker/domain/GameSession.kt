package com.aschalew.codebreaker.domain

import kotlin.random.Random

/**
 * Immutable snapshot tying a [Game], the guess being assembled and the running score together.
 * Every operation returns a new session; no-ops return the same instance.
 */
data class GameSession(
    val game: Game,
    val draft: GuessDraft = GuessDraft(),
    val wins: Int = 0,
    val losses: Int = 0,
) {
    val canSubmit: Boolean get() = !game.isOver && draft.isComplete

    fun newGame(random: Random): GameSession = copy(game = Game.start(random), draft = GuessDraft())

    fun pick(colour: PegColour): GameSession =
        if (game.isOver) this else copy(draft = draft.add(colour))

    fun removeSlot(index: Int): GameSession =
        if (game.isOver || draft[index] == null) this else copy(draft = draft.removeAt(index))

    fun undo(): GameSession = if (game.isOver) this else copy(draft = draft.undo())

    fun clear(): GameSession = if (game.isOver || draft.isEmpty) this else copy(draft = GuessDraft())

    fun submit(): GameSession {
        if (!canSubmit) return this
        val next = game.submit(draft.toCode()!!)
        return copy(
            game = next,
            draft = GuessDraft(),
            wins = wins + if (next.status == GameStatus.WON) 1 else 0,
            losses = losses + if (next.status == GameStatus.LOST) 1 else 0,
        )
    }

    companion object {
        fun start(random: Random): GameSession = GameSession(Game.start(random))
    }
}
