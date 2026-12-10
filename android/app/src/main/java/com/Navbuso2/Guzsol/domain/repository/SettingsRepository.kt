package com.Navbuso2.Guzsol.domain.repository

import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.StageOptions
import com.Navbuso2.Guzsol.domain.model.Tempo

interface SettingsRepository {
    fun options(): StageOptions
    fun setMode(mode: GameMode)
    fun setTempo(tempo: Tempo)
    fun setPartnerLevel(level: PartnerLevel)
    fun setHandoffPause(enabled: Boolean)
}
