package com.example.echoproof.ui.screens.privacy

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShieldMoon
import androidx.compose.material.icons.filled.Transcribe
import androidx.compose.material.icons.filled.VideocamOff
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
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Outline
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceContainerLow
import com.example.echoproof.ui.viewmodel.PrivacyViewModel

@Composable
fun PrivacyCenterScreen(
    viewModel: PrivacyViewModel,
    onNavigate: (String) -> Unit,
    onEmergencyTrigger: () -> Unit
) {
    val privacyState by viewModel.privacyState.collectAsState()

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "EchoProof",
                onProfileClick = { onNavigate("account") }
            )
        },
        bottomBar = {
            EchoProofBottomBar(
                currentRoute = "privacy",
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
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Header Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShieldMoon,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Text(
                    text = "PRIVACY PROTECTED",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your phone remembers events, not conversations.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceVariant,
                    lineHeight = 22.sp
                )
            }

            // LIVE SENSOR STATUS Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SecondaryContainer)
                    )
                    Text(
                        text = "LIVE SENSOR STATUS",
                        style = LabelCaps,
                        color = OnSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrivacyStatusRow(
                        icon = Icons.Default.MicOff,
                        label = "Raw Audio Stored",
                        statusText = "NO",
                        isGood = true
                    )
                    PrivacyStatusRow(
                        icon = Icons.Default.VideocamOff,
                        label = "Continuous Video",
                        statusText = "OFF",
                        isGood = true
                    )
                    PrivacyStatusRow(
                        icon = Icons.Default.Transcribe,
                        label = "Speech Transcription",
                        statusText = "OFF",
                        isGood = true
                    )
                    PrivacyStatusRow(
                        icon = Icons.Default.Memory,
                        label = "On-Device Processing",
                        statusText = "ACTIVE",
                        isGood = true,
                        isHighlighted = true
                    )
                    PrivacyStatusRow(
                        icon = Icons.Default.LocationOff,
                        label = "Location Sharing",
                        statusText = if (privacyState.locationSharingActive) "LIVE" else "OFF",
                        isGood = !privacyState.locationSharingActive
                    )
                }
            }

            // ON-DEVICE DATA FLOW Section (5-Stage Visual Pipeline)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Primary)
                    )
                    Text(
                        text = "ON-DEVICE DATA FLOW",
                        style = LabelCaps,
                        color = OnSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainer)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        DataFlowStageItem(stage = "STAGE 1", title = "Sensor Input", isLast = false)
                        DataFlowStageItem(stage = "STAGE 2", title = "Local Feature Extraction", isLast = false)
                        DataFlowStageItem(stage = "STAGE 3", title = "Event Analysis", isLast = false)
                        DataFlowStageItem(stage = "STAGE 4", title = "Data Minimization", isLast = false)
                        DataFlowStageItem(stage = "FINAL", title = "Secure Evidence Retained", isLast = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyStatusRow(
    icon: ImageVector,
    label: String,
    statusText: String,
    isGood: Boolean,
    isHighlighted: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isHighlighted) SecondaryContainer.copy(alpha = 0.15f) else SurfaceContainer)
            .border(
                1.dp,
                if (isHighlighted) Secondary.copy(alpha = 0.4f) else OutlineVariant.copy(alpha = 0.2f),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isHighlighted) Secondary else OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isHighlighted) Secondary else OnSurface,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isHighlighted) SecondaryContainer.copy(alpha = 0.3f) else SurfaceContainerHigh)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = statusText,
                    style = DataMono,
                    color = if (isGood) Secondary else OnSurfaceVariant,
                    fontSize = 11.sp
                )
                if (isGood) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Secondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DataFlowStageItem(
    stage: String,
    title: String,
    isLast: Boolean
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(if (isLast) 28.dp else 22.dp)
                    .clip(CircleShape)
                    .background(if (isLast) Primary else SurfaceContainerHigh)
                    .border(
                        2.dp,
                        if (isLast) Primary.copy(alpha = 0.4f) else OutlineVariant.copy(alpha = 0.3f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLast) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(OutlineVariant)
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(24.dp)
                        .background(OutlineVariant.copy(alpha = 0.4f))
                )
            }
        }

        Column {
            Text(
                text = stage,
                style = LabelCaps,
                color = if (isLast) Primary else OnSurfaceVariant,
                fontSize = 10.sp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isLast) Primary else OnSurface,
                fontWeight = if (isLast) FontWeight.Bold else FontWeight.SemiBold
            )
        }
    }
}
