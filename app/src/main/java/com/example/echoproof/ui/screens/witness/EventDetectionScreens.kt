package com.example.echoproof.ui.screens.witness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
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
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.viewmodel.HomeViewModel

@Composable
fun EventDetectionScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onOpenAnalysis: () -> Unit
) {
    val sensorState by viewModel.liveSensorState.collectAsState()

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Event Detection Engine",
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainer)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("REAL-TIME CORRELATION STATUS", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Acceleration:", style = MaterialTheme.typography.bodyMedium, color = OnSurface)
                        Text("${"%.2f".format(sensorState.currentAcceleration)} m/s²", style = DataMono, color = Primary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Threshold Limit:", style = MaterialTheme.typography.bodyMedium, color = OnSurface)
                        Text("22.00 m/s²", style = DataMono, color = Error)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Acoustic Shock Sensor:", style = MaterialTheme.typography.bodyMedium, color = OnSurface)
                        Text("ARMED", style = DataMono, color = Secondary)
                    }
                }
            }

            Button(
                onClick = onOpenAnalysis,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("VIEW MULTI-SENSOR ANALYSIS MATRIX", style = LabelCaps, color = Background, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun EventAnalysisScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Event Correlation Matrix",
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Sensor Correlation Pipeline",
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Combines 3-axis accelerometer vectors, gyroscope rotational angular velocity, and acoustic impulse waveforms to compute multi-sensor confidence scores.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainer)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FEATURE WEIGHTS", style = LabelCaps, color = OnSurfaceVariant, fontSize = 10.sp)
                    Text("• Acceleration Jerk (da/dt): 45%", style = DataMono, color = OnSurface)
                    Text("• Rotational Angular Velocity (ω): 25%", style = DataMono, color = OnSurface)
                    Text("• Acoustic Decibel Spike (>82dB): 20%", style = DataMono, color = OnSurface)
                    Text("• GPS Velocity Delta Context: 10%", style = DataMono, color = OnSurface)
                }
            }
        }
    }
}
