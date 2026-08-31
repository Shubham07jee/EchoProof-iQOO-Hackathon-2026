package com.example.echoproof.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.example.echoproof.data.model.LiveSensorState
import com.example.echoproof.data.model.MonitoringStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedDeque

class SensorMonitorEngine(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _sensorState = MutableStateFlow(LiveSensorState())
    val sensorState: StateFlow<LiveSensorState> = _sensorState.asStateFlow()

    private val _incidentEvents = MutableSharedFlow<DetectionResult>(extraBufferCapacity = 5)
    val incidentEvents: SharedFlow<DetectionResult> = _incidentEvents.asSharedFlow()

    private val detector = ImpactDetector()
    private val readingBuffer = ConcurrentLinkedDeque<SensorReading>()
    private val waveformBuffer = ConcurrentLinkedDeque<Float>()
    private val scope = CoroutineScope(Dispatchers.Default)

    private var currentAccX = 0f
    private var currentAccY = 0f
    private var currentAccZ = 9.8f
    private var currentGyroX = 0f
    private var currentGyroY = 0f
    private var currentGyroZ = 0f

    private var isRegistered = false
    private var currentSensitivity = "MEDIUM"
    private var audioShockFlag = false

    init {
        _sensorState.update {
            it.copy(
                motionAvailable = accelerometer != null,
                isHardwareBacked = true
            )
        }
    }

    fun setSensitivity(sensitivity: String) {
        currentSensitivity = sensitivity
    }

    fun setAudioShockDetected(detected: Boolean) {
        audioShockFlag = detected
    }

    fun startMonitoring(stage: MonitoringStage = MonitoringStage.WATCH_MODE) {
        if (accelerometer == null) {
            Log.w("EchoProof", "[EchoProof] Accelerometer hardware not available")
            return
        }

        // Use SENSOR_DELAY_GAME (~50Hz) for precise physical impact and jerk detection
        val rate = when (stage) {
            MonitoringStage.WATCH_MODE -> SensorManager.SENSOR_DELAY_GAME
            MonitoringStage.EVENT_CANDIDATE -> SensorManager.SENSOR_DELAY_GAME
            MonitoringStage.EVIDENCE_MODE -> SensorManager.SENSOR_DELAY_FASTEST
        }

        if (isRegistered) {
            sensorManager.unregisterListener(this)
        }

        accelerometer.let { 
            sensorManager.registerListener(this, it, rate)
            Log.d("EchoProof", "[EchoProof] Accelerometer active")
        }
        gyroscope?.let { 
            sensorManager.registerListener(this, it, rate)
            Log.d("EchoProof", "[EchoProof] Gyroscope active")
        }
        isRegistered = true

        _sensorState.update {
            it.copy(
                isWitnessActive = true,
                motionActive = true,
                monitoringStage = stage
            )
        }
    }

    fun stopMonitoring() {
        if (isRegistered) {
            sensorManager.unregisterListener(this)
            isRegistered = false
            Log.d("EchoProof", "[EchoProof] Sensor monitoring stopped")
        }
        _sensorState.update {
            it.copy(
                isWitnessActive = false,
                motionActive = false,
                monitoringStage = MonitoringStage.WATCH_MODE
            )
        }
        readingBuffer.clear()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        val now = System.currentTimeMillis()

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            currentAccX = event.values[0]
            currentAccY = event.values[1]
            currentAccZ = event.values[2]
        } else if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            currentGyroX = event.values[0]
            currentGyroY = event.values[1]
            currentGyroZ = event.values[2]
        }

        val reading = SensorReading(
            timestamp = now,
            accX = currentAccX,
            accY = currentAccY,
            accZ = currentAccZ,
            gyroX = currentGyroX,
            gyroY = currentGyroY,
            gyroZ = currentGyroZ
        )

        readingBuffer.addLast(reading)
        while (readingBuffer.size > 50) {
            readingBuffer.removeFirst()
        }

        val normalizedWave = (reading.totalAcceleration / 30f).coerceIn(0.05f, 1f)
        waveformBuffer.addLast(normalizedWave)
        while (waveformBuffer.size > 20) {
            waveformBuffer.removeFirst()
        }

        // Anomaly Evaluation via multi-sensor window
        val detection = detector.evaluateWindow(
            readingBuffer.toList(),
            currentSensitivity,
            audioShockFlag
        )

        if (detection.isImpactDetected) {
            scope.launch {
                _incidentEvents.emit(detection)
            }
        }

        _sensorState.update {
            it.copy(
                currentAcceleration = reading.totalAcceleration,
                currentAngularVelocity = reading.totalAngularVelocity,
                recentWaveform = waveformBuffer.toList()
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun simulateIncident(type: String = "IMPACT") {
        detector.resetCooldown()
        Log.d("EchoProof", "[EchoProof] Impact candidate detected (Developer Simulation: $type)")
        Log.d("EchoProof", "[EchoProof] Incident confirmed (Developer Simulation: $type, Confidence: 93%)")
        val detection = DetectionResult(
            isImpactDetected = true,
            confidence = 93,
            evidenceStrength = 89,
            peakMotion = 28.6f,
            peakGyro = 6.8f,
            eventType = type
        )
        scope.launch {
            _incidentEvents.emit(detection)
        }
    }
}
