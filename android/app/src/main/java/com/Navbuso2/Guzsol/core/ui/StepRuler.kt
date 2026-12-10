package com.Navbuso2.Guzsol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Navbuso2.Guzsol.core.theme.NeonCyan
import com.Navbuso2.Guzsol.core.theme.NeonMagenta
import com.Navbuso2.Guzsol.core.theme.SurfaceRaised

@Composable
fun StepRuler(
    steps: Int,
    leadSteps: List<Int>,
    responseSteps: List<Int>,
    playhead: Int,
    modifier: Modifier = Modifier,
    height: Dp = 34.dp,
    revealedUpTo: Int = steps,
    leadColor: Color = NeonMagenta,
    responseColor: Color = NeonCyan,
    showPlayhead: Boolean = true,
    dimLead: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.fillMaxWidth().height(height)
    ) {
        for (index in 0 until steps) {
            val hasLead = leadSteps.contains(index) && index < revealedUpTo
            val hasResponse = responseSteps.contains(index) && index < revealedUpTo
            val fill = when {
                hasLead && hasResponse -> Brush.verticalGradient(
                    listOf(leadColor.copy(alpha = 0.85f), responseColor.copy(alpha = 0.85f))
                )

                hasLead -> Brush.verticalGradient(
                    listOf(
                        leadColor.copy(alpha = if (dimLead) 0.34f else 0.80f),
                        leadColor.copy(alpha = if (dimLead) 0.18f else 0.52f)
                    )
                )

                hasResponse -> Brush.verticalGradient(
                    listOf(responseColor.copy(alpha = 0.80f), responseColor.copy(alpha = 0.52f))
                )

                else -> Brush.verticalGradient(
                    listOf(SurfaceRaised.copy(alpha = 0.92f), SurfaceRaised.copy(alpha = 0.72f))
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(fill, RoundedCornerShape(5.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (showPlayhead && index == playhead) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(3.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White, NeonCyan.copy(alpha = 0.75f))
                                )
                            )
                    )
                }
                if (!showPlayhead && (hasLead || hasResponse)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .background(
                                Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(3.dp)
                            )
                    )
                }
            }
        }
    }
}
