package com.ksp.tallycounter.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ksp.tallycounter.core.haptic.Haptics
import com.ksp.tallycounter.core.util.CounterIcons
import com.ksp.tallycounter.core.util.parseColorHex
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.TimeRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val cardDateFmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

@Composable
fun CounterCard(
    counter: Counter,
    rangeTotal: Int,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = parseColorHex(counter.colorHex)
    val onAccent = Color.Black
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(accent)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpen() }
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = CounterIcons.forKey(counter.iconKey),
                contentDescription = null,
                tint = onAccent,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                counter.name,
                color = onAccent,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = onAccent,
                modifier = Modifier.size(18.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpen() }
                .padding(vertical = 8.dp),
        ) {
            Text(
                rangeTotal.toString(),
                color = onAccent,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CardCircleStepButton(
                label = "−",
                onPress = {
                    Haptics.tap(haptic)
                    onDecrement(counter.stepValue)
                },
            )
            CardCircleStepButton(
                label = "+",
                onPress = {
                    Haptics.tap(haptic)
                    onIncrement(counter.stepValue)
                },
            )
        }
    }
}

@Composable
fun CounterCardCalendar(
    counter: Counter,
    rangeTotal: Int,
    dailyCounts: Map<LocalDate, Int>,
    range: TimeRange,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onOpen: () -> Unit,
    onMoreOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = parseColorHex(counter.colorHex)
    val today = LocalDate.now()
    val onAccent = Color.Black
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(accent)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpen() }
                .padding(horizontal = 2.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = CounterIcons.forKey(counter.iconKey),
                contentDescription = null,
                tint = onAccent,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                counter.name,
                color = onAccent,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                rangeTotal.toString(),
                color = onAccent,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(2.dp))
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = onAccent,
                modifier = Modifier.size(20.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpen() },
        ) {
            when (range) {
                TimeRange.TODAY -> TodayHero(value = dailyCounts[today] ?: 0, onAccent = onAccent)
                TimeRange.THIS_WEEK -> WeekRow(
                    weekStartSunday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)),
                    today = today,
                    counts = dailyCounts,
                    onAccent = onAccent,
                )
                TimeRange.LAST_WEEK -> WeekRow(
                    weekStartSunday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)).minusWeeks(1),
                    today = today,
                    counts = dailyCounts,
                    onAccent = onAccent,
                )
                TimeRange.THIS_MONTH -> MonthGrid(
                    month = YearMonth.from(today),
                    today = today,
                    counts = dailyCounts,
                    onAccent = onAccent,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RoundIconButton(icon = Icons.Outlined.MoreHoriz, onClick = onMoreOptions)
            Spacer(Modifier.weight(1f))
            Text(
                today.format(cardDateFmt),
                color = onAccent,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.weight(1f))
            CardCircleStepButton(
                label = "−",
                onPress = {
                    Haptics.tap(haptic)
                    onDecrement(counter.stepValue)
                },
            )
            CardCircleStepButton(
                label = "+",
                onPress = {
                    Haptics.tap(haptic)
                    onIncrement(counter.stepValue)
                },
            )
        }
    }
}

@Composable
private fun TodayHero(value: Int, onAccent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            value.toString(),
            color = onAccent,
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun WeekRow(
    weekStartSunday: LocalDate,
    today: LocalDate,
    counts: Map<LocalDate, Int>,
    onAccent: Color,
) {
    val days = (0..6).map { weekStartSunday.plusDays(it.toLong()) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        DayHeaderRow(onAccent = onAccent)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            days.forEach { d ->
                DayCell(
                    modifier = Modifier.weight(1f),
                    count = counts[d] ?: 0,
                    isToday = d == today,
                    isFuture = d.isAfter(today),
                    onAccent = onAccent,
                )
            }
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    counts: Map<LocalDate, Int>,
    onAccent: Color,
) {
    val firstOfMonth = month.atDay(1)
    val leadingBlanks = firstOfMonth.dayOfWeek.value % 7
    val daysInMonth = month.lengthOfMonth()
    val totalCells = leadingBlanks + daysInMonth
    val rowCount = (totalCells + 6) / 7

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        DayHeaderRow(onAccent = onAccent)
        for (row in 0 until rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (col in 0..6) {
                    val cellIndex = row * 7 + col
                    val dayOfMonth = cellIndex - leadingBlanks + 1
                    if (dayOfMonth in 1..daysInMonth) {
                        val date = month.atDay(dayOfMonth)
                        DayCell(
                            modifier = Modifier.weight(1f),
                            count = counts[date] ?: 0,
                            isToday = date == today,
                            isFuture = date.isAfter(today),
                            onAccent = onAccent,
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayHeaderRow(onAccent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { label ->
            Text(
                label,
                color = onAccent.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DayCell(
    count: Int,
    isToday: Boolean,
    isFuture: Boolean,
    onAccent: Color,
    modifier: Modifier = Modifier,
) {
    val borderAlpha = when {
        isToday -> 0f
        count > 0 -> 0.9f
        isFuture -> 0.18f
        else -> 0.18f
    }
    val bg = if (isToday) Color.Black else Color.Transparent
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (borderAlpha > 0f) {
                    Modifier.border(width = 1.5.dp, color = onAccent.copy(alpha = borderAlpha), shape = RoundedCornerShape(12.dp))
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isToday -> Text(
                count.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
            count > 0 -> Text(
                "X",
                color = onAccent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
            else -> Unit
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CardCircleStepButton(
    label: String,
    onPress: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val longPressMs = LocalViewConfiguration.current.longPressTimeoutMillis
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    onPress()
                    val up = withTimeoutOrNull(longPressMs) { waitForUpOrCancellation() }
                    if (up == null) {
                        val job = scope.launch {
                            var delayMs = 180L
                            while (isActive) {
                                onPress()
                                delay(delayMs)
                                if (delayMs > 55L) delayMs -= 15L
                            }
                        }
                        waitForUpOrCancellation()
                        job.cancel()
                    }
                    down.consume()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}
