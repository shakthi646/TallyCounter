package com.ksp.tallycounter.presentation.addedit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.tallycounter.core.util.CounterIcons
import com.ksp.tallycounter.core.util.parseColorHex
import com.ksp.tallycounter.core.util.toHex
import com.ksp.tallycounter.domain.model.CountType
import com.ksp.tallycounter.presentation.components.CountZenTopBar
import com.ksp.tallycounter.ui.theme.CounterColorPalette

@Composable
fun AddEditCounterScreen(
    counterId: Long?,
    onDone: () -> Unit,
    vm: AddEditCounterViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val accent = parseColorHex(state.colorHex)

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            CountZenTopBar(
                title = if (counterId == null) "New counter" else "Edit counter",
                onBack = onDone,
                actions = {
                    if (counterId != null) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                                .clickable { vm.delete(onDone) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                FieldCard(label = "Name") {
                    AppTextField(
                        value = state.name,
                        onValueChange = vm::onName,
                        placeholder = "e.g. Water, Pushups",
                    )
                }

                FieldCard(label = "Icon") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(CounterIcons.available) { (key, icon) ->
                            val selected = state.iconKey == key
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) accent.copy(alpha = 0.18f)
                                        else MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                                    .clickable { vm.onIcon(key) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = key,
                                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                FieldCard(label = "Color") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(CounterColorPalette) { color ->
                            val hex = color.toHex()
                            val selected = hex.equals(state.colorHex, ignoreCase = true)
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .then(
                                        if (selected) Modifier.border(
                                            3.dp, MaterialTheme.colorScheme.onSurface, CircleShape
                                        ) else Modifier
                                    )
                                    .clickable { vm.onColor(hex) },
                            )
                        }
                    }
                }

                FieldCard(label = "Unit") {
                    AppTextField(
                        value = state.unit,
                        onValueChange = vm::onUnit,
                        placeholder = "glasses, reps, pages…",
                    )
                }

                FieldCard(label = "Step value") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(1, 2, 5, 10, 25, 50, 100)) { step ->
                            val selected = state.stepValue == step
                            Text(
                                "+$step",
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) accent else MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .clickable { vm.onStep(step) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                FieldCard(label = "Count type") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CountType.entries.toTypedArray()) { type ->
                            val selected = state.countType == type
                            Text(
                                type.name.lowercase().replaceFirstChar { it.titlecase() },
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) accent else MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .clickable { vm.onCountType(type) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                FieldCard(label = "Daily goal (optional)") {
                    AppTextField(
                        value = state.goalText,
                        onValueChange = vm::onGoal,
                        placeholder = "e.g. 8",
                        keyboard = KeyboardType.Number,
                    )
                }

                FieldCard(label = "Category (optional)") {
                    AppTextField(
                        value = state.category,
                        onValueChange = vm::onCategory,
                        placeholder = "Health, Habits, Finance…",
                    )
                }

                Spacer(Modifier.height(8.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(accent)
                        .clickable(enabled = state.name.isNotBlank()) { vm.save(onDone) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (counterId == null) "Create counter" else "Save changes",
                        color = androidx.compose.ui.graphics.Color.Black,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FieldCard(label: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        content()
    }
}

@Composable
private fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboard: KeyboardType = KeyboardType.Text,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (value.isEmpty()) {
            Text(
                placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = LocalTextStyle.current.copy(fontSize = 16.sp),
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
