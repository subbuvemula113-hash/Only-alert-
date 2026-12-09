
package com.onlyalert.safety

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlin.math.sqrt

class OnlyAlertForegroundService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private var lastShakeTime: Long = 0
    private var lastAlertSentTime: Long = 0

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1001, buildNotification())
        acquirePersistentWakeLock()
        registerShakeSensor()
        scheduleWatchdogAlarm()
    }

    private fun acquirePersistentWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (wakeLock == null) {
                wakeLock = pm.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "OnlyAlert:AlwaysOnShakeLock"
                )
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(24 * 60 * 60 * 1000L)
            }
        } catch (_: Exception) {
        }
    }

    private fun registerShakeSensor() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sensorManager.unregisterListener(this)
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        startForeground(1001, buildNotification())
        acquirePersistentWakeLock()
        registerShakeSensor()
        scheduleWatchdogAlarm()
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val gForce = sqrt((x * x + y * y + z * z).toDouble()) / SensorManager.GRAVITY_EARTH
        if (gForce > 2.4) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > 400) {
                lastShakeTime = now
                if (now - lastAlertSentTime > 10_000) {
                    lastAlertSentTime = now
                    acquirePersistentWakeLock()
                    playEmergencySiren()
                    vibrateAlert()
                    sendEmergencySmsWithLocation()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun playEmergencySiren() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        am.setStreamVolume(AudioManager.STREAM_ALARM, maxVol, 0)

        Thread {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                repeat(6) {
                    tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 450)
                    Thread.sleep(500)
                }
                tone.release()
            } catch (_: Exception) {
            }
        }.start()
    }

    private fun vibrateAlert() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(1000)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun getSavedContacts(): List<String> {
        val prefs = getSharedPreferences("only_alert_prefs", Context.MODE_PRIVATE)
        val raw = prefs.getString("emergency_contacts", "") ?: ""
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(20)
            .ifEmpty { listOf("112") }
    }

    private fun sendEmergencySmsWithLocation() {
        val locLink = getCurrentLocationLink()
        val prefs = getSharedPreferences("only_alert_prefs", Context.MODE_PRIVATE)
        val vehicle = prefs.getString("vehicle_note", "")?.trim().orEmpty()
        val medical = prefs.getString("medical_id", "")?.trim().orEmpty()

        val extraDetails = buildString {
            if (vehicle.isNotEmpty()) append("\nVehicle: $vehicle")
            if (medical.isNotEmpty()) append("\nMedical ID: $medical")
        }

        val msg = "ONLY ALERT SHAKE SOS! నాకు సహాయం కావాలి.\nLocation: $locLink$extraDetails"
        val contacts = getSavedContacts()

        try {
            val smsManager = getSystemService(SmsManager::class.java)
            for (number in contacts) {
                smsManager.sendTextMessage(number, null, msg, null, null)
            }
        } catch (_: Exception) {
        }
    }

    private fun getCurrentLocationLink(): String {
        return try {
            val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc: Location? = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (loc != null) {
                "https://maps.google.com/?q=${loc.latitude},${loc.longitude}"
            } else {
                "https://maps.google.com/?q=16.7,81.7"
            }
        } catch (_: Exception) {
            "https://maps.google.com/?q=16.7,81.7"
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, "only_alert_channel")
            .setContentTitle("Only Alert")
            .setContentText("Background & Screen-Off Shake SOS Active")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "only_alert_channel",
                "Only Alert Protection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setSound(null, AudioAttributes.Builder().build())
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun scheduleWatchdogAlarm() {
        try {
            val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(applicationContext, BootReceiver::class.java).apply {
                action = "com.onlyalert.safety.CHECK_SERVICE"
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pi = PendingIntent.getBroadcast(applicationContext, 909, intent, flags)
            am.setExactAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + 60_000L,
                pi
            )
        } catch (_: Exception) {
        }
    }

    private fun restartSelf() {
        val restartIntent = Intent(applicationContext, OnlyAlertForegroundService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(applicationContext, restartIntent)
            } else {
                startService(restartIntent)
            }
        } catch (_: Exception) {
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        restartSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        try {
            sensorManager.unregisterListener(this)
        } catch (_: Exception) {
        }
        restartSelf()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
