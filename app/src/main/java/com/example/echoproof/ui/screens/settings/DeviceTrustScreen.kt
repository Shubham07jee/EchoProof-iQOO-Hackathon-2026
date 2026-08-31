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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.crypto.CryptoEngine
import com.example.echoproof.data.model.DeviceTrustInfo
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
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceContainerLow

@Composable
fun DeviceTrustScreen(
    onBack: () -> Unit
) {
    // Load real device trust info from Android Keystore
    val trustInfo: DeviceTrustInfo = remember { CryptoEngine.getDeviceTrustInfo() }

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Device Trust",
                showBack = true,
                onBackClick = onBack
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Device Trust",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cryptographic key security and hardware attestation status.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }

            // Hardware-Backed Status Banner
            val isHardware = trustInfo.isInsideSecureHardware
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isHardware) SecondaryContainer.copy(alpha = 0.15f) else ErrorContainer.copy(alpha = 0.15f))
                    .border(
                        1.dp,
                        if (isHardware) Secondary.copy(alpha = 0.4f) else Error.copy(alpha = 0.4f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isHardware) SecondaryContainer.copy(alpha = 0.3f) else ErrorContainer.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isHardware) Icons.Default.Shield else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isHardware) Secondary else Error,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isHardware) "HARDWARE-BACKED TEE" else "SOFTWARE KEYSTORE",
                                style = LabelCaps,
                                color = if (isHardware) Secondary else Error,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = trustInfo.keyAttestationStatus,
                                style = DataMonoSmall,
                                color = OnSurface,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Text(
                        text = if (isHardware)
                            "Private signing key is protected inside hardware security module. It cannot be extracted by software even with root access."
                        else
                            "Running in software keystore mode (emulator or device without TEE). Evidence signatures are valid but not hardware-attested.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }

            // Key Details Card
            TrustSection(title = "SIGNING KEY DETAILS") {
                TrustDetailRow(
                    icon = Icons.Default.Key,
                    label = "Key Alias",
                    value = trustInfo.keyAlias,
                    monospace = true
                )
                TrustDetailRow(
                    icon = Icons.Default.Security,
                    label = "Algorithm",
                    value = trustInfo.algorithm,
                    monospace = true
                )
                TrustDetailRow(
                    icon = Icons.Default.Fingerprint,
                    label = "Digest",
                    value = trustInfo.digest,
                    monospace = true
                )
                TrustDetailRow(
                    icon = Icons.Default.Memory,
                    label = "Hardware-Backed",
                    value = if (isHardware) "YES" else "NO",
                    valueColor = if (isHardware) Secondary else Error,
                    monospace = true
                )
            }

            // Public Key Fingerprint Card
            TrustSection(title = "PUBLIC KEY FINGERPRINT") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceContainerLow)
                        .padding(14.dp)
                ) {
                    Text(
                        text = trustInfo.publicKeyFingerprint,
                        style = DataMono,
                        color = Primary,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = "SHA-256 fingerprint of the device's ECDSA public key. Verifiers can use this to confirm evidence was signed by this specific device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }

            // Evidence Protection Pipeline
            TrustSection(title = "EVIDENCE PROTECTION PIPELINE") {
                listOf(
                    Triple(Icons.Default.Lock, "On-Device Processing", "All sensor analysis runs on-device"),
                    Triple(Icons.Default.Fingerprint, "SHA-256 Hash", "Canonical payload deterministically hashed"),
                    Triple(Icons.Default.Key, "ECDSA P-256 Signature", "Signed with hardware-protected private key"),
                    Triple(Icons.Default.Verified, "Chain Link", "Previous event hash embedded for tamper detection"),
                    Triple(Icons.Default.CheckCircle, "Verification", "Any verifier can recompute hash and validate signature")
                ).forEachIndexed { index, (icon, step, detail) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                    if (index < 4) {
                        Box(
                            modifier = Modifier
                                .padding(start = 17.dp)
                                .width(2.dp)
                                .height(10.dp)
                                .background(OutlineVariant)
                        )
                    }
                }
            }

            // Security Disclaimer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainerHigh)
                    .padding(14.dp)
            ) {
                Text(
                    text = "Private signing keys are generated inside the Android Keystore and never leave the secure enclave. " +
                            "EchoProof cannot access the raw private key material. " +
                            "Evidence signatures are produced by the Android hardware security module directly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TrustSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceContainer)
            .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = LabelCaps,
            color = OnSurfaceVariant,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )
        content()
    }
}

@Composable
private fun TrustDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = OnSurface,
    monospace: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }
        Text(
            text = value,
            style = if (monospace) DataMonoSmall else MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontSize = 12.sp
        )
    }
}
