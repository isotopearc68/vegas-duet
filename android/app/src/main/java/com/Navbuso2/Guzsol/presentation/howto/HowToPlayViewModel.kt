package com.Navbuso2.Guzsol.presentation.howto

import androidx.lifecycle.ViewModel
import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.data.sample.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HowToPlayUiState(
    val demoLead: List<Int> = SampleData.openingDemoLead,
    val demoResponse: List<Int> = SampleData.openingDemoResponse,
    val perfectWindowMs: Int = GameConfig.PERFECT_WINDOW_MS,
    val tightWindowMs: Int = GameConfig.TIGHT_WINDOW_MS,
    val looseWindowMs: Int = GameConfig.LOOSE_WINDOW_MS,
    val sparks: Int = GameConfig.SPARKS,
    val expandedCard: Int = -1
)

class HowToPlayViewModel : ViewModel() {

    private val _state = MutableStateFlow(HowToPlayUiState())
    val state: StateFlow<HowToPlayUiState> = _state.asStateFlow()

    fun toggleCard(index: Int) {
        _state.update { it.copy(expandedCard = if (it.expandedCard == index) -1 else index) }
    }
}
