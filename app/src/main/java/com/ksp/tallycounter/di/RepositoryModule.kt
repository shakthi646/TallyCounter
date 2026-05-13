package com.ksp.tallycounter.di

import android.content.Context
import com.ksp.tallycounter.data.preferences.PreferencesRepositoryImpl
import com.ksp.tallycounter.data.repository.CounterRepositoryImpl
import com.ksp.tallycounter.domain.repository.CounterRepository
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {

    @Binds
    @Singleton
    abstract fun bindCounterRepository(impl: CounterRepositoryImpl): CounterRepository
}

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    @Singleton
    fun providePreferencesRepository(@ApplicationContext context: Context): PreferencesRepository =
        PreferencesRepositoryImpl(context)
}
