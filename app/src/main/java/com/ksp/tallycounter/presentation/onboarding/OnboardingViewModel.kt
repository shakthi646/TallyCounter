package com.ksp.tallycounter.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.data.seed.SeedCounters
import com.ksp.tallycounter.domain.repository.CounterRepository
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferences: PreferencesRepository,
    private val counters: CounterRepository,
) : ViewModel() {

    fun finishOnboarding() {
        viewModelScope.launch {
            // Seed sample counters on first launch so the user lands on a populated dashboard.
            SeedCounters.defaults.forEach { counters.upsertCounter(it) }
            preferences.setOnboardingComplete(true)
        }
    }
}
