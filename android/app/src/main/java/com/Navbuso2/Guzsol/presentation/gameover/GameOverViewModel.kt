package com.Navbuso2.Guzsol.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Navbuso2.Guzsol.domain.repository.ScoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameOverViewModel(private val scoreRepository: ScoreRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val record = scoreRepository.record()
        _state.update { it.copy(bestScore = record.bestScore, bestChain = record.bestChain) }
    }
}
