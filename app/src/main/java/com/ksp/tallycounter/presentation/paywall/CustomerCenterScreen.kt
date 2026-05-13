package com.ksp.tallycounter.presentation.paywall

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.revenuecat.purchases.ui.revenuecatui.customercenter.CustomerCenter

/**
 * Renders the RevenueCat-hosted Customer Center for managing the active subscription,
 * cancellations, refunds, and restore flows. Configured in the RevenueCat dashboard.
 */
@Composable
fun CustomerCenterScreen(onDismiss: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        CustomerCenter(onDismiss = onDismiss)
    }
}
