package com.aschalew.codebreaker.domain

/** The guess the player is currently assembling; slots can be filled and cleared individually. */
data class GuessDraft(val slots: List<PegColour?> = List(Code.LENGTH) { null }) {

    init {
        require(slots.size == Code.LENGTH) { "A draft has exactly ${Code.LENGTH} slots" }
    }

    val filled: Int get() = slots.count { it != null }
    val isEmpty: Boolean get() = filled == 0
    val isComplete: Boolean get() = filled == Code.LENGTH

    operator fun get(index: Int): PegColour? = slots[index]

    /** Puts the colour in the first empty slot; unchanged when every slot is taken. */
    fun add(colour: PegColour): GuessDraft {
        val index = slots.indexOfFirst { it == null }
        return if (index < 0) this else copy(slots = slots.toMutableList().also { it[index] = colour })
    }

    fun removeAt(index: Int): GuessDraft = copy(slots = slots.toMutableList().also { it[index] = null })

    /** Empties the right-most filled slot. */
    fun undo(): GuessDraft {
        val index = slots.indexOfLast { it != null }
        return if (index < 0) this else removeAt(index)
    }

    fun toCode(): Code? = if (isComplete) Code(slots.filterNotNull()) else null
}
