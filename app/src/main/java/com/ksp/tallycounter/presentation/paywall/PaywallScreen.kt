package com.ksp.tallycounter.presentation.paywall

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.tallycounter.presentation.components.CircleIconButton

@Composable
fun PaywallScreen(
    onClose: () -> Unit,
    onOpenCustomerCenter: () -> Unit,
    vm: PaywallViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity

    var showCancelReminder by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                PaywallEvent.PurchaseSuccess -> onClose()
                PaywallEvent.SubscriptionUpgradeReminder -> showCancelReminder = true
                is PaywallEvent.RestoreSuccess -> {
                    val msg = if (event.isPro) "Pro restored" else "No active purchases found"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (event.isPro) onClose()
                }
                is PaywallEvent.Toast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val accent = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            CircleIconButton(Icons.Outlined.Close, onClick = onClose)
        }

        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.WorkspacePremium, null, tint = accent, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            if (state.isUpgradeFlow) "Upgrade your plan" else "Unlock CountZen Pro",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            if (state.isUpgradeFlow) "Switch to a longer plan or go Lifetime."
            else "Everything you need to track and stay consistent.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )

        Spacer(Modifier.height(20.dp))
        if (!state.isUpgradeFlow) FeatureList(accent = accent)

        Spacer(Modifier.weight(1f))

        when {
            state.loading -> Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accent)
            }
            state.hasLifetime -> Text(
                "You're on Lifetime — nothing to upgrade.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                textAlign = TextAlign.Center,
            )
            state.plans.isEmpty() -> Text(
                state.errorMessage ?: "No plans available",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                textAlign = TextAlign.Center,
            )
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.plans.forEach { plan ->
                    PlanRow(
                        plan = plan,
                        selected = plan.tier == state.selected,
                        accent = accent,
                        onSelect = { vm.select(plan.tier) },
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val continueEnabled = !state.loading && !state.purchasing && state.plans.isNotEmpty() && activity != null
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (continueEnabled) accent else accent.copy(alpha = 0.5f))
                .clickable(enabled = continueEnabled) { activity?.let(vm::purchase) },
            contentAlignment = Alignment.Center,
        ) {
            if (state.purchasing) {
                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    if (state.isUpgradeFlow) "Upgrade" else "Continue",
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        if (!state.isUpgradeFlow) {
            Text(
                "Restore purchase",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !state.purchasing) { vm.restore() }
                    .padding(vertical = 12.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
            )
        } else {
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showCancelReminder) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Lifetime purchased") },
            text = {
                Text(
                    "Your existing subscription is still active and will keep renewing. " +
                        "Cancel it in Manage subscription to avoid further charges."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showCancelReminder = false
                    onOpenCustomerCenter()
                }) { Text("Manage subscription") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCancelReminder = false
                    onClose()
                }) { Text("Later") }
            },
        )
    }
}

@Composable
private fun FeatureList(accent: Color) {
    val features = listOf(
        "Unlimited counters",
        "Home screen widgets",
        "Beautiful themes",
        "Cloud backup & restore",
        "Advanced history & insights",
        "Unlimited quick presets",
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        features.forEach { f ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Check, null, tint = accent, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(f, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun PlanRow(plan: PlanOption, selected: Boolean, accent: Color, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(if (selected) Modifier.border(2.dp, accent, RoundedCornerShape(20.dp)) else Modifier)
            .clickable { onSelect() }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) accent else MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Outlined.Check, null, tint = Color.Black, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(plan.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (plan.tag != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        plan.tag,
                        color = Color.Black,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(plan.per, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        }
        Text(plan.price, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
