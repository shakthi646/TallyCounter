package com.ksp.tallycounter.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ksp.tallycounter.core.util.formatDate
import java.time.LocalDate

data class DayCount(val date: LocalDate, val count: Int)

@Composable
fun WeeklyGrid(
    weeks: List<List<DayCount>>,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val maxValue = (weeks.flatten().maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                Text(
                    d,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                week.forEach { day ->
                    val intensity = if (maxValue == 0) 0f else day.count.toFloat() / maxValue
                    val cellColor =
                        if (day.count <= 0) MaterialTheme.colorScheme.surfaceContainerHigh
                        else accent.copy(alpha = 0.25f + 0.6f * intensity.coerceIn(0f, 1f))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cellColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day.count > 0) {
                            Text(
                                day.count.toString(),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
