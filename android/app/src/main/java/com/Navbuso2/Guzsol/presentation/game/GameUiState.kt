package com.Navbuso2.Guzsol.presentation.game

import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.Note
import com.Navbuso2.Guzsol.domain.model.SetResult
import com.Navbuso2.Guzsol.domain.model.Verdict

enum class GamePhase {
    IDLE,
    LEAD,
    HANDOFF,
    RESPONSE,
    REVEAL
}

data class GameUiState(
    val phase: GamePhase = GamePhase.IDLE,
    val mode: GameMode = GameMode.PRACTICE,
    val duetIndex: Int = 1,
    val beatMs: Int = GameConfig.BEAT_LADDER[0],
    val playhead: Int = 0,
    val leadNotes: List<Note> = emptyList(),
    val responseNotes: List<Note> = emptyList(),
    val litLeadLane: Int = -1,
    val litResponseLane: Int = -1,
    val sparks: Int = GameConfig.SPARKS,
    val score: Int = 0,
    val chain: Float = 1f,
    val spotlightLane: Int = 0,
    val lastVerdict: Verdict? = null,
    val verdictLane: Int = 0,
    val verdictId: Int = 0,
    val revealedSteps: Int = 0,
    val paused: Boolean = false,
    val pauseVisible: Boolean = false,
    val handoffVisible: Boolean = false,
    val perfectNotes: Int = 0,
    val cleanAnswers: Int = 0,
    val gradedNotes: Int = 0,
    val scoredNotes: Int = 0,
    val bestChain: Float = 1f
) {
    val leadSteps: List<Int> get() = leadNotes.map { it.step }
    val responseSteps: List<Int> get() = responseNotes.map { it.step }
    val noteCount: Int
        get() = if (phase == GamePhase.LEAD) leadNotes.size else responseNotes.size
}

sealed interface GameEvent {
    data class SetOver(
        val result: SetResult,
        val leadSteps: List<Int>,
        val responseSteps: List<Int>
    ) : GameEvent
}
