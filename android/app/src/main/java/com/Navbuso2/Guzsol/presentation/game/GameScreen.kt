package com.Navbuso2.Guzsol.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Navbuso2.Guzsol.R
import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.core.di.ServiceLocator
import com.Navbuso2.Guzsol.core.theme.LeadLanes
import com.Navbuso2.Guzsol.core.theme.NeonCyan
import com.Navbuso2.Guzsol.core.theme.NeonGold
import com.Navbuso2.Guzsol.core.theme.NeonGreen
import com.Navbuso2.Guzsol.core.theme.NeonMagenta
import com.Navbuso2.Guzsol.core.theme.NeonRed
import com.Navbuso2.Guzsol.core.theme.PanelStage
import com.Navbuso2.Guzsol.core.theme.ResponseLanes
import com.Navbuso2.Guzsol.core.theme.SurfaceNight
import com.Navbuso2.Guzsol.core.theme.TextPrimary
import com.Navbuso2.Guzsol.core.theme.TextSecondary
import com.Navbuso2.Guzsol.core.ui.NeonPad
import com.Navbuso2.Guzsol.core.ui.PrimaryButton
import com.Navbuso2.Guzsol.core.ui.ScreenBackground
import com.Navbuso2.Guzsol.core.ui.SecondaryButton
import com.Navbuso2.Guzsol.core.ui.SparkMeter
import com.Navbuso2.Guzsol.core.ui.StatCard
import com.Navbuso2.Guzsol.core.ui.StepRuler
import com.Navbuso2.Guzsol.core.util.formatChain
import com.Navbuso2.Guzsol.core.util.formatGrouped
import com.Navbuso2.Guzsol.domain.model.SetResult
import com.Navbuso2.Guzsol.domain.model.Verdict
import com.Navbuso2.Guzsol.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    sessionKey: Int,
    onMenu: () -> Unit,
    onSetOver: (SetResult, List<Int>, List<Int>) -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(sessionKey) {
        viewModel.startSession(sessionKey)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.SetOver -> onSetOver(event.result, event.leadSteps, event.responseSteps)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.pause() }
    }

    GameContent(
        state = state,
        onMenu = onMenu,
        onPrimary = viewModel::onPrimaryAction,
        onLeadPad = viewModel::onLeadPad,
        onResponsePad = viewModel::onResponsePad,
        onPauseToggle = viewModel::togglePause,
        onEndSet = viewModel::endSetEarly,
        onHandoffReady = viewModel::onHandoffReady
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onMenu: () -> Unit,
    onPrimary: () -> Unit,
    onLeadPad: (Int) -> Unit,
    onResponsePad: (Int) -> Unit,
    onPauseToggle: (Boolean) -> Unit,
    onEndSet: () -> Unit,
    onHandoffReady: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            Color(0xF00A0A0F),
            Color(0xD912121F),
            Color(0xF00A0A0F)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onPause = { onPauseToggle(true) })

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .padding(horizontal = 16.dp)
            ) {
                SparkMeter(
                    remaining = state.sparks,
                    total = GameConfig.SPARKS,
                    state = stringResource(R.string.state_sparks, state.sparks, GameConfig.SPARKS)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.label_spotlight, state.spotlightLane + 1),
                    color = NeonGold,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                StageBoard(
                    state = state,
                    onLeadPad = onLeadPad,
                    onResponsePad = onResponsePad
                )
                if (state.handoffVisible) {
                    HandoffOverlay(onReady = onHandoffReady)
                }
            }

            SplitPanel(
                state = state,
                onPrimary = onPrimary,
                onMenu = onMenu
            )
        }

        if (state.pauseVisible) {
            PauseDialog(
                onResume = { onPauseToggle(false) },
                onEndSet = onEndSet
            )
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    val phaseColor = when (state.phase) {
        GamePhase.LEAD -> NeonMagenta
        GamePhase.RESPONSE -> NeonCyan
        GamePhase.REVEAL -> NeonGold
        else -> TextPrimary
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color.Black.copy(alpha = 0.32f))
            .padding(horizontal = 12.dp)
    ) {
        IconTile(
            icon = R.drawable.icon_home,
            description = stringResource(R.string.cd_open_pause),
            onClick = onPause
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
        ) {
            Text(
                text = phaseTitle(state.phase),
                color = phaseColor,
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(
                    R.string.label_duet_progress,
                    state.duetIndex,
                    GameConfig.DUETS_PER_SET
                ),
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall
            )
        }
        IconTile(
            icon = R.drawable.icon_pause,
            description = stringResource(R.string.cd_pause),
            onClick = onPause
        )
    }
}

@Composable
private fun IconTile(icon: Int, description: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun StageBoard(
    state: GameUiState,
    onLeadPad: (Int) -> Unit,
    onResponsePad: (Int) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val frame: Dp = 10.dp
        val gap: Dp = 8.dp
        val boardMax: Dp = if (maxWidth < 380.dp) maxWidth else 380.dp
        val rawPad = (boardMax - frame * 2 - gap * 3) / 4
        val padSize: Dp = rawPad.coerceIn(52.dp, 84.dp)
        val boardWidth: Dp = padSize * 4 + gap * 3 + frame * 2
        val shape = RoundedCornerShape(18.dp)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(boardWidth)
                    .shadow(16.dp, shape, ambientColor = NeonMagenta, spotColor = NeonCyan)
                    .background(SurfaceNight.copy(alpha = 0.86f), shape)
                    .border(
                        2.dp,
                        Brush.linearGradient(
                            listOf(
                                NeonMagenta.copy(alpha = 0.55f),
                                NeonCyan.copy(alpha = 0.55f)
                            )
                        ),
                        shape
                    )
                    .padding(frame - 2.dp)
            ) {
                PadRow(
                    sprite = R.drawable.sprite_1,
                    lanes = LeadLanes,
                    padSize = padSize,
                    gap = gap,
                    litLane = state.litLeadLane,
                    spotlightLane = state.spotlightLane,
                    rowState = stringResource(R.string.state_lead_row),
                    description = stringResource(R.string.cd_lead_pad),
                    onTap = onLeadPad
                )

                Spacer(modifier = Modifier.height(10.dp))

                StepRuler(
                    steps = GameConfig.BAR_STEPS,
                    leadSteps = state.leadSteps,
                    responseSteps = if (state.phase == GamePhase.REVEAL) state.responseSteps else emptyList(),
                    playhead = state.playhead,
                    revealedUpTo = if (state.phase == GamePhase.REVEAL) {
                        state.revealedSteps
                    } else {
                        GameConfig.BAR_STEPS
                    },
                    dimLead = state.phase == GamePhase.RESPONSE,
                    height = 34.dp
                )

                Spacer(modifier = Modifier.height(10.dp))

                PadRow(
                    sprite = R.drawable.sprite_2,
                    lanes = ResponseLanes,
                    padSize = padSize,
                    gap = gap,
                    litLane = state.litResponseLane,
                    spotlightLane = state.spotlightLane,
                    rowState = stringResource(R.string.state_response_row),
                    description = stringResource(R.string.cd_response_pad),
                    onTap = onResponsePad
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = hintFor(state.phase),
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedVisibility(
                visible = state.lastVerdict != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val verdict = state.lastVerdict
                if (verdict != null) {
                    Text(
                        text = verdictLabel(verdict),
                        color = verdictColor(verdict),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun PadRow(
    sprite: Int,
    lanes: List<Color>,
    padSize: Dp,
    gap: Dp,
    litLane: Int,
    spotlightLane: Int,
    rowState: String,
    description: String,
    onTap: (Int) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
        for (lane in 0 until GameConfig.LANES) {
            NeonPad(
                sprite = sprite,
                lane = lanes[lane],
                size = padSize,
                lit = litLane == lane,
                spotlight = spotlightLane == lane,
                state = rowState,
                contentDescription = description,
                onTap = { onTap(lane) }
            )
        }
    }
}

@Composable
private fun HandoffOverlay(onReady: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.86f))
            .padding(horizontal = 32.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(84.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.handoff_title),
            color = TextPrimary,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.handoff_subtitle),
            color = TextSecondary,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(modifier = Modifier.height(22.dp))
        PrimaryButton(
            text = stringResource(R.string.cta_ready),
            onClick = onReady,
            height = 56.dp,
            accent = NeonCyan,
            accentEnd = NeonMagenta
        )
    }
}

@Composable
private fun SplitPanel(
    state: GameUiState,
    onPrimary: () -> Unit,
    onMenu: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = NeonCyan, spotColor = NeonCyan)
            .background(PanelStage.copy(alpha = 0.94f), shape)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatCard(
                label = stringResource(R.string.stat_score),
                value = formatGrouped(state.score),
                valueColor = TextPrimary,
                live = true,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.stat_chain),
                value = stringResource(R.string.value_chain, formatChain(state.chain)),
                valueColor = NeonMagenta,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.stat_notes),
                value = stringResource(
                    R.string.value_notes,
                    state.noteCount,
                    GameConfig.PHRASE_NOTES
                ),
                valueColor = NeonCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        PrimaryButton(
            text = ctaLabel(state),
            onClick = onPrimary,
            height = 60.dp,
            accent = NeonMagenta
        )

        Spacer(modifier = Modifier.height(10.dp))

        SecondaryButton(
            text = stringResource(R.string.cta_menu),
            onClick = onMenu,
            glyph = R.drawable.icon_home,
            height = 46.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ctaLabel(state: GameUiState): String = when (state.phase) {
    GamePhase.IDLE -> stringResource(R.string.cta_tap)
    GamePhase.LEAD -> stringResource(R.string.cta_go)
    GamePhase.HANDOFF -> stringResource(R.string.cta_ready)
    GamePhase.RESPONSE -> stringResource(R.string.cta_go)
    GamePhase.REVEAL -> if (state.duetIndex >= GameConfig.DUETS_PER_SET) {
        stringResource(R.string.cta_finish_set)
    } else {
        stringResource(R.string.cta_next_duet)
    }
}

@Composable
private fun phaseTitle(phase: GamePhase): String = when (phase) {
    GamePhase.IDLE -> stringResource(R.string.phase_ready)
    GamePhase.LEAD -> stringResource(R.string.phase_lead)
    GamePhase.HANDOFF -> stringResource(R.string.phase_handoff)
    GamePhase.RESPONSE -> stringResource(R.string.phase_response)
    GamePhase.REVEAL -> stringResource(R.string.phase_reveal)
}

@Composable
private fun hintFor(phase: GamePhase): String = when (phase) {
    GamePhase.IDLE -> stringResource(R.string.hint_idle)
    GamePhase.LEAD -> stringResource(R.string.hint_lead)
    GamePhase.HANDOFF -> stringResource(R.string.hint_handoff)
    GamePhase.RESPONSE -> stringResource(R.string.hint_response)
    GamePhase.REVEAL -> stringResource(R.string.hint_reveal)
}

@Composable
private fun verdictLabel(verdict: Verdict): String = when (verdict) {
    Verdict.PERFECT -> stringResource(R.string.verdict_perfect)
    Verdict.TIGHT -> stringResource(R.string.verdict_tight)
    Verdict.LOOSE -> stringResource(R.string.verdict_loose)
    Verdict.OFFBEAT -> stringResource(R.string.verdict_offbeat)
    Verdict.COLLISION -> stringResource(R.string.verdict_collision)
    Verdict.WRONG_ROW -> stringResource(R.string.verdict_wrong_row)
}

private fun verdictColor(verdict: Verdict): Color = when (verdict) {
    Verdict.PERFECT -> NeonCyan
    Verdict.TIGHT -> NeonGreen
    Verdict.LOOSE -> NeonGold
    else -> NeonRed
}
