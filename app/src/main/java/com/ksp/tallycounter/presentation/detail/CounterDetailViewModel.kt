package com.ksp.tallycounter.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.core.util.computeStreaks
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CounterEntry
import com.ksp.tallycounter.domain.model.TimeRange
import com.ksp.tallycounter.domain.model.window
import com.ksp.tallycounter.domain.repository.CounterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CounterDetailUiState(
    val counter: Counter? = null,
    val entries: List<CounterEntry> = emptyList(),
    val todayTotal: Int = 0,
    val monthTotal: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val viewedMonth: YearMonth = YearMonth.now(),
    val monthDailyCounts: Map<LocalDate, Int> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CounterDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: CounterRepository,
) : ViewModel() {

    private val counterId: Long = savedStateHandle.get<Long>("counterId") ?: 0L
    private val zone: ZoneId = ZoneId.systemDefault()
    private val _viewedMonth = MutableStateFlow(YearMonth.now(zone))

    val uiState: StateFlow<CounterDetailUiState> =
        combine(
            repo.observeCounter(counterId),
            repo.observeEntries(counterId),
            _viewedMonth,
        ) { counter, entries, viewedMonth ->
            val now = LocalDate.now(zone)
            val todayW = TimeRange.TODAY.window(zone, now)
            val todayTotal = entries
                .filter { it.timestamp in todayW.startMillis until todayW.endMillisExclusive }
                .sumOf { it.delta }
            val (current, best) = computeStreaks(entries, zone)

            val monthStart = viewedMonth.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val monthEnd = viewedMonth.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val monthDaily = entries
                .filter { it.timestamp in monthStart until monthEnd }
                .groupBy { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
                .mapValues { (_, list) -> list.sumOf { it.delta } }
            val monthTotal = monthDaily.values.sum()

            CounterDetailUiState(
                counter = counter,
                entries = entries,
                todayTotal = todayTotal,
                monthTotal = monthTotal,
                currentStreak = current,
                bestStreak = best,
                viewedMonth = viewedMonth,
                monthDailyCounts = monthDaily,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CounterDetailUiState())

    fun delta(value: Int) { viewModelScope.launch { repo.addEntry(counterId, value) } }

    fun undoLast() {
        viewModelScope.launch { repo.lastEntry(counterId)?.let { repo.deleteEntry(it.id) } }
    }

    fun resetDay() {
        viewModelScope.launch {
            val w = TimeRange.TODAY.window(zone)
            repo.resetDay(counterId, w.startMillis, w.endMillisExclusive)
        }
    }

    fun nextMonth() { _viewedMonth.value = _viewedMonth.value.plusMonths(1) }
    fun prevMonth() { _viewedMonth.value = _viewedMonth.value.minusMonths(1) }

    fun delete(onComplete: () -> Unit) {
        viewModelScope.launch {
            repo.deleteCounter(counterId)
            onComplete()
        }
    }
}
