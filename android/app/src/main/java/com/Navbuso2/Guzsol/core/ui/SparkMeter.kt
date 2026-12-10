package com.Navbuso2.Guzsol.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Navbuso2.Guzsol.R

@Composable
fun SparkMeter(
    remaining: Int,
    total: Int,
    state: String,
    modifier: Modifier = Modifier,
    tokenSize: Dp = 20.dp
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.semantics { stateDescription = state }
    ) {
        for (index in 0 until total) {
            val alive = index < remaining
            val tokenAlpha by animateFloatAsState(
                targetValue = if (alive) 1f else 0.18f,
                animationSpec = tween(240),
                label = "sparkAlpha"
            )
            Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(tokenSize).alpha(tokenAlpha)
            )
        }
    }
}
