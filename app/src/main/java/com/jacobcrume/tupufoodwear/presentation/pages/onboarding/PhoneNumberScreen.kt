package com.jacobcrume.tupufoodwear.presentation.pages.onboarding

import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.input.RemoteInputIntentHelper
import androidx.wear.input.wearableExtender
import com.jacobcrume.tupufoodwear.presentation.composables.LoginScreen
import com.jacobcrume.tupufoodwear.presentation.sendAuthCode
import kotlinx.coroutines.launch
import kotlin.text.isDigit

@Composable
fun PhoneNumberScreen(onNextClick: (phoneNumber: String) -> Unit) {
    // A variable to store the received text in
    var userInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // A key to identify the text we are receiving when coming back from the remote input
    val inputTextKey = "input_text"

    val remoteInputs: List<RemoteInput> = listOf(
        RemoteInput.Builder(inputTextKey)
            .setLabel("Select an input method")
            .wearableExtender {
                setEmojisAllowed(false)
                setInputActionType(EditorInfo.IME_ACTION_GO)
            }.build()
    )

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        it.data?.let { data ->
            // Get all the results
            val results: Bundle = RemoteInput.getResultsFromIntent(data)
            // Use the inputTextKey to select the input we are interested in
            val newInputText: CharSequence? = results.getCharSequence(inputTextKey)
            // Save the text to our variable as a string. Ensure to handle the null case
            userInput = newInputText?.toString() ?: ""
            isError = userInput.isNotEmpty() && !userInput.all { it.isDigit() }
        }
    }

    val intent: Intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
    RemoteInputIntentHelper.putRemoteInputsExtra(intent, remoteInputs)

    LoginScreen(
        message = "Enter your phone number",
        subMessage = if (isError) "Please enter numbers only" else userInput,
        subMessageColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
        nextEnabled = userInput.isNotEmpty() && !isError,
        onNextClick = {
            coroutineScope.launch {
                sendAuthCode(userInput)
                onNextClick(userInput)
            }
        },
    ) {
        FilledIconButton(
            onClick = { launcher.launch(intent) },
        ) {
            Icon(Icons.Rounded.Keyboard, contentDescription = "Keyboard")
        }
    }
}