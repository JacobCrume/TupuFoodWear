package com.jacobcrume.tupufoodwear.presentation.pages.onboarding

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import com.jacobcrume.tupufoodwear.presentation.composables.LoginScreen

@Composable
fun WelcomeScreen(onNextClick: () -> Unit) {
    LoginScreen(message = "Welcome to Tupu Food!", onNextClick = onNextClick, topContent = {
        Icon(
            modifier = Modifier.size(32.dp, 32.dp),
            imageVector = Icons.Rounded.WavingHand,
            contentDescription = "QR Code",
        )
    })
}