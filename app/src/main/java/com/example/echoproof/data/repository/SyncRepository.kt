package com.example.echoproof.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.echoproof.data.local.dao.EvidenceDao
import com.example.echoproof.data.model.SyncState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SyncStatus(
    val isOnline: Boolean = true,
    val isSyncing: Boolean = false,
    val pendingCount: Int = 0,
    val syncedCount: Int = 0,
    val lastSyncTimeFormatted: String = "Never"
)

class SyncRepository(
    private val context: Context,
    private val evidenceDao: EvidenceDao
) {
    private val _syncStatus = MutableStateFlow(SyncStatus())
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            evidenceDao.getPendingSyncCountFlow().collect { pending ->
                val all = evidenceDao.getAllEvidence()
                val synced = all.count { it.syncStatus == SyncState.SYNCED.name }
                _syncStatus.value = _syncStatus.value.copy(
                    pendingCount = pending,
                    syncedCount = synced,
                    isOnline = isNetworkConnected()
                )
            }
        }
    }

    fun isNetworkConnected(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = connectivityManager?.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun triggerManualSync(): Boolean {
        if (!isNetworkConnected()) {
            _syncStatus.value = _syncStatus.value.copy(isOnline = false, isSyncing = false)
            return false
        }

        val currentUser = auth.currentUser
        val uid = currentUser?.uid ?: "anonymous_device_user"

        _syncStatus.value = _syncStatus.value.copy(isSyncing = true)
        val all = evidenceDao.getAllEvidence()
        var updated = 0

        for (item in all) {
            if (item.syncStatus != SyncState.SYNCED.name) {
                try {
                    val eventRef = "users/$uid/evidence/${item.eventNumber}"
                    val storagePrefix = "users/$uid/evidence/${item.eventNumber}"

                    // 1. Upload Photo if present
                    var photoStorageUrl: String? = null
                    if (!item.visualEvidenceUri.isNullOrBlank()) {
                        val photoFile = File(item.visualEvidenceUri)
                        if (photoFile.exists()) {
                            val photoRef = storage.reference.child("$storagePrefix/photo.jpg")
                            photoRef.putFile(Uri.fromFile(photoFile)).await()
                            photoStorageUrl = try { photoRef.downloadUrl.await().toString() } catch (e: Exception) { photoRef.path }
                        }
                    }

                    // 2. Upload Video if present
                    var videoStorageUrl: String? = null
                    if (!item.videoEvidenceUri.isNullOrBlank()) {
                        val videoFile = File(item.videoEvidenceUri)
                        if (videoFile.exists()) {
                            val videoRef = storage.reference.child("$storagePrefix/video.mp4")
                            videoRef.putFile(Uri.fromFile(videoFile)).await()
                            videoStorageUrl = try { videoRef.downloadUrl.await().toString() } catch (e: Exception) { videoRef.path }
                        }
                    }

                    // 3. Upload Audio if present
                    var audioStorageUrl: String? = null
                    if (!item.audioEvidenceUri.isNullOrBlank()) {
                        val audioFile = File(item.audioEvidenceUri)
                        if (audioFile.exists()) {
                            val audioRef = storage.reference.child("$storagePrefix/audio.m4a")
                            audioRef.putFile(Uri.fromFile(audioFile)).await()
                            audioStorageUrl = try { audioRef.downloadUrl.await().toString() } catch (e: Exception) { audioRef.path }
                        }
                    }

                    // 4. Write Structured Metadata to Firestore
                    val docData = hashMapOf(
                        "id" to item.id,
                        "eventNumber" to item.eventNumber,
                        "eventType" to item.eventType,
                        "timestamp" to item.timestamp,
                        "confidenceScore" to item.confidenceScore,
                        "evidenceStrength" to item.evidenceStrength,
                        "motionMagnitudeMax" to item.motionMagnitudeMax,
                        "gyroPeakRads" to item.gyroPeakRads,
                        "audioPeakDb" to item.audioPeakDb,
                        "audioImpulseDetected" to item.audioImpulseDetected,
                        "latitude" to item.latitude,
                        "longitude" to item.longitude,
                        "locationAccuracyMeters" to item.locationAccuracyMeters,
                        "photoStorageUrl" to photoStorageUrl,
                        "videoStorageUrl" to videoStorageUrl,
                        "videoEvidenceHash" to item.videoEvidenceHash,
                        "videoDurationSeconds" to item.videoDurationSeconds,
                        "audioStorageUrl" to audioStorageUrl,
                        "audioEvidenceHash" to item.audioEvidenceHash,
                        "audioDurationSeconds" to item.audioDurationSeconds,
                        "previousEventHash" to item.previousEventHash,
                        "recordSha256Hash" to item.recordSha256Hash,
                        "digitalSignatureBase64" to item.digitalSignatureBase64,
                        "isHardwareBacked" to item.isHardwareBacked,
                        "verificationStatus" to item.verificationStatus,
                        "syncStatus" to "SYNCED",
                        "syncedAt" to System.currentTimeMillis(),
                        "ownerUid" to uid
                    )

                    firestore.document(eventRef).set(docData, SetOptions.merge()).await()

                    // 5. Update local Room record to SYNCED only after real Firebase confirmation
                    evidenceDao.updateEvidence(item.copy(syncStatus = SyncState.SYNCED.name))
                    updated++
                } catch (e: Exception) {
                    evidenceDao.updateEvidence(item.copy(syncStatus = SyncState.FAILED.name))
                }
            }
        }

        val allAfter = evidenceDao.getAllEvidence()
        val syncedAfter = allAfter.count { it.syncStatus == SyncState.SYNCED.name }
        val pendingAfter = allAfter.count { it.syncStatus != SyncState.SYNCED.name }
        val nowFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        _syncStatus.value = _syncStatus.value.copy(
            isSyncing = false,
            pendingCount = pendingAfter,
            syncedCount = syncedAfter,
            lastSyncTimeFormatted = nowFmt
        )
        return updated > 0
    }
}
