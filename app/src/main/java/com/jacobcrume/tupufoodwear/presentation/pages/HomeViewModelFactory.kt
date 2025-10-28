package com.jacobcrume.tupufoodwear.presentation.pages

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jacobcrume.tupufoodwear.presentation.Settings

class HomeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(Settings.getInstance(context)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

