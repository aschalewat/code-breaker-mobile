package com.aschalew.codebreaker.domain

/** The six peg colours a code can be made of. */
enum class PegColour(val label: String) {
    GREEN("Green"),
    YELLOW("Yellow"),
    RED("Red"),
    GRAY("Gray"),
    ORANGE("Orange"),
    BLUE("Blue"),
    ;

    /** 1-based number, used as the colour-blind symbol. */
    val number: Int get() = ordinal + 1

    companion object {
        /** Case-insensitive lookup; also accepts the British spelling "grey". */
        fun fromName(name: String?): PegColour? {
            val normalised = name?.trim()?.uppercase() ?: return null
            if (normalised == "GREY") return GRAY
            return entries.firstOrNull { it.name == normalised }
        }
    }
}
