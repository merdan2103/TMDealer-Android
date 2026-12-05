package com.tmdealer.android.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureTokenStore(context: Context) {
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "tmdealer_secure_session",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun read(): String? = preferences.getString("access_token", null)

    fun readRefresh(): String? = preferences.getString("refresh_token", null)

    fun save(accessToken: String, refreshToken: String) {
        preferences.edit()
            .putString("access_token", accessToken)
            .putString("refresh_token", refreshToken)
            .apply()
    }

    fun clear() {
        preferences.edit()
            .remove("access_token")
            .remove("refresh_token")
            .apply()
    }
}
