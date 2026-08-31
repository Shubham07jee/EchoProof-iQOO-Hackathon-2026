package com.example.echoproof.ui.screens.detail

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.echoproof.export.EvidenceExporter
import com.example.echoproof.ui.components.EchoProofTopBar
import com.example.echoproof.ui.components.SensorWaveformCanvas
import com.example.echoproof.ui.theme.Background
import com.example.echoproof.ui.theme.DataMono
import com.example.echoproof.ui.theme.DataMonoSmall
import com.example.echoproof.ui.theme.Error
import com.example.echoproof.ui.theme.ErrorContainer
import com.example.echoproof.ui.theme.LabelCaps
import com.example.echoproof.ui.theme.OnPrimary
import com.example.echoproof.ui.theme.OnSurface
import com.example.echoproof.ui.theme.OnSurfaceVariant
import com.example.echoproof.ui.theme.Outline
import com.example.echoproof.ui.theme.OutlineVariant
import com.example.echoproof.ui.theme.Primary
import com.example.echoproof.ui.theme.Secondary
import com.example.echoproof.ui.theme.SecondaryContainer
import com.example.echoproof.ui.theme.Surface
import com.example.echoproof.ui.theme.SurfaceContainer
import com.example.echoproof.ui.theme.SurfaceContainerHigh
import com.example.echoproof.ui.theme.SurfaceContainerHighest
import com.example.echoproof.ui.theme.SurfaceContainerLow
import com.example.echoproof.ui.theme.SurfaceDim
import com.example.echoproof.ui.theme.Tertiary
import com.example.echoproof.ui.viewmodel.DetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EventDetailScreen(
    evidenceId: String,
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onVerifyClick: (String) -> Unit
) {
    val context = LocalContext.current
    val capsule by viewModel.capsule.collectAsState()

    LaunchedEffect(evidenceId) {
        viewModel.loadEvidence(evidenceId)
    }

    Scaffold(
        topBar = {
            EchoProofTopBar(
                title = "Event Detail",
                showBack = true,
                onBackClick = onBack,
                onProfileClick = {}
            )
        },
        containerColor = Background
    ) { paddingValues ->
        if (capsule == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading evidence capsule...", color = OnSurfaceVariant, style = DataMono)
            }
        } else {
            val ev = capsule!!
            val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(ev.timestamp)).uppercase()
            val timeFmt = SimpleDateFormat("HH:mm:ss 'UTC'", Locale.US).format(Date(ev.timestamp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Status Badge Header (Matching Image 11 & 12)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainerLow)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = ev.eventNumber,
                                    style = DataMono,
                                    color = OnSurfaceVariant,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "INTEGRITY VERIFIED",
                                    style = LabelCaps,
                                    color = Primary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = dateFmt,
                                style = DataMonoSmall,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = timeFmt,
                                style = DataMonoSmall,
                                color = OnSurface
                            )
                        }
                    }
                }

                // MULTI-SENSOR EVIDENCE CAPSULE Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainer.copy(alpha = 0.8f))
                        .border(1.dp, OutlineVariant.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "MULTI-SENSOR EVIDENCE CAPSULE",
                                style = MaterialTheme.typography.headlineSmall,
                                fontSize = 15.sp,
                                color = OnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // SHA-256 Hash Box with Copy Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceDim)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SHA-256: ${ev.recordSha256Hash}",
                                    style = DataMonoSmall,
                                    color = OnSurfaceVariant,
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy SHA-256 Hash",
                                    tint = Primary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("SHA256 Hash", ev.recordSha256Hash))
                                            Toast.makeText(context, "Hash copied to clipboard", Toast.LENGTH_SHORT).show()
                                        }
                                )
                            }
                        }

                        // Metrics Grid: AI Confidence & Evidence Strength
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceContainerHigh)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("AI Confidence", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                                        Icon(Icons.Default.Psychology, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                                    }
                                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(text = "${ev.confidenceScore}", style = MaterialTheme.typography.headlineMedium, color = OnSurface, fontWeight = FontWeight.Bold)
                                        Text(text = "%", style = DataMonoSmall, color = OnSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceContainerHigh)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Evidence Strength", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Secondary, modifier = Modifier.size(16.dp))
                                    }
                                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(text = "${ev.evidenceStrength}", style = MaterialTheme.typography.headlineMedium, color = OnSurface, fontWeight = FontWeight.Bold)
                                        Text(text = "/100", style = DataMonoSmall, color = OnSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
                                    }
                                }
                            }
                        }

                        // SENSOR REPLAY Section
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("SENSOR REPLAY", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceDim)
                                    .padding(12.dp)
                            ) {
                                SensorWaveformCanvas(
                                    points = if (ev.waveformPoints.isNotEmpty()) ev.waveformPoints else listOf(0.1f, 0.2f, 0.95f, 0.3f, 0.1f),
                                    lineColor = Error,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Sensor Data Tags
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SensorTag(icon = Icons.Default.TrackChanges, label = "Motion Spike", color = Error)
                                SensorTag(icon = Icons.Default.ScreenRotation, label = "Rotation Change", color = Primary)
                                SensorTag(icon = Icons.Default.Mic, label = "Audio Impulse", color = Tertiary)
                            }
                        }

                        // INCIDENT LOCATION CONTEXT SECTION
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("INCIDENT LOCATION CONTEXT", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceDim)
                                    .border(1.dp, OutlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = if (ev.latitude != null) Secondary else OnSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "GPS TELEMETRY",
                                                style = LabelCaps,
                                                color = OnSurface,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Text(
                                            text = if (ev.latitude != null) "SATELLITE FIXED" else "UNAVAILABLE",
                                            style = DataMonoSmall,
                                            color = if (ev.latitude != null) Secondary else Outline,
                                            fontSize = 9.sp
                                        )
                                    }

                                    if (ev.latitude != null && ev.longitude != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Latitude:", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                                            Text("%.5f".format(ev.latitude), style = DataMono, color = OnSurface, fontSize = 12.sp)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Longitude:", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                                            Text("%.5f".format(ev.longitude), style = DataMono, color = OnSurface, fontSize = 12.sp)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Accuracy:", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                                            Text(
                                                ev.locationAccuracyMeters?.let { "±${it.toInt()} m" } ?: "±5 m",
                                                style = DataMono,
                                                color = OnSurface,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Captured:", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)
                                            Text(timeFmt, style = DataMono, color = OnSurfaceVariant, fontSize = 12.sp)
                                        }
                                    } else {
                                        Text(
                                            text = "Location Unavailable (No GPS signal fixed at incident time)",
                                            style = DataMonoSmall,
                                            color = OnSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        // ATTACHED MULTIMEDIA EVIDENCE SECTION
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ATTACHED MULTIMEDIA EVIDENCE", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)

                            val hasMedia = !ev.visualEvidenceUri.isNullOrBlank() || !ev.videoEvidenceUri.isNullOrBlank() || !ev.audioEvidenceUri.isNullOrBlank()

                            if (!hasMedia) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceDim)
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No media files attached • Privacy Mode Active",
                                        style = DataMonoSmall,
                                        color = OnSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                // 1. Video Player if present
                                if (!ev.videoEvidenceUri.isNullOrBlank()) {
                                    VideoEvidencePlayerCard(videoUri = ev.videoEvidenceUri, videoHash = ev.videoEvidenceHash)
                                }

                                // 2. Audio Player if present
                                if (!ev.audioEvidenceUri.isNullOrBlank()) {
                                    AudioEvidencePlayerCard(audioUri = ev.audioEvidenceUri, audioHash = ev.audioEvidenceHash)
                                }

                                // 3. Photo Evidence Tag
                                if (!ev.visualEvidenceUri.isNullOrBlank()) {
                                    PhotoEvidenceCard(photoUri = ev.visualEvidenceUri)
                                }
                            }
                        }
                    }
                }

                // REALITY TIMELINE Section
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("REALITY TIMELINE", style = LabelCaps, color = OnSurfaceVariant, fontSize = 11.sp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ev.timelineEvents.forEach { timeline ->
                            RealityTimelineItem(event = timeline)
                        }
                    }
                }

                // Export Button
                Button(
                    onClick = { EvidenceExporter.shareEvidencePackage(context, ev) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(top = 8.dp, bottom = 16.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = null,
                            tint = OnPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "EXPORT VERIFIED EVIDENCE PACKAGE",
                            style = LabelCaps,
                            color = OnPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(SurfaceContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(text = label, style = DataMonoSmall, color = OnSurface, fontSize = 10.sp)
    }
}

@Composable
fun RealityTimelineItem(event: com.example.echoproof.data.model.TimelineEvent) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(if (event.isCritical) 14.dp else 10.dp)
                .clip(CircleShape)
                .background(if (event.isCritical) Error else Primary),
            contentAlignment = Alignment.Center
        ) {
            if (event.isCritical) {
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Background))
            }
        }

        if (event.isCritical) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ErrorContainer.copy(alpha = 0.25f))
                    .padding(10.dp)
            ) {
                Column {
                    Text(text = event.description, style = MaterialTheme.typography.bodyLarge, color = Error, fontWeight = FontWeight.Bold)
                    Text(text = "${event.timeFormatted} ${event.confidenceNote?.let { "($it)" } ?: ""}", style = DataMonoSmall, color = Error)
                }
            }
        } else {
            Column {
                Text(text = event.description, style = MaterialTheme.typography.bodyLarge, color = OnSurface)
                Text(text = event.timeFormatted, style = DataMonoSmall, color = OnSurfaceVariant)
            }
        }
    }
}

@Composable
fun VideoEvidencePlayerCard(videoUri: String, videoHash: String?) {
    val context = LocalContext.current
    var exoPlayer by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<androidx.media3.exoplayer.ExoPlayer?>(null) }

    androidx.compose.runtime.DisposableEffect(videoUri) {
        val player = androidx.media3.exoplayer.ExoPlayer.Builder(context).build().apply {
            val mediaItem = androidx.media3.common.MediaItem.fromUri(android.net.Uri.parse(videoUri))
            setMediaItem(mediaItem)
            prepare()
        }
        exoPlayer = player
        onDispose {
            player.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceDim)
            .border(1.dp, OutlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        imageVector = Icons.Default.ScreenRotation,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "VIDEO EVIDENCE STREAM (.MP4)",
                        style = LabelCaps,
                        color = OnSurface,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "HARDWARE CAPTURED",
                    style = DataMonoSmall,
                    color = Primary,
                    fontSize = 9.sp
                )
            }

            // ExoPlayer Video Surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Background),
                contentAlignment = Alignment.Center
            ) {
                exoPlayer?.let { player ->
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { ctx ->
                            androidx.media3.ui.PlayerView(ctx).apply {
                                this.player = player
                                useController = true
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (!videoHash.isNullOrBlank()) {
                Text(
                    text = "Video SHA-256: $videoHash",
                    style = DataMonoSmall,
                    color = OnSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun AudioEvidencePlayerCard(audioUri: String, audioHash: String?) {
    var isPlaying by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var isCompleted by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var mediaPlayer by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<android.media.MediaPlayer?>(null) }
    val file = java.io.File(audioUri)
    val fileExists = file.exists()

    androidx.compose.runtime.DisposableEffect(audioUri) {
        val player = android.media.MediaPlayer()
        if (fileExists) {
            try {
                player.setDataSource(audioUri)
                player.prepare()
                player.setOnCompletionListener {
                    isPlaying = false
                    isCompleted = true
                }
            } catch (ignored: Exception) {}
        }
        mediaPlayer = player
        onDispose {
            try {
                player.stop()
                player.release()
            } catch (ignored: Exception) {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceDim)
            .border(1.dp, OutlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = Tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "INCIDENT AUDIO EVIDENCE (.M4A)",
                        style = LabelCaps,
                        color = OnSurface,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "USER-AUTHORIZED",
                    style = DataMonoSmall,
                    color = Tertiary,
                    fontSize = 9.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceContainerHigh)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) Tertiary else SurfaceDim)
                        .clickable(enabled = fileExists) {
                            mediaPlayer?.let { player ->
                                if (isPlaying) {
                                    player.pause()
                                    isPlaying = false
                                } else {
                                    if (isCompleted) {
                                        player.seekTo(0)
                                        isCompleted = false
                                    }
                                    player.start()
                                    isPlaying = true
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPlaying) "❚❚" else "▶",
                        color = if (isPlaying) Background else Tertiary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (isPlaying) "Playing recorded evidence audio..." else if (fileExists) "Tap to review audio evidence (${file.name})" else "Audio clip file not found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            if (!audioHash.isNullOrBlank()) {
                Text(
                    text = "Audio SHA-256: $audioHash",
                    style = DataMonoSmall,
                    color = OnSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun PhotoEvidenceCard(photoUri: String) {
    val file = java.io.File(photoUri)
    val bitmap = androidx.compose.runtime.remember(photoUri) {
        if (file.exists()) {
            android.graphics.BitmapFactory.decodeFile(photoUri)
        } else null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceDim)
            .border(1.dp, OutlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        imageVector = Icons.Default.TrackChanges,
                        contentDescription = null,
                        tint = Secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PHOTO SNAPSHOT (.JPG)",
                        style = LabelCaps,
                        color = OnSurface,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "SECURED",
                    style = DataMonoSmall,
                    color = Secondary,
                    fontSize = 9.sp
                )
            }

            if (bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Evidence Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Text(
                    text = "Path: ${file.name}",
                    style = DataMonoSmall,
                    color = OnSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }
    }
}
