package com.Navbuso2.Guzsol.presentation.menu

import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.Tempo

data class MenuUiState(
    val bestScore: Int = 0,
    val bestAccuracy: Int = 0,
    val bestChain: Float = 1f,
    val mode: GameMode = GameMode.PRACTICE,
    val tempo: Tempo = Tempo.CLUB
) {
    val statsVisible: Boolean get() = bestScore > 0 && bestAccuracy > 0
}
