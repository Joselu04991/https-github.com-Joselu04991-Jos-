package com.example.data.api

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object EncryptedKeysManager {
    private const val TAG = "EncryptedKeysManager"
    private const val PREFS_FILE_NAME = "secure_keys_prefs"
    private const val KEY_API_FOOTBALL = "api_football_key"

    private fun getSharedPrefs(context: Context): SharedPreferences? {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing EncryptedSharedPreferences", e)
            null
        }
    }

    /**
     * Securely saves the custom API-Football key.
     */
    fun saveApiFootballKey(context: Context, apiKey: String) {
        val prefs = getSharedPrefs(context)
        if (prefs != null) {
            prefs.edit().putString(KEY_API_FOOTBALL, apiKey.trim()).apply()
            Log.d(TAG, "API key securely stored in EncryptedSharedPreferences")
        } else {
            // Fallback to standard SharedPreferences if Keystore/EncryptedSharedPreferences fails (older/unsupported devices)
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_API_FOOTBALL, apiKey.trim()).apply()
            Log.w(TAG, "Fallback to standard SharedPreferences for storing key")
        }
    }

    /**
     * Retrieves the saved custom API-Football key.
     */
    fun getApiFootballKey(context: Context): String? {
        val prefs = getSharedPrefs(context)
        val key = if (prefs != null) {
            prefs.getString(KEY_API_FOOTBALL, null)
        } else {
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
                .getString(KEY_API_FOOTBALL, null)
        }
        return if (key.isNullOrBlank()) null else key
    }

    /**
     * Clears the custom API-Football key.
     */
    fun clearApiFootballKey(context: Context) {
        val prefs = getSharedPrefs(context)
        if (prefs != null) {
            prefs.edit().remove(KEY_API_FOOTBALL).apply()
        } else {
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
                .edit().remove(KEY_API_FOOTBALL).apply()
        }
        Log.d(TAG, "API key cleared from secure preferences")
    }
}
