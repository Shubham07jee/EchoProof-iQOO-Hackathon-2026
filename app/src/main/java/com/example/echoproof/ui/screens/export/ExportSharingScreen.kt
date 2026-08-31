package com.example.echoproof.ui.screens.export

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
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.export.EvidenceExporter
import com.example.echoproof.ui.components.EchoProofTopBar
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Outline
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.viewmodel.DetailViewModel

@Composable
fun ExportSharingScreen(
    evidenceId: String,
    viewModel: DetailViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val capsule by viewModel.capsule.collectAsState()

    var includeSensorTelemetry by remember { mutableStateOf(true) }
    var includeRealityTimeline by remember { mutableStateOf(true) }
    var includeCryptoSignature by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Secure Evidence Export",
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
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Generate Verified Package",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Exports an immutable, cryptographically sealed record package containing SHA-256 hashes and hardware signatures.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )

                if (capsule != null) {
                    val ev = capsule!!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerHigh)
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TARGET EVIDENCE RECORD", style = LabelCaps, color = Primary, fontSize = 10.sp)
                            Text(ev.eventNumber, style = MaterialTheme.typography.headlineSmall, color = OnSurface, fontWeight = FontWeight.Bold)
                            Text("SHA-256: ${ev.recordSha256Hash.take(16)}...", style = DataMonoSmall, color = OnSurfaceVariant)
                        }
                    }
                }

                // Export Options
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("PACKAGE INCLUSIONS", style = LabelCaps, color = OnSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(start = 6.dp))

                    ExportOptionRow(
                        title = "Multi-Sensor Telemetry & Jerk Metrics",
                        checked = includeSensorTelemetry,
                        onCheckedChange = { includeSensorTelemetry = it }
                    )
                    ExportOptionRow(
                        title = "Reality Timeline Sequence",
                        checked = includeRealityTimeline,
                        onCheckedChange = { includeRealityTimeline = it }
                    )
                    ExportOptionRow(
                        title = "Hardware Keystore ECDSA Signature",
                        checked = includeCryptoSignature,
                        onCheckedChange = { includeCryptoSignature = it }
                    )
                }

                // Legal Disclaimer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceContainerHigh.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "LEGAL NOTICE: This export constitutes a technical \"Verified Evidence Package\". It provides cryptographic integrity verification of physical on-device sensor data.",
                        style = DataMonoSmall,
                        color = OnSurfaceVariant,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            Button(
                onClick = {
                    capsule?.let { EvidenceExporter.shareEvidencePackage(context, it) }
                },
                enabled = capsule != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(18.dp))
                    Text("SHARE VERIFIED EVIDENCE PACKAGE", style = LabelCaps, color = OnPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ExportOptionRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = Secondary, uncheckedColor = Outline)
        )
        Text(text = title, style = MaterialTheme.typography.bodyMedium, color = OnSurface, fontSize = 13.sp)
    }
}
