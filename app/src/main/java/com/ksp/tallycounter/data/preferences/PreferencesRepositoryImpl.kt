package com.ksp.tallycounter.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ksp.tallycounter.domain.repository.AppPreferences
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "countzen_prefs")

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val context: Context,
) : PreferencesRepository {

    private object Keys {
        val Onboarding = booleanPreferencesKey("onboarding_complete")
        val Haptics = booleanPreferencesKey("haptics_enabled")
        val Pro = booleanPreferencesKey("is_pro")
        val Theme = stringPreferencesKey("theme_key")
    }

    override val preferences: Flow<AppPreferences> = context.dataStore.data.map { p ->
        AppPreferences(
            onboardingComplete = p[Keys.Onboarding] ?: false,
            hapticsEnabled = p[Keys.Haptics] ?: true,
            isPro = p[Keys.Pro] ?: false,
            themeKey = p[Keys.Theme] ?: "default",
        )
    }

    override suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.Onboarding] = complete }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.Haptics] = enabled }
    }

    override suspend fun setPro(isPro: Boolean) {
        context.dataStore.edit { it[Keys.Pro] = isPro }
    }

    override suspend fun setTheme(key: String) {
        context.dataStore.edit { it[Keys.Theme] = key }
    }
}
