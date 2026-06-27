package com.tether.app.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.unit.dp
import com.tether.app.core.domain.model.ThemeConfig
import com.tether.app.core.domain.model.ThemeMode
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import java.awt.Color
import javax.swing.JEditorPane
import javax.swing.JScrollPane

@Composable
actual fun ReaderWebView(
    contentHtml: String,
    isWebViewMode: Boolean,
    themeConfig: ThemeConfig,
    modifier: Modifier,
    onPageLoaded: () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark =
        when (themeConfig.themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM_DEFAULT -> isSystemDark
        }
    val bgColor =
        if (isDark && themeConfig.useBlackTheme) {
            "#000000"
        } else if (isDark) {
            "#121212"
        } else {
            "#ffffff"
        }

    val javaBgColor = Color.decode(bgColor)
    // Removed redundant HTML wrapper, contentHtml is already fully styled in common module

    val isUrl = isWebViewMode
    if (isUrl) {
        val uriHandler = LocalUriHandler.current
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier.padding(32.dp).widthIn(max = 500.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Viewing Original Web Page",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "To view the full article with modern formatting, CSS, and interactive media, click the button below to open it in your system browser.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(onClick = { uriHandler.openUri(contentHtml) }) {
                        Text("Open Website")
                    }
                }
            }
        }
    } else {
        SwingPanel(
            factory = {
                val editorPane =
                    JEditorPane().apply {
                        contentType = "text/html"
                        text = contentHtml
                        isEditable = false
                        background = javaBgColor
                    }
                JScrollPane(editorPane).apply {
                    background = javaBgColor
                    viewport.background = javaBgColor
                    border = null
                }.also {
                    // Swing components initialize instantly
                    onPageLoaded()
                }
            },
            update = { scrollPane ->
                val editorPane = scrollPane.viewport.view as JEditorPane
                editorPane.background = javaBgColor
                editorPane.text = contentHtml
                scrollPane.background = javaBgColor
                scrollPane.viewport.background = javaBgColor
            },
            modifier = modifier.fillMaxSize(),
        )
    }
}
