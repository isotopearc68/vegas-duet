package com.Navbuso2.Guzsol.presentation.settings

import androidx.lifecycle.ViewModel
import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.Tempo
import com.Navbuso2.Guzsol.domain.repository.ScoreRepository
import com.Navbuso2.Guzsol.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val scoreRepository: ScoreRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val options = settingsRepository.options()
        val record = scoreRepository.record()
        _state.update {
            it.copy(
                tempo = options.tempo,
                partnerLevel = options.partnerLevel,
                handoffPause = options.handoffPause,
                bestScore = record.bestScore
            )
        }
    }

    fun selectTempo(index: Int) {
        val tempo = Tempo.entries[index.coerceIn(0, Tempo.entries.lastIndex)]
        settingsRepository.setTempo(tempo)
        _state.update { it.copy(tempo = tempo) }
    }

    fun selectPartnerLevel(index: Int) {
        val level = if (index == 1) PartnerLevel.SHOWOFF else PartnerLevel.STEADY
        settingsRepository.setPartnerLevel(level)
        _state.update { it.copy(partnerLevel = level) }
    }

    fun setHandoffPause(enabled: Boolean) {
        settingsRepository.setHandoffPause(enabled)
        _state.update { it.copy(handoffPause = enabled) }
    }

    fun showResetConfirm(visible: Boolean) {
        _state.update { it.copy(confirmResetVisible = visible) }
    }

    fun confirmReset() {
        scoreRepository.reset()
        _state.update { it.copy(confirmResetVisible = false, bestScore = 0) }
    }
}
