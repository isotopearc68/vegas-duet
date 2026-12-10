package com.Navbuso2.Guzsol.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val SCREEN_FADE_MS = 320
    const val TICK_MS = 16L

    const val BAR_STEPS = 8
    const val PHRASE_NOTES = 4
    const val MAX_PASSES = 2
    const val SPARKS = 3
    const val LANES = 4
    const val DUETS_PER_SET = 5

    const val PERFECT_WINDOW_MS = 60
    const val TIGHT_WINDOW_MS = 130
    const val LOOSE_WINDOW_MS = 220

    const val PERFECT_POINTS = 100
    const val TIGHT_POINTS = 60
    const val LOOSE_POINTS = 25

    const val CLEAN_COMPLEMENT_BONUS = 150
    const val DUET_BONUS_STEP = 50
    const val SPOTLIGHT_MULTIPLIER = 2

    const val HANDOFF_AUTO_MS = 4000L
    const val REVEAL_HOLD_MS = 2400L
    const val VERDICT_LIFE_MS = 520L
    const val PAD_LIGHT_MS = 220L

    val BEAT_LADDER = intArrayOf(520, 470, 420, 375, 330)
    val CHAIN_LADDER = floatArrayOf(1f, 1.5f, 2f, 3f)

    fun beatForDuet(duetIndex: Int, startingBeatMs: Int): Int {
        val base = BEAT_LADDER[(duetIndex - 1).coerceIn(0, BEAT_LADDER.lastIndex)]
        val shift = startingBeatMs - BEAT_LADDER[0]
        return (base + shift).coerceIn(240, 760)
    }
}
