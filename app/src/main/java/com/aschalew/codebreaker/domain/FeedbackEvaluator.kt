package com.aschalew.codebreaker.domain

/** Standard two-pass code-breaking scoring that stays correct when colours repeat. */
object FeedbackEvaluator {

    fun evaluate(secret: Code, guess: Code): Feedback {
        val secretLeft = IntArray(PegColour.entries.size)
        val guessLeft = IntArray(PegColour.entries.size)
        var exact = 0
        for (i in 0 until Code.LENGTH) {
            val s = secret[i]
            val g = guess[i]
            if (s == g) {
                exact++
            } else {
                secretLeft[s.ordinal]++
                guessLeft[g.ordinal]++
            }
        }
        val misplaced = secretLeft.indices.sumOf { minOf(secretLeft[it], guessLeft[it]) }
        return Feedback(exact, misplaced)
    }
}
