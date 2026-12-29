package com.aschalew.codebreaker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessDraftTest {
    @Test fun add_fillsFirstEmptySlot() {
        val draft = GuessDraft().add(PegColour.RED).add(PegColour.BLUE).removeAt(0).add(PegColour.GREEN)
        assertEquals(PegColour.GREEN, draft[0])
        assertEquals(PegColour.BLUE, draft[1])
    }

    @Test fun add_whenFull_isIgnored() {
        val full = GuessDraft().add(PegColour.RED).add(PegColour.RED).add(PegColour.RED).add(PegColour.RED)
        assertTrue(full.isComplete)
        assertEquals(full, full.add(PegColour.BLUE))
    }

    @Test fun undo_removesRightmostFilled() {
        val draft = GuessDraft().add(PegColour.RED).add(PegColour.BLUE).undo()
        assertEquals(PegColour.RED, draft[0])
        assertNull(draft[1])
    }

    @Test fun undo_whenEmpty_returnsSame() {
        val empty = GuessDraft()
        assertSame(empty, empty.undo())
    }

    @Test fun toCode_onlyWhenComplete() {
        val partial = GuessDraft().add(PegColour.RED)
        assertNull(partial.toCode())
        val code = partial.add(PegColour.GREEN).add(PegColour.BLUE).add(PegColour.GRAY).toCode()
        assertEquals(Code.parse("red,green,blue,gray"), code)
    }
}
