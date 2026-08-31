package com.example.echoproof.ui.screens.location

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.echoproof.ui.theme.Error
import com.example.echoproof.ui.theme.ErrorContainer
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnErrorContainer
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.viewmodel.EmergencyViewModel

@Composable
fun LiveLocationScreen(
    viewModel: EmergencyViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.liveLocationSession.collectAsState()

    val minutes = session.durationSeconds / 60
    val seconds = session.durationSeconds % 60
    val formattedDuration = "%02d:%02d".format(minutes, seconds)

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Live Location",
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
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(if (session.isSharing) SecondaryContainer.copy(alpha = 0.2f) else SurfaceContainer)
                        .border(
                            2.dp,
                            if (session.isSharing) Secondary else OnSurfaceVariant,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = if (session.isSharing) Secondary else OnSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = if (session.isSharing) "LIVE LOCATION SHARING" else "LOCATION SHARING INACTIVE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (session.isSharing) Secondary else OnSurface,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainer)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        LocationDetailRow(label = "Shared with:", value = session.sharedWithContact)
                        LocationDetailRow(label = "Duration:", value = formattedDuration)
                        LocationDetailRow(
                            label = "Accuracy:",
                            value = session.accuracyMeters?.let { "±${it.toInt()} m" } ?: "Locating..."
                        )
                        LocationDetailRow(
                            label = "Coordinates:",
                            value = if (session.latitude != null && session.longitude != null) {
                                "${"%.5f".format(session.latitude)}, ${"%.5f".format(session.longitude)}"
                            } else {
                                "Acquiring GPS fix..."
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.toggleLocationSharing()
                    if (!session.isSharing) onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (session.isSharing) ErrorContainer else Primary
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (session.isSharing) Icons.Default.StopCircle else Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (session.isSharing) OnErrorContainer else Background,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (session.isSharing) "STOP SHARING" else "START SHARING LOCATION",
                        style = LabelCaps,
                        color = if (session.isSharing) OnErrorContainer else Background,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = LabelCaps, color = OnSurfaceVariant, fontSize = 12.sp)
        Text(text = value, style = DataMono, color = OnSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
