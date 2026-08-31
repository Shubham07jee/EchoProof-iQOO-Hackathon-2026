package com.example.echoproof.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.echoproof.MainActivity
import com.example.echoproof.R

class WitnessForegroundService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            Log.d("EchoProof", "[EchoProof] Witness Mode stopped")
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildForegroundNotification()
        startForeground(NOTIFICATION_ID, notification)
        Log.d("EchoProof", "[EchoProof] Witness Mode started")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val witnessChannel = NotificationChannel(
                CHANNEL_WITNESS_ID,
                "Witness Mode Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows persistent status while EchoProof is actively monitoring sensors"
            }

            val emergencyChannel = NotificationChannel(
                CHANNEL_EMERGENCY_ID,
                "Emergency Incident Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alerts when impact or emergency events are detected"
                enableVibration(true)
            }

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(witnessChannel)
            manager.createNotificationChannel(emergencyChannel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_WITNESS_ID)
            .setContentTitle("EchoProof Witness Mode Active")
            .setContentText("Watching for significant events • All sensors nominal")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val CHANNEL_WITNESS_ID = "echoproof_witness_channel"
        const val CHANNEL_EMERGENCY_ID = "echoproof_emergency_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START_WITNESS"
        const val ACTION_STOP = "ACTION_STOP_WITNESS"

        fun startService(context: Context) {
            val intent = Intent(context, WitnessForegroundService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, WitnessForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
