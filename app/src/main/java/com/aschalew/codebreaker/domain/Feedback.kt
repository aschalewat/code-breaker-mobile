package com.aschalew.codebreaker.domain

/**
 * Result of comparing a guess with the secret code.
 *
 * @property exact pegs with the right colour in the right position (black pins)
 * @property misplaced pegs with a right colour in the wrong position (white pins)
 */
data class Feedback(val exact: Int, val misplaced: Int) {

    init {
        require(exact >= 0 && misplaced >= 0 && exact + misplaced <= Code.LENGTH) {
            "Invalid feedback: $exact exact, $misplaced misplaced"
        }
    }

    val isWin: Boolean get() = exact == Code.LENGTH
}
