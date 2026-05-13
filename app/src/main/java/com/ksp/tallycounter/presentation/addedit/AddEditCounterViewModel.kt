package com.ksp.tallycounter.presentation.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.core.util.toHex
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CountType
import com.ksp.tallycounter.domain.repository.CounterRepository
import com.ksp.tallycounter.ui.theme.CounterColorPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditState(
    val id: Long? = null,
    val name: String = "",
    val iconKey: String = "circle",
    val colorHex: String = CounterColorPalette[0].toHex(),
    val unit: String = "",
    val stepValue: Int = 1,
    val countType: CountType = CountType.WHOLE,
    val goalText: String = "",
    val category: String = "",
)

@HiltViewModel
class AddEditCounterViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: CounterRepository,
) : ViewModel() {
    private val counterId: Long? = savedStateHandle.get<Long>("counterId")?.takeIf { it > 0 }

    private val _state = MutableStateFlow(AddEditState(id = counterId))
    val state: StateFlow<AddEditState> = _state.asStateFlow()

    init {
        if (counterId != null) {
            viewModelScope.launch {
                repo.getCounter(counterId)?.let { c ->
                    _state.value = AddEditState(
                        id = c.id,
                        name = c.name,
                        iconKey = c.iconKey,
                        colorHex = c.colorHex,
                        unit = c.unit,
                        stepValue = c.stepValue,
                        countType = c.countType,
                        goalText = c.goal?.toString().orEmpty(),
                        category = c.category,
                    )
                }
            }
        }
    }

    fun onName(v: String) = _state.update { it.copy(name = v) }
    fun onIcon(v: String) = _state.update { it.copy(iconKey = v) }
    fun onColor(v: String) = _state.update { it.copy(colorHex = v) }
    fun onUnit(v: String) = _state.update { it.copy(unit = v) }
    fun onStep(v: Int) = _state.update { it.copy(stepValue = v.coerceAtLeast(1)) }
    fun onCountType(v: CountType) = _state.update { it.copy(countType = v) }
    fun onGoal(v: String) = _state.update { it.copy(goalText = v.filter { ch -> ch.isDigit() }) }
    fun onCategory(v: String) = _state.update { it.copy(category = v) }

    fun save(onDone: () -> Unit) {
        val s = _state.value
        if (s.name.isBlank()) return
        viewModelScope.launch {
            repo.upsertCounter(
                Counter(
                    id = s.id ?: 0L,
                    name = s.name.trim(),
                    iconKey = s.iconKey,
                    colorHex = s.colorHex,
                    unit = s.unit.trim(),
                    stepValue = s.stepValue,
                    countType = s.countType,
                    goal = s.goalText.toIntOrNull(),
                    category = s.category.trim(),
                )
            )
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val id = _state.value.id ?: return
        viewModelScope.launch { repo.deleteCounter(id); onDone() }
    }
}
