package com.Navbuso2.Guzsol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Navbuso2.Guzsol.core.theme.NeonCyan
import com.Navbuso2.Guzsol.core.theme.SurfaceRaised
import com.Navbuso2.Guzsol.core.theme.TextMuted
import com.Navbuso2.Guzsol.core.theme.TextPrimary

@Composable
fun SegmentedChoice(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    selectedState: String,
    unselectedState: String,
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    height: Dp = 52.dp
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth().height(height)
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selectedIndex
            val shape = RoundedCornerShape(12.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .background(
                        if (active) accent.copy(alpha = 0.14f) else SurfaceRaised.copy(alpha = 0.86f),
                        shape
                    )
                    .border(
                        if (active) 2.dp else 1.dp,
                        if (active) accent else Color.White.copy(alpha = 0.10f),
                        shape
                    )
                    .selectable(selected = active, onClick = { onSelect(index) })
                    .semantics {
                        stateDescription = if (active) selectedState else unselectedState
                    }
            ) {
                Text(
                    text = label,
                    color = if (active) TextPrimary else TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
