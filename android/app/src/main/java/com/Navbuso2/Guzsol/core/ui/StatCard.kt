package com.Navbuso2.Guzsol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Navbuso2.Guzsol.core.theme.SurfaceRaised
import com.Navbuso2.Guzsol.core.theme.TextMuted

@Composable
fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    live: Boolean = false,
    state: String? = null
) {
    if (value.isBlank()) return
    val shape = RoundedCornerShape(14.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 54.dp)
            .background(SurfaceRaised.copy(alpha = 0.88f), shape)
            .border(1.dp, valueColor.copy(alpha = 0.34f), shape)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .semantics {
                if (live) liveRegion = LiveRegionMode.Polite
                if (state != null) stateDescription = state
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(valueColor, CircleShape)
            )
            Text(
                text = value,
                color = valueColor,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Text(
            text = label,
            color = TextMuted,
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
