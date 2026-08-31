package com.example.echoproof.ui.screens.witness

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.echoproof.ui.components.SensorWaveformCanvas
import com.example.echoproof.ui.components.WitnessRadarPulse
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMono
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceDim
import com.example.echoproof.ui.viewmodel.HomeViewModel

@Composable
fun WitnessModeScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit
) {
    val isWitnessActive by viewModel.isWitnessActive.collectAsState()
    val sensorState by viewModel.liveSensorState.collectAsState()

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Witness Mode Controller",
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            WitnessRadarPulse(
                isActive = isWitnessActive,
                onClick = { viewModel.toggleWitnessMode() }
            )

            Text(
                text = if (isWitnessActive) "WITNESS MODE ACTIVE" else "WITNESS MODE STANDBY",
                style = MaterialTheme.typography.headlineMedium,
                color = if (isWitnessActive) Primary else OnSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Stage: ${sensorState.monitoringStage.label}",
                style = LabelCaps,
                color = Secondary,
                fontSize = 11.sp
            )

            // Live Telemetry Readout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainer)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("LIVE PHYSICAL SENSORS", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)

                    LiveTelemetryRow(
                        name = "Vector Acceleration:",
                        value = "${"%.2f".format(sensorState.currentAcceleration)} m/s²"
                    )
                    LiveTelemetryRow(
                        name = "Angular Velocity:",
                        value = "${"%.2f".format(sensorState.currentAngularVelocity)} rad/s"
                    )
                    LiveTelemetryRow(
                        name = "Acoustic Noise Floor:",
                        value = "${"%.1f".format(sensorState.currentRmsDb)} dB"
                    )
                    LiveTelemetryRow(
                        name = "Hardware Enclave:",
                        value = if (sensorState.isHardwareBacked) "TEE ACTIVE" else "SOFTWARE"
                    )
                }
            }

            // Real-Time Waveform
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("REAL-TIME MOTION BUFFER", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceDim)
                        .padding(10.dp)
                ) {
                    SensorWaveformCanvas(
                        points = if (sensorState.recentWaveform.isNotEmpty()) sensorState.recentWaveform else listOf(0.1f, 0.12f, 0.1f),
                        lineColor = Primary,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Button(
                onClick = { viewModel.toggleWitnessMode() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isWitnessActive) SurfaceContainerHigh else Primary
                )
            ) {
                Text(
                    text = if (isWitnessActive) "DEACTIVATE WITNESS MODE" else "ACTIVATE WITNESS MODE",
                    style = LabelCaps,
                    color = if (isWitnessActive) OnSurface else OnPrimary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun LiveTelemetryRow(name: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = OnSurface)
        Text(value, style = DataMono, color = Secondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
