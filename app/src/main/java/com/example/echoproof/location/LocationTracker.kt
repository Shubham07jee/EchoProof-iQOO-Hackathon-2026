package com.example.echoproof.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.UUID

import android.util.Log

data class LiveLocationSession(
    val isSharing: Boolean = false,
    val sessionId: String = "",
    val sharedWithContact: String = "Emergency Contact",
    val durationSeconds: Long = 0,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null
)

class LocationTracker(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()

    private val _liveSession = MutableStateFlow(LiveLocationSession())
    val liveSession: StateFlow<LiveLocationSession> = _liveSession.asStateFlow()

    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { loc ->
                _currentLocation.value = loc
                val session = _liveSession.value
                if (session.isSharing) {
                    _liveSession.value = session.copy(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        accuracyMeters = loc.accuracy
                    )
                    // Push real-time coordinate update to Firestore live session
                    val uid = auth.currentUser?.uid ?: "anonymous_user"
                    if (session.sessionId.isNotBlank()) {
                        scope.launch(Dispatchers.IO) {
                            try {
                                val updateData = hashMapOf(
                                    "latitude" to loc.latitude,
                                    "longitude" to loc.longitude,
                                    "accuracyMeters" to loc.accuracy,
                                    "updatedAt" to System.currentTimeMillis()
                                )
                                firestore.document("liveSessions/${session.sessionId}").set(updateData, SetOptions.merge())
                                firestore.document("users/$uid/liveSessions/${session.sessionId}").set(updateData, SetOptions.merge())
                                Log.d("EchoProof", "[EchoProof] Live location update sent (lat=${loc.latitude}, lon=${loc.longitude}, accuracy=±${loc.accuracy}m)")
                            } catch (ignored: Exception) {}
                        }
                    }
                }
            }
        }
    }

    fun hasPermission(): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            Log.d("EchoProof", "[EchoProof] LOCATION permission = GRANTED")
        } else {
            Log.d("EchoProof", "[EchoProof] LOCATION permission = DENIED")
        }
        return granted
    }

    @SuppressLint("MissingPermission")
    suspend fun getLatestLocation(): Location? {
        if (!hasPermission()) {
            Log.d("EchoProof", "[EchoProof] Location unavailable")
            return null
        }

        Log.d("EchoProof", "[EchoProof] Requesting high accuracy location")
        return try {
            val cts = com.google.android.gms.tasks.CancellationTokenSource()
            val freshLoc = try {
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cts.token
                ).await()
            } catch (e: Exception) {
                null
            }

            val loc = freshLoc ?: try {
                fusedLocationClient.lastLocation.await()
            } catch (e: Exception) {
                null
            }

            if (loc != null) {
                _currentLocation.value = loc
                Log.d("EchoProof", "[EchoProof] Location received")
                Log.d("EchoProof", "[EchoProof] Latitude = ${loc.latitude}")
                Log.d("EchoProof", "[EchoProof] Longitude = ${loc.longitude}")
                Log.d("EchoProof", "[EchoProof] Accuracy = ±${loc.accuracy}m")
            } else {
                Log.d("EchoProof", "[EchoProof] Location unavailable (No GPS fix yet)")
            }
            loc
        } catch (e: Exception) {
            Log.w("EchoProof", "[EchoProof] Location unavailable (Exception: ${e.message})")
            null
        }
    }

    @SuppressLint("MissingPermission")
    fun startLiveSharing(contactName: String = "Emergency Contact") {
        if (!hasPermission()) {
            Log.d("EchoProof", "[EchoProof] LOCATION UNAVAILABLE (Cannot start live sharing without permission)")
            return
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L).apply {
            setMinUpdateDistanceMeters(2f)
        }.build()

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: Exception) {
            Log.w("EchoProof", "[EchoProof] requestLocationUpdates exception: ${e.message}")
        }

        val sessionId = UUID.randomUUID().toString().take(8).uppercase()
        val lat = _currentLocation.value?.latitude
        val lng = _currentLocation.value?.longitude
        val acc = _currentLocation.value?.accuracy

        _liveSession.value = LiveLocationSession(
            isSharing = true,
            sessionId = sessionId,
            sharedWithContact = contactName,
            durationSeconds = 0,
            latitude = lat,
            longitude = lng,
            accuracyMeters = acc
        )

        Log.d("EchoProof", "[EchoProof] Live location sharing started: Session $sessionId")

        // Initialize remote live session in Firebase Firestore
        val uid = auth.currentUser?.uid ?: "anonymous_user"
        scope.launch(Dispatchers.IO) {
            try {
                val initialData = hashMapOf(
                    "sessionId" to sessionId,
                    "ownerUid" to uid,
                    "status" to "LIVE",
                    "startedAt" to System.currentTimeMillis(),
                    "sharedWithContact" to contactName,
                    "latitude" to lat,
                    "longitude" to lng,
                    "accuracyMeters" to acc
                )
                firestore.document("liveSessions/$sessionId").set(initialData)
                firestore.document("users/$uid/liveSessions/$sessionId").set(initialData)
            } catch (ignored: Exception) {}
        }

        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive) {
                delay(1000)
                _liveSession.value = _liveSession.value.copy(
                    durationSeconds = _liveSession.value.durationSeconds + 1
                )
            }
        }
    }

    fun stopLiveSharing() {
        val session = _liveSession.value
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: Exception) {
            // ignore
        }

        if (session.isSharing && session.sessionId.isNotBlank()) {
            val uid = auth.currentUser?.uid ?: "anonymous_user"
            scope.launch(Dispatchers.IO) {
                try {
                    val endData = mapOf(
                        "status" to "ENDED",
                        "endedAt" to System.currentTimeMillis()
                    )
                    firestore.document("liveSessions/${session.sessionId}").set(endData, SetOptions.merge())
                    firestore.document("users/$uid/liveSessions/${session.sessionId}").set(endData, SetOptions.merge())
                    Log.d("EchoProof", "[EchoProof] Live location session ended in Firebase: ${session.sessionId}")
                } catch (ignored: Exception) {}
            }
        }

        timerJob?.cancel()
        timerJob = null
        _liveSession.value = LiveLocationSession(isSharing = false)
        Log.d("EchoProof", "[EchoProof] Live location sharing stopped")
    }
}
