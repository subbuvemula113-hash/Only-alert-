package com.onlyalert.safety

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object PrefsManager {
    private const val PREF_NAME = "OnlyAlertPrefs"
    private const val KEY_CONTACTS = "emergency_contacts_json"
    private const val KEY_LANG = "app_lang"
    private const val MAX_CONTACTS = 20

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANG, "te") ?: "te"
    }

    fun setLanguage(context: Context, langCode: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, langCode).apply()
    }

    fun getContacts(context: Context): List<EmergencyContact> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CONTACTS, "[]") ?: "[]"
        val result = mutableListOf<EmergencyContact>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until minOf(arr.length(), MAX_CONTACTS)) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name", "Contact").trim()
                val phone = obj.optString("phone", "").trim()
                if (phone.isNotEmpty()) {
                    result.add(EmergencyContact(name.ifEmpty { "Contact" }, phone))
                }
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveContacts(context: Context, contacts: List<EmergencyContact>): Boolean {
        if (contacts.size > MAX_CONTACTS) return false
        val arr = JSONArray()
        for (c in contacts.take(MAX_CONTACTS)) {
            val cleanPhone = c.phone.replace(Regex("[^0-9+]"), "").trim()
            if (cleanPhone.isNotEmpty()) {
                val obj = JSONObject()
                obj.put("name", c.name.trim().ifEmpty { "Contact" })
                obj.put("phone", cleanPhone)
                arr.put(obj)
            }
        }
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CONTACTS, arr.toString()).apply()
        return true
    }

    fun addContact(context: Context, name: String, phone: String): Pair<Boolean, String> {
        val current = getContacts(context).toMutableList()
        if (current.size >= MAX_CONTACTS) {
            return Pair(false, "గరిష్టంగా 20 కాంటాక్ట్స్ మాత్రమే సేవ్ చేయగలరు / Maximum 20 contacts allowed")
        }
        val cleanPhone = phone.replace(Regex("[^0-9+]"), "").trim()
        val digitsOnly = cleanPhone.replace(Regex("[^0-9]"), "")
        if (digitsOnly.length < 10 || digitsOnly.length > 15) {
            return Pair(false, "సరైన ఫోన్ నంబర్ ఇవ్వండి / Enter a valid phone number")
        }
        current.add(EmergencyContact(name.trim().ifEmpty { "Contact" }, cleanPhone))
        saveContacts(context, current)
        return Pair(true, "సేవ్ అయింది / Saved")
    }

    fun removeContactAt(context: Context, index: Int) {
        val current = getContacts(context).toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            saveContacts(context, current)
        }
    }
}
