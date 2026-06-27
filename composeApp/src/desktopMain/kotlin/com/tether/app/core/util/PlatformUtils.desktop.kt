package com.tether.app.core.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.Clipboard
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

actual fun isMobilePlatform(): Boolean = false

@Composable
actual fun SystemBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // Desktop does not have a system back button
}

actual suspend fun Clipboard.setTextKmp(text: String) {
    try {
        val selection = StringSelection(text)
        Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
    } catch (e: Exception) {
        // Desktop clipboard might be unavailable in some headless environments
    }
}
