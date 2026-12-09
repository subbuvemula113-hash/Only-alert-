package com.onlyalert.safety

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import kotlin.math.sqrt

class OnlyAlertForegroundService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private var shakeCount = 0
    private var firstShakeTime = 0L
    private var lastShakeTime = 0L

    private val shakeThresholdG = 2.65f
    private val shakeWindowMs = 2500L
    private val shakeCooldownMs = 320L

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundCompat()

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "OnlyAlert::ShakeWakeLock"
        ).apply {
            setReferenceCounted(false)
            if (!isHeld) {
                acquire()
            }
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    private fun startForegroundCompat() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundCompat()
        if (wakeLock?.isHeld != true) {
            try {
                wakeLock?.acquire()
            } catch (_: Exception) {
            }
        }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        if (SosAlertManager.isCountdownActive) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val gForce = sqrt((x * x + y * y + z * z).toDouble()) / SensorManager.GRAVITY_EARTH
        val now = System.currentTimeMillis()

        if (gForce > shakeThresholdG) {
            if (now - lastShakeTime < shakeCooldownMs) return
            lastShakeTime = now

            if (shakeCount == 0 || (now - firstShakeTime) > shakeWindowMs) {
                shakeCount = 1
                firstShakeTime = now
            } else {
                shakeCount++
            }

            SosAlertManager.vibrate(this, 75)

            if (shakeCount >= 3) {
                shakeCount = 0
                firstShakeTime = 0L

                val openAppIntent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra(EXTRA_SHAKE_TRIGGERED, true)
                }
                try {
                    startActivity(openAppIntent)
                } catch (_: Exception) {
                    SosAlertManager.triggerSosImmediately(this)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        try {
            sensorManager.unregisterListener(this)
        } catch (_: Exception) {
        }
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {
        }
        super.onDestroy()

        val restartIntent = Intent(applicationContext, OnlyAlertForegroundService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                applicationContext.startForegroundService(restartIntent)
            } else {
                applicationContext.startService(restartIntent)
            }
        } catch (_: Exception) {
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Only Alert Protection Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps Shake SOS active even when screen is off or app is closed"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isTe = PrefsManager.getLanguage(this) != "en"
        val title = if (isTe) "Only Alert రక్షణ యాక్టివ్‌లో ఉంది" else "Only Alert Protection Active"
        val text = if (isTe) "స్క్రీన్ ఆఫ్‌లో ఉన్నా 3 సార్లు షేక్ చేస్తే SOS వస్తుంది" else "Shake 3 times to trigger SOS even with screen off"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "only_alert_protection_channel"
        const val NOTIFICATION_ID = 2001
        const val EXTRA_SHAKE_TRIGGERED = "com.onlyalert.safety.EXTRA_SHAKE_TRIGGERED"
    }
}
