package com.ksp.tallycounter.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.tallycounter.billing.FREE_COUNTER_LIMIT
import com.ksp.tallycounter.core.util.parseColorHex
import com.ksp.tallycounter.domain.model.TimeRange
import com.ksp.tallycounter.presentation.components.CircleIconButton
import com.ksp.tallycounter.presentation.components.CounterCard
import com.ksp.tallycounter.presentation.components.CounterCardCalendar
import com.ksp.tallycounter.presentation.components.MoreOptionsSheet
import com.ksp.tallycounter.presentation.components.TimeRangeChips

@Composable
fun DashboardScreen(
    onOpenCounter: (Long) -> Unit,
    onAddCounter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenPaywall: () -> Unit,
    vm: DashboardViewModel = hiltViewModel(),
) {
    val ui by vm.uiState.collectAsState()
    var sheetCounterId by remember { mutableStateOf<Long?>(null) }
    val sheetRow = sheetCounterId?.let { id -> ui.rows.firstOrNull { it.counter.id == id } }
    val addLocked = !ui.isPro && ui.rows.size >= FREE_COUNTER_LIMIT
    val handleAdd: () -> Unit = if (addLocked) onOpenPaywall else onAddCounter

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "CountZen",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Track anything, instantly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!ui.isPro) {
                        PremiumBadge(onClick = onOpenPaywall)
                        Spacer(Modifier.size(8.dp))
                    }
                    CircleIconButton(icon = Icons.Outlined.AutoGraph, onClick = onOpenInsights)
                    Spacer(Modifier.size(8.dp))
                    CircleIconButton(icon = Icons.Outlined.Settings, onClick = onOpenSettings)
                }

                TimeRangeChips(
                    selected = ui.range,
                    onSelect = vm::setRange,
                    modifier = Modifier.padding(vertical = 4.dp),
                )

                Spacer(Modifier.height(12.dp))

                if (ui.rows.isEmpty() && !ui.isLoading) {
                    EmptyState(onAdd = handleAdd)
                } else if (ui.range == TimeRange.TODAY) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        gridItems(ui.rows, key = { it.counter.id }) { row ->
                            CounterCard(
                                counter = row.counter,
                                rangeTotal = row.rangeTotal,
                                onIncrement = { v -> vm.increment(row.counter.id, v) },
                                onDecrement = { v -> vm.increment(row.counter.id, -v) },
                                onOpen = { onOpenCounter(row.counter.id) },
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            Spacer(Modifier.height(96.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(ui.rows, key = { it.counter.id }) { row ->
                            CounterCardCalendar(
                                counter = row.counter,
                                rangeTotal = row.rangeTotal,
                                dailyCounts = row.dailyCounts,
                                range = ui.range,
                                onIncrement = { v -> vm.increment(row.counter.id, v) },
                                onDecrement = { v -> vm.increment(row.counter.id, -v) },
                                onOpen = { onOpenCounter(row.counter.id) },
                                onMoreOptions = { sheetCounterId = row.counter.id },
                            )
                        }
                        item { Spacer(Modifier.height(96.dp)) }
                    }
                }
            }

            AddCounterPill(
                onClick = handleAdd,
                locked = addLocked,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
            )
        }
    }

    if (sheetRow != null) {
        val accent = remember(sheetRow.counter.colorHex) { parseColorHex(sheetRow.counter.colorHex) }
        MoreOptionsSheet(
            onDismiss = { sheetCounterId = null },
            onDelta = { v -> vm.increment(sheetRow.counter.id, v) },
            onUndo = { vm.undoLastFor(sheetRow.counter.id) },
            onReset = { vm.resetDay(sheetRow.counter.id) },
            onAddNote = { onOpenCounter(sheetRow.counter.id) },
            accent = accent,
            onDelete = { vm.deleteCounter(sheetRow.counter.id) },
        )
    }
}

@Composable
private fun AddCounterPill(onClick: () -> Unit, locked: Boolean = false, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.secondary)
            .clickable { onClick() }
            .padding(horizontal = 28.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (locked) Icons.Outlined.Lock else Icons.Outlined.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondary,
        )
        Spacer(Modifier.size(8.dp))
        Text(
            if (locked) "Unlock to add more" else "Add Counter",
            color = MaterialTheme.colorScheme.onSecondary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun PremiumBadge(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.WorkspacePremium,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.size(6.dp))
        Text(
            "Pro",
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun EmptyState(onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "No counters yet",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Create your first counter — water, pushups, anything.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "Add counter",
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onAdd() }
                .padding(horizontal = 24.dp, vertical = 14.dp),
            fontWeight = FontWeight.SemiBold,
        )
    }
}
