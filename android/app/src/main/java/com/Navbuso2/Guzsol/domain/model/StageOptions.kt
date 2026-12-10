package com.Navbuso2.Guzsol.domain.model

data class StageOptions(
    val mode: GameMode,
    val tempo: Tempo,
    val partnerLevel: PartnerLevel,
    val handoffPause: Boolean
)
