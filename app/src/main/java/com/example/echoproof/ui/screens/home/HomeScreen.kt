package com.example.echoproof.ui.screens.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.ui.components.EchoProofBottomBar
import com.example.echoproof.ui.components.EchoProofTopBar
import com.example.echoproof.ui.components.WitnessRadarPulse
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMono
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.Error
import com.example.echoproof.ui.theme.ErrorContainer
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Outline
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceContainerHighest
import com.example.echoproof.ui.theme.SurfaceContainerLow
import com.example.echoproof.ui.theme.SurfaceVariant
import com.example.echoproof.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigate: (String) -> Unit,
    onOpenEvidenceDetail: (String) -> Unit,
    onEmergencyTrigger: () -> Unit
) {
    val isWitnessActive by viewModel.isWitnessActive.collectAsState()
    val sensorState by viewModel.liveSensorState.collectAsState()
    val latestEvidence by viewModel.latestEvidence.collectAsState()

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "EchoProof",
                onProfileClick = { onNavigate("account") }
            )
        },
        bottomBar = {
            EchoProofBottomBar(
                currentRoute = "home",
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // App Title Header Pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = "EchoProof",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Central Witness Mode Core & Concentric Radar Pulse
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                WitnessRadarPulse(
                    isActive = isWitnessActive,
                    onClick = { viewModel.toggleWitnessMode() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isWitnessActive) "Witness Mode Active" else "Witness Mode Standby",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isWitnessActive) "Watching for significant events" else "Tap core to activate secure monitoring",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }

            // SENSOR ARRAY Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SENSOR ARRAY",
                        style = LabelCaps,
                        color = OnSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (isWitnessActive) "ALL SYSTEMS NOMINAL" else "READY",
                        style = DataMonoSmall,
                        color = if (isWitnessActive) Secondary else Outline
                    )
                }

                // 2-Row, 3-Column Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SensorStatusPill(
                            icon = Icons.Default.MotionPhotosOn,
                            label = "MOTION",
                            isActive = isWitnessActive && sensorState.motionActive,
                            modifier = Modifier.weight(1f)
                        )
                        SensorStatusPill(
                            icon = Icons.Default.Mic,
                            label = "AUDIO",
                            isActive = isWitnessActive,
                            modifier = Modifier.weight(1f)
                        )
                        SensorStatusPill(
                            icon = Icons.Default.LocationOn,
                            label = "LOCATION",
                            isActive = isWitnessActive,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SensorStatusPill(
                            icon = Icons.Default.Videocam,
                            label = "CAMERA",
                            isActive = false, // Event-triggered, standby by default
                            modifier = Modifier.weight(1f)
                        )
                        SensorStatusPill(
                            icon = Icons.Default.Lock,
                            label = "SECURITY",
                            isActive = true,
                            modifier = Modifier.weight(1f)
                        )
                        SensorStatusPill(
                            icon = Icons.Default.Sync,
                            label = "SYNC",
                            isActive = sensorState.syncConnected,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // LATEST EVIDENCE Card
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "LATEST EVIDENCE",
                    style = LabelCaps,
                    color = OnSurfaceVariant,
                    letterSpacing = 1.sp
                )

                if (latestEvidence != null) {
                    val ev = latestEvidence!!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceContainerHigh.copy(alpha = 0.8f))
                            .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .clickable { onOpenEvidenceDetail(ev.id) }
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = ev.recordSha256Hash.take(10) + "..." + ev.recordSha256Hash.takeLast(4),
                                        style = DataMonoSmall,
                                        color = Primary
                                    )
                                }
                                Text(
                                    text = "05 SEP 2026",
                                    style = DataMonoSmall,
                                    color = OnSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ErrorContainer.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${ev.eventType.title} Detected",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontSize = 16.sp,
                                        color = OnSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${ev.confidenceScore}% CONFIDENCE",
                                            style = DataMonoSmall,
                                            color = Secondary
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(Outline)
                                        )
                                        Text(
                                            text = "VERIFIED",
                                            style = LabelCaps,
                                            fontSize = 9.sp,
                                            color = OnSurfaceVariant,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(SurfaceVariant)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions: PRIVACY CENTER & EVIDENCE VAULT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainer)
                        .clickable { onNavigate("privacy") }
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "PRIVACY CENTER",
                            style = LabelCaps,
                            color = OnSurface,
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainer)
                        .clickable { onNavigate("events") }
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "EVIDENCE VAULT",
                            style = LabelCaps,
                            color = OnSurface,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorStatusPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) SurfaceContainer else SurfaceContainerLow)
            .border(
                1.dp,
                if (isActive) Secondary.copy(alpha = 0.3f) else OutlineVariant.copy(alpha = 0.2f),
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isActive) Secondary.copy(alpha = 0.15f) else SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isActive) Secondary else OnSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = LabelCaps,
                fontSize = 10.sp,
                color = if (isActive) OnSurface else OnSurfaceVariant
            )
        }
    }
}
