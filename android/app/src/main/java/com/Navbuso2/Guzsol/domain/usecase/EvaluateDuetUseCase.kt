package com.Navbuso2.Guzsol.domain.usecase

import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.domain.model.Note

class EvaluateDuetUseCase {

    fun cleanComplement(leadNotes: List<Note>, responseNotes: List<Note>): Boolean {
        if (responseNotes.size < GameConfig.PHRASE_NOTES) return false
        val leadSteps = leadNotes.map { it.step }.toSet()
        return responseNotes.none { leadSteps.contains(it.step) }
    }

    fun bonus(duetIndex: Int, clean: Boolean): Int {
        val ladder = GameConfig.DUET_BONUS_STEP * duetIndex
        return if (clean) ladder + GameConfig.CLEAN_COMPLEMENT_BONUS else ladder
    }

    fun accuracy(graded: Int, scored: Int): Int {
        if (graded <= 0) return 0
        return ((scored * 100f) / graded).toInt().coerceIn(0, 100)
    }

    fun spotlightLane(duetIndex: Int): Int = (duetIndex * 3) % GameConfig.LANES
}
