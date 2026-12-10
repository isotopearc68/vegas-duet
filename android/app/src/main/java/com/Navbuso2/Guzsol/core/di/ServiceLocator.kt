package com.Navbuso2.Guzsol.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.Navbuso2.Guzsol.data.local.PreferencesStore
import com.Navbuso2.Guzsol.data.repository.ScoreRepositoryImpl
import com.Navbuso2.Guzsol.data.repository.SettingsRepositoryImpl
import com.Navbuso2.Guzsol.data.sample.SampleData
import com.Navbuso2.Guzsol.domain.usecase.EvaluateDuetUseCase
import com.Navbuso2.Guzsol.domain.usecase.GeneratePartnerPhraseUseCase
import com.Navbuso2.Guzsol.domain.usecase.ScoreNoteUseCase

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory != null) return
        val store = PreferencesStore(context.applicationContext)
        factory = AppViewModelFactory(
            scoreRepository = ScoreRepositoryImpl(store),
            settingsRepository = SettingsRepositoryImpl(store),
            generatePartnerPhrase = GeneratePartnerPhraseUseCase(SampleData.fallbackPhraseSteps),
            scoreNote = ScoreNoteUseCase(),
            evaluateDuet = EvaluateDuetUseCase()
        )
    }

    val viewModelFactory: ViewModelProvider.Factory
        get() = requireNotNull(factory)
}
