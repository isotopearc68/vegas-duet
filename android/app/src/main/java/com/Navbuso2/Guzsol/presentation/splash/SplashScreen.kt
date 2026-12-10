package com.Navbuso2.Guzsol.presentation.splash

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.Navbuso2.Guzsol.core.theme.SurfaceRaised
import com.Navbuso2.Guzsol.core.theme.TextMuted
import com.Navbuso2.Guzsol.core.theme.TextPrimary
import com.Navbuso2.Guzsol.core.theme.TextSecondary
import com.Navbuso2.Guzsol.core.ui.ScreenBackground

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val viewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()
    var handed by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished && !handed) {
            handed = true
            onFinished()
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition(label = "splashLoop")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "ringSweep"
    )
    val glow by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1400), repeatMode = RepeatMode.Reverse),
        label = "ringGlow"
    )
    val shimmer by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(2600), repeatMode = RepeatMode.Reverse),
        label = "stripShimmer"
    )
    val entry by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
        label = "splashEntry"
    )

    ScreenBackground(
        overlay = listOf(
            Color(0xE60A0A0F),
            Color(0xF212121F),
            Color(0xFA0A0A0F)
        ),
        imageAlpha = 0.55f
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(3.dp)
                .align(Alignment.CenterStart)
                .padding(start = 0.dp)
                .background(NeonMagenta.copy(alpha = shimmer))
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(3.dp)
                .align(Alignment.CenterEnd)
                .background(NeonCyan.copy(alpha = shimmer))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(NeonMagenta.copy(alpha = glow * 0.35f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .graphicsLayer { rotationZ = sweep }
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    NeonCyan.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    NeonMagenta.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(132.dp)
                        .background(Color(0xCC12121F), CircleShape)
                        .border(2.dp, NeonMagenta.copy(alpha = 0.85f), CircleShape)
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_stage_emblem),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                scaleX = 0.82f + 0.18f * entry
                                scaleY = 0.82f + 0.18f * entry
                                alpha = entry
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = stringResource(R.string.app_title),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(entry),
                style = MaterialTheme.typography.displaySmall
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.splash_tagline),
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(entry),
                style = MaterialTheme.typography.labelSmall
            )

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                color = NeonCyan,
                trackColor = SurfaceRaised,
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_loading),
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall
            )

            Spacer(modifier = Modifier.height(30.dp))

            SparkRow()
        }
    }
}

@Composable
private fun SparkRow() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until 12) {
            Box(
                modifier = Modifier
                    .size(if (index % 3 == 0) 7.dp else 5.dp)
                    .background(NeonGold.copy(alpha = 0.18f), RoundedCornerShape(2.dp))
            )
        }
    }
}
