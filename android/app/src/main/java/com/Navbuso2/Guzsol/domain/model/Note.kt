package com.Navbuso2.Guzsol.domain.model

data class Note(
    val step: Int,
    val lane: Int,
    val offsetMs: Int,
    val verdict: Verdict = Verdict.PERFECT,
    val points: Int = 0
)
