package com.Navbuso2.Guzsol.data.sample

import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.Tempo

object SampleData {

    val fallbackPhraseSteps = listOf(0, 2, 4, 6)

    val openingDemoLead = listOf(0, 3)
    val openingDemoResponse = listOf(1, 5)

    val defaultMode = GameMode.PRACTICE
    val defaultTempo = Tempo.CLUB
    val defaultPartnerLevel = PartnerLevel.STEADY
    const val defaultHandoffPause = true
}
