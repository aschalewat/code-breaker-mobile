package com.aschalew.codebreaker.domain

import kotlin.random.Random

/** An ordered, fixed-length sequence of pegs. Colours may repeat. */
data class Code(val pegs: List<PegColour>) {

    init {
        require(pegs.size == LENGTH) { "A code needs exactly $LENGTH pegs" }
    }

    operator fun get(index: Int): PegColour = pegs[index]

    companion object {
        const val LENGTH = 4

        fun of(vararg pegs: PegColour): Code = Code(pegs.toList())

        /** Parses e.g. `"red, green, blue, red"`. */
        fun parse(commaSeparated: String): Code = Code(
            commaSeparated.split(",").map { part ->
                PegColour.fromName(part)
                    ?: throw IllegalArgumentException("Unknown colour: '${part.trim()}'")
            },
        )

        fun random(random: Random): Code = Code(List(LENGTH) { PegColour.entries.random(random) })
    }
}
