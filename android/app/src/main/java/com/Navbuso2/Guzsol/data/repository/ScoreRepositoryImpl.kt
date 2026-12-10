package com.Navbuso2.Guzsol.data.repository

import com.Navbuso2.Guzsol.data.local.PreferencesStore
import com.Navbuso2.Guzsol.domain.model.ClubRecord
import com.Navbuso2.Guzsol.domain.repository.ScoreRepository

class ScoreRepositoryImpl(private val store: PreferencesStore) : ScoreRepository {

    override fun record(): ClubRecord = ClubRecord(
        bestScore = store.int(PreferencesStore.KEY_BEST_SCORE, 0),
        bestAccuracy = store.int(PreferencesStore.KEY_BEST_ACCURACY, 0),
        bestChain = store.float(PreferencesStore.KEY_BEST_CHAIN, 1f)
    )

    override fun submit(score: Int, accuracy: Int, chain: Float): Boolean {
        val current = record()
        if (accuracy > current.bestAccuracy) {
            store.putInt(PreferencesStore.KEY_BEST_ACCURACY, accuracy)
        }
        if (chain > current.bestChain) {
            store.putFloat(PreferencesStore.KEY_BEST_CHAIN, chain)
        }
        if (score > current.bestScore) {
            store.putInt(PreferencesStore.KEY_BEST_SCORE, score)
            return true
        }
        return false
    }

    override fun reset() {
        store.clear(
            listOf(
                PreferencesStore.KEY_BEST_SCORE,
                PreferencesStore.KEY_BEST_ACCURACY,
                PreferencesStore.KEY_BEST_CHAIN
            )
        )
    }
}
