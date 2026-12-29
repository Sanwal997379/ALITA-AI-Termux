package com.alita.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class SettingsActivity : Activity() {

    private data class Perm(val name: String, val on: Boolean, val action: String)

    private lateinit var prefs: SharedPreferences
    private lateinit var geminiStatus: TextView
    private lateinit var elevenStatus: TextView
    private lateinit var langStatus: TextView
    private lateinit var permBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs.get(this)

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(40), dp(20), dp(40))
        }
        column.add(label("SETTINGS", 26f, Theme.NEON_BLUE, true), 0)

        // Owner name
        column.add(label("Owner naam (sir / boss / Sanwal)", 14f, Theme.SOFT), 24)
        val nameField = field("Naam likhein").apply {
            setText(prefs.getString(Prefs.KEY_OWNER, "Sanwal"))
        }
        column.add(nameField, 8)
        column.add(button("Naam Save karo") {
            val n = nameField.text.toString().trim().ifEmpty { "Sanwal" }
            prefs.edit().putString(Prefs.KEY_OWNER, n).apply()
            toast("Naam save ho gaya: $n")
        }, 8)

        // Language
        column.add(label("Language", 16f, Theme.NEON_BLUE, true), 28)
        langStatus = label("", 13f, Theme.SOFT)
        column.add(langStatus, 6)
        column.add(
            hrow(
                button("English") { saveLanguage("English") },
                button("Urdu") { saveLanguage("Urdu") },
                button("Saraiki") { saveLanguage("Saraiki") }
            ),
            8
        )

        // Gemini key
        column.add(label("Gemini API Key", 16f, Theme.NEON_BLUE, true), 28)
        geminiStatus = label("", 13f, Theme.SOFT)
        column.add(geminiStatus, 6)
        val geminiField = field("Gemini key paste karein", secret = true)
        column.add(geminiField, 8)
        column.add(
            hrow(
                button("Save") { saveKey(Prefs.KEY_GEMINI, geminiField) },
                button("Delete") { deleteKey(Prefs.KEY_GEMINI) }
            ),
            8
        )

        // ElevenLabs key
        column.add(label("ElevenLabs API Key", 16f, Theme.NEON_BLUE, true), 28)
        elevenStatus = label("", 13f, Theme.SOFT)
        column.add(elevenStatus, 6)
        val elevenField = field("ElevenLabs key paste karein", secret = true)
        column.add(elevenField, 8)
        column.add(
            hrow(
                button("Save") { saveKey(Prefs.KEY_ELEVEN, elevenField) },
                button("Delete") { deleteKey(Prefs.KEY_ELEVEN) }
            ),
            8
        )

        // Permissions
        column.add(label("Permissions", 16f, Theme.NEON_BLUE, true), 28)
        permBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        column.add(permBox, 8)
        column.add(button("App ki sab permissions kholo") {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(android.net.Uri.fromParts("package", packageName, null))
            )
        }, 12)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Theme.BG)
            addView(column)
        })
        refreshLanguage()
    }

    override fun onResume() {
        super.onResume()
        refreshKeys()
        refreshPermissions()
    }

    private fun saveLanguage(lang: String) {
        prefs.edit().putString(Prefs.KEY_LANG, lang).apply()
        refreshLanguage()
        toast("Language: $lang")
    }

    private fun refreshLanguage() {
        langStatus.text = "Current: ${prefs.getString(Prefs.KEY_LANG, "English")}"
    }

    private fun saveKey(name: String, field: EditText) {
        val value = field.text.toString().trim()
        if (value.isEmpty()) {
            toast("Key khali hai")
            return
        }
        prefs.edit().putString(name, value).apply()
        field.setText("")
        refreshKeys()
        toast("Key save ho gayi")
    }

    private fun deleteKey(name: String) {
        prefs.edit().remove(name).apply()
        refreshKeys()
        toast("Key delete ho gayi")
    }

    private fun refreshKeys() {
        geminiStatus.text = keyStatus(Prefs.KEY_GEMINI)
        elevenStatus.text = keyStatus(Prefs.KEY_ELEVEN)
    }

    private fun keyStatus(name: String): String {
        val v = prefs.getString(name, null)
        return if (v == null) "Abhi save nahi hui" else "Saved: ${Prefs.mask(v)}"
    }

    private fun granted(permission: String): Boolean =
        checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun refreshPermissions() {
        permBox.removeAllViews()
        val rows = listOf(
            Perm("Microphone", granted(Manifest.permission.RECORD_AUDIO), Settings.ACTION_APPLICATION_DETAILS_SETTINGS),
            Perm("Contacts", granted(Manifest.permission.READ_CONTACTS), Settings.ACTION_APPLICATION_DETAILS_SETTINGS),
            Perm(
                "Notifications",
                if (Build.VERSION.SDK_INT >= 33) granted(Manifest.permission.POST_NOTIFICATIONS) else true,
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            ),
            Perm("Display over other apps", Settings.canDrawOverlays(this), Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
        )
        for (p in rows) {
            val statusText = if (p.on) "ON" else "OFF"
            val color = if (p.on) Color.parseColor("#00FFB4") else Color.parseColor("#FF6B6B")
            val nameView = label(p.name, 14f, Theme.TEXT).apply { gravity = Gravity.START or Gravity.CENTER_VERTICAL }
            val statusView = label(statusText, 14f, color, true)
            val openBtn = button("Kholo") {
                startActivity(Intent(p.action))
            }
            permBox.add(hrow(nameView, statusView, openBtn), 6)
        }
    }
}
