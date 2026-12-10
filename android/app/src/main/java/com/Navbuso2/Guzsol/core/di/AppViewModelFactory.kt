package com.Navbuso2.Guzsol.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Navbuso2.Guzsol.domain.repository.ScoreRepository
import com.Navbuso2.Guzsol.domain.repository.SettingsRepository
import com.Navbuso2.Guzsol.domain.usecase.EvaluateDuetUseCase
import com.Navbuso2.Guzsol.domain.usecase.GeneratePartnerPhraseUseCase
import com.Navbuso2.Guzsol.domain.usecase.ScoreNoteUseCase
import com.Navbuso2.Guzsol.presentation.app.AppViewModel
import com.Navbuso2.Guzsol.presentation.game.GameViewModel
import com.Navbuso2.Guzsol.presentation.gameover.GameOverViewModel
import com.Navbuso2.Guzsol.presentation.howto.HowToPlayViewModel
import com.Navbuso2.Guzsol.presentation.menu.MenuViewModel
import com.Navbuso2.Guzsol.presentation.settings.SettingsViewModel
import com.Navbuso2.Guzsol.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val scoreRepository: ScoreRepository,
    private val settingsRepository: SettingsRepository,
    private val generatePartnerPhrase: GeneratePartnerPhraseUseCase,
    private val scoreNote: ScoreNoteUseCase,
    private val evaluateDuet: EvaluateDuetUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(scoreRepository, settingsRepository)

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    scoreRepository,
                    settingsRepository,
                    generatePartnerPhrase,
                    scoreNote,
                    evaluateDuet
                )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(scoreRepository)

            modelClass.isAssignableFrom(HowToPlayViewModel::class.java) -> HowToPlayViewModel()
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settingsRepository, scoreRepository)

            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
