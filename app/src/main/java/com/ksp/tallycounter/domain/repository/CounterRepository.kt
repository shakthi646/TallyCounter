package com.ksp.tallycounter.domain.repository

import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CounterEntry
import kotlinx.coroutines.flow.Flow

interface CounterRepository {
    fun observeCounters(): Flow<List<Counter>>
    fun observeCounter(id: Long): Flow<Counter?>
    fun observeEntries(counterId: Long): Flow<List<CounterEntry>>
    fun observeEntriesInRange(counterId: Long, fromMillis: Long, toMillis: Long): Flow<List<CounterEntry>>

    suspend fun getCounter(id: Long): Counter?
    suspend fun upsertCounter(counter: Counter): Long
    suspend fun deleteCounter(id: Long)
    suspend fun reorderCounters(orderedIds: List<Long>)

    suspend fun addEntry(counterId: Long, delta: Int, note: String? = null): Long
    suspend fun deleteEntry(entryId: Long)
    suspend fun updateEntry(entry: CounterEntry)
    suspend fun resetDay(counterId: Long, dayStartMillis: Long, dayEndMillisExclusive: Long)
    suspend fun lastEntry(counterId: Long): CounterEntry?
}
