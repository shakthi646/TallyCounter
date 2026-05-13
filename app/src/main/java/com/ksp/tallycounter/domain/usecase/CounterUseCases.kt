package com.ksp.tallycounter.domain.usecase

import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CounterEntry
import com.ksp.tallycounter.domain.model.TimeRange
import com.ksp.tallycounter.domain.model.window
import com.ksp.tallycounter.domain.repository.CounterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCountersUseCase @Inject constructor(private val repo: CounterRepository) {
    operator fun invoke(): Flow<List<Counter>> = repo.observeCounters()
}

class ObserveCounterUseCase @Inject constructor(private val repo: CounterRepository) {
    operator fun invoke(id: Long): Flow<Counter?> = repo.observeCounter(id)
}

class ObserveEntriesInRangeUseCase @Inject constructor(private val repo: CounterRepository) {
    operator fun invoke(counterId: Long, range: TimeRange): Flow<List<CounterEntry>> {
        val w = range.window()
        return repo.observeEntriesInRange(counterId, w.startMillis, w.endMillisExclusive)
    }
}

class ObserveEntriesUseCase @Inject constructor(private val repo: CounterRepository) {
    operator fun invoke(counterId: Long): Flow<List<CounterEntry>> = repo.observeEntries(counterId)
}

class IncrementCounterUseCase @Inject constructor(private val repo: CounterRepository) {
    suspend operator fun invoke(counterId: Long, delta: Int) {
        if (delta == 0) return
        repo.addEntry(counterId, delta)
    }
}

class UndoLastUseCase @Inject constructor(private val repo: CounterRepository) {
    suspend operator fun invoke(counterId: Long): Boolean {
        val last = repo.lastEntry(counterId) ?: return false
        repo.deleteEntry(last.id)
        return true
    }
}

class ResetDayUseCase @Inject constructor(private val repo: CounterRepository) {
    suspend operator fun invoke(counterId: Long) {
        val w = TimeRange.TODAY.window()
        repo.resetDay(counterId, w.startMillis, w.endMillisExclusive)
    }
}

class UpsertCounterUseCase @Inject constructor(private val repo: CounterRepository) {
    suspend operator fun invoke(counter: Counter): Long = repo.upsertCounter(counter)
}

class DeleteCounterUseCase @Inject constructor(private val repo: CounterRepository) {
    suspend operator fun invoke(id: Long) = repo.deleteCounter(id)
}
