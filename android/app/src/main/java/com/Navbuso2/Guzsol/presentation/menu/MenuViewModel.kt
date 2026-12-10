package com.Navbuso2.Guzsol.presentation.menu

import androidx.lifecycle.ViewModel
import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.repository.ScoreRepository
import com.Navbuso2.Guzsol.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val scoreRepository: ScoreRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val record = scoreRepository.record()
        val options = settingsRepository.options()
        _state.update {
            it.copy(
                bestScore = record.bestScore,
                bestAccuracy = record.bestAccuracy,
                bestChain = record.bestChain,
                mode = options.mode,
                tempo = options.tempo
            )
        }
    }

    fun selectMode(index: Int) {
        val mode = if (index == 1) GameMode.DUET else GameMode.PRACTICE
        settingsRepository.setMode(mode)
        _state.update { it.copy(mode = mode) }
    }
}
