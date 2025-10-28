package com.jacobcrume.tupufoodwear.presentation.pages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacobcrume.tupufoodwear.presentation.Meal
import com.jacobcrume.tupufoodwear.presentation.Settings
import com.jacobcrume.tupufoodwear.presentation.getMenu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class HomeViewModel(
    private val settings: Settings
) : ViewModel() {
    private val _meals = MutableStateFlow<List<Meal>?>(null)
    val meals: StateFlow<List<Meal>?> = _meals

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchMenu()
    }

    fun fetchMenu() {
        if (settings.cookie.isNullOrEmpty()) {
            _meals.value = emptyList()
            _isLoading.value = false
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _meals.value = getMenu(
                dateTime = LocalDateTime.now(),
                cookie = settings.cookie ?: "",
            )
            _isLoading.value = false
        }
    }
}

