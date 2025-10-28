package com.jacobcrume.tupufoodwear.presentation

class SettingsRepository(private val settings: Settings) {
    fun getCookie(): String? = settings.cookie
    fun setCookie(value: String?) { settings.cookie = value }
    fun getQrCode(): String? = settings.qrCode
    fun setQrCode(value: String?) { settings.qrCode = value }
}

