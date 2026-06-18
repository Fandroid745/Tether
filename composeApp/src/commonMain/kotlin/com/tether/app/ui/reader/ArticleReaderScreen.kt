package com.tether.app.ui.reader

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tether.app.domain.model.Article
import com.tether.app.presentation.viewmodel.ThemeViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderScreen(
    article: Article,
    themeViewModel: ThemeViewModel = koinInject(),
    onBackClick: () -> Unit
) {
    val themeConfig by themeViewModel.themeConfig.collectAsState()
    val uriHandler = LocalUriHandler.current
    var isReaderMode by remember(article.id) { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = article.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    ) 
                },
                navigationIcon = {
                    FilledIconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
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
                    IconButton(onClick = { uriHandler.openUri(article.link) }) {
                        Icon(Icons.Default.Share, contentDescription = "Open in Browser")
                    }
                }
            )
        }
    ) { padding ->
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

            val contentHtml = if (isReaderMode) {
                extractedContent ?: article.content.takeIf { !it.isNullOrBlank() }
                    ?: article.description.takeIf { !it.isNullOrBlank() }
                    ?: "<p><i>This feed provided no content or summary.</i></p>"
            } else {
                article.link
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
