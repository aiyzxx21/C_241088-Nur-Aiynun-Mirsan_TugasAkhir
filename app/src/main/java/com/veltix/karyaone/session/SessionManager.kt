
package com.veltix.karyaone.session

import android.content.Context
import android.content.SharedPreferences
import com.veltix.karyaone.model.User

class SessionManager(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    companion object {
        private const val PREF_NAME = "KaryaOneSession"

        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
    }

    // Menyimpan sesi setelah login berhasil
    fun saveLogin(user: User) {
        preferences.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putLong(KEY_USER_ID, user.idUser)
            putString(KEY_USER_NAME, user.nama)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_ROLE, user.role)
            apply()
        }
    }

    // Memeriksa status login
    fun isLoggedIn(): Boolean {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // Mengambil ID pengguna
    fun getUserId(): Long {
        return preferences.getLong(KEY_USER_ID, -1L)
    }

    // Mengambil nama pengguna
    fun getUserName(): String {
        return preferences.getString(KEY_USER_NAME, "") ?: ""
    }

    // Mengambil email pengguna
    fun getUserEmail(): String {
        return preferences.getString(KEY_USER_EMAIL, "") ?: ""
    }

    // Mengambil role pengguna
    fun getUserRole(): String {
        return preferences.getString(KEY_USER_ROLE, "") ?: ""
    }

    // Memperbarui nama dan email pada sesi aktif
    fun updateUserProfile(nama: String, email: String) {
        preferences.edit().apply {
            putString(KEY_USER_NAME, nama)
            putString(KEY_USER_EMAIL, email)
            apply()
        }
    }

    // Menghapus sesi ketika logout
    fun logout() {
        preferences.edit().clear().apply()
    }
}
