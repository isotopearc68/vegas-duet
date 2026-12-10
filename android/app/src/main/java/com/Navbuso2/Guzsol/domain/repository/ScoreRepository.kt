package com.Navbuso2.Guzsol.domain.repository

import com.Navbuso2.Guzsol.domain.model.ClubRecord

interface ScoreRepository {
    fun record(): ClubRecord
    fun submit(score: Int, accuracy: Int, chain: Float): Boolean
    fun reset()
}
