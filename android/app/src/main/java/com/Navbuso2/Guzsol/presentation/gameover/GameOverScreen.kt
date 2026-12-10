package com.Navbuso2.Guzsol.presentation.gameover

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Navbuso2.Guzsol.R
import com.Navbuso2.Guzsol.core.config.GameConfig
import com.Navbuso2.Guzsol.core.di.ServiceLocator
import com.Navbuso2.Guzsol.core.theme.NeonCyan
import com.Navbuso2.Guzsol.core.theme.NeonGold
import com.Navbuso2.Guzsol.core.theme.NeonGreen
import com.Navbuso2.Guzsol.core.theme.NeonMagenta
import com.Navbuso2.Guzsol.core.theme.NeonRed
import com.Navbuso2.Guzsol.core.theme.TextPrimary
import com.Navbuso2.Guzsol.core.theme.TextSecondary
import com.Navbuso2.Guzsol.core.ui.DecorBlob
import com.Navbuso2.Guzsol.core.ui.GlassCard
import com.Navbuso2.Guzsol.core.ui.PrimaryButton
import com.Navbuso2.Guzsol.core.ui.ScreenBackground
import com.Navbuso2.Guzsol.core.ui.SecondaryButton
import com.Navbuso2.Guzsol.core.ui.StatCard
import com.Navbuso2.Guzsol.core.ui.StepRuler
import com.Navbuso2.Guzsol.core.util.formatChain
import com.Navbuso2.Guzsol.core.util.formatGrouped
import com.Navbuso2.Guzsol.domain.model.Outcome
import com.Navbuso2.Guzsol.domain.model.SetResult

@Composable
fun GameOverScreen(
    result: SetResult,
    leadSteps: List<Int>,
    responseSteps: List<Int>,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        viewModel.refresh()
    }

    GameOverContent(
        result = result,
        state = state,
        leadSteps = leadSteps,
        responseSteps = responseSteps,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: SetResult,
    state: GameOverUiState,
    leadSteps: List<Int>,
    responseSteps: List<Int>,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "resultLoop")
    val glow by transition.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(tween(3000), repeatMode = RepeatMode.Reverse),
        label = "emblemGlow"
    )
    val entry by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "resultEntry"
    )
    val accent = if (result.outcome == Outcome.STAGE_FAULT) NeonRed else NeonGold

    ScreenBackground(
        overlay = listOf(
            Color(0xE6160018),
            Color(0xF012121F),
            Color(0xFA0A0A0F)
        ),
        blobs = listOf(DecorBlob(NeonMagenta.copy(alpha = 0.24f), Offset(540f, 620f), 760f))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(accent.copy(alpha = glow * 0.4f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(136.dp)
                        .background(Color(0xCC12121F), CircleShape)
                        .border(2.dp, accent.copy(alpha = 0.8f), CircleShape)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_5),
                        contentDescription = stringResource(R.string.cd_record_emblem),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                scaleX = 0.84f + 0.16f * entry
                                scaleY = 0.84f + 0.16f * entry
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = outcomeTitle(result.outcome),
                color = accent,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = formatGrouped(result.score),
                color = TextPrimary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.displaySmall
            )

            if (result.newRecord) {
                Text(
                    text = stringResource(R.string.result_new_record),
                    color = NeonGold,
                    style = MaterialTheme.typography.labelSmall
                )
            } else {
                Text(
                    text = stringResource(R.string.label_best, formatGrouped(state.bestScore)),
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val timingRow = result.accuracy > 0 && result.perfectNotes > 0
            val chainRow = result.bestChain > 1f && result.cleanAnswers > 0

            if (timingRow) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    label = stringResource(R.string.stat_accuracy),
                    value = stringResource(R.string.value_percent, result.accuracy),
                    valueColor = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_perfect),
                    value = result.perfectNotes.toString(),
                    valueColor = NeonGreen,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            }

            if (chainRow) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    label = stringResource(R.string.stat_best_chain),
                    value = stringResource(R.string.value_chain, formatChain(result.bestChain)),
                    valueColor = NeonMagenta,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_clean),
                    value = stringResource(
                        R.string.value_fraction,
                        result.cleanAnswers,
                        result.duetsPlayed
                    ),
                    valueColor = NeonGold,
                    modifier = Modifier.weight(1f)
                )
            }
            }

            if (!timingRow && !chainRow) {
                Text(
                    text = stringResource(R.string.result_empty),
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                Text(
                    text = stringResource(R.string.result_recap),
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                StepRuler(
                    steps = GameConfig.BAR_STEPS,
                    leadSteps = leadSteps,
                    responseSteps = responseSteps,
                    playhead = -1,
                    showPlayhead = false,
                    height = 30.dp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                onClick = onPlayAgain,
                glyph = R.drawable.ic_replay_glyph,
                height = 60.dp,
                textSize = 22
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                glyph = R.drawable.icon_home,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun outcomeTitle(outcome: Outcome): String = when (outcome) {
    Outcome.ENCORE -> stringResource(R.string.outcome_encore)
    Outcome.HOUSE_LIGHTS -> stringResource(R.string.outcome_house_lights)
    Outcome.STAGE_FAULT -> stringResource(R.string.outcome_stage_fault)
}
