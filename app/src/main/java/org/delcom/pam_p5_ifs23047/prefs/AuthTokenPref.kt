package org.delcom.pam_p5_ifs23047.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class AuthTokenPref(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("auth_token_prefs", Context.MODE_PRIVATE)

    // Key untuk menyimpan token
    private val AUTH_TOKEN_KEY = "AUTH_TOKEN_KEY"
    private val REFRESH_TOKEN_KEY = "REFRESH_TOKEN_KEY"

    // Menyimpan token
    fun saveAuthToken(token: String) {
        // Tambahkan commit = true agar sinkron
        sharedPreferences.edit(commit = true) {
            putString(AUTH_TOKEN_KEY, token)
        }
    }

    // Menyimpan refresh token
    fun saveRefreshToken(token: String) {
        // Tambahkan commit = true agar sinkron
        sharedPreferences.edit(commit = true) {
            putString(REFRESH_TOKEN_KEY, token)
        }
    }
    // Mengambil token
    fun getAuthToken(): String? {
        return sharedPreferences.getString(AUTH_TOKEN_KEY, null)
    }

    // Menghapus token
    fun clearAuthToken() {
        sharedPreferences.edit { remove(AUTH_TOKEN_KEY) }
    }

    // Mengambil token
    fun getRefreshToken(): String? {
        return sharedPreferences.getString(REFRESH_TOKEN_KEY, null)
    }

    // Menghapus token
    fun clearRefreshToken() {
        sharedPreferences.edit { remove(REFRESH_TOKEN_KEY) }
    }
}
