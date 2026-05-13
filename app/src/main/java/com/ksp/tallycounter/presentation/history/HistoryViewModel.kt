package com.ksp.tallycounter.presentation.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CounterEntry
import com.ksp.tallycounter.domain.repository.CounterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val counter: Counter? = null,
    val groups: List<Pair<LocalDate, List<CounterEntry>>> = emptyList(),
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: CounterRepository,
) : ViewModel() {
    private val counterId: Long = savedStateHandle.get<Long>("counterId") ?: 0L

    val uiState: StateFlow<HistoryUiState> =
        combine(repo.observeCounter(counterId), repo.observeEntries(counterId)) { counter, entries ->
            val zone = ZoneId.systemDefault()
            val grouped = entries
                .groupBy { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
                .toSortedMap(compareByDescending { it })
                .toList()
            HistoryUiState(counter = counter, groups = grouped)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun deleteEntry(id: Long) { viewModelScope.launch { repo.deleteEntry(id) } }
}
