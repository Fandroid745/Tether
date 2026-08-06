/*
 *
 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 *  *
 *  *  This program is free software; you can redistribute it and/or modify it under
 *  *  the terms of the GNU General Public License as published by the Free Software
 *  *  Foundation; either version 3 of the License, or (at your option) any later
 *  *  version.
 *  *
 *  *  This program is distributed in the hope that it will be useful, but WITHOUT ANY
 *  *  WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 *  *  PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *  *
 *  *  You should have received a copy of the GNU General Public License along with
 *  *  this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package com.fandroid745.tether.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fandroid745.tether.core.domain.model.ThemeConfig
import com.fandroid745.tether.core.domain.model.ThemeMode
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
        // JEditorPane only supports HTML 3.2. Unsupported HTML5 tags can cause truncation.
        val sanitizedHtml = contentHtml
            .replace(Regex("(?i)</?(figure|picture|svg|nav|aside|header|footer|main|article|section|path|g)[^>]*>"), "")
            .replace(Regex("(?i)<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), "")
            
        SwingPanel(
            factory = {
                val editorPane =
                    JEditorPane().apply {
                        contentType = "text/html"
                        text = sanitizedHtml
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
                editorPane.text = sanitizedHtml
                scrollPane.background = javaBgColor
                scrollPane.viewport.background = javaBgColor
            },
            modifier = modifier.fillMaxSize(),
        )
    }
}
