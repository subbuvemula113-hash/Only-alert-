package com.onlyalert.safety

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvAppTitle: TextView
    private lateinit var btnToggleLang: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvCountdown: TextView
    private lateinit var btnSos: Button
    private lateinit var btnCancelSos: Button
    private lateinit var btnManageContacts: Button
    private lateinit var btnPermissionsCheck: Button
    private lateinit var tvContactsSummary: TextView
    private lateinit var tvLocationSummary: TextView

    private val permissionRequestCode = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAppTitle = findViewById(R.id.tvAppTitle)
        btnToggleLang = findViewById(R.id.btnToggleLang)
        tvStatus = findViewById(R.id.tvStatus)
        tvCountdown = findViewById(R.id.tvCountdown)
        btnSos = findViewById(R.id.btnSos)
        btnCancelSos = findViewById(R.id.btnCancelSos)
        btnManageContacts = findViewById(R.id.btnManageContacts)
        btnPermissionsCheck = findViewById(R.id.btnPermissionsCheck)
        tvContactsSummary = findViewById(R.id.tvContactsSummary)
        tvLocationSummary = findViewById(R.id.tvLocationSummary)

        applyLanguageTexts()
        refreshSummaryUi()

        btnToggleLang.setOnClickListener {
            val nextLang = if (PrefsManager.getLanguage(this) == "te") "en" else "te"
            PrefsManager.setLanguage(this, nextLang)
            applyLanguageTexts()
            refreshSummaryUi()
            startProtectionService()
        }

        btnSos.setOnClickListener {
            tvCountdown.text = ""
            SosAlertManager.triggerSosImmediately(this)
            val isTe = PrefsManager.getLanguage(this) != "en"
            tvStatus.text = if (isTe) "🚨 SOS యాక్టివ్ — సైరన్ & SMS అలర్ట్!" else "🚨 SOS ACTIVE — SIREN & SMS ALERT!"
            Toast.makeText(
                this,
                if (isTe) "🚨 SOS అలర్ట్ ప్రారంభమైంది!" else "🚨 SOS Alert triggered!",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnCancelSos.setOnClickListener {
            SosAlertManager.cancelAllSos(this)
            tvCountdown.text = ""
            applyLanguageTexts()
            val isTe = PrefsManager.getLanguage(this) != "en"
            Toast.makeText(
                this,
                if (isTe) "SOS ఆపివేయబడింది" else "SOS Cancelled",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnManageContacts.setOnClickListener {
            showContactsDialog()
        }

        btnPermissionsCheck.setOnClickListener {
            requestAllRequiredPermissions()
            requestBatteryOptimizationExemption()
            startProtectionService()
        }

        requestAllRequiredPermissions()
        requestBatteryOptimizationExemption()
        startProtectionService()

        handleIncomingShakeIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIncomingShakeIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        refreshSummaryUi()
    }

    private fun handleIncomingShakeIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(OnlyAlertForegroundService.EXTRA_SHAKE_TRIGGERED, false) == true) {
            val isTe = PrefsManager.getLanguage(this) != "en"
            tvStatus.text = if (isTe) "📳 షేక్ గుర్తించబడింది! 5 సెకన్లలో SOS..." else "📳 Shake detected! SOS in 5 seconds..."
            SosAlertManager.startCountdown(
                context = this,
                onTick = { secondsLeft ->
                    runOnUiThread {
                        tvCountdown.text = if (secondsLeft > 0) "${secondsLeft}s" else ""
                    }
                },
                onTriggered = {
                    runOnUiThread {
                        tvCountdown.text = ""
                        tvStatus.text = if (isTe) "🚨 SOS యాక్టివ్ — SMS పంపబడింది!" else "🚨 SOS ACTIVE — SMS SENT!"
                    }
                }
            )
        }
    }

    private fun applyLanguageTexts() {
        val isTe = PrefsManager.getLanguage(this) != "en"
        tvAppTitle.text = if (isTe) "🛡️ Only Alert" else "🛡️ Only Alert"
        btnToggleLang.text = if (isTe) "English" else "తెలుగు"
        if (!SosAlertManager.isCountdownActive) {
            tvStatus.text = if (isTe) {
                "సిద్ధంగా ఉంది — 3 సార్లు షేక్ చేయండి లేదా SOS నొక్కండి"
            } else {
                "Ready — Shake 3 times or press SOS"
            }
        }
        btnSos.text = "SOS"
        btnCancelSos.text = if (isTe) "CANCEL SOS / ఆపండి" else "CANCEL SOS"
        btnManageContacts.text = if (isTe) "ఎమర్జెన్సీ కాంటాక్ట్స్ (1–20)" else "Emergency Contacts (1–20)"
        btnPermissionsCheck.text = if (isTe) {
            "అనుమతులు & బ్యాటరీ సెట్టింగ్స్"
        } else {
            "Permissions & Battery Settings"
        }
    }

    private fun refreshSummaryUi() {
        val isTe = PrefsManager.getLanguage(this) != "en"
        val count = PrefsManager.getContacts(this).size
        tvContactsSummary.text = if (isTe) {
            "సేవ్ చేసిన ఎమర్జెన్సీ కాంటాక్ట్స్: $count / 20"
        } else {
            "Saved Emergency Contacts: $count / 20"
        }
        val locLink = LocationHelper.getCurrentLocationLink(this)
        tvLocationSummary.text = if (isTe) {
            "GPS లొకేషన్: $locLink"
        } else {
            "GPS Location: $locLink"
        }
    }

    private fun startProtectionService() {
        val svcIntent = Intent(this, OnlyAlertForegroundService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(svcIntent)
            } else {
                startService(svcIntent)
            }
        } catch (_: Exception) {
        }
    }

    private fun requestAllRequiredPermissions() {
        val needed = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_CONTACTS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), permissionRequestCode)
        }
    }

    private fun requestBatteryOptimizationExemption() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun showContactsDialog() {
        val isTe = PrefsManager.getLanguage(this) != "en"
        val currentList = PrefsManager.getContacts(this)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 20, 36, 12)
        }

        val etName = EditText(this).apply {
            hint = if (isTe) "పేరు (ఉదా: అమ్మ, నాన్న)" else "Name (e.g. Mom, Dad)"
        }
        val etPhone = EditText(this).apply {
            hint = if (isTe) "ఫోన్ నంబర్ (ఉదా: 9876543210)" else "Phone number (e.g. 9876543210)"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }

        val listInfo = TextView(this).apply {
            text = if (currentList.isEmpty()) {
                if (isTe) "ఇంకా కాంటాక్ట్స్ లేవు (${currentList.size}/20)" else "No contacts yet (${currentList.size}/20)"
            } else {
                val lines = currentList.mapIndexed { idx, c -> "${idx + 1}. ${c.name} - ${c.phone}" }.joinToString("\n")
                "${if (isTe) "సేవ్ అయినవి" else "Saved"} (${currentList.size}/20):\n$lines"
            }
            setPadding(0, 12, 0, 0)
        }

        container.addView(etName)
        container.addView(etPhone)
        container.addView(listInfo)

        AlertDialog.Builder(this)
            .setTitle(if (isTe) "కాంటాక్ట్స్ జోడించండి (గరిష్టం 20)" else "Add Contact (Max 20)")
            .setView(container)
            .setPositiveButton(if (isTe) "సేవ్ చేయండి" else "Save") { _, _ ->
                val (ok, msg) = PrefsManager.addContact(this, etName.text.toString(), etPhone.text.toString())
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                refreshSummaryUi()
                if (ok) showContactsDialog()
            }
            .setNeutralButton(if (isTe) "చివరిది తొలగించు" else "Remove Last") { _, _ ->
                val list = PrefsManager.getContacts(this)
                if (list.isNotEmpty()) {
                    PrefsManager.removeContactAt(this, list.lastIndex)
                    Toast.makeText(this, if (isTe) "తొలగించబడింది" else "Removed", Toast.LENGTH_SHORT).show()
                    refreshSummaryUi()
                }
            }
            .setNegativeButton(if (isTe) "మూసివేయి" else "Close", null)
            .show()
    }
}
