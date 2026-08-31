package com.example.echoproof.ui.screens.onboarding

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.crypto.CryptoEngine
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMono
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh

@Composable
fun DeviceSetupScreen(
    onContinue: () -> Unit
) {
    val trustInfo = CryptoEngine.getDeviceTrustInfo()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Device Security & Trust",
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Initializing your device hardware cryptographic enclave.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SecuritySpecItem(
                    label = "KEY ALIAS",
                    value = trustInfo.keyAlias
                )
                SecuritySpecItem(
                    label = "CRYPTOGRAPHIC ALGORITHM",
                    value = trustInfo.algorithm
                )
                SecuritySpecItem(
                    label = "DIGITAL SIGNATURE DIGEST",
                    value = trustInfo.digest
                )
                SecuritySpecItem(
                    label = "ENCLAVE STATUS",
                    value = trustInfo.keyAttestationStatus,
                    isHighlight = true
                )
                SecuritySpecItem(
                    label = "PUBLIC KEY FINGERPRINT",
                    value = trustInfo.publicKeyFingerprint
                )
            }
        }

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Text(
                text = "PROCEED TO PERMISSIONS",
                style = LabelCaps,
                color = OnPrimary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun SecuritySpecItem(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceContainerHigh, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = LabelCaps,
            color = OnSurfaceVariant,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isHighlight) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = DataMono,
                color = if (isHighlight) Secondary else OnSurface,
                fontSize = 12.sp
            )
        }
    }
}
