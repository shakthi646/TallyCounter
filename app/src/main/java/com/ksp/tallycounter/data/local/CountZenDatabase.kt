package com.ksp.tallycounter.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ksp.tallycounter.data.local.dao.CounterDao
import com.ksp.tallycounter.data.local.dao.EntryDao
import com.ksp.tallycounter.data.local.entity.CounterEntity
import com.ksp.tallycounter.data.local.entity.EntryEntity

@Database(
    entities = [CounterEntity::class, EntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class CountZenDatabase : RoomDatabase() {
    abstract fun counterDao(): CounterDao
    abstract fun entryDao(): EntryDao

    companion object {
        const val NAME = "countzen.db"
    }
}
