package com.aschalew.codebreaker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class CodeTest {
    @Test fun parse_acceptsCaseSpacesAndGrey() {
        assertEquals(
            Code.of(PegColour.RED, PegColour.GRAY, PegColour.BLUE, PegColour.GREEN),
            Code.parse(" Red, GREY ,blue,green"),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun parse_unknownColour_throws() {
        Code.parse("red,pink,blue,green")
    }

    @Test(expected = IllegalArgumentException::class)
    fun constructor_wrongLength_throws() {
        Code.parse("red,red,red")
    }

    @Test fun random_isDeterministicForSeed() {
        assertEquals(Code.random(Random(7)), Code.random(Random(7)))
    }

    @Test fun fromName_null_returnsNull() {
        assertNull(PegColour.fromName(null))
    }

    @Test fun numbers_areOneBased() {
        assertEquals(1, PegColour.GREEN.number)
        assertEquals(6, PegColour.BLUE.number)
    }
}
