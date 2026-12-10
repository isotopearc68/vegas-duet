package com.Navbuso2.Guzsol.domain.model

data class SetResult(
    val outcome: Outcome,
    val score: Int,
    val accuracy: Int,
    val perfectNotes: Int,
    val bestChain: Float,
    val cleanAnswers: Int,
    val duetsPlayed: Int,
    val newRecord: Boolean
)
