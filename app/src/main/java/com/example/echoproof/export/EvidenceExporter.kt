package com.example.echoproof.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.echoproof.data.model.EvidenceCapsule
import com.google.gson.GsonBuilder
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object EvidenceExporter {

    fun generateVerifiedEvidenceJson(capsule: EvidenceCapsule): String {
        val gson = GsonBuilder().setPrettyPrinting().create()
        return gson.toJson(capsule)
    }

    fun generateTextReport(capsule: EvidenceCapsule): String {
        val timeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.US).format(Date(capsule.timestamp))
        return """
================================================================================
                        ECHOPROOF WITNESS EVIDENCE PACKAGE
================================================================================
RECORD IDENTIFIER: ${capsule.eventNumber}
RECORD ID (UUID):  ${capsule.id}
TIMESTAMP:         $timeFmt
EVENT TYPE:        ${capsule.eventType.name}
AI CONFIDENCE:     ${capsule.confidenceScore}%
EVIDENCE STRENGTH: ${capsule.evidenceStrength}/100

--------------------------------------------------------------------------------
                         CRYPTOGRAPHIC INTEGRITY PROOF
--------------------------------------------------------------------------------
SHA-256 HASH:
${capsule.recordSha256Hash}

PREVIOUS EVENT HASH (BLOCKCHAIN CHAIN LINK):
${capsule.previousEventHash}

DIGITAL SIGNATURE (ECDSA P-256):
${capsule.digitalSignatureBase64}

SECURITY ENCLAVE:  ${if (capsule.isHardwareBacked) "Hardware-Backed TEE / StrongBox Active" else "Software Keystore"}
VERIFICATION:      ${capsule.verificationStatus.name}

--------------------------------------------------------------------------------
                           MULTI-SENSOR TELEMETRY
--------------------------------------------------------------------------------
Peak Vector Acceleration: ${capsule.motionMagnitudeMax} m/s^2
Peak Angular Velocity:    ${capsule.gyroPeakRads} rad/s
Peak Audio Decibels:      ${capsule.audioPeakDb} dB
Acoustic Impulse Shock:   ${if (capsule.audioImpulseDetected) "YES (Detected)" else "NO"}
GPS Latitude:             ${capsule.latitude ?: "N/A"}
GPS Longitude:            ${capsule.longitude ?: "N/A"}
Location Accuracy:        ${capsule.locationAccuracyMeters?.let { "±$it m" } ?: "N/A"}
Visual Photo Attachment:  ${capsule.visualEvidenceUri ?: "None (Camera restricted / unavailable)"}
Video Evidence Clip:      ${capsule.videoEvidenceUri?.let { "${capsule.videoDurationSeconds ?: 5}s clip • SHA-256: ${capsule.videoEvidenceHash}" } ?: "None"}
Audio Evidence Clip:      ${capsule.audioEvidenceUri?.let { "${capsule.audioDurationSeconds ?: 5}s authorized clip • SHA-256: ${capsule.audioEvidenceHash}" } ?: "None (Privacy Mode: Audio storage disabled)"}

--------------------------------------------------------------------------------
                              REALITY TIMELINE
--------------------------------------------------------------------------------
${capsule.timelineEvents.joinToString("\n") { "[${it.timeFormatted}] ${it.description} ${it.confidenceNote?.let { c -> "($c)" } ?: ""}" }}

================================================================================
LEGAL DISCLAIMER:
This document is a machine-generated "Verified Evidence Package" created using
cryptographic hardware signing and on-device sensor feature correlation.
Privacy-first architecture: No raw conversations or continuous surveillance.
================================================================================
        """.trimIndent()
    }

    fun shareEvidencePackage(context: Context, capsule: EvidenceCapsule) {
        try {
            val reportText = generateTextReport(capsule)
            val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
            val reportFile = File(exportDir, "EchoProof_${capsule.eventNumber}_EvidencePackage.txt")
            reportFile.writeText(reportText)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                reportFile
            )

            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "EchoProof Verified Evidence Package - ${capsule.eventNumber}")
                putExtra(Intent.EXTRA_TEXT, "Attached is the cryptographic Verified Evidence Package for Incident ${capsule.eventNumber}.")
                type = "text/plain"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(sendIntent, "Export Verified Evidence Package").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            // Fallback to plain text share
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_SUBJECT, "EchoProof Evidence - ${capsule.eventNumber}")
                putExtra(Intent.EXTRA_TEXT, generateTextReport(capsule))
                type = "text/plain"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share Evidence"))
        }
    }
}
