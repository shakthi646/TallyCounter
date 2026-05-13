package com.ksp.tallycounter.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val defaultPositive = listOf(1, 2, 3, 4, 5, 10, 25, 100)
private val defaultNegative = listOf(-100, -25, -10, -5, -4, -3, -2, -1)

@Composable
fun MoreOptionsSheet(
    onDismiss: () -> Unit,
    onDelta: (Int) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onAddNote: () -> Unit,
    accent: Color,
    onDelete: (() -> Unit)? = null,
    positivePresets: List<Int> = defaultPositive,
    negativePresets: List<Int> = defaultNegative,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val items: List<Int> = positivePresets + negativePresets
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 12.dp)
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.outline)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
            ) {
                items(items) { value ->
                    PresetRow(value = value) {
                        onDelta(value)
                        onDismiss()
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ActionRow(label = "Undo last action", icon = Icons.Outlined.Undo, onClick = { onUndo(); onDismiss() })
                ActionRow(label = "Reset day", icon = Icons.Outlined.RestartAlt, onClick = { onReset(); onDismiss() })
                ActionRow(label = "Add note", icon = Icons.Outlined.Notes, onClick = { onAddNote(); onDismiss() })
                if (onDelete != null) {
                    ActionRow(
                        label = "Delete counter",
                        icon = Icons.Outlined.DeleteOutline,
                        onClick = { onDelete(); onDismiss() },
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PresetRow(value: Int, onClick: () -> Unit) {
    val label = if (value > 0) "+$value" else value.toString()
    val color = if (value > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = color,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun ActionRow(label: String, icon: ImageVector, onClick: () -> Unit, tint: Color? = null) {
    val iconColor = tint ?: MaterialTheme.colorScheme.onSurfaceVariant
    val textColor = tint ?: MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconColor)
        Spacer(Modifier.width(14.dp))
        Text(label, color = textColor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
    }
}
