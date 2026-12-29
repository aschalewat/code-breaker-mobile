package com.aschalew.codebreaker.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FeedbackEvaluatorTest {

    private fun check(secret: String, guess: String, exact: Int, misplaced: Int) {
        assertEquals(
            "secret [$secret] guess [$guess]",
            Feedback(exact, misplaced),
            FeedbackEvaluator.evaluate(Code.parse(secret), Code.parse(guess)),
        )
    }

    @Test fun scoresGuessAgainstSecret() {
        check("red,green,blue,yellow", "red,green,blue,yellow", 4, 0)
        check("red,green,blue,yellow", "green,red,yellow,blue", 0, 4)
        check("red,green,blue,yellow", "gray,gray,orange,orange", 0, 0)
        check("red,green,blue,yellow", "red,gray,gray,gray", 1, 0)
        check("red,green,blue,yellow", "gray,red,gray,gray", 0, 1)
    }

    @Test fun repeatedColours_areNotDoubleCounted() {
        check("red,red,blue,blue", "red,red,red,red", 2, 0)
        check("red,red,blue,blue", "blue,blue,red,red", 0, 4)
        check("red,green,green,blue", "green,green,red,red", 1, 2)
        check("red,red,red,blue", "red,blue,blue,blue", 2, 0)
        check("red,blue,gray,gray", "gray,gray,gray,red", 1, 2)
        check("green,green,green,green", "green,green,green,green", 4, 0)
        check("green,yellow,yellow,yellow", "yellow,green,green,green", 0, 2)
    }
}
