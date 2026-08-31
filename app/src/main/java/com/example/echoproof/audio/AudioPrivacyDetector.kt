package com.example.echoproof.audio

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.log10
import kotlin.math.sqrt

import android.os.Build
import com.example.echoproof.crypto.CryptoEngine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

data class AudioEvidenceResult(
    val filePath: String,
    val sha256Hash: String,
    val durationSeconds: Long,
    val fileSizeBytes: Long
)

class AudioPrivacyDetector(private val context: Context) {

    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat).coerceAtLeast(2048)

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _isAudioActive = MutableStateFlow(false)
    val isAudioActive: StateFlow<Boolean> = _isAudioActive.asStateFlow()

    private val _currentDbLevel = MutableStateFlow(0f)
    val currentDbLevel: StateFlow<Float> = _currentDbLevel.asStateFlow()

    private val _isImpulseShockDetected = MutableStateFlow(false)
    val isImpulseShockDetected: StateFlow<Boolean> = _isImpulseShockDetected.asStateFlow()

    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun startListening() {
        if (!hasPermission()) {
            _isAudioActive.value = false
            return
        }

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                _isAudioActive.value = false
                return
            }

            audioRecord?.startRecording()
            _isAudioActive.value = true
            android.util.Log.d("EchoProof", "[EchoProof] Audio analysis active")

            recordingJob = scope.launch {
                val audioBuffer = ShortArray(bufferSize)
                while (isActive) {
                    val readCount = audioRecord?.read(audioBuffer, 0, bufferSize) ?: 0
                    if (readCount > 0) {
                        // Calculate RMS Amplitude
                        var sum = 0.0
                        for (i in 0 until readCount) {
                            sum += audioBuffer[i] * audioBuffer[i]
                        }
                        val rms = sqrt(sum / readCount)
                        val db = if (rms > 0) (20 * log10(rms / 32767.0) + 90).toFloat().coerceIn(0f, 120f) else 0f
                        _currentDbLevel.value = db

                        // Sudden acoustic impulse detection (e.g. crash / loud bang)
                        if (db > 82f) {
                            _isImpulseShockDetected.value = true
                            delay(500)
                            _isImpulseShockDetected.value = false
                        }
                        // RAW AUDIO BUFFER IS IMMEDIATELY DISCARDED HERE
                    }
                    delay(50)
                }
            }
        } catch (e: Exception) {
            _isAudioActive.value = false
        }
    }

    fun stopListening() {
        try {
            recordingJob?.cancel()
            recordingJob = null
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
        } catch (e: Exception) {
            // ignore
        } finally {
            _isAudioActive.value = false
            _currentDbLevel.value = 0f
            _isImpulseShockDetected.value = false
        }
    }

    /**
     * Records an authorized incident audio clip using MediaRecorder.
     * Strictly opt-in and triggered only during qualifying incidents when enabled.
     */
    suspend fun recordEvidenceAudio(durationSeconds: Long = 3): AudioEvidenceResult? = withContext(Dispatchers.IO) {
        if (!hasPermission()) {
            android.util.Log.d("EchoProof", "[EchoProof] AUDIO permission = DENIED")
            return@withContext null
        }
        android.util.Log.d("EchoProof", "[EchoProof] AUDIO permission = GRANTED")

        val wasListening = _isAudioActive.value
        if (wasListening) {
            stopListening()
            // Allow Audio HAL to release mic hardware lock before MediaRecorder binds
            delay(200)
        }

        val evidenceDir = File(context.filesDir, "evidence").apply { if (!exists()) mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val audioFile = File(evidenceDir, "EVIDENCE_AUDIO_$timeStamp.m4a")

        var mediaRecorder: MediaRecorder? = null
        try {
            android.util.Log.d("EchoProof", "[EchoProof] Audio recording started")

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder = recorder

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioSamplingRate(44100)
            recorder.setAudioEncodingBitRate(96000)
            recorder.setOutputFile(audioFile.absolutePath)
            recorder.prepare()
            recorder.start()

            delay(durationSeconds * 1000)

            try {
                recorder.stop()
            } catch (e: Exception) {
                android.util.Log.w("EchoProof", "[EchoProof] MediaRecorder stop error: ${e.message}")
            }
            recorder.release()
            mediaRecorder = null

            if (audioFile.exists() && audioFile.length() > 0) {
                val hash = CryptoEngine.calculateFileSha256(audioFile)
                android.util.Log.d("EchoProof", "[EchoProof] Audio recording saved: ${audioFile.absolutePath}")
                android.util.Log.d("EchoProof", "[EchoProof] Audio SHA-256 generated: $hash")
                android.util.Log.d("EchoProof", "[EchoProof] Audio recording stopped")

                AudioEvidenceResult(
                    filePath = audioFile.absolutePath,
                    sha256Hash = hash,
                    durationSeconds = durationSeconds,
                    fileSizeBytes = audioFile.length()
                )
            } else {
                android.util.Log.w("EchoProof", "[EchoProof] Audio recording resulted in empty file")
                android.util.Log.d("EchoProof", "[EchoProof] Audio recording stopped")
                null
            }
        } catch (e: Exception) {
            android.util.Log.w("EchoProof", "[EchoProof] Audio recording failed: ${e.message}")
            android.util.Log.d("EchoProof", "[EchoProof] Audio recording stopped")
            try {
                mediaRecorder?.release()
            } catch (ignored: Exception) {}
            null
        } finally {
            if (wasListening) {
                delay(150)
                startListening()
            }
        }
    }
}
