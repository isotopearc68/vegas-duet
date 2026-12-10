package com.Navbuso2.Guzsol.data.repository

import com.Navbuso2.Guzsol.data.local.PreferencesStore
import com.Navbuso2.Guzsol.data.sample.SampleData
import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.StageOptions
import com.Navbuso2.Guzsol.domain.model.Tempo
import com.Navbuso2.Guzsol.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    override fun options(): StageOptions = StageOptions(
        mode = readEnum(PreferencesStore.KEY_MODE, SampleData.defaultMode) { GameMode.valueOf(it) },
        tempo = readEnum(PreferencesStore.KEY_TEMPO, SampleData.defaultTempo) { Tempo.valueOf(it) },
        partnerLevel = readEnum(PreferencesStore.KEY_PARTNER, SampleData.defaultPartnerLevel) {
            PartnerLevel.valueOf(it)
        },
        handoffPause = store.boolean(PreferencesStore.KEY_HANDOFF, SampleData.defaultHandoffPause)
    )

    override fun setMode(mode: GameMode) = store.putString(PreferencesStore.KEY_MODE, mode.name)

    override fun setTempo(tempo: Tempo) = store.putString(PreferencesStore.KEY_TEMPO, tempo.name)

    override fun setPartnerLevel(level: PartnerLevel) =
        store.putString(PreferencesStore.KEY_PARTNER, level.name)

    override fun setHandoffPause(enabled: Boolean) =
        store.putBoolean(PreferencesStore.KEY_HANDOFF, enabled)

    private fun <T> readEnum(key: String, fallback: T, parse: (String) -> T): T {
        val raw = store.string(key, "")
        if (raw.isEmpty()) return fallback
        return runCatching { parse(raw) }.getOrDefault(fallback)
    }
}
