package com.example.echoproof.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.ui.components.EchoProofTopBar
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMono
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.viewmodel.SettingsViewModel

@Composable
fun SyncStatusScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val syncStatus by viewModel.syncStatus.collectAsState()

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Sync & Offline Queue",
                showBack = true,
                onBackClick = onBack,
                onProfileClick = {}
            )
        },
        containerColor = Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SecondaryContainer.copy(alpha = 0.15f))
                        .border(1.dp, Secondary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            text = if (syncStatus.isOnline) "CLOUD SYNCHRONIZATION ONLINE" else "OFFLINE - LOCAL STORAGE SAFE",
                            style = LabelCaps,
                            color = if (syncStatus.isOnline) Secondary else Primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Evidence capsules remain stored locally on device and are automatically synced when internet returns.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainer)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("QUEUE STATUS", style = LabelCaps, color = OnSurfaceVariant, fontSize = 10.sp)
                    SyncMetricRow(label = "PENDING UPLOADS", value = "${syncStatus.pendingCount}")
                    SyncMetricRow(label = "SYNCHRONIZED CAPSULES", value = "${syncStatus.syncedCount}")
                    SyncMetricRow(label = "LAST SYNC ATTEMPT", value = syncStatus.lastSyncTimeFormatted)
                }
            }

            Button(
                onClick = { viewModel.triggerManualSync() },
                enabled = !syncStatus.isSyncing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (syncStatus.isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = OnPrimary)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = OnPrimary)
                    }
                    Text("TRIGGER MANUAL SYNC", style = LabelCaps, color = OnPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SyncMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
        Text(text = value, style = DataMono, color = Secondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
