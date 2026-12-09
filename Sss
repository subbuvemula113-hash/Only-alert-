package com.onlyalert.safety

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

object SosAlertManager {
    private var countdownTimer: CountDownTimer? = null
    private var sirenThread: Thread? = null
    @Volatile
    private var isSirenPlaying = false
    @Volatile
    var isCountdownActive = false
        private set

    fun startCountdown(
        context: Context,
        onTick: (secondsLeft: Int) -> Unit,
        onTriggered: () -> Unit
    ) {
        cancelCountdownOnly()
        isCountdownActive = true
        vibrate(context, 120)

        countdownTimer = object : CountDownTimer(5000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val sec = ((millisUntilFinished / 1000L) + 1).toInt().coerceAtMost(5)
                onTick(sec)
            }

            override fun onFinish() {
                isCountdownActive = false
                onTick(0)
                triggerSosImmediately(context)
                onTriggered()
            }
        }.start()
    }

    fun cancelCountdownOnly() {
        countdownTimer?.cancel()
        countdownTimer = null
        isCountdownActive = false
    }

    fun cancelAllSos(context: Context) {
        cancelCountdownOnly()
        stopSiren()
        vibrate(context, 80)
    }

    fun triggerSosImmediately(context: Context) {
        cancelCountdownOnly()
        startSiren()
        vibrate(context, 700)
        sendEmergencySmsToAll(context)
    }

    fun startSiren() {
        if (isSirenPlaying) return
        isSirenPlaying = true
        sirenThread = Thread {
            var toneGen: ToneGenerator? = null
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
                while (isSirenPlaying) {
                    toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 350)
                    Thread.sleep(420)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    toneGen?.stopTone()
                    toneGen?.release()
                } catch (_: Exception) {
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun stopSiren() {
        isSirenPlaying = false
        try {
            sirenThread?.interrupt()
        } catch (_: Exception) {
        }
        sirenThread = null
    }

    fun sendEmergencySmsToAll(context: Context): Pair<Int, String> {
        val contacts = PrefsManager.getContacts(context).take(20)
        val locationLink = LocationHelper.getCurrentLocationLink(context)
        val lang = PrefsManager.getLanguage(context)

        val messageBody = if (lang == "en") {
            "EMERGENCY SOS! I need immediate help. My GPS Location: $locationLink"
        } else {
            "అత్యవసర SOS! నాకు తక్షణ సహాయం కావాలి. నా GPS లొకేషన్: $locationLink"
        }

        if (contacts.isEmpty()) {
            return Pair(0, "No emergency contacts saved")
        }

        val hasSmsPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        if (!hasSmsPerm) {
            openSmsComposerFallback(context, contacts.map { it.phone }, messageBody)
            return Pair(contacts.size, "Opened SMS app (SEND_SMS permission not granted)")
        }

        var sentCount = 0
        for (c in contacts) {
            try {
                val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getDefault()
                }
                val parts = smsManager.divideMessage(messageBody)
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(c.phone, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(c.phone, null, messageBody, null, null)
                }
                sentCount++
            } catch (_: Exception) {
            }
        }

        if (sentCount == 0) {
            openSmsComposerFallback(context, contacts.map { it.phone }, messageBody)
            return Pair(contacts.size, "Opened SMS app fallback")
        }

        return Pair(sentCount, "SMS sent to $sentCount contacts")
    }

    private fun openSmsComposerFallback(context: Context, phones: List<String>, body: String) {
        try {
            val uri = Uri.parse("smsto:${phones.joinToString(",")}")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun vibrate(context: Context, durationMs: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vib.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
        }
    }
}
