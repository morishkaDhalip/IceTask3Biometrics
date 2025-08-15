package com.fake.myapplication2

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SecurePrefs {
    private const val FILE = "secure_prefs"
    private const val KEY_ENABLE_BIOMETRIC = "enable_biometric"
    private const val KEY_UNLOCK_TOKEN = "unlock_token"

    private fun prefs(ctx: Context) = EncryptedSharedPreferences.create(
        ctx,
        FILE,
        MasterKey.Builder(ctx).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun setBiometricEnabled(ctx: Context, enabled: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_ENABLE_BIOMETRIC, enabled).apply()
    }
    fun isBiometricEnabled(ctx: Context) = prefs(ctx).getBoolean(KEY_ENABLE_BIOMETRIC, false)

    fun saveUnlockToken(ctx: Context, token: String) {
        prefs(ctx).edit().putString(KEY_UNLOCK_TOKEN, token).apply()
    }
    fun getUnlockToken(ctx: Context) = prefs(ctx).getString(KEY_UNLOCK_TOKEN, null)
    fun clear(ctx: Context) { prefs(ctx).edit().clear().apply() }
}