package com.Navbuso2.Guzsol.core.navigation

import com.Navbuso2.Guzsol.domain.model.SetResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val sessionKey: Int) : Screen

    data class GameOver(
        val result: SetResult,
        val leadSteps: List<Int>,
        val responseSteps: List<Int>
    ) : Screen

    data object HowToPlay : Screen

    data object Settings : Screen
}
