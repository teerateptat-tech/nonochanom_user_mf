package com.nonthakorn.nonochanomapp

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val userid: Int,
    val username: String,
    val phone: String,
    val datecreate: String? = null
)

object UserSession {
    private const val PREF_NAME = "user_session"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USERNAME = "username"
    private const val KEY_PHONE = "phone"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // บันทึกข้อมูล user เมื่อ login สำเร็จ
    fun saveUserSession(context: Context, user: UserProfile) {
        getPrefs(context).edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, user.userid)
            putString(KEY_USERNAME, user.username)
            putString(KEY_PHONE, user.phone)
            apply()
        }
    }

    // ตรวจสอบว่า login แล้วหรือยัง
    fun isLoggedIn(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // ดึงข้อมูล user ที่ login อยู่
    fun getCurrentUser(context: Context): UserProfile? {
        val prefs = getPrefs(context)
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            return null
        }

        return UserProfile(
            userid = prefs.getInt(KEY_USER_ID, 0),
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            phone = prefs.getString(KEY_PHONE, "") ?: ""
        )
    }

    // ออกจากระบบ
    fun logout(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    // ดึง userid ของ user ปัจจุบัน
    fun getCurrentUserId(context: Context): Int {
        return getPrefs(context).getInt(KEY_USER_ID, 0)
    }
}