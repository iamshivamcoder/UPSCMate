package com.example.upscmate.data.database.entity.study

enum class SessionType {
    FOCUS,
    BREAK;

    companion object {
        fun fromString(value: String): SessionType = valueOf(value.uppercase())

        fun fromStringOrNull(value: String): SessionType? =
            try {
                valueOf(value.uppercase())
            } catch (e: IllegalArgumentException) {
                null
            }

        fun isFocusSession(value: String?): Boolean = value?.uppercase() == FOCUS.name
    }

    override fun toString(): String = name
}