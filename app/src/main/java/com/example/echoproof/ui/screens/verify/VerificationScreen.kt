package com.example.echoproof.ui.screens.verify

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.Error
import com.example.echoproof.ui.theme.ErrorContainer
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceDim
import com.example.echoproof.ui.viewmodel.DetailViewModel

@Composable
fun VerificationScreen(
    evidenceId: String,
    viewModel: DetailViewModel,
    onBack: () -> Unit
) {
    val capsule by viewModel.capsule.collectAsState()
    val verificationResult by viewModel.verificationResult.collectAsState()
    val isVerifying by viewModel.isVerifying.collectAsState()

    LaunchedEffect(evidenceId) {
        viewModel.loadEvidence(evidenceId)
        viewModel.verifyCurrentCapsule()
    }

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Cryptographic Verification",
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Result Banner
            if (isVerifying) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerHigh)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = Primary, modifier = Modifier.size(36.dp))
                        Text(
                            text = "Recalculating SHA-256 & Verifying ECDSA Signature...",
                            style = DataMono,
                            color = OnSurface,
                            fontSize = 12.sp
                        )
                    }
                }
            } else if (verificationResult != null) {
                val res = verificationResult!!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (res.isValid) SecondaryContainer.copy(alpha = 0.2f) else ErrorContainer.copy(alpha = 0.2f))
                        .border(
                            1.dp,
                            if (res.isValid) Secondary.copy(alpha = 0.5f) else Error.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (res.isValid) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (res.isValid) Secondary else Error,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (res.isValid) "VERIFIED" else "TAMPER DETECTED",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (res.isValid) Secondary else Error,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (res.isValid) "Evidence integrity and hardware signature confirmed." else "Cryptographic hash or signature mismatch detected.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                // Verification Pipeline Breakdown
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "VERIFICATION AUDIT PIPELINE", style = LabelCaps, color = OnSurfaceVariant, letterSpacing = 1.sp)

                    VerificationAuditRow(
                        step = "1. Record Schema Structure",
                        isPassed = res.recordSchemaValid,
                        detail = "Valid JSON canonical representation"
                    )
                    VerificationAuditRow(
                        step = "2. Canonical SHA-256 Hash",
                        isPassed = res.hashMatches,
                        detail = "Matches stored hash (${res.calculatedHash.take(8)}...)"
                    )
                    VerificationAuditRow(
                        step = "3. ECDSA Digital Signature",
                        isPassed = res.signatureValid,
                        detail = "Hardware Keystore P-256 key verified"
                    )
                    VerificationAuditRow(
                        step = "4. Evidence Chain Continuity",
                        isPassed = res.chainLinkValid,
                        detail = "Linked to preceding verified blockchain hash"
                    )
                }

                // Stored vs Calculated Hash Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("CALCULATED SHA-256 DIGEST", style = LabelCaps, color = Primary, fontSize = 10.sp)
                        Text(res.calculatedHash, style = DataMonoSmall, color = OnSurface, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("STORED RECORD DIGEST", style = LabelCaps, color = OnSurfaceVariant, fontSize = 10.sp)
                        Text(res.storedHash, style = DataMonoSmall, color = OnSurfaceVariant, fontSize = 10.sp)
                    }
                }
            }

            Button(
                onClick = { viewModel.verifyCurrentCapsule() },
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
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(18.dp))
                    Text("RE-RUN VERIFICATION ENGINE", style = LabelCaps, color = OnPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun VerificationAuditRow(
    step: String,
    isPassed: Boolean,
    detail: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = step, style = MaterialTheme.typography.bodyLarge, color = OnSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(text = detail, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant, fontSize = 11.sp)
        }
        Icon(
            imageVector = if (isPassed) Icons.Default.CheckCircle else Icons.Default.Error,
            contentDescription = null,
            tint = if (isPassed) Secondary else Error,
            modifier = Modifier.size(20.dp)
        )
    }
}
