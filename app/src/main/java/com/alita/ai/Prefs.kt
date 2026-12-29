package com.alita.ai

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object Prefs {
    private const val FILE = "alita_secure_prefs"
    const val KEY_OWNER = "owner_name"
    const val KEY_LANG = "language"
    const val KEY_GEMINI = "gemini_key"
    const val KEY_ELEVEN = "elevenlabs_key"

    // Keys are stored encrypted on the device (Android Keystore).
    fun get(ctx: Context): SharedPreferences {
        val master = MasterKey.Builder(ctx)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            ctx,
            FILE,
            master,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // Never show a full key after saving.
    fun mask(key: String): String =
        if (key.length <= 4) "••••" else "••••••••" + key.takeLast(4)
}
