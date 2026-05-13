package com.ksp.tallycounter.presentation.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Upgrade
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.tallycounter.presentation.components.CountZenTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenCustomerCenter: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val prefs by vm.prefs.collectAsState()
    val entitlement by vm.entitlement.collectAsState()
    val context = LocalContext.current
    var showBackupSheet by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(vm::exportBackup) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(vm::importBackup) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            val msg = when (event) {
                is BackupEvent.ExportSuccess -> "Backup exported (${event.items} items)"
                is BackupEvent.ImportSuccess -> "Backup restored (${event.items} items)"
                is BackupEvent.Failure -> event.message
                is BackupEvent.RestoreSuccess ->
                    if (event.isPro) "Pro restored" else "No active purchases found"
                is BackupEvent.RestoreFailure -> event.message
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CountZenTopBar(title = "Settings", onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    PremiumCard(
                        isPro = prefs.isPro,
                        onClick = if (prefs.isPro) onOpenCustomerCenter else onOpenPaywall,
                    )
                    Spacer(Modifier.size(6.dp))
                }
                if (entitlement.hasLifetime && entitlement.activeSubProductId != null) {
                    item { DanglingSubBanner(onClick = onOpenCustomerCenter) }
                }
                if (prefs.isPro) {
                    item {
                        SettingRow(
                            icon = Icons.Outlined.ManageAccounts,
                            label = "Manage subscription",
                            subtitle = "Cancel, refund, or change plan",
                            onClick = onOpenCustomerCenter,
                        )
                    }
                    if (entitlement.activeSubProductId != null && !entitlement.hasLifetime) {
                        item {
                            SettingRow(
                                icon = Icons.Outlined.Upgrade,
                                label = "Upgrade plan",
                                subtitle = "Switch to yearly or go Lifetime",
                                onClick = onOpenPaywall,
                            )
                        }
                    }
                } else {
                    item {
                        SettingRow(
                            icon = Icons.Outlined.Restore,
                            label = "Restore purchases",
                            subtitle = "Recover a previous purchase",
                            onClick = vm::restorePurchases,
                        )
                    }
                }
                item { SectionTitle("Preferences") }
                item {
                    SettingRow(
                        icon = Icons.Outlined.Vibration,
                        label = "Haptic feedback",
                        subtitle = "Subtle vibration on tap",
                        trailing = {
                            Switch(
                                checked = prefs.hapticsEnabled,
                                onCheckedChange = vm::toggleHaptics,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                )
                            )
                        },
                    )
                }
                item { SectionTitle("Data") }
                item {
                    SettingRow(
                        icon = Icons.Outlined.Backup,
                        label = "Backup & restore",
                        subtitle = "Export or import all counters and entries",
                        onClick = { showBackupSheet = true },
                    )
                }
                item { SectionTitle("About") }
                item { SettingRow(Icons.Outlined.Star, "Rate CountZen") }
                item { SettingRow(Icons.Outlined.PrivacyTip, "Privacy policy") }
                item { SettingRow(Icons.Outlined.Info, "About", subtitle = "Version 1.0") }
            }
        }
    }

    if (showBackupSheet) {
        BackupSheet(
            onDismiss = { showBackupSheet = false },
            onExport = {
                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                exportLauncher.launch("countzen_backup_$stamp.json")
            },
            onImport = {
                importLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
            },
        )
    }
}

@Composable
private fun BackupSheet(
    onDismiss: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 12.dp)
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.outline)
            )
            Text(
                "Backup & restore",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            Text(
                "Export saves a JSON file you can store anywhere. Importing replaces all current data.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp),
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                BackupActionRow(
                    icon = Icons.Outlined.FileDownload,
                    label = "Export backup",
                    onClick = { onExport(); onDismiss() },
                )
                Spacer(Modifier.height(2.dp))
                BackupActionRow(
                    icon = Icons.Outlined.FileUpload,
                    label = "Import backup",
                    tint = MaterialTheme.colorScheme.error,
                    onClick = { onImport(); onDismiss() },
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun BackupActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color? = null,
) {
    val iconColor = tint ?: MaterialTheme.colorScheme.onSurfaceVariant
    val textColor = tint ?: MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconColor)
        Spacer(Modifier.width(14.dp))
        Text(label, color = textColor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 4.dp),
    )
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) {
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun DanglingSubBanner(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Subscription still active",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "You own Lifetime — cancel your subscription to stop further charges.",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun PremiumCard(isPro: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f))
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.WorkspacePremium, null, tint = MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (isPro) "CountZen Pro" else "Unlock CountZen Pro",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                if (isPro) "Manage subscription" else "Unlimited counters, widgets, backup & more",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
