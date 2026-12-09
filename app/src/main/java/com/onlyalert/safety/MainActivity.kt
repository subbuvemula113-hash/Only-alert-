
package com.onlyalert.safety

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.location.Location
import android.location.LocationManager
import android.media.AudioManager
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.telephony.SmsManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var isTelugu = true
    private var isSirenPlaying = false
    private var isTorchOn = false
    private var isRecording = false
    private var mediaRecorder: MediaRecorder? = null
    private var safetyTimer: CountDownTimer? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestAppPermissions()
        startProtectionService()
        buildFullUI()
    }

    private fun requestAppPermissions() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA,
            Manifest.permission.VIBRATE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 101)
        }
    }

    private fun startProtectionService() {
        val serviceIntent = Intent(this, OnlyAlertForegroundService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(this, serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } catch (_: Exception) {
        }
    }

    private fun getSavedContacts(): List<String> {
        val raw = prefs().getString("emergency_contacts", "") ?: ""
        val list = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20)
        return if (list.isNotEmpty()) list else listOf("112")
    }

    private fun saveContacts(list: List<String>) {
        val cleaned = list.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20)
        prefs().edit().putString("emergency_contacts", cleaned.joinToString(",")).apply()
    }

    private fun buildFullUI() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#111318"))
            setPadding(24, 24, 24, 48)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "ONLY ALERT"
            textSize = 26f
            setTextColor(Color.WHITE)
        }

        val subtitle = TextView(this).apply {
            text = if (isTelugu) {
                "షేక్ చేస్తే సైరన్ + SMS అలర్ట్ వస్తుంది"
            } else {
                "Shake triggers Siren + SMS Alert"
            }
            textSize = 14f
            setTextColor(Color.parseColor("#FF6B6B"))
            setPadding(0, 4, 0, 16)
        }

        root.addView(title)
        root.addView(subtitle)

        fun addBtn(label: String, bgHex: String, textHex: String = "#FFFFFF", onClick: () -> Unit) {
            val b = Button(this).apply {
                text = label
                textSize = 15f
                setTextColor(Color.parseColor(textHex))
                setBackgroundColor(Color.parseColor(bgHex))
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
                layoutParams = lp
                setOnClickListener { onClick() }
            }
            root.addView(b)
        }

        addBtn(if (isTelugu) "భాష మార్చు: తెలుగు / English" else "Language: English / తెలుగు", "#263238") {
            isTelugu = !isTelugu
            buildFullUI()
        }

        addBtn(if (isTelugu) "🚨 SOS అలర్ట్ + సైరన్ + SMS" else "🚨 SOS ALERT + SIREN + SMS", "#D32F2F") {
            triggerEmergencyAlert(
                if (isTelugu) "EMERGENCY SOS! నాకు తక్షణ సహాయం కావాలి!" else "EMERGENCY SOS! I need help!",
                playSiren = true
            )
        }

        addBtn(if (isTelugu) "🚔 SAVE ME (పోలీస్ అలర్ట్)" else "🚔 SAVE ME (POLICE ALERT)", "#B71C1C") {
            triggerEmergencyAlert(
                if (isTelugu) "SAVE ME! పోలీస్ సహాయం అవసరం!" else "SAVE ME! Police help needed!",
                playSiren = true
            )
            dialNumber("100")
        }

        addBtn(if (isTelugu) "🎤 HELP ME (వాయిస్ ట్రిగ్గర్)" else "🎤 HELP ME (VOICE TRIGGER)", "#6A1B9A") {
            startVoiceHelpListener()
        }

        addBtn(if (isTelugu) "✅ I'M SAFE (సైరన్ ఆపు & SMS)" else "✅ I'M SAFE (STOP SIREN & SMS)", "#2E7D32") {
            stopSiren()
            safetyTimer?.cancel()
            sendSmsToContacts(
                if (isTelugu) "నేను ఇప్పుడు సురక్షితంగా ఉన్నాను (I'M SAFE)." else "I am SAFE now."
            )
            toast(if (isTelugu) "సైరన్ ఆగిపోయింది, I'm Safe SMS పంపబడింది" else "Siren stopped, I'm Safe SMS sent")
        }

        addBtn(if (isTelugu) "📞 ఎమర్జెన్సీ కాంటాక్ట్స్ (1-20)" else "📞 EMERGENCY CONTACTS (1-20)", "#1565C0") {
            showContactsManagerDialog()
        }

        addBtn(if (isTelugu) "📱 ఫేక్ కాల్" else "📱 FAKE CALL", "#37474F") {
            showFakeCallDialog()
        }

        addBtn(if (isTelugu) "🔦 స్ట్రోబ్ / ఫ్లాష్ లైట్" else "🔦 STROBE / FLASHLIGHT", "#37474F") {
            toggleFlashlight()
        }

        addBtn(if (isTelugu) "🎙️ వాయిస్ రికార్డ్" else "🎙️ VOICE RECORD", "#37474F") {
            toggleVoiceRecording()
        }

        addBtn(if (isTelugu) "📷 క్విక్ ఫోటో" else "📷 QUICK PHOTO", "#37474F") {
            try {
                startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
            } catch (_: Exception) {
            }
        }

        addBtn(if (isTelugu) "⏱️ సేఫ్టీ టైమర్" else "⏱️ SAFETY TIMER", "#37474F") {
            showSafetyTimerDialog()
        }

        addBtn(if (isTelugu) "🚗 వెహికల్ నోట్" else "🚗 VEHICLE NOTE", "#37474F") {
            val saved = prefs().getString("vehicle_note", "") ?: ""
            showInputDialog(
                if (isTelugu) "వెహికల్ నోట్" else "Vehicle Note",
                saved.ifEmpty { if (isTelugu) "వాహన నంబర్ / వివరాలు" else "Vehicle number / details" }
            ) { text ->
                prefs().edit().putString("vehicle_note", text).apply()
                toast(if (isTelugu) "వెహికల్ నోట్ సేవ్ అయింది" else "Vehicle note saved")
            }
        }

        addBtn(if (isTelugu) "🩺 మెడికల్ ID" else "🩺 MEDICAL ID", "#37474F") {
            val saved = prefs().getString("medical_id", "") ?: ""
            showInputDialog(
                if (isTelugu) "మెడికల్ ID" else "Medical ID",
                saved.ifEmpty { if (isTelugu) "బ్లడ్ గ్రూప్, అలర్జీలు, మందులు" else "Blood group, allergies, meds" }
            ) { text ->
                prefs().edit().putString("medical_id", text).apply()
                toast(if (isTelugu) "మెడికల్ ID సేవ్ అయింది" else "Medical ID saved")
            }
        }

        addBtn(if (isTelugu) "🆘 హెల్ప్‌లైన్ నంబర్లు" else "🆘 HELPLINE NUMBERS", "#00695C") {
            showHelplinesDialog()
        }

        addBtn(if (isTelugu) "🧮 క్యాలిక్యులేటర్ మోడ్ (PIN: 1122)" else "🧮 CALCULATOR MODE (PIN: 1122)", "#455A64") {
            showDisguisedCalculatorDialog()
        }

        addBtn(if (isTelugu) "📖 యూజర్ గైడ్" else "📖 USER GUIDE", "#455A64") {
            showUserGuideDialog()
        }

        addBtn(if (isTelugu) "📤 లొకేషన్ షేర్ (WhatsApp / SMS / Email)" else "📤 SHARE LOCATION", "#0277BD") {
            val locLink = getLocationUrl()
            val msg = if (isTelugu) "నా ఎమర్జెన్సీ లొకేషన్: $locLink" else "My emergency location: $locLink"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, msg)
            }
            startActivity(Intent.createChooser(shareIntent, "Only Alert"))
        }

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun showContactsManagerDialog() {
        val current = getSavedContacts().joinToString(", ")
        val edit = EditText(this).apply {
            setText(current)
            hint = "9876543210, 9123456789"
        }
        AlertDialog.Builder(this)
            .setTitle(if (isTelugu) "ఎమర్జెన్సీ కాంటాక్ట్స్ (కామాతో వేరు చేయండి)" else "Emergency Contacts (comma separated)")
            .setView(edit)
            .setPositiveButton(if (isTelugu) "సేవ్" else "Save") { _, _ ->
                val nums = edit.text.toString().split(",")
                saveContacts(nums)
                toast(if (isTelugu) "కాంటాక్ట్స్ సేవ్ అయ్యాయి" else "Contacts saved")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun triggerEmergencyAlert(baseMessage: String, playSiren: Boolean) {
        if (playSiren) startSiren()
        val locUrl = getLocationUrl()
        val vehicle = prefs().getString("vehicle_note", "")?.trim().orEmpty()
        val medical = prefs().getString("medical_id", "")?.trim().orEmpty()

        val extraDetails = buildString {
            if (vehicle.isNotEmpty()) append("\nVehicle: $vehicle")
            if (medical.isNotEmpty()) append("\nMedical ID: $medical")
        }

        val fullMsg = "$baseMessage\nLocation: $locUrl$extraDetails"
        sendSmsToContacts(fullMsg)
        toast(if (isTelugu) "సైరన్ + లొకేషన్ & వివరాల SMS పంపబడింది!" else "Siren + Location & details SMS sent!")
    }

    private fun sendSmsToContacts(message: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            toast(if (isTelugu) "SMS పర్మిషన్ Allow చేయండి" else "Please allow SMS permission")
            return
        }
        val smsManager = getSystemService(SmsManager::class.java)
        for (number in getSavedContacts()) {
            try {
                smsManager.sendTextMessage(number, null, message, null, null)
            } catch (_: Exception) {
            }
        }
    }

    private fun getLocationUrl(): String {
        val lm = getSystemService(LOCATION_SERVICE) as LocationManager
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val loc: Location? = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (loc != null) {
                return "https://maps.google.com/?q=${loc.latitude},${loc.longitude}"
            }
        }
        return "https://maps.google.com/?q=16.7,81.7"
    }

    private fun startSiren() {
        if (isSirenPlaying) return
        isSirenPlaying = true
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        Thread {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                while (isSirenPlaying) {
                    tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 450)
                    Thread.sleep(500)
                }
                tone.release()
            } catch (_: Exception) {
            }
        }.start()
    }

    private fun stopSiren() {
        isSirenPlaying = false
    }

    private fun toggleFlashlight() {
        try {
            val cm = getSystemService(CAMERA_SERVICE) as CameraManager
            val camId = cm.cameraIdList.firstOrNull() ?: return
            isTorchOn = !isTorchOn
            cm.setTorchMode(camId, isTorchOn)
            toast(if (isTorchOn) "Flashlight ON" else "Flashlight OFF")
        } catch (_: Exception) {
        }
    }

    private fun toggleVoiceRecording() {
        if (!isRecording) {
            try {
                val outFile = File(externalCacheDir, "only_alert_rec.3gp")
                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                    setOutputFile(outFile.absolutePath)
                    prepare()
                    start()
                }
                isRecording = true
                toast(if (isTelugu) "వాయిస్ రికార్డింగ్ ప్రారంభమైంది" else "Voice recording started")
            } catch (_: Exception) {
            }
        } else {
            try {
                mediaRecorder?.stop()
                mediaRecorder?.release()
            } catch (_: Exception) {
            }
            mediaRecorder = null
            isRecording = false
            toast(if (isTelugu) "వాయిస్ రికార్డింగ్ సేవ్ అయింది" else "Voice recording saved")
        }
    }

    private fun startVoiceHelpListener() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isTelugu) "te-IN" else Locale.getDefault())
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (isTelugu) "'Help me' లేదా 'Save me' అని చెప్పండి" else "Say 'Help me' or 'Save me'"
            )
        }
        try {
            startActivityForResult(intent, 202)
        } catch (_: Exception) {
            toast(if (isTelugu) "వాయిస్ గుర్తింపు అందుబాటులో లేదు" else "Speech recognition unavailable")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 202 && resultCode == RESULT_OK) {
            val matches = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.joinToString(" ")?.lowercase(Locale.getDefault()) ?: ""
            if (spoken.contains("help") || spoken.contains("save") || spoken.contains("సహాయం")) {
                triggerEmergencyAlert(
                    if (isTelugu) "VOICE HELP ALERT: $spoken" else "VOICE HELP ALERT: $spoken",
                    playSiren = true
                )
            } else {
                toast(spoken)
            }
        }
    }

    private fun showFakeCallDialog() {
        AlertDialog.Builder(this)
            .setTitle(if (isTelugu) "ఫేక్ కాల్" else "Fake Call")
            .setMessage(if (isTelugu) "5 సెకన్లలో నకిలీ కాల్ వస్తుంది..." else "Incoming fake call in 5 seconds...")
            .setPositiveButton("OK") { _, _ ->
                handler.postDelayed({
                    if (!isFinishing) {
                        AlertDialog.Builder(this)
                            .setTitle("Incoming Call")
                            .setMessage("Emergency Caller\n+91 98765 43210")
                            .setPositiveButton("Answer", null)
                            .setNegativeButton("Decline", null)
                            .show()
                    }
                }, 5000)
            }
            .show()
    }

    private fun showSafetyTimerDialog() {
        val options = arrayOf("5 min", "10 min", "15 min", "30 min")
        AlertDialog.Builder(this)
            .setTitle(if (isTelugu) "సేఫ్టీ టైమర్" else "Safety Timer")
            .setItems(options) { _, which ->
                val minutes = listOf(5, 10, 15, 30)[which]
                safetyTimer?.cancel()
                safetyTimer = object : CountDownTimer(minutes * 60_000L, 1000L) {
                    override fun onTick(millisUntilFinished: Long) {}
                    override fun onFinish() {
                        triggerEmergencyAlert(
                            if (isTelugu) "సేఫ్టీ టైమర్ ముగిసింది!" else "Safety timer expired!",
                            playSiren = true
                        )
                    }
                }.start()
                toast(if (isTelugu) "$minutes నిమిషాల టైమర్ స్టార్ట్ అయింది" else "$minutes min timer started")
            }
            .show()
    }

    private fun showDisguisedCalculatorDialog() {
        val edit = EditText(this).apply {
            hint = "Enter code (Secret PIN: 1122)"
        }
        AlertDialog.Builder(this)
            .setTitle("Calculator")
            .setView(edit)
            .setPositiveButton("=") { _, _ ->
                val v = edit.text.toString().trim()
                if (v == "1122") {
                    toast(if (isTelugu) "Only Alert అన్‌లాక్ అయింది" else "Only Alert Unlocked")
                } else {
                    toast("= $v")
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showHelplinesDialog() {
        val helplines = arrayOf(
            "Police: 100",
            "National Emergency: 112",
            "Women Helpline: 181",
            "Ambulance: 108"
        )
        AlertDialog.Builder(this)
            .setTitle(if (isTelugu) "హెల్ప్‌లైన్ నంబర్లు" else "Helpline Numbers")
            .setItems(helplines) { _, which ->
                dialNumber(helplines[which].substringAfter(": ").trim())
            }
            .show()
    }

    private fun showUserGuideDialog() {
        val text = if (isTelugu) {
            "1. SOS / షేక్ చేస్తే సైరన్ మోగుతుంది మరియు సేవ్ చేసిన నంబర్లకు లొకేషన్ SMS వెళ్తుంది.\n" +
                "2. ఎమర్జెన్సీ కాంటాక్ట్స్ బటన్‌లో మీ నంబర్లు (1 నుండి 20 వరకు) సేవ్ చేసుకోండి.\n" +
                "3. ఫోన్ Settings → Apps → Only Alert → Battery లో Unrestricted ఎంచుకోండి.\n" +
                "4. I'm Safe నొక్కితే సైరన్ ఆగి సురక్షిత SMS వెళ్తుంది."
        } else {
            "1. SOS / Shake plays siren and sends location SMS to saved contacts.\n" +
                "2. Add 1-20 numbers under Emergency Contacts.\n" +
                "3. Set Battery to Unrestricted in app settings.\n" +
                "4. Tap I'm Safe to stop siren and notify contacts."
        }
        AlertDialog.Builder(this)
            .setTitle(if (isTelugu) "యూజర్ గైడ్" else "User Guide")
            .setMessage(text)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showInputDialog(title: String, hintText: String, onSave: (String) -> Unit) {
        val edit = EditText(this).apply { hint = hintText }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(edit)
            .setPositiveButton(if (isTelugu) "సేవ్" else "Save") { _, _ ->
                onSave(edit.text.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
            
