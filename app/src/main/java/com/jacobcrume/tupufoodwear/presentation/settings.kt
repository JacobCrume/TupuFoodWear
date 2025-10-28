package com.jacobcrume.tupufoodwear.presentation

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class Settings private constructor(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)

    var cookie: String?
        get() = prefs.getString("cookie", null)
        set(value) {
            prefs.edit {
                if (value != null) putString("cookie", value)
                else remove("cookie")
            }
        }

    var qrCode: String?
        get() = prefs.getString("qrCode", null)
        set(value) {
            prefs.edit {
                if (value != null) putString("qrCode", value)
                else remove("qrCode")
            }
        }

    companion object {
        @Volatile
        private var instance: Settings? = null

        fun getInstance(context: Context): Settings =
            instance ?: synchronized(this) {
                instance ?: Settings(context.applicationContext).also { instance = it }
            }
    }
}
