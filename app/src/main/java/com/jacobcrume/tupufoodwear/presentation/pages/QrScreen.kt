package com.jacobcrume.tupufoodwear.presentation.pages

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Text
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.jacobcrume.tupufoodwear.presentation.Settings
import com.jacobcrume.tupufoodwear.presentation.getQrCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun QrPage() {
    val context = LocalContext.current
    val settings = remember { Settings.getInstance(context) }
    var qrCode by remember { mutableStateOf(settings.qrCode) }
    val cookie = settings.cookie
    var isLoading by remember { mutableStateOf(qrCode.isNullOrEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    // Keep screen on while this composable is in composition
    DisposableEffect(Unit) {
        val activity = context as? android.app.Activity
        activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(cookie) {
        if (qrCode.isNullOrEmpty() && !cookie.isNullOrEmpty()) {
            isLoading = true
            try {
                val newQr = withContext(Dispatchers.IO) { getQrCode(cookie) }
                if (newQr.isNotEmpty()) {
                    settings.qrCode = newQr
                    qrCode = newQr
                } else {
                    error = "Failed to load QR code."
                }
            } catch (e: Exception) {
                error = "Error: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                isLoading = false
            }
        }
    }

    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val padding = 8.dp
    val screenWidthDp = config.screenWidthDp.dp
    val targetSizeDp: Dp = (screenWidthDp - padding * 2).coerceAtLeast(64.dp)
    val sizePx = with(density) { targetSizeDp.toPx().roundToInt() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Black),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator()
            }
            error != null -> {
                Text(error!!, color = androidx.compose.ui.graphics.Color.White)
            }
            !qrCode.isNullOrEmpty() -> {
                val qrBitmap = remember(qrCode, sizePx) {
                    generateQrBitmap(qrCode!!, sizePx)
                }
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR code",
                    modifier = Modifier.size(targetSizeDp)
                )
            }
        }
    }
}

private fun generateQrBitmap(text: String, size: Int): Bitmap {
    val writer = QRCodeWriter()
    val matrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size)
    val width = matrix.width
    val height = matrix.height
    val bmp = createBitmap(width, height)
    for (x in 0 until width) {
        for (y in 0 until height) {
            bmp[x, y] = if (matrix.get(x, y)) Color.WHITE else Color.BLACK
        }
    }
    return bmp
}