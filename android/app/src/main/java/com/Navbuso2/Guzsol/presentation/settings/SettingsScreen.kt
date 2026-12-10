package com.Navbuso2.Guzsol.presentation.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.Navbuso2.Guzsol.core.di.ServiceLocator
import com.Navbuso2.Guzsol.core.theme.NeonCyan
import com.Navbuso2.Guzsol.core.theme.NeonGold
import com.Navbuso2.Guzsol.core.theme.NeonRed
import com.Navbuso2.Guzsol.core.theme.SurfaceRaised
import com.Navbuso2.Guzsol.core.theme.TextMuted
import com.Navbuso2.Guzsol.core.theme.TextPrimary
import com.Navbuso2.Guzsol.core.theme.TextSecondary
import com.Navbuso2.Guzsol.core.ui.GlassCard
import com.Navbuso2.Guzsol.core.ui.ScreenBackground
import com.Navbuso2.Guzsol.core.ui.ScreenHeader
import com.Navbuso2.Guzsol.core.ui.SecondaryButton
import com.Navbuso2.Guzsol.core.ui.SegmentedChoice
import com.Navbuso2.Guzsol.core.util.formatGrouped
import com.Navbuso2.Guzsol.domain.model.PartnerLevel
import com.Navbuso2.Guzsol.domain.model.Tempo
import com.Navbuso2.Guzsol.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsScreen(onMenu: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    SettingsContent(
        state = state,
        onTempo = viewModel::selectTempo,
        onPartnerLevel = viewModel::selectPartnerLevel,
        onHandoff = viewModel::setHandoffPause,
        onAskReset = { viewModel.showResetConfirm(true) },
        onDismissReset = { viewModel.showResetConfirm(false) },
        onConfirmReset = viewModel::confirmReset,
        onMenu = onMenu
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onTempo: (Int) -> Unit,
    onPartnerLevel: (Int) -> Unit,
    onHandoff: (Boolean) -> Unit,
    onAskReset: () -> Unit,
    onDismissReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            Color(0xE00A0A0F),
            Color(0xCC16213E),
            Color(0xEF0A0A0F)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                backDescription = stringResource(R.string.cd_back_to_menu),
                onBack = onMenu
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                    SettingLabel(
                        title = stringResource(R.string.setting_tempo),
                        hint = stringResource(R.string.setting_tempo_hint)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedChoice(
                        options = listOf(
                            stringResource(R.string.tempo_lounge),
                            stringResource(R.string.tempo_club),
                            stringResource(R.string.tempo_afterhours)
                        ),
                        selectedIndex = when (state.tempo) {
                            Tempo.LOUNGE -> 0
                            Tempo.CLUB -> 1
                            Tempo.AFTERHOURS -> 2
                        },
                        onSelect = onTempo,
                        selectedState = stringResource(R.string.state_selected),
                        unselectedState = stringResource(R.string.state_not_selected),
                        accent = NeonCyan
                    )
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                    SettingLabel(
                        title = stringResource(R.string.setting_partner),
                        hint = stringResource(R.string.setting_partner_hint)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedChoice(
                        options = listOf(
                            stringResource(R.string.partner_steady),
                            stringResource(R.string.partner_showoff)
                        ),
                        selectedIndex = if (state.partnerLevel == PartnerLevel.SHOWOFF) 1 else 0,
                        onSelect = onPartnerLevel,
                        selectedState = stringResource(R.string.state_selected),
                        unselectedState = stringResource(R.string.state_not_selected),
                        accent = NeonGold
                    )
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SettingLabel(
                                title = stringResource(R.string.setting_handoff),
                                hint = stringResource(R.string.setting_handoff_hint)
                            )
                        }
                        val switchState = if (state.handoffPause) {
                            stringResource(R.string.state_on)
                        } else {
                            stringResource(R.string.state_off)
                        }
                        Switch(
                            checked = state.handoffPause,
                            onCheckedChange = onHandoff,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TextPrimary,
                                checkedTrackColor = NeonCyan.copy(alpha = 0.6f),
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = SurfaceRaised
                            ),
                            modifier = Modifier.semantics { stateDescription = switchState }
                        )
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.setting_record),
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = formatGrouped(state.bestScore),
                                color = NeonGold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryButton(
                        text = stringResource(R.string.cta_reset_record),
                        onClick = onAskReset,
                        height = 48.dp,
                        borderColor = NeonRed.copy(alpha = 0.5f),
                        textColor = NeonRed,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = stringResource(R.string.settings_note),
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall
                )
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

        if (state.confirmResetVisible) {
            ConfirmResetDialog(
                onConfirm = onConfirmReset,
                onDismiss = onDismissReset
            )
        }
    }
}

@Composable
private fun SettingLabel(title: String, hint: String) {
    Text(
        text = title,
        color = TextPrimary,
        style = MaterialTheme.typography.titleMedium
    )
    Text(
        text = hint,
        color = TextMuted,
        style = MaterialTheme.typography.labelSmall
    )
}
