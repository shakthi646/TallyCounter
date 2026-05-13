package com.ksp.tallycounter.data.repository

import com.ksp.tallycounter.data.local.dao.CounterDao
import com.ksp.tallycounter.data.local.dao.EntryDao
import com.ksp.tallycounter.data.mapper.toDomain
import com.ksp.tallycounter.data.mapper.toEntity
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CounterEntry
import com.ksp.tallycounter.domain.repository.CounterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CounterRepositoryImpl @Inject constructor(
    private val counterDao: CounterDao,
    private val entryDao: EntryDao,
) : CounterRepository {

    override fun observeCounters(): Flow<List<Counter>> =
        counterDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeCounter(id: Long): Flow<Counter?> =
        counterDao.observeById(id).map { it?.toDomain() }

    override fun observeEntries(counterId: Long): Flow<List<CounterEntry>> =
        entryDao.observeForCounter(counterId).map { list -> list.map { it.toDomain() } }

    override fun observeEntriesInRange(counterId: Long, fromMillis: Long, toMillis: Long): Flow<List<CounterEntry>> =
        entryDao.observeInRange(counterId, fromMillis, toMillis).map { list -> list.map { it.toDomain() } }

    override suspend fun getCounter(id: Long): Counter? = counterDao.getById(id)?.toDomain()

    override suspend fun upsertCounter(counter: Counter): Long =
        counterDao.upsert(counter.toEntity())

    override suspend fun deleteCounter(id: Long) = counterDao.deleteById(id)

    override suspend fun reorderCounters(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> counterDao.updateSortOrder(id, index) }
    }

    override suspend fun addEntry(counterId: Long, delta: Int, note: String?): Long =
        entryDao.insert(
            com.ksp.tallycounter.data.local.entity.EntryEntity(
                counterId = counterId,
                delta = delta,
                timestamp = System.currentTimeMillis(),
                note = note,
            )
        )

    override suspend fun deleteEntry(entryId: Long) = entryDao.deleteById(entryId)

    override suspend fun updateEntry(entry: CounterEntry) = entryDao.update(entry.toEntity())

    override suspend fun resetDay(counterId: Long, dayStartMillis: Long, dayEndMillisExclusive: Long) {
        entryDao.deleteInRange(counterId, dayStartMillis, dayEndMillisExclusive)
    }

    override suspend fun lastEntry(counterId: Long): CounterEntry? =
        entryDao.lastForCounter(counterId)?.toDomain()
}
