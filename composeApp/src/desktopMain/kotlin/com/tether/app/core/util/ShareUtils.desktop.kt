package com.tether.app.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

@Composable
actual fun rememberShareHandler(): (String) -> Unit {
    return remember {
        { url ->
            try {
                val stringSelection = StringSelection(url)
                Toolkit.getDefaultToolkit().systemClipboard.setContents(stringSelection, null)
            } catch (e: Exception) {
                // Ignore headless environment issues
            }
        }
    }
}
