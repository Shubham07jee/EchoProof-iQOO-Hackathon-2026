package com.example.echoproof.ui.screens.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.ui.components.EchoProofBottomBar
import com.example.echoproof.ui.components.EchoProofTopBar
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMono
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.Error
import com.example.echoproof.ui.theme.ErrorContainer
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnErrorContainer
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceContainerLow
import com.example.echoproof.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigate: (String) -> Unit,
    onSimulateIncident: () -> Unit,
    onEmergencyTrigger: () -> Unit
) {
    val sensitivity by viewModel.sensitivity.collectAsState()
    val cloudSync by viewModel.cloudSyncEnabled.collectAsState()
    val saveAudioEvidence by viewModel.saveAudioEvidenceEnabled.collectAsState()
    val biometric by viewModel.biometricEnabled.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Settings",
                onProfileClick = { onNavigate("account") }
            )
        },
        bottomBar = {
            EchoProofBottomBar(
                currentRoute = "settings",
                onNavigate = onNavigate,
                onEmergencyClick = onEmergencyTrigger
            )
        },
        containerColor = Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "System Configuration",
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface,
                fontWeight = FontWeight.Bold
            )

            // Incident Detection Sensitivity
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("DETECTION SENSITIVITY", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("LOW", "BALANCED", "HIGH").forEach { level ->
                        val isSelected = sensitivity == level
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Primary else SurfaceContainer)
                                .clickable { viewModel.updateSensitivity(level) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level,
                                style = LabelCaps,
                                color = if (isSelected) Background else OnSurface,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Toggles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainer)
            ) {
                SettingsSwitchRow(
                    icon = Icons.Default.CloudSync,
                    title = "Cloud Encrypted Sync",
                    subtitle = "Queues verified capsules for encrypted backup",
                    checked = cloudSync,
                    onCheckedChange = { viewModel.toggleCloudSync(it) }
                )
                SettingsSwitchRow(
                    icon = Icons.Default.Mic,
                    title = "Save Incident Audio Evidence",
                    subtitle = "Save 5s audio clip on verified incidents (Default: OFF)",
                    checked = saveAudioEvidence,
                    onCheckedChange = { viewModel.toggleSaveAudioEvidence(it) }
                )
                SettingsSwitchRow(
                    icon = Icons.Default.Fingerprint,
                    title = "Biometric Vault Lock",
                    subtitle = "Require fingerprint / face to open evidence",
                    checked = biometric,
                    onCheckedChange = { viewModel.toggleBiometric(it) }
                )
            }

            // Navigation Links to Sub-settings
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainer)
            ) {
                SettingsNavRow(
                    icon = Icons.Default.Security,
                    title = "Device Trust & Keystore",
                    value = "TEE Hardware Active",
                    onClick = { onNavigate("device_trust") }
                )
                SettingsNavRow(
                    icon = Icons.Default.ContactPhone,
                    title = "Emergency Contacts",
                    value = "1 Configured",
                    onClick = { onNavigate("emergency_contacts_setup") }
                )
                SettingsNavRow(
                    icon = Icons.Default.Sync,
                    title = "Sync Status & Offline Queue",
                    value = if (syncStatus.pendingCount > 0) "${syncStatus.pendingCount} Pending" else "All Synced",
                    onClick = { onNavigate("sync_status") }
                )
                SettingsNavRow(
                    icon = Icons.Default.Storage,
                    title = "Account & Data Management",
                    value = "Manage",
                    onClick = { onNavigate("account") }
                )
            }

            // Developer Testing & Incident Simulation
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("DEVELOPER / TEST PIPELINE", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                Button(
                    onClick = onSimulateIncident,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Primary)
                        Text("SIMULATE IMPACT INCIDENT", style = LabelCaps, color = Primary, fontSize = 12.sp)
                    }
                }
            }

            // Clear Cache Button
            Button(
                onClick = { viewModel.clearLocalEvidence() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh)
            ) {
                Text("CLEAR LOCAL EVIDENCE CACHE", style = LabelCaps, color = Error, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = OnSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnPrimary,
                checkedTrackColor = Primary,
                uncheckedThumbColor = OnSurfaceVariant,
                uncheckedTrackColor = SurfaceContainerHigh
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = OnSurface, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
        Text(text = value, style = DataMonoSmall, color = Secondary, fontSize = 11.sp)
    }
}
