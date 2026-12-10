package com.Navbuso2.Guzsol.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.Note
import com.Navbuso2.Guzsol.domain.model.Outcome
import com.Navbuso2.Guzsol.domain.model.SetResult
import com.Navbuso2.Guzsol.domain.model.StageOptions
import com.Navbuso2.Guzsol.domain.model.Verdict
import com.Navbuso2.Guzsol.domain.repository.ScoreRepository
import com.Navbuso2.Guzsol.domain.repository.SettingsRepository
import com.Navbuso2.Guzsol.domain.usecase.EvaluateDuetUseCase
import com.Navbuso2.Guzsol.domain.usecase.GeneratePartnerPhraseUseCase
import com.Navbuso2.Guzsol.domain.usecase.ScoreNoteUseCase
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val scoreRepository: ScoreRepository,
    private val settingsRepository: SettingsRepository,
    private val generatePartnerPhrase: GeneratePartnerPhraseUseCase,
    private val scoreNote: ScoreNoteUseCase,
    private val evaluateDuet: EvaluateDuetUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var sessionKey = -1
    private var options: StageOptions = settingsRepository.options()
    private var loopJob: Job? = null
    private var handoffJob: Job? = null
    private var revealJob: Job? = null
    private var padJob: Job? = null
    private var phaseStart = 0L
    private var pausedAt = 0L
    private var over = false

    fun startSession(key: Int) {
        if (sessionKey == key) return
        sessionKey = key
        over = false
        cancelJobs()
        options = settingsRepository.options()
        _state.value = GameUiState(
            mode = options.mode,
            beatMs = GameConfig.beatForDuet(1, options.tempo.beatMs),
            spotlightLane = evaluateDuet.spotlightLane(1)
        )
    }

    fun onPrimaryAction() {
        when (_state.value.phase) {
            GamePhase.IDLE -> beginLead()
            GamePhase.LEAD -> closeLead()
            GamePhase.RESPONSE -> closeResponse()
            GamePhase.REVEAL -> advanceDuet()
            GamePhase.HANDOFF -> dismissHandoff()
        }
    }

    fun onHandoffReady() {
        dismissHandoff()
    }

    fun onLeadPad(lane: Int) {
        val current = _state.value
        if (current.paused) return
        when (current.phase) {
            GamePhase.LEAD ->
                if (current.mode == GameMode.DUET) recordLeadNote(lane) else flashLead(lane)
            GamePhase.RESPONSE -> penalise(lane, Verdict.WRONG_ROW, 1)
            else -> flashLead(lane)
        }
    }

    fun onResponsePad(lane: Int) {
        val current = _state.value
        if (current.paused) return
        if (current.phase != GamePhase.RESPONSE) {
            flashResponse(lane)
            return
        }
        if (current.responseNotes.size >= GameConfig.PHRASE_NOTES) return

        val placement = placement(current.beatMs)
        val step = placement.first
        val offset = placement.second
        val spotlight = lane == current.spotlightLane

        if (current.leadSteps.contains(step)) {
            penalise(lane, Verdict.COLLISION, if (spotlight) 2 else 1)
            return
        }

        val verdict = scoreNote.verdict(offset)
        val points = scoreNote.points(verdict, spotlight, current.chain)
        val chain = scoreNote.nextChain(current.chain, verdict)
        val note = Note(step, lane, offset, verdict, points)

        _state.update {
            it.copy(
                responseNotes = it.responseNotes + note,
                score = it.score + points,
                chain = chain,
                bestChain = maxOf(it.bestChain, chain),
                litResponseLane = lane,
                lastVerdict = verdict,
                verdictLane = lane,
                verdictId = it.verdictId + 1,
                gradedNotes = it.gradedNotes + 1,
                scoredNotes = if (verdict == Verdict.OFFBEAT) it.scoredNotes else it.scoredNotes + 1,
                perfectNotes = if (verdict == Verdict.PERFECT) it.perfectNotes + 1 else it.perfectNotes
            )
        }
        schedulePadRelease()
        if (_state.value.responseNotes.size >= GameConfig.PHRASE_NOTES) closeResponse()
    }

    fun togglePause(visible: Boolean) {
        val current = _state.value
        if (visible == current.pauseVisible) return
        if (visible) {
            pausedAt = now()
            _state.update { it.copy(pauseVisible = true, paused = true) }
        } else {
            if (pausedAt > 0L) phaseStart += now() - pausedAt
            pausedAt = 0L
            _state.update { it.copy(pauseVisible = false, paused = false) }
        }
    }

    fun endSetEarly() {
        finish(Outcome.HOUSE_LIGHTS)
    }

    fun pause() {
        loopJob?.cancel()
        loopJob = null
        if (!_state.value.paused && _state.value.phase != GamePhase.IDLE) {
            pausedAt = now()
            _state.update { it.copy(paused = true) }
        }
    }

    override fun onCleared() {
        cancelJobs()
        super.onCleared()
    }

    private fun beginLead() {
        val current = _state.value
        val partner = if (current.mode == GameMode.PRACTICE) {
            generatePartnerPhrase.invoke(current.duetIndex, options.partnerLevel).notes
        } else {
            emptyList()
        }
        phaseStart = now()
        pausedAt = 0L
        _state.update {
            it.copy(
                phase = GamePhase.LEAD,
                leadNotes = partner,
                responseNotes = emptyList(),
                playhead = 0,
                litLeadLane = -1,
                litResponseLane = -1,
                revealedSteps = 0,
                paused = false
            )
        }
        runLoop()
    }

    private fun closeLead() {
        if (_state.value.phase != GamePhase.LEAD) return
        val current = _state.value
        val lead = if (current.leadNotes.isEmpty()) {
            generatePartnerPhrase.invoke(current.duetIndex, options.partnerLevel).notes
        } else {
            current.leadNotes
        }
        _state.update { it.copy(leadNotes = lead) }
        if (current.mode == GameMode.DUET && options.handoffPause) {
            loopJob?.cancel()
            loopJob = null
            _state.update { it.copy(phase = GamePhase.HANDOFF, handoffVisible = true) }
            handoffJob?.cancel()
            handoffJob = viewModelScope.launch {
                delay(GameConfig.HANDOFF_AUTO_MS)
                dismissHandoff()
            }
        } else {
            beginResponse()
        }
    }

    private fun dismissHandoff() {
        handoffJob?.cancel()
        handoffJob = null
        if (_state.value.phase != GamePhase.HANDOFF) return
        _state.update { it.copy(handoffVisible = false) }
        beginResponse()
    }

    private fun beginResponse() {
        phaseStart = now()
        pausedAt = 0L
        _state.update {
            it.copy(
                phase = GamePhase.RESPONSE,
                responseNotes = emptyList(),
                playhead = 0,
                litLeadLane = -1,
                litResponseLane = -1,
                handoffVisible = false,
                paused = false
            )
        }
        runLoop()
    }

    private fun closeResponse() {
        if (_state.value.phase != GamePhase.RESPONSE) return
        val current = _state.value
        val clean = evaluateDuet.cleanComplement(current.leadNotes, current.responseNotes)
        val bonus = evaluateDuet.bonus(current.duetIndex, clean)
        phaseStart = now()
        pausedAt = 0L
        _state.update {
            it.copy(
                phase = GamePhase.REVEAL,
                score = it.score + bonus,
                cleanAnswers = if (clean) it.cleanAnswers + 1 else it.cleanAnswers,
                revealedSteps = 0,
                playhead = 0,
                paused = false
            )
        }
        runLoop()
    }

    private fun advanceDuet() {
        revealJob?.cancel()
        revealJob = null
        val current = _state.value
        if (current.duetIndex >= GameConfig.DUETS_PER_SET) {
            finish(Outcome.ENCORE)
            return
        }
        val next = current.duetIndex + 1
        _state.update {
            it.copy(
                duetIndex = next,
                beatMs = GameConfig.beatForDuet(next, options.tempo.beatMs),
                spotlightLane = evaluateDuet.spotlightLane(next),
                leadNotes = emptyList(),
                responseNotes = emptyList(),
                revealedSteps = 0,
                playhead = 0,
                lastVerdict = null
            )
        }
        beginLead()
    }

    private fun recordLeadNote(lane: Int) {
        val current = _state.value
        if (current.leadNotes.size >= GameConfig.PHRASE_NOTES) return
        val placement = placement(current.beatMs)
        val step = placement.first
        if (current.leadSteps.contains(step)) {
            flashLead(lane)
            return
        }
        val note = Note(step, lane, placement.second, scoreNote.verdict(placement.second))
        _state.update {
            it.copy(
                leadNotes = it.leadNotes + note,
                litLeadLane = lane,
                lastVerdict = note.verdict,
                verdictLane = lane,
                verdictId = it.verdictId + 1
            )
        }
        schedulePadRelease()
        if (_state.value.leadNotes.size >= GameConfig.PHRASE_NOTES) closeLead()
    }

    private fun penalise(lane: Int, verdict: Verdict, cost: Int) {
        _state.update {
            it.copy(
                sparks = (it.sparks - cost).coerceAtLeast(0),
                chain = 1f,
                litLeadLane = lane,
                lastVerdict = verdict,
                verdictLane = lane,
                verdictId = it.verdictId + 1,
                gradedNotes = it.gradedNotes + 1
            )
        }
        schedulePadRelease()
        if (_state.value.sparks <= 0) finish(Outcome.STAGE_FAULT)
    }

    private fun flashLead(lane: Int) {
        _state.update { it.copy(litLeadLane = lane) }
        schedulePadRelease()
    }

    private fun flashResponse(lane: Int) {
        _state.update { it.copy(litResponseLane = lane) }
        schedulePadRelease()
    }

    private fun schedulePadRelease() {
        padJob?.cancel()
        padJob = viewModelScope.launch {
            delay(GameConfig.PAD_LIGHT_MS)
            _state.update { it.copy(litLeadLane = -1, litResponseLane = -1) }
        }
    }

    private fun runLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                if (_state.value.paused) continue
                tick()
            }
        }
    }

    private fun tick() {
        val current = _state.value
        val barMs = current.beatMs.toLong() * GameConfig.BAR_STEPS
        if (barMs <= 0L) return
        val elapsed = now() - phaseStart
        val passes = (elapsed / barMs).toInt()
        val step = (((elapsed % barMs) / current.beatMs).toInt()).coerceIn(0, GameConfig.BAR_STEPS - 1)

        when (current.phase) {
            GamePhase.LEAD -> {
                val auto = current.mode == GameMode.PRACTICE
                val lane = if (auto) {
                    current.leadNotes.firstOrNull { it.step == step }?.lane ?: -1
                } else {
                    current.litLeadLane
                }
                if (step != current.playhead || lane != current.litLeadLane) {
                    _state.update { it.copy(playhead = step, litLeadLane = lane) }
                }
                val limit = if (auto) 1 else GameConfig.MAX_PASSES
                if (passes >= limit) closeLead()
            }

            GamePhase.RESPONSE -> {
                val leadLane = current.leadNotes.firstOrNull { it.step == step }?.lane ?: -1
                if (step != current.playhead || leadLane != current.litLeadLane) {
                    _state.update { it.copy(playhead = step, litLeadLane = leadLane) }
                }
                if (passes >= GameConfig.MAX_PASSES) closeResponse()
            }

            GamePhase.REVEAL -> {
                if (step != current.playhead || step + 1 > current.revealedSteps) {
                    _state.update {
                        it.copy(playhead = step, revealedSteps = maxOf(it.revealedSteps, step + 1))
                    }
                }
                if (passes >= 1) {
                    loopJob?.cancel()
                    loopJob = null
                    _state.update {
                        it.copy(revealedSteps = GameConfig.BAR_STEPS, playhead = GameConfig.BAR_STEPS - 1)
                    }
                    scheduleAutoAdvance()
                }
            }

            else -> Unit
        }
    }

    private fun scheduleAutoAdvance() {
        revealJob?.cancel()
        revealJob = viewModelScope.launch {
            delay(GameConfig.REVEAL_HOLD_MS)
            if (_state.value.phase == GamePhase.REVEAL && !_state.value.paused) advanceDuet()
        }
    }

    private fun placement(beatMs: Int): Pair<Int, Int> {
        val barMs = beatMs.toLong() * GameConfig.BAR_STEPS
        val position = ((now() - phaseStart) % barMs).toInt()
        val nearest = (position.toFloat() / beatMs).roundToInt()
        val offset = position - nearest * beatMs
        return Pair(nearest % GameConfig.BAR_STEPS, offset)
    }

    private fun finish(outcome: Outcome) {
        if (over) return
        over = true
        cancelJobs()
        val current = _state.value
        val accuracy = evaluateDuet.accuracy(current.gradedNotes, current.scoredNotes)
        val newRecord = scoreRepository.submit(current.score, accuracy, current.bestChain)
        val result = SetResult(
            outcome = outcome,
            score = current.score,
            accuracy = accuracy,
            perfectNotes = current.perfectNotes,
            bestChain = current.bestChain,
            cleanAnswers = current.cleanAnswers,
            duetsPlayed = current.duetIndex,
            newRecord = newRecord
        )
        _state.update { it.copy(paused = true, pauseVisible = false, handoffVisible = false) }
        viewModelScope.launch {
            _events.send(GameEvent.SetOver(result, current.leadSteps, current.responseSteps))
        }
    }

    private fun cancelJobs() {
        loopJob?.cancel()
        loopJob = null
        handoffJob?.cancel()
        handoffJob = null
        revealJob?.cancel()
        revealJob = null
        padJob?.cancel()
        padJob = null
    }

    private fun now(): Long = System.currentTimeMillis()
}
