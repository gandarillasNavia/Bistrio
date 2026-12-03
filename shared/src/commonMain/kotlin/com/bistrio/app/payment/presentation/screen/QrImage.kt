package com.bistrio.app.payment.presentation.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.dp
import com.bistrio.ds.theme.BistrioTheme
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import org.jetbrains.compose.resources.decodeToImageBitmap

private val QrSize = 260.dp

@OptIn(ExperimentalEncodingApi::class)
@Composable
fun QrImage(base64: String, contentDescription: String, modifier: Modifier = Modifier) {
    val bitmap = remember(base64) {
        runCatching { Base64.decode(base64.substringAfter("base64,")).decodeToImageBitmap() }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            filterQuality = FilterQuality.None,
            modifier = modifier
                .background(Color.White)
                .padding(BistrioTheme.spacing.medium)
                .size(QrSize)
        )
    }
}
