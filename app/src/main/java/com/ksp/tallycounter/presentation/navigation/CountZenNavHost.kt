package com.ksp.tallycounter.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ksp.tallycounter.domain.repository.AppPreferences
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import com.ksp.tallycounter.presentation.addedit.AddEditCounterScreen
import com.ksp.tallycounter.presentation.dashboard.DashboardScreen
import com.ksp.tallycounter.presentation.detail.CounterDetailScreen
import com.ksp.tallycounter.presentation.history.HistoryScreen
import com.ksp.tallycounter.presentation.insights.InsightsScreen
import com.ksp.tallycounter.presentation.onboarding.OnboardingScreen
import com.ksp.tallycounter.presentation.paywall.CustomerCenterScreen
import com.ksp.tallycounter.presentation.paywall.PaywallScreen
import com.ksp.tallycounter.presentation.settings.SettingsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StartDestinationViewModel @Inject constructor(
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    val prefs: StateFlow<AppPreferences?> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

@Composable
fun CountZenNavHost(
    vm: StartDestinationViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val prefs by vm.prefs.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        val loaded = prefs ?: return@Surface
        NavHost(
            navController = navController,
            startDestination = if (loaded.onboardingComplete) Routes.Dashboard else Routes.Onboarding,
            enterTransition = { slideInHorizontally(tween(280)) { it / 4 } + fadeIn(tween(220)) },
            exitTransition = { slideOutHorizontally(tween(280)) { -it / 6 } + fadeOut(tween(180)) },
            popEnterTransition = { slideInHorizontally(tween(280)) { -it / 4 } + fadeIn(tween(220)) },
            popExitTransition = { slideOutHorizontally(tween(280)) { it / 6 } + fadeOut(tween(180)) },
        ) {
            composable(Routes.Onboarding) {
                OnboardingScreen(
                    onFinish = {
                        navController.navigate(Routes.Dashboard) {
                            popUpTo(Routes.Onboarding) { inclusive = true }
                        }
                    },
                    onShowPaywall = { navController.navigate(Routes.Paywall) },
                )
            }
            composable(Routes.Dashboard) {
                DashboardScreen(
                    onOpenCounter = { id -> navController.navigate(Routes.detail(id)) },
                    onAddCounter = { navController.navigate(Routes.addEdit()) },
                    onOpenSettings = { navController.navigate(Routes.Settings) },
                    onOpenInsights = { navController.navigate(Routes.Insights) },
                    onOpenPaywall = { navController.navigate(Routes.Paywall) },
                )
            }
            composable(
                route = Routes.Detail,
                arguments = listOf(navArgument("counterId") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("counterId") ?: return@composable
                CounterDetailScreen(
                    counterId = id,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.addEdit(id)) },
                    onHistory = { navController.navigate(Routes.history(id)) },
                )
            }
            composable(
                route = Routes.AddEdit,
                arguments = listOf(
                    navArgument("counterId") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("counterId")?.takeIf { it > 0 }
                AddEditCounterScreen(
                    counterId = id,
                    onDone = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.History,
                arguments = listOf(navArgument("counterId") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("counterId") ?: return@composable
                HistoryScreen(counterId = id, onBack = { navController.popBackStack() })
            }
            composable(Routes.Insights) {
                InsightsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.Settings) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPaywall = { navController.navigate(Routes.Paywall) },
                    onOpenCustomerCenter = { navController.navigate(Routes.CustomerCenter) },
                )
            }
            composable(Routes.Paywall) {
                PaywallScreen(
                    onClose = { navController.popBackStack() },
                    onOpenCustomerCenter = {
                        navController.navigate(Routes.CustomerCenter) {
                            popUpTo(Routes.Paywall) { inclusive = true }
                        }
                    },
                )
            }
            composable(Routes.CustomerCenter) {
                CustomerCenterScreen(onDismiss = { navController.popBackStack() })
            }
        }
    }
}
