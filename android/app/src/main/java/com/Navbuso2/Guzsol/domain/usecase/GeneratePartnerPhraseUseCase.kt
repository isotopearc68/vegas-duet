package com.Navbuso2.Guzsol.domain.usecase

import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.domain.model.Note
import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.Phrase
import kotlin.random.Random

class GeneratePartnerPhraseUseCase(private val fallbackSteps: List<Int>) {

    fun invoke(duetIndex: Int, level: PartnerLevel): Phrase {
        var attempt = 1
        while (attempt <= MAX_ATTEMPTS) {
            val seed = (duetIndex.toLong() * 7919L) xor (attempt.toLong() * 104729L)
            val candidate = build(seed, level)
            if (playable(candidate)) return Phrase(candidate, seed)
            attempt++
        }
        val seed = duetIndex.toLong() * 7919L
        val random = Random(seed)
        val notes = fallbackSteps.map { step ->
            Note(step = step, lane = random.nextInt(GameConfig.LANES), offsetMs = 0)
        }
        return Phrase(notes, seed)
    }

    private fun build(seed: Long, level: PartnerLevel): List<Note> {
        val random = Random(seed)
        val steps = linkedSetOf<Int>()
        if (level == PartnerLevel.SHOWOFF) {
            val anchor = random.nextInt(GameConfig.BAR_STEPS - 1)
            steps.add(anchor)
            steps.add(anchor + 1)
        }
        while (steps.size < GameConfig.PHRASE_NOTES) {
            steps.add(random.nextInt(GameConfig.BAR_STEPS))
        }
        return steps.sorted().map { step ->
            Note(
                step = step,
                lane = random.nextInt(GameConfig.LANES),
                offsetMs = random.nextInt(-45, 46)
            )
        }
    }

    private fun playable(notes: List<Note>): Boolean {
        if (notes.size != GameConfig.PHRASE_NOTES) return false
        val taken = notes.map { it.step }.toSet()
        val free = (0 until GameConfig.BAR_STEPS).filterNot { taken.contains(it) }
        if (free.size < GameConfig.PHRASE_NOTES) return false
        val half = GameConfig.BAR_STEPS / 2
        return free.any { it < half } && free.any { it >= half }
    }

    private companion object {
        const val MAX_ATTEMPTS = 20
    }
}
