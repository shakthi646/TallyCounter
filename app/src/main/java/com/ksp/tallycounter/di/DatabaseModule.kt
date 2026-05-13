package com.ksp.tallycounter.di

import android.content.Context
import androidx.room.Room
import com.ksp.tallycounter.data.local.CountZenDatabase
import com.ksp.tallycounter.data.local.dao.CounterDao
import com.ksp.tallycounter.data.local.dao.EntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CountZenDatabase =
        Room.databaseBuilder(context, CountZenDatabase::class.java, CountZenDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideCounterDao(db: CountZenDatabase): CounterDao = db.counterDao()
    @Provides fun provideEntryDao(db: CountZenDatabase): EntryDao = db.entryDao()
}
