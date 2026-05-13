package com.ksp.tallycounter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.ksp.tallycounter.data.local.entity.CounterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CounterDao {
    @Query("SELECT * FROM counters WHERE archived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<CounterEntity>>

    @Query("SELECT * FROM counters ORDER BY sortOrder ASC, id ASC")
    suspend fun getAll(): List<CounterEntity>

    @Upsert
    suspend fun upsertAll(counters: List<CounterEntity>): List<Long>

    @Query("DELETE FROM counters")
    suspend fun deleteAll()

    @Query("SELECT * FROM counters WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<CounterEntity?>

    @Query("SELECT * FROM counters WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CounterEntity?

    @Query("SELECT COUNT(*) FROM counters WHERE archived = 0")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(counter: CounterEntity): Long

    @Delete
    suspend fun delete(counter: CounterEntity)

    @Query("DELETE FROM counters WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE counters SET sortOrder = :order WHERE id = :id")
    suspend fun updateSortOrder(id: Long, order: Int)
}
