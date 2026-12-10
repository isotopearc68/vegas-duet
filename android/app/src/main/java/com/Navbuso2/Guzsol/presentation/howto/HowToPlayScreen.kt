package com.Navbuso2.Guzsol.presentation.howto

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.Navbuso2.Guzsol.core.theme.TextMuted
import com.Navbuso2.Guzsol.core.theme.TextPrimary
import com.Navbuso2.Guzsol.core.theme.TextSecondary
import com.Navbuso2.Guzsol.core.ui.GlassCard
import com.Navbuso2.Guzsol.core.ui.ScreenBackground
import com.Navbuso2.Guzsol.core.ui.ScreenHeader
import com.Navbuso2.Guzsol.core.ui.SecondaryButton
import com.Navbuso2.Guzsol.core.ui.SparkMeter
import com.Navbuso2.Guzsol.core.ui.StepRuler

@Composable
fun HowToPlayScreen(onMenu: () -> Unit) {
    val viewModel: HowToPlayViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    HowToPlayContent(
        state = state,
        onToggleCard = viewModel::toggleCard,
        onMenu = onMenu
    )
}

@Composable
private fun HowToPlayContent(
    state: HowToPlayUiState,
    onToggleCard: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "demoLoop")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = GameConfig.BAR_STEPS.toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "demoPlayhead"
    )

    ScreenBackground(
        overlay = listOf(
            Color(0xE00A0A0F),
            Color(0xCC12121F),
            Color(0xEF0A0A0F)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.rules_title),
                subtitle = stringResource(R.string.rules_subtitle),
                backDescription = stringResource(R.string.cd_back_to_menu),
                onBack = onMenu
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                RuleCard(
                    index = 0,
                    sprite = R.drawable.sprite_1,
                    accent = NeonMagenta,
                    title = stringResource(R.string.rule_one_title),
                    body = stringResource(R.string.rule_one_body),
                    detail = stringResource(R.string.rule_one_detail),
                    expanded = state.expandedCard == 0,
                    onToggle = onToggleCard
                )
                RuleCard(
                    index = 1,
                    sprite = R.drawable.sprite_2,
                    accent = NeonCyan,
                    title = stringResource(R.string.rule_two_title),
                    body = stringResource(R.string.rule_two_body),
                    detail = stringResource(R.string.rule_two_detail),
                    expanded = state.expandedCard == 1,
                    onToggle = onToggleCard
                )
                RuleCard(
                    index = 2,
                    sprite = R.drawable.sprite_4,
                    accent = NeonGold,
                    title = stringResource(R.string.rule_three_title),
                    body = stringResource(R.string.rule_three_body),
                    detail = stringResource(R.string.rule_three_detail),
                    expanded = state.expandedCard == 2,
                    onToggle = onToggleCard
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                    Text(
                        text = stringResource(R.string.rules_timing_title),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TimingChip(
                            label = stringResource(
                                R.string.timing_perfect,
                                state.perfectWindowMs
                            ),
                            color = NeonCyan
                        )
                        TimingChip(
                            label = stringResource(R.string.timing_tight, state.tightWindowMs),
                            color = NeonGreen
                        )
                        TimingChip(
                            label = stringResource(R.string.timing_loose, state.looseWindowMs),
                            color = NeonGold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    StepRuler(
                        steps = GameConfig.BAR_STEPS,
                        leadSteps = state.demoLead,
                        responseSteps = state.demoResponse,
                        playhead = sweep.toInt().coerceIn(0, GameConfig.BAR_STEPS - 1),
                        height = 28.dp
                    )
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SparkMeter(
                            remaining = state.sparks,
                            total = state.sparks,
                            state = stringResource(
                                R.string.state_sparks,
                                state.sparks,
                                state.sparks
                            ),
                            tokenSize = 18.dp
                        )
                        Text(
                            text = stringResource(R.string.rules_spark_note),
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                glyph = R.drawable.icon_home,
                height = 54.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun RuleCard(
    index: Int,
    sprite: Int,
    accent: Color,
    title: String,
    body: String,
    detail: String,
    expanded: Boolean,
    onToggle: (Int) -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(index) }
            .semantics {
                stateDescription = if (expanded) title else body
            },
        radius = 16.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(accent.copy(alpha = 0.16f), CircleShape)
            ) {
                Image(
                    painter = painterResource(sprite),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = accent,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = body,
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = detail,
                color = TextMuted,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun TimingChip(label: String, color: Color) {
    Text(
        text = label,
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelSmall
    )
}
