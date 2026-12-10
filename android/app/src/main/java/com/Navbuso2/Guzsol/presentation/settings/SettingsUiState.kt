package com.Navbuso2.Guzsol.presentation.settings

import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.Tempo

data class SettingsUiState(
    val tempo: Tempo = Tempo.CLUB,
    val partnerLevel: PartnerLevel = PartnerLevel.STEADY,
    val handoffPause: Boolean = true,
    val bestScore: Int = 0,
    val confirmResetVisible: Boolean = false
)
