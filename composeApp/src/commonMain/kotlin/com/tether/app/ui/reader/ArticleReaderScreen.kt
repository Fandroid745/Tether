package com.tether.app.ui.reader

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import com.tether.app.domain.model.Article
import com.tether.app.domain.model.ThemeConfig
import com.tether.app.presentation.viewmodel.ThemeViewModel
import com.tether.app.utils.rememberShareHandler
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderScreen(
    article: Article,
    themeViewModel: ThemeViewModel = koinInject(),
    onToggleBookmark: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val themeConfig by themeViewModel.themeConfig.collectAsState()
    val uriHandler = LocalUriHandler.current
    var isReaderMode by remember(article.id) { mutableStateOf(true) }
    var isBookmarked by remember(article.id) { mutableStateOf(article.isBookmarked) }

    val shareHandler = rememberShareHandler()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            var extractedContent by remember { mutableStateOf<String?>(null) }
            var isExtracting by remember { mutableStateOf(false) }
            val rssFetcher: com.tether.app.data.network.RssFetcher = koinInject()
            
            LaunchedEffect(isReaderMode, article.id) {
                if (isReaderMode) {
                    val localContent = article.content.takeIf { !it.isNullOrBlank() } ?: article.description
                    // If the content is suspiciously short (< 500 chars), trigger full Readability extraction
                    if (localContent.length < 500 && extractedContent == null) {
                        isExtracting = true
                        try {
                            val html = rssFetcher.fetchHtml(article.link)
                            val extractor = com.tether.app.domain.ArticleExtractor()
                            extractedContent = extractor.extractContent(article.link, html)
                        } catch (e: Exception) {
                            extractedContent = null
                        } finally {
                            isExtracting = false
                        }
                    }
                }
            }

            val isDarkTheme = when (themeConfig.themeMode) {
                com.tether.app.domain.model.ThemeMode.DARK -> true
                com.tether.app.domain.model.ThemeMode.LIGHT -> false
                com.tether.app.domain.model.ThemeMode.SYSTEM_DEFAULT -> isSystemInDarkTheme()
            }
            
            // Re-evaluate if OLED true
            val isOled = isDarkTheme && themeConfig.useBlackTheme
            val textColor = if (isDarkTheme) "#E2E2E2" else "#1A1C18"
            val bgColor = if (isOled) "#000000" else if (isDarkTheme) "#121311" else "#FCFDF6"
            val linkColor = if (isDarkTheme) "#9DCC96" else "#386634"
            val codeBgColor = if (isDarkTheme) "#2A2D2A" else "#E5EBE0"
            val quoteColor = if (isDarkTheme) "#A0A0A0" else "#555555"

            val rawHtml = if (isReaderMode) {
                extractedContent ?: article.content.takeIf { !it.isNullOrBlank() }
                    ?: article.description.takeIf { !it.isNullOrBlank() }
                    ?: "<p><i>This feed provided no content or summary.</i></p>"
            } else {
                article.link
            }

            val contentHtml = if (isReaderMode) {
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
                            font-size: 18px;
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
                    modifier = Modifier.fillMaxSize()
                )
                if (isExtracting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Material 3 Expressive Floating Toolbar
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilledTonalIconToggleButton(
                                checked = isReaderMode,
                                onCheckedChange = { isReaderMode = true }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Article, contentDescription = "Reader View")
                            }
                            FilledTonalIconToggleButton(
                                checked = !isReaderMode,
                                onCheckedChange = { isReaderMode = false }
                            ) {
                                Icon(Icons.Default.Language, contentDescription = "Web View")
                            }
                        }

                        IconButton(
                            onClick = {
                                isBookmarked = !isBookmarked
                                onToggleBookmark(isBookmarked)
                            }
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else LocalContentColor.current
                            )
                        }

                        FloatingActionButton(
                            onClick = { shareHandler(article.link) },
                            modifier = Modifier.size(48.dp),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            elevation = FloatingActionButtonDefaults.elevation(0.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
            }
            if (isReaderMode && article.content.isNullOrBlank()) {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "This feed only provides a summary or description.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FilledTonalButton(onClick = { isReaderMode = false }) {
                                Text("Load Web View")
                            }
                            OutlinedButton(onClick = { uriHandler.openUri(article.link) }) {
                                Text("Open in Browser")
                            }
                        }
                    }
                }
            }
        }
    }
}
