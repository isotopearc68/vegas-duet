package com.Navbuso2.Guzsol.core.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun NeonPad(
    sprite: Int,
    lane: Color,
    size: Dp,
    lit: Boolean,
    spotlight: Boolean,
    state: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (lit) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessHigh),
        label = "padScale"
    )
    val glow by animateFloatAsState(
        targetValue = if (lit) 0.9f else 0.28f,
        animationSpec = tween(220),
        label = "padGlow"
    )
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (spotlight) {
        com.Navbuso2.Guzsol.core.theme.NeonGold
    } else {
        lane.copy(alpha = if (lit) 0.95f else 0.45f)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(
                Brush.radialGradient(
                    listOf(lane.copy(alpha = glow * 0.45f), Color.Transparent)
                ),
                shape
            )
            .border(2.dp, borderColor, shape)
            .semantics { stateDescription = state }
            .then(
                if (onTap != null) Modifier.clickable(onClick = onTap) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        0f to Color.White.copy(alpha = 0.12f),
                        0.5f to Color.Transparent,
                        1f to lane.copy(alpha = 0.10f)
                    ),
                    shape
                )
        )
        Image(
            painter = painterResource(sprite),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .alpha(if (lit) 1f else 0.42f)
        )
    }
}
