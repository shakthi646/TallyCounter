package com.ksp.tallycounter.presentation.detail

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.tallycounter.core.haptic.Haptics
import com.ksp.tallycounter.core.util.CounterIcons
import com.ksp.tallycounter.core.util.ShareCard
import com.ksp.tallycounter.core.util.parseColorHex
import com.ksp.tallycounter.presentation.components.EditDeleteSheet
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val monthHeadingFmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
private val dateRowFmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

@Composable
fun CounterDetailScreen(
    counterId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onHistory: () -> Unit,
    vm: CounterDetailViewModel = hiltViewModel(),
) {
    val ui by vm.uiState.collectAsState()
    val counter = ui.counter
    val accent = counter?.colorHex?.let { parseColorHex(it) } ?: MaterialTheme.colorScheme.primary
    val onAccent = Color.Black
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var showSheet by remember { mutableStateOf(false) }
    val today = LocalDate.now()

    Scaffold(
        containerColor = accent,
        contentWindowInsets = WindowInsets.systemBars,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(accent)
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleAction(icon = Icons.Outlined.Close, onClick = onBack)
                Spacer(Modifier.weight(1f))
                CircleAction(
                    icon = Icons.Outlined.Share,
                    onClick = {
                        counter?.let { c ->
                            ShareCard.share(
                                context = context,
                                counterName = c.name,
                                unit = c.unit,
                                value = ui.monthTotal,
                                accentColor = accent.toArgb(),
                            )
                        }
                    },
                )
                Spacer(Modifier.width(8.dp))
                CircleAction(icon = Icons.Outlined.MoreHoriz, onClick = { showSheet = true })
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = CounterIcons.forKey(counter?.iconKey ?: "circle"),
                    contentDescription = null,
                    tint = onAccent,
                    modifier = Modifier.size(34.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    counter?.name ?: "",
                    color = onAccent,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Total" + if (counter?.unit?.isNotBlank() == true) " · ${counter.unit}" else "",
                        color = onAccent.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        ui.monthTotal.toString(),
                        color = onAccent,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            MonthHeader(
                month = ui.viewedMonth,
                onPrev = vm::prevMonth,
                onNext = vm::nextMonth,
                onAccent = onAccent,
            )

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MonthGrid(
                    month = ui.viewedMonth,
                    today = today,
                    counts = ui.monthDailyCounts,
                    accent = accent,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoundIconButton(
                        icon = Icons.Outlined.MoreHoriz,
                        bg = Color.Black,
                        tint = Color.White,
                        onClick = { showSheet = true },
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        today.format(dateRowFmt),
                        color = Color.Black,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.weight(1f))
                    StepCircleButton(
                        label = "−",
                        bg = Color.Black,
                        tint = Color.White,
                        onPress = {
                            Haptics.tap(haptic)
                            vm.delta(-(counter?.stepValue ?: 1))
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    StepCircleButton(
                        label = "+",
                        bg = Color.Black,
                        tint = Color.White,
                        onPress = {
                            Haptics.tap(haptic)
                            vm.delta(counter?.stepValue ?: 1)
                        },
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showSheet) {
        EditDeleteSheet(
            onDismiss = { showSheet = false },
            onEdit = onEdit,
            onDelete = { vm.delete { onBack() } },
        )
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onAccent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallCircleAction(icon = Icons.Outlined.ChevronLeft, tint = onAccent, onClick = onPrev)
        Spacer(Modifier.width(12.dp))
        Text(
            month.format(monthHeadingFmt),
            color = onAccent,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.weight(1f))
        SmallCircleAction(icon = Icons.Outlined.ChevronRight, tint = onAccent, onClick = onNext)
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    counts: Map<LocalDate, Int>,
    accent: Color,
) {
    val firstOfMonth = month.atDay(1)
    val leadingBlanks = firstOfMonth.dayOfWeek.value % 7
    val daysInMonth = month.lengthOfMonth()
    val totalCells = leadingBlanks + daysInMonth
    val rowCount = (totalCells + 6) / 7

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { label ->
                Text(
                    label,
                    color = Color.Black.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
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
                        DetailDayCell(
                            modifier = Modifier.weight(1f),
                            date = date,
                            count = counts[date] ?: 0,
                            isToday = date == today,
                            isFuture = date.isAfter(today),
                            accent = accent,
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
private fun DetailDayCell(
    date: LocalDate,
    count: Int,
    isToday: Boolean,
    isFuture: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val bg = when {
        isToday -> Color.Black
        count > 0 -> accent.copy(alpha = 0.18f)
        else -> Color.Transparent
    }
    val borderAlpha = when {
        isToday -> 0f
        isFuture -> 0.12f
        count > 0 -> 0f
        else -> 0.12f
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (borderAlpha > 0f) {
                    Modifier.border(
                        width = 1.dp,
                        color = Color.Black.copy(alpha = borderAlpha),
                        shape = RoundedCornerShape(12.dp),
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        val textColor = if (isToday) Color.White else Color.Black
        if (isToday) {
            Text(
                count.toString(),
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
        } else if (count > 0) {
            Text(
                count.toString(),
                color = textColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        } else {
            Text(
                date.dayOfMonth.toString(),
                color = Color.Black.copy(alpha = 0.35f),
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun CircleAction(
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
private fun SmallCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.12f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun StepCircleButton(
    label: String,
    bg: Color,
    tint: Color,
    onPress: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val longPressMs = LocalViewConfiguration.current.longPressTimeoutMillis
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bg)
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
        Text(label, color = tint, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}
