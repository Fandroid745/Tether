package com.tether.app.ui.reader

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.tether.app.data.network.RssFetcher
import com.tether.app.domain.ArticleExtractor
import com.tether.app.domain.model.Article
import com.tether.app.domain.model.ThemeMode
import com.tether.app.presentation.viewmodel.ThemeViewModel
import com.tether.app.utils.rememberShareHandler
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderScreen(
    article: Article,
    themeViewModel: ThemeViewModel = koinInject(),
    onToggleBookmark: (Boolean) -> Unit,
    onBackClick: () -> Unit,
) {
    val themeConfig by themeViewModel.themeConfig.collectAsState()
    val uriHandler = LocalUriHandler.current
    var isReaderMode by remember(article.id) { mutableStateOf(true) }
    var isBookmarked by remember(article.id) { mutableStateOf(article.isBookmarked) }

    val shareHandler = rememberShareHandler()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    FilledIconButton(onClick = onBackClick, modifier = Modifier.padding(start = 8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            var extractedContent by remember { mutableStateOf<String?>(null) }
            var isExtracting by remember { mutableStateOf(false) }
            var isWebViewLoading by remember { mutableStateOf(true) }
            val rssFetcher: RssFetcher = koinInject()

            val infiniteTransition = rememberInfiniteTransition()
            val rotationAngle by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
            )

            LaunchedEffect(article.id) {
                isWebViewLoading = true
                kotlinx.coroutines.delay(800) // Mask the native WebView render flash
                isWebViewLoading = false
            }

            LaunchedEffect(isReaderMode, article.id) {
                if (isReaderMode) {
                    val localContent = article.content.takeIf { !it.isNullOrBlank() } ?: article.description
                    // If the content is suspiciously short (< 500 chars), trigger full Readability extraction
                    if (localContent.length < 500 && extractedContent == null) {
                        isExtracting = true
                        try {
                            val html = rssFetcher.fetchHtml(article.link)
                            val extractor = ArticleExtractor()
                            extractedContent = extractor.extractContent(article.link, html)
                        } catch (e: Exception) {
                            extractedContent = null
                        } finally {
                            isExtracting = false
                        }
                    }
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
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .offset(x = if (isExtracting || isWebViewLoading) 10000.dp else 0.dp),
                )

                if (isExtracting || isWebViewLoading) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            progress = 0.75f,
                            modifier =
                                Modifier
                                    .size(48.dp)
                                    .rotate(rotationAngle),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 4.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }

                // Material 3 Expressive Floating Toolbar
                Surface(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilledTonalIconToggleButton(
                                checked = isReaderMode,
                                onCheckedChange = { isReaderMode = true },
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Article, contentDescription = "Reader View")
                            }
                            FilledTonalIconToggleButton(
                                checked = !isReaderMode,
                                onCheckedChange = { isReaderMode = false },
                            ) {
                                Icon(Icons.Default.Language, contentDescription = "Web View")
                            }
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
        }
    }
}
