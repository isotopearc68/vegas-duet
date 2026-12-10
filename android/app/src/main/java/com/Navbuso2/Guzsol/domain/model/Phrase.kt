package com.Navbuso2.Guzsol.domain.model

data class Phrase(
    val notes: List<Note>,
    val seed: Long
) {
    val steps: List<Int> get() = notes.map { it.step }
}
