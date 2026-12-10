package com.Navbuso2.Guzsol.domain.usecase

import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.domain.model.Verdict
import kotlin.math.abs
import kotlin.math.roundToInt

class ScoreNoteUseCase {

    fun verdict(offsetMs: Int): Verdict {
        val distance = abs(offsetMs)
        return when {
            distance <= GameConfig.PERFECT_WINDOW_MS -> Verdict.PERFECT
            distance <= GameConfig.TIGHT_WINDOW_MS -> Verdict.TIGHT
            distance <= GameConfig.LOOSE_WINDOW_MS -> Verdict.LOOSE
            else -> Verdict.OFFBEAT
        }
    }

    fun points(verdict: Verdict, spotlight: Boolean, chain: Float): Int {
        val base = when (verdict) {
            Verdict.PERFECT -> GameConfig.PERFECT_POINTS
            Verdict.TIGHT -> GameConfig.TIGHT_POINTS
            Verdict.LOOSE -> GameConfig.LOOSE_POINTS
            else -> 0
        }
        if (base == 0) return 0
        val lane = if (spotlight) GameConfig.SPOTLIGHT_MULTIPLIER else 1
        return (base * lane * chain).roundToInt()
    }

    fun nextChain(current: Float, verdict: Verdict): Float {
        if (verdict != Verdict.PERFECT) return GameConfig.CHAIN_LADDER.first()
        val index = GameConfig.CHAIN_LADDER.indexOfFirst { it >= current - 0.001f }
        val next = (if (index < 0) 0 else index) + 1
        return GameConfig.CHAIN_LADDER[next.coerceAtMost(GameConfig.CHAIN_LADDER.lastIndex)]
    }
}
