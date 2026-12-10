package com.Navbuso2.Guzsol.presentation.menu

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Navbuso2.Guzsol.R
import com.Navbuso2.Guzsol.core.di.ServiceLocator
import com.Navbuso2.Guzsol.core.theme.NeonCyan
import com.Navbuso2.Guzsol.core.theme.NeonGold
import com.Navbuso2.Guzsol.core.theme.NeonMagenta
import com.Navbuso2.Guzsol.core.theme.SurfaceNight
import com.Navbuso2.Guzsol.core.theme.TextMuted
import com.Navbuso2.Guzsol.core.theme.TextPrimary
import com.Navbuso2.Guzsol.core.ui.DecorBlob
import com.Navbuso2.Guzsol.core.ui.GlassCard
import com.Navbuso2.Guzsol.core.ui.PrimaryButton
import com.Navbuso2.Guzsol.core.ui.ScreenBackground
import com.Navbuso2.Guzsol.core.ui.SecondaryButton
import com.Navbuso2.Guzsol.core.ui.SegmentedChoice
import com.Navbuso2.Guzsol.core.ui.StatCard
import com.Navbuso2.Guzsol.core.util.formatGrouped
import com.Navbuso2.Guzsol.domain.model.GameMode
import com.Navbuso2.Guzsol.domain.model.Tempo

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onRules = onRules,
        onSettings = onSettings,
        onSelectMode = viewModel::selectMode
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onSelectMode: (Int) -> Unit
) {
    val transition = rememberInfiniteTransition(label = "menuLoop")
    val pulse by transition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2800), repeatMode = RepeatMode.Reverse),
        label = "menuPulse"
    )

    ScreenBackground(
        overlay = listOf(
            Color(0x8C0A0A0F),
            Color(0xB312121F),
            Color(0xE60A0A0F)
        ),
        blobs = listOf(
            DecorBlob(NeonMagenta.copy(alpha = 0.20f), Offset(140f, 260f), 640f),
            DecorBlob(NeonCyan.copy(alpha = 0.16f), Offset(960f, 2050f), 700f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            MenuHeader(bestScore = state.bestScore)

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoTile(
                        sprite = R.drawable.sprite_4,
                        label = stringResource(R.string.menu_tile_stage_set),
                        value = stringResource(R.string.menu_tile_stage_set_value),
                        accent = NeonMagenta,
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        sprite = R.drawable.sprite_3,
                        label = stringResource(R.string.menu_tile_tempo),
                        value = tempoLabel(state.tempo),
                        accent = NeonGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (state.statsVisible) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            label = stringResource(R.string.stat_best_score),
                            value = formatGrouped(state.bestScore),
                            valueColor = NeonGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = stringResource(R.string.stat_accuracy),
                            value = stringResource(R.string.value_percent, state.bestAccuracy),
                            valueColor = NeonCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 18.dp) {
                    Text(
                        text = stringResource(R.string.menu_mode_label),
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedChoice(
                        options = listOf(
                            stringResource(R.string.mode_practice),
                            stringResource(R.string.mode_duet)
                        ),
                        selectedIndex = if (state.mode == GameMode.DUET) 1 else 0,
                        onSelect = onSelectMode,
                        selectedState = stringResource(R.string.state_selected),
                        unselectedState = stringResource(R.string.state_not_selected)
                    )
                }
            }

            Text(
                text = stringResource(R.string.menu_hint),
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                style = MaterialTheme.typography.labelSmall
            )

            PrimaryButton(
                text = stringResource(R.string.cta_play),
                caption = if (state.mode == GameMode.DUET) {
                    stringResource(R.string.menu_caption_duet)
                } else {
                    stringResource(R.string.menu_caption_practice)
                },
                glyph = R.drawable.ic_play_glyph,
                onClick = onPlay,
                height = 150.dp,
                textSize = 30,
                accent = NeonMagenta.copy(alpha = 0.55f + pulse * 0.45f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_rules),
                    onClick = onRules,
                    height = 52.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_settings),
                    onClick = onSettings,
                    height = 52.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MenuHeader(bestScore: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = stringResource(R.string.app_title),
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .height(34.dp)
                .background(SurfaceNight.copy(alpha = 0.8f), RoundedCornerShape(17.dp))
                .border(1.dp, NeonGold.copy(alpha = 0.44f), RoundedCornerShape(17.dp))
                .padding(horizontal = 12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.label_best, formatGrouped(bestScore)),
                color = NeonGold,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun InfoTile(
    sprite: Int,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, radius = 16.dp, contentPadding = 12.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(sprite),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = label,
                    color = TextMuted,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = value,
                    color = accent,
                    maxLines = 1,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun tempoLabel(tempo: Tempo): String = when (tempo) {
    Tempo.LOUNGE -> stringResource(R.string.tempo_lounge)
    Tempo.CLUB -> stringResource(R.string.tempo_club)
    Tempo.AFTERHOURS -> stringResource(R.string.tempo_afterhours)
}
