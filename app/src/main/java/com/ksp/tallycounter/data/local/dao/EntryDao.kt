package com.ksp.tallycounter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.ksp.tallycounter.data.local.entity.EntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    @Query("SELECT * FROM entries WHERE counterId = :counterId ORDER BY timestamp DESC")
    fun observeForCounter(counterId: Long): Flow<List<EntryEntity>>

    @Query("""
        SELECT * FROM entries
        WHERE counterId = :counterId AND timestamp >= :from AND timestamp < :to
        ORDER BY timestamp DESC
    """)
    fun observeInRange(counterId: Long, from: Long, to: Long): Flow<List<EntryEntity>>

    @Query("""
        SELECT IFNULL(SUM(delta), 0) FROM entries
        WHERE counterId = :counterId AND timestamp >= :from AND timestamp < :to
    """)
    fun observeSum(counterId: Long, from: Long, to: Long): Flow<Int>

    @Query("""
        SELECT IFNULL(SUM(delta), 0) FROM entries
        WHERE counterId = :counterId AND timestamp >= :from AND timestamp < :to
    """)
    suspend fun sum(counterId: Long, from: Long, to: Long): Int

    @Query("SELECT * FROM entries WHERE counterId = :counterId ORDER BY timestamp DESC LIMIT 1")
    suspend fun lastForCounter(counterId: Long): EntryEntity?

    @Query("SELECT * FROM entries ORDER BY timestamp ASC")
    suspend fun getAll(): List<EntryEntity>

    @Insert
    suspend fun insertAll(entries: List<EntryEntity>): List<Long>

    @Insert
    suspend fun insert(entry: EntryEntity): Long

    @Update
    suspend fun update(entry: EntryEntity)

    @Upsert
    suspend fun upsert(entry: EntryEntity): Long

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM entries WHERE counterId = :counterId AND timestamp >= :from AND timestamp < :to")
    suspend fun deleteInRange(counterId: Long, from: Long, to: Long)
}
