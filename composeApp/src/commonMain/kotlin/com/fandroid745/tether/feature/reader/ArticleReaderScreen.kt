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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fandroid745.tether.core.domain.model.Article
import com.fandroid745.tether.core.domain.model.ThemeMode
import com.fandroid745.tether.core.util.rememberShareHandler
import com.fandroid745.tether.feature.settings.ThemeViewModel
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.set
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderScreen(
    article: Article,
    onToggleBookmark: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel = koinInject(),
    articleReaderViewModel: ArticleReaderViewModel = koinInject(),
) {
    val themeConfig by themeViewModel.themeConfig.collectAsStateWithLifecycle()
    val settings: ObservableSettings = koinInject()
    var isReaderMode by remember(article.id) {
        mutableStateOf(
            settings.getBoolean(
                "reader_mode_default",
                true,
            ),
        )
    }
    var isBookmarked by remember(article.id) { mutableStateOf(article.isBookmarked) }
    var fontSize by remember { mutableIntStateOf(settings.getInt("reader_font_size", 18)) }
    var showFontDialog by remember { mutableStateOf(false) }

    val shareHandler = rememberShareHandler()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    FilledIconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
        bottomBar = {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        IconButton(
                            onClick = {
                                isReaderMode = !isReaderMode
                                settings["reader_mode_default"] = isReaderMode
                            },
                        ) {
                            Icon(
                                imageVector = if (isReaderMode) Icons.Default.Language else Icons.AutoMirrored.Filled.Article,
                                contentDescription = "Toggle Reader Mode",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { },
                        ) {
                            Icon(
                                Icons.Default.FormatSize,
                                contentDescription = "Font Size",
                                tint = LocalContentColor.current,
                            )
                        }

                        IconButton(
                            onClick = {
                                isBookmarked = !isBookmarked
                                onToggleBookmark(isBookmarked)
                            },
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else LocalContentColor.current,
                            )
                        }

                        FloatingActionButton(
                            onClick = { shareHandler(article.link) },
                            modifier = Modifier.size(48.dp),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            elevation = FloatingActionButtonDefaults.elevation(0.dp),
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            val extractionState by articleReaderViewModel.extractionState.collectAsStateWithLifecycle()

            val extractedContent = (extractionState as? ExtractionState.Success)?.content
            val isExtracting = extractionState is ExtractionState.Extracting

            LaunchedEffect(isReaderMode, article.id) {
                if (isReaderMode) {
                    val localContent =
                        article.content.takeIf { !it.isNullOrBlank() } ?: article.description
                    val saveForOffline = settings.getBoolean("behavior_save_for_offline", false)
                    articleReaderViewModel.extractArticleContent(
                        article.id,
                        article.link,
                        localContent,
                        saveForOffline,
                    )
                }
            }

            val isDarkTheme =
                when (themeConfig.themeMode) {
                    ThemeMode.DARK -> true
                    ThemeMode.LIGHT -> false
                    ThemeMode.SYSTEM_DEFAULT -> isSystemInDarkTheme()
                }

            // Helper function to convert Compose Color to CSS hex
            fun Color.toCssHex(): String {
                val r = (red * 255).toInt().toString(16).padStart(2, '0')
                val g = (green * 255).toInt().toString(16).padStart(2, '0')
                val b = (blue * 255).toInt().toString(16).padStart(2, '0')
                return "#$r$g$b"
            }

            val colorScheme = MaterialTheme.colorScheme

            // Re-evaluate if OLED true
            val isOled = isDarkTheme && themeConfig.useBlackTheme
            val textColor = colorScheme.onBackground.toCssHex()
            val bgColor = if (isOled) "#000000" else colorScheme.background.toCssHex()
            val linkColor = colorScheme.primary.toCssHex()
            val codeBgColor = colorScheme.surfaceVariant.toCssHex()
            val quoteColor = colorScheme.onSurfaceVariant.toCssHex()

            val rawHtml =
                if (isReaderMode) {
                    extractedContent ?: article.content.takeIf { !it.isNullOrBlank() }
                        ?: article.description.takeIf { !it.isNullOrBlank() }
                        ?: "<p><i>This feed provided no content or summary.</i></p>"
                } else {
                    article.link
                }

            val contentHtml =
                if (isReaderMode) {
                    """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                        <style>
                            body { 
                                font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; 
                                line-height: 1.6; 
                                padding: 16px; 
                                padding-bottom: 120px;
                                color: $textColor; 
                                background-color: $bgColor; 
                                font-size: ${fontSize}px;
                                margin: 0;
                            }
                            img, iframe, video { max-width: 100%; height: auto; border-radius: 8px; margin-top: 16px; margin-bottom: 16px; }
                            a { color: $linkColor; text-decoration: none; }
                            h1, h2, h3, h4 { line-height: 1.3; margin-top: 24px; margin-bottom: 16px; }
                            p { margin-top: 0; margin-bottom: 16px; }
                            pre, code { background: $codeBgColor; padding: 4px; border-radius: 4px; overflow-x: auto; font-family: monospace; }
                            pre { padding: 12px; }
                            blockquote { border-left: 4px solid $linkColor; margin-left: 0; padding-left: 16px; color: $quoteColor; font-style: italic; }
                        </style>
                    </head>
                    <body>
                        <h1>${article.title}</h1>
                        $rawHtml
                    </body>
                    </html>
                    """.trimIndent()
                } else {
                    rawHtml
                }

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                ReaderWebView(
                    contentHtml = contentHtml,
                    isWebViewMode = !isReaderMode,
                    themeConfig = themeConfig,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .offset(x = if (isExtracting) 10000.dp else 0.dp),
                )

                if (isExtracting) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 4.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }
            }
        }

        if (showFontDialog) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showFontDialog = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .padding(bottom = 32.dp),
                ) {
                    Text(
                        text = "Text Size",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text("A", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = fontSize.toFloat(),
                            onValueChange = {
                                fontSize = it.toInt()
                                settings["reader_font_size"] = fontSize
                            },
                            valueRange = 12f..32f,
                            steps = 20,
                            modifier = Modifier.weight(1f),
                        )
                        Text("A", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}
