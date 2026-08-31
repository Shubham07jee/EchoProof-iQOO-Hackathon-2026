package com.example.echoproof.camera

import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.echoproof.crypto.CryptoEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent

import kotlin.coroutines.resume

enum class VideoRecordingState {
    IDLE,
    RECORDING,
    SAVING,
    SAVED,
    FAILED,
    UNAVAILABLE
}

data class VideoEvidenceResult(
    val filePath: String,
    val sha256Hash: String,
    val durationSeconds: Long,
    val fileSizeBytes: Long
)

class CameraEvidenceManager(private val context: Context) {

    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    // CameraX use-case references — only written from main thread via bindCamera()
    @Volatile private var imageCapture: ImageCapture? = null
    @Volatile private var videoCapture: VideoCapture<Recorder>? = null
    @Volatile private var activeRecording: Recording? = null
    @Volatile private var lastLifecycleOwner: LifecycleOwner? = null

    private val _videoRecordingState = MutableStateFlow(VideoRecordingState.IDLE)
    val videoRecordingState: StateFlow<VideoRecordingState> = _videoRecordingState.asStateFlow()

    // ── Permission ─────────────────────────────────────────────────────────────

    fun hasPermission(): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        Log.d("EchoProof", "[EchoProof] CAMERA permission = ${if (granted) "GRANTED" else "DENIED"}")
        return granted
    }

    // ── Binding ────────────────────────────────────────────────────────────────
    //
    // CameraX requires ProcessCameraProvider.bindToLifecycle() to run on the
    // MAIN thread.  We therefore always hop to the main executor before binding.

    fun bindCamera(lifecycleOwner: LifecycleOwner) {
        lastLifecycleOwner = lifecycleOwner

        if (!hasPermission()) {
            Log.d("EchoProof", "[EchoProof] CameraX binding deferred (Awaiting runtime CAMERA permission)")
            return
        }

        // Ensure we are on the main thread — ProcessCameraProvider requires it.
        if (Looper.myLooper() == Looper.getMainLooper()) {
            doBind(lifecycleOwner)
        } else {
            mainHandler.post { doBind(lifecycleOwner) }
        }
    }

    private fun doBind(lifecycleOwner: LifecycleOwner) {
        Log.d("EchoProof", "[EchoProof] CameraX initialized")
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()

                val imageCaptureInstance = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val recorder = Recorder.Builder()
                    .setQualitySelector(QualitySelector.from(Quality.SD))
                    .build()
                val videoCaptureInstance = VideoCapture.withOutput(recorder)

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    imageCaptureInstance,
                    videoCaptureInstance
                )

                imageCapture = imageCaptureInstance
                videoCapture = videoCaptureInstance
                Log.d("EchoProof", "[EchoProof] CameraX bound successfully")

            } catch (e: Exception) {
                Log.w("EchoProof", "[EchoProof] CameraX binding exception: ${e.message}")
                imageCapture = null
                videoCapture = null
            }
        }, mainExecutor)
    }

    fun rebindIfPermitted() {
        lastLifecycleOwner?.let { bindCamera(it) }
    }

    // ── Photo Capture ──────────────────────────────────────────────────────────
    //
    // suspendCancellableCoroutine is used so that cancellation propagates cleanly.
    // The actual takePicture() call must be issued from the cameraExecutor thread
    // (CameraX's preferred off-main dispatcher for capture).  The coroutine itself
    // is resumed from within the OnImageSavedCallback which CameraX dispatches to
    // cameraExecutor.

    suspend fun captureEvidenceSnapshot(): String? {
        if (!hasPermission()) {
            Log.d("EchoProof", "[EchoProof] CAMERA UNAVAILABLE (Camera permission not granted)")
            return null
        }

        val capture = imageCapture
        if (capture == null) {
            Log.d("EchoProof", "[EchoProof] CAMERA UNAVAILABLE (ImageCapture use-case not bound — was bindCamera() called?)")
            return null
        }

        val evidenceDir = File(context.filesDir, "evidence").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val photoFile = File(evidenceDir, "EVIDENCE_$timeStamp.jpg")

        Log.d("EchoProof", "[EchoProof] Photo capture started")

        return suspendCancellableCoroutine { cont ->
            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

            try {
                capture.takePicture(
                    outputOptions,
                    cameraExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                            if (photoFile.exists() && photoFile.length() > 0L) {
                                Log.d("EchoProof", "[EchoProof] Photo saved: ${photoFile.absolutePath}")
                                Log.d("EchoProof", "[EchoProof] Photo size: ${photoFile.length()} bytes")
                                cont.resume(photoFile.absolutePath)
                            } else {
                                Log.w("EchoProof", "[EchoProof] Photo capture failed: File empty or missing after onImageSaved")
                                cont.resume(null)
                            }
                        }

                        override fun onError(exc: ImageCaptureException) {
                            Log.w("EchoProof", "[EchoProof] Photo capture failed: ${exc.imageCaptureError} — ${exc.message}")
                            cont.resume(null)
                        }
                    }
                )
            } catch (e: Exception) {
                Log.w("EchoProof", "[EchoProof] Photo capture failed: Exception — ${e.message}")
                cont.resume(null)
            }

            cont.invokeOnCancellation {
                // Nothing to cancel on CameraX photo — it will either complete or error
            }
        }
    }

    // ── Video Recording ────────────────────────────────────────────────────────
    //
    // CameraX 1.3+ requires PendingRecording.start() to be called on the MAIN
    // thread (or at minimum on the same thread that initialised the VideoCapture
    // use-case session).  We therefore switch to the main dispatcher, call start(),
    // then suspend while waiting for VideoRecordEvent.Finalize — which CameraX
    // delivers on the executor we pass to start() (here: mainExecutor).
    //
    // The recording duration wait is done via a separate coroutine launched on
    // the IO dispatcher after start() returns, so that neither the main thread
    // nor the camera executor is blocked.

    suspend fun recordEvidenceVideo(durationSeconds: Long = 3): VideoEvidenceResult? {
        if (!hasPermission()) {
            Log.d("EchoProof", "[EchoProof] CAMERA UNAVAILABLE (Camera permission not granted for video)")
            _videoRecordingState.value = VideoRecordingState.UNAVAILABLE
            return null
        }

        val capture = videoCapture
        if (capture == null) {
            Log.d("EchoProof", "[EchoProof] CAMERA UNAVAILABLE (VideoCapture use-case not bound)")
            _videoRecordingState.value = VideoRecordingState.UNAVAILABLE
            return null
        }

        val evidenceDir = File(context.filesDir, "evidence").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val videoFile = File(evidenceDir, "EVIDENCE_VIDEO_$timeStamp.mp4")

        Log.d("EchoProof", "[EchoProof] Video recording requested")
        _videoRecordingState.value = VideoRecordingState.RECORDING

        // suspendCancellableCoroutine wraps the entire start→finalize cycle.
        val result: VideoEvidenceResult? = suspendCancellableCoroutine { cont ->

            // PendingRecording.start() MUST be called on the main thread.
            mainHandler.post {
                try {
                    val outputOptions = FileOutputOptions.Builder(videoFile).build()

                    val recording = capture.output
                        .prepareRecording(context, outputOptions)
                        .start(mainExecutor) { event ->
                            when (event) {
                                is VideoRecordEvent.Start -> {
                                    Log.d("EchoProof", "[EchoProof] Video recording started")
                                }
                                is VideoRecordEvent.Finalize -> {
                                    if (!event.hasError()) {
                                        Log.d("EchoProof", "[EchoProof] Video finalized")
                                        if (videoFile.exists() && videoFile.length() > 0L) {
                                            val hash = CryptoEngine.calculateFileSha256(videoFile)
                                            Log.d("EchoProof", "[EchoProof] Video saved: ${videoFile.absolutePath}")
                                            Log.d("EchoProof", "[EchoProof] Video size: ${videoFile.length()} bytes")
                                            Log.d("EchoProof", "[EchoProof] Video SHA-256: $hash")
                                            _videoRecordingState.value = VideoRecordingState.SAVED
                                            cont.resume(
                                                VideoEvidenceResult(
                                                    filePath = videoFile.absolutePath,
                                                    sha256Hash = hash,
                                                    durationSeconds = durationSeconds,
                                                    fileSizeBytes = videoFile.length()
                                                )
                                            )
                                        } else {
                                            Log.w("EchoProof", "[EchoProof] VIDEO FINALIZE FAILED: File empty or missing after Finalize")
                                            _videoRecordingState.value = VideoRecordingState.FAILED
                                            cont.resume(null)
                                        }
                                    } else {
                                        Log.w("EchoProof", "[EchoProof] VIDEO FINALIZE FAILED: error=${event.error}, cause=${event.cause?.message}")
                                        _videoRecordingState.value = VideoRecordingState.FAILED
                                        cont.resume(null)
                                    }
                                }
                                else -> { /* Status events — ignored */ }
                            }
                        }

                    // Hold the recording reference so stop() can be called
                    activeRecording = recording

                    // Schedule stop() on a background thread after the duration,
                    // without blocking the main thread.
                    cameraExecutor.execute {
                        try {
                            Thread.sleep(durationSeconds * 1000L)
                        } catch (_: InterruptedException) {}
                        Log.d("EchoProof", "[EchoProof] Video recording stopped")
                        _videoRecordingState.value = VideoRecordingState.SAVING
                        recording.stop()
                        activeRecording = null
                    }

                } catch (e: Exception) {
                    Log.w("EchoProof", "[EchoProof] VIDEO FINALIZE FAILED: Exception on start — ${e.message}")
                    _videoRecordingState.value = VideoRecordingState.FAILED
                    cont.resume(null)
                }
            }

            cont.invokeOnCancellation {
                try {
                    activeRecording?.stop()
                    activeRecording = null
                } catch (_: Exception) {}
                _videoRecordingState.value = VideoRecordingState.IDLE
            }
        }

        if (_videoRecordingState.value != VideoRecordingState.SAVED) {
            _videoRecordingState.value = VideoRecordingState.IDLE
        }
        return result
    }
}
