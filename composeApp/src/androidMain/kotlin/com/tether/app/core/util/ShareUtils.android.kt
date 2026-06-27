package com.tether.app.core.util

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberShareHandler(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { url ->
            val intent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, url)
                }
            val chooser = Intent.createChooser(intent, "Share Article")
            context.startActivity(chooser)
        }
    }
}
