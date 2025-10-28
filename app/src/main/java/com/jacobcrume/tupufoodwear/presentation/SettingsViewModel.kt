package com.jacobcrume.tupufoodwear.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    private val _cookie = MutableStateFlow(repository.getCookie())
    val cookie: StateFlow<String?> = _cookie.asStateFlow()

    private val _qrCode = MutableStateFlow(repository.getQrCode())
    val qrCode: StateFlow<String?> = _qrCode.asStateFlow()

    fun setCookie(value: String?) {
        repository.setCookie(value)
        _cookie.value = value
    }

    fun setQrCode(value: String?) {
        repository.setQrCode(value)
        _qrCode.value = value
    }
}

