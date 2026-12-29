package com.alita.ai

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private var recognizer: SpeechRecognizer? = null
    private var pulse: ObjectAnimator? = null
    private lateinit var status: TextView
    private lateinit var micLabel: TextView
    private val reqMic = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val owner = Prefs.get(this).getString(Prefs.KEY_OWNER, "Sanwal") ?: "Sanwal"

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(56), dp(24), dp(40))
        }

        // Top bar: menu (left) and settings (right)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(iconButton("☰") { toast("Menu agle phase mein aayega") })
        topBar.addView(View(this), LinearLayout.LayoutParams(0, 0, 1f))
        topBar.addView(iconButton("⚙") { startActivity(Intent(this, SettingsActivity::class.java)) })
        column.add(topBar, 0)

        column.add(label("JARVIS AI", 34f, Theme.NEON_BLUE, true), 24)
        column.add(label("Ji $owner, JARVIS hazir hai", 14f, Theme.SOFT), 6)

        micLabel = label("MIC", 18f, Theme.TEXT, true).apply {
            background = box(Theme.CARD, Theme.PURPLE, 80, android.graphics.drawable.GradientDrawable.OVAL)
            setOnClickListener { toggleListening() }
        }
        column.addView(
            micLabel,
            LinearLayout.LayoutParams(dp(160), dp(160)).apply { topMargin = dp(48) }
        )

        status = label("Mic dabayen aur boliye", 14f, Theme.SOFT)
        column.add(status, 28)

        val tiles = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tiles.addView(
            button("CHAT") { status.text = "Chat screen agle phase mein aayega" },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(6), 0, dp(6), 0) }
        )
        tiles.addView(
            button("SETTINGS") { startActivity(Intent(this, SettingsActivity::class.java)) },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(6), 0, dp(6), 0) }
        )
        column.add(tiles, 40)

        val root = FrameLayout(this).apply { setBackgroundColor(Theme.BG) }
        root.addView(column, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(RgbEdgeView(this), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        setContentView(root)
    }

    private fun toggleListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), reqMic)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Is phone par speech recognition available nahi"
            return
        }
        startListening()
    }

    private fun startListening() {
        recognizer?.destroy()
        val r = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                setListening(true)
                status.text = "Sun raha hoon..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { setListening(false) }
            override fun onError(error: Int) {
                setListening(false)
                status.text = "Awaaz samajh nahi aayi (code $error)"
            }
            override fun onResults(results: Bundle?) {
                setListening(false)
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                status.text = if (text.isBlank()) "Kuch sunai nahi diya" else "Aapne kaha: $text"
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        r.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag())
            }
        )
    }

    // Urdu and Saraiki use ur-PK; English and the rest fall back to en-US.
    private fun languageTag(): String =
        when (Prefs.get(this).getString(Prefs.KEY_LANG, "English")) {
            "Urdu", "Saraiki" -> "ur-PK"
            else -> "en-US"
        }

    private fun setListening(on: Boolean) {
        micLabel.text = if (on) "LISTENING" else "MIC"
        pulse?.cancel()
        if (on) {
            pulse = ObjectAnimator.ofPropertyValuesHolder(
                micLabel,
                PropertyValuesHolder.ofFloat("scaleX", 1f, 1.12f),
                PropertyValuesHolder.ofFloat("scaleY", 1f, 1.12f)
            ).apply {
                duration = 600
                repeatCount = ObjectAnimator.INFINITE
                repeatMode = ObjectAnimator.REVERSE
                start()
            }
        } else {
            micLabel.scaleX = 1f
            micLabel.scaleY = 1f
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == reqMic && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else if (requestCode == reqMic) {
            status.text = "Mic permission zaroori hai. Settings se do."
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        pulse?.cancel()
        super.onDestroy()
    }
}
