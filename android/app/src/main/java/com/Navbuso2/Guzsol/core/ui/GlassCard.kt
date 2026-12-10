package com.Navbuso2.Guzsol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Navbuso2.Guzsol.core.theme.SurfaceNight

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    container: Color = SurfaceNight.copy(alpha = 0.82f),
    borderColor: Color = Color.White.copy(alpha = 0.10f),
    elevation: Dp = 10.dp,
    gloss: Boolean = true,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(container, shape)
            .border(1.dp, borderColor, shape)
    ) {
        if (gloss) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.07f),
                            0.35f to Color.Transparent,
                            1f to Color.Transparent
                        ),
                        shape
                    )
            )
        }
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}
