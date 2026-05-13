package com.ksp.tallycounter.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.TimeRange
import com.ksp.tallycounter.domain.model.window
import com.ksp.tallycounter.domain.repository.CounterRepository
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val range: TimeRange = TimeRange.TODAY,
    val isLoading: Boolean = true,
    val rows: List<DashboardRow> = emptyList(),
    val isPro: Boolean = false,
)

data class DashboardRow(
    val counter: Counter,
    val rangeTotal: Int,
    val dailyCounts: Map<LocalDate, Int> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: CounterRepository,
    private val preferences: PreferencesRepository,
) : ViewModel() {

    private val _range = MutableStateFlow(TimeRange.TODAY)
    val range: StateFlow<TimeRange> = _range.asStateFlow()
    private val zone: ZoneId = ZoneId.systemDefault()

    val uiState: StateFlow<DashboardUiState> = combine(
        _range,
        repo.observeCounters(),
        preferences.preferences,
    ) { range, counters, prefs -> Triple(range, counters, prefs) }
        .flatMapLatest { (range, counters, prefs) ->
            if (counters.isEmpty()) {
                flowOf(DashboardUiState(range = range, isLoading = false, isPro = prefs.isPro))
            } else {
                val w = range.window(zone)
                val rowFlows = counters.map { c ->
                    repo.observeEntriesInRange(c.id, w.startMillis, w.endMillisExclusive).map { entries ->
                        val daily = entries.groupBy { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
                            .mapValues { (_, v) -> v.sumOf { it.delta } }
                        DashboardRow(c, daily.values.sum(), daily)
                    }
                }
                combine(rowFlows) { rows ->
                    DashboardUiState(
                        range = range,
                        isLoading = false,
                        isPro = prefs.isPro,
                        rows = rows.toList(),
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setRange(range: TimeRange) { _range.value = range }

    fun increment(counterId: Long, delta: Int) {
        viewModelScope.launch { repo.addEntry(counterId, delta) }
    }

    fun undoLastFor(counterId: Long) {
        viewModelScope.launch {
            repo.lastEntry(counterId)?.let { repo.deleteEntry(it.id) }
        }
    }

    fun resetDay(counterId: Long) {
        viewModelScope.launch {
            val w = TimeRange.TODAY.window(zone)
            repo.resetDay(counterId, w.startMillis, w.endMillisExclusive)
        }
    }

    fun deleteCounter(counterId: Long) {
        viewModelScope.launch { repo.deleteCounter(counterId) }
    }
}
