package com.tether.app.core.util

import android.content.ClipData
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard

actual fun isMobilePlatform(): Boolean = true

@Composable
actual fun SystemBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    BackHandler(enabled = enabled, onBack = onBack)
}

actual suspend fun Clipboard.setTextKmp(text: String) {
    this.setClipEntry(
        ClipEntry(
            ClipData.newPlainText("Tether Export", text),
        ),
    )
}
