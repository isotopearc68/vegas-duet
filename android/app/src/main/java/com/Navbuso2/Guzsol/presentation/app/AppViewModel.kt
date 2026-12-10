package com.Navbuso2.Guzsol.presentation.app

import androidx.lifecycle.ViewModel
import com.Navbuso2.Guzsol.core.navigation.Screen
import com.Navbuso2.Guzsol.domain.model.SetResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = mutableListOf<Screen>()
    private var sessionKey = 0

    fun onSplashFinished() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openGame() {
        sessionKey++
        push(Screen.Game(sessionKey))
    }

    fun openHowToPlay() {
        push(Screen.HowToPlay)
    }

    fun openSettings() {
        push(Screen.Settings)
    }

    fun openResult(result: SetResult, leadSteps: List<Int>, responseSteps: List<Int>) {
        backStack.removeAll { it is Screen.Game }
        _screen.value = Screen.GameOver(result, leadSteps, responseSteps)
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }

    private fun push(target: Screen) {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.add(current)
        _screen.value = target
    }
}
