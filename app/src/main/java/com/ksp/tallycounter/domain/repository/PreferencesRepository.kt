package com.ksp.tallycounter.domain.repository

import kotlinx.coroutines.flow.Flow

data class AppPreferences(
    val onboardingComplete: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val isPro: Boolean = false,
    val themeKey: String = "default",
)

interface PreferencesRepository {
    val preferences: Flow<AppPreferences>
    suspend fun setOnboardingComplete(complete: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setPro(isPro: Boolean)
    suspend fun setTheme(key: String)
}
