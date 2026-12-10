package com.Navbuso2.Guzsol.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.core.di.ServiceLocator
import com.Navbuso2.Guzsol.core.navigation.Screen
import com.Navbuso2.Guzsol.core.theme.BgDeep
import com.Navbuso2.Guzsol.presentation.game.GameScreen
import com.Navbuso2.Guzsol.presentation.gameover.GameOverScreen
import com.Navbuso2.Guzsol.presentation.howto.HowToPlayScreen
import com.Navbuso2.Guzsol.presentation.menu.MenuScreen
import com.Navbuso2.Guzsol.presentation.settings.SettingsScreen
import com.Navbuso2.Guzsol.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = screen !is Screen.Splash) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            label = "screenHost",
            transitionSpec = {
                when (targetState) {
                    is Screen.Game ->
                        (fadeIn(tween(GameConfig.SCREEN_FADE_MS)) +
                            slideInVertically { full -> full / 12 }) togetherWith
                            fadeOut(tween(260))

                    is Screen.GameOver ->
                        (fadeIn(tween(GameConfig.SCREEN_FADE_MS)) +
                            scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(260))

                    else -> fadeIn(tween(GameConfig.SCREEN_FADE_MS)) togetherWith
                        fadeOut(tween(280))
                }
            }
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashScreen(onFinished = appViewModel::onSplashFinished)

                is Screen.Menu -> MenuScreen(
                    onPlay = appViewModel::openGame,
                    onRules = appViewModel::openHowToPlay,
                    onSettings = appViewModel::openSettings
                )

                is Screen.Game -> GameScreen(
                    sessionKey = target.sessionKey,
                    onMenu = appViewModel::openMenu,
                    onSetOver = appViewModel::openResult
                )

                is Screen.GameOver -> GameOverScreen(
                    result = target.result,
                    leadSteps = target.leadSteps,
                    responseSteps = target.responseSteps,
                    onPlayAgain = appViewModel::openGame,
                    onMenu = appViewModel::openMenu
                )

                is Screen.HowToPlay -> HowToPlayScreen(onMenu = appViewModel::openMenu)

                is Screen.Settings -> SettingsScreen(onMenu = appViewModel::openMenu)
            }
        }
    }
}
