package com.ksp.tallycounter.presentation.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.core.util.computeStreaks
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.TimeRange
import com.ksp.tallycounter.domain.model.window
import com.ksp.tallycounter.domain.repository.CounterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class InsightsUi(
    val totalToday: Int = 0,
    val totalMonth: Int = 0,
    val bestStreak: Int = 0,
    val mostActive: Counter? = null,
    val perCounter: List<Pair<Counter, Int>> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val repo: CounterRepository,
) : ViewModel() {

    val ui: StateFlow<InsightsUi> = repo.observeCounters().flatMapLatest { counters ->
        if (counters.isEmpty()) flowOf(InsightsUi())
        else combine(counters.map { c -> repo.observeEntries(c.id) }) { entriesArr ->
            val today = TimeRange.TODAY.window()
            val month = TimeRange.THIS_MONTH.window()
            var totalToday = 0
            var totalMonth = 0
            var bestStreakAll = 0
            val perCounter = counters.mapIndexed { i, c ->
                val entries = entriesArr[i]
                val t = entries.filter { it.timestamp in today.startMillis until today.endMillisExclusive }.sumOf { it.delta }
                val m = entries.filter { it.timestamp in month.startMillis until month.endMillisExclusive }.sumOf { it.delta }
                val (_, best) = computeStreaks(entries)
                totalToday += t
                totalMonth += m
                bestStreakAll = maxOf(bestStreakAll, best)
                c to m
            }
            InsightsUi(
                totalToday = totalToday,
                totalMonth = totalMonth,
                bestStreak = bestStreakAll,
                mostActive = perCounter.maxByOrNull { it.second }?.first,
                perCounter = perCounter.sortedByDescending { it.second },
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUi())
}
