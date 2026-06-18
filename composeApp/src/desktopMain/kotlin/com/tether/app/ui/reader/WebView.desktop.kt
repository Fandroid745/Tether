package com.tether.app.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.unit.dp
import javax.swing.JEditorPane
import javax.swing.JScrollPane

import com.tether.app.domain.model.ThemeConfig

@Composable
actual fun ReaderWebView(
    contentHtml: String,
    isWebViewMode: Boolean,
    themeConfig: ThemeConfig,
    modifier: Modifier
) {
    val (bgColor, textColor) = when (themeConfig) {
        ThemeConfig.LIGHT -> "#ffffff" to "#1c1b1f"
        ThemeConfig.DARK -> "#121212" to "#e6e1e5"
        ThemeConfig.OLED -> "#000000" to "#ffffff"
    }

    val linkColor = when (themeConfig) {
        ThemeConfig.LIGHT -> "#6750a4"
        else -> "#d0bcff"
    }

    val javaBgColor = java.awt.Color.decode(bgColor)
    val javaTextColor = java.awt.Color.decode(textColor)

    val styledHtml = """
        <html>
        <head>
            <style>
                body {
                    font-family: sans-serif;
                    line-height: 1.6;
                    padding: 16px;
                    color: $textColor;
                    background-color: $bgColor;
                }
                a {
                    color: $linkColor;
                }
                img {
                    max-width: 100%;
                    height: auto;
                }
            </style>
        </head>
        <body>
            $contentHtml
        </body>
        </html>
    """.trimIndent()

    val isUrl = isWebViewMode
    if (isUrl) {
        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Card(
                modifier = Modifier.padding(32.dp).widthIn(max = 500.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Viewing Original Web Page",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "To view the full article with modern formatting, CSS, and interactive media, click the button below to open it in your system browser.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
                val editorPane = JEditorPane().apply {
                    contentType = "text/html"
                    text = styledHtml
                    isEditable = false
                    background = javaBgColor
                    foreground = javaTextColor
                }
                JScrollPane(editorPane).apply {
                    background = javaBgColor
                    viewport.background = javaBgColor
                    border = null
                }
            },
            update = { scrollPane ->
                val editorPane = scrollPane.viewport.view as JEditorPane
                editorPane.background = javaBgColor
                editorPane.foreground = javaTextColor
                editorPane.text = styledHtml
                scrollPane.background = javaBgColor
                scrollPane.viewport.background = javaBgColor
            },
            modifier = modifier.fillMaxSize()
        )
    }
}
