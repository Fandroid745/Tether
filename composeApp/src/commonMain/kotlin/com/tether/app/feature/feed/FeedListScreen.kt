package com.tether.app.feature.feed

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import com.tether.app.core.util.setTextKmp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tether.app.core.util.formatMillisToDateString
import com.tether.app.core.domain.model.Article
import com.tether.app.feature.feed.FeedListViewModel
import kotlinx.coroutines.launch
import newsreader.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedListScreen(
    onArticleClick: (Article) -> Unit,
    onSettingsClick: () -> Unit,
    onOpenDrawer: () -> Unit,
    onAddFeedClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedListViewModel = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var isSearchExpanded by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    Box(modifier = modifier) {
        LaunchedEffect(isSearchExpanded) {
            if (isSearchExpanded) {
                searchFocusRequester.requestFocus()
            }
        }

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

        Scaffold(
            topBar = {
                if (isSearchExpanded) {
                    TopAppBar(
                        title = {
                            TextField(
                                value = uiState.searchQuery,
                                onValueChange = { viewModel.updateSearchQuery(it) },
                                modifier = Modifier.fillMaxWidth().focusRequester(searchFocusRequester),
                                placeholder = { Text(stringResource(Res.string.search_articles)) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { 
                                isSearchExpanded = false
                                viewModel.updateSearchQuery("")
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        },
                        actions = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        }
                    )
                } else {
                    TopAppBar(
                        title = {
                            val activeTitle =
                                if (uiState.showBookmarkedOnly) {
                                    stringResource(Res.string.bookmarks)
                                } else if (uiState.selectedFeedId == null) {
                                    stringResource(Res.string.all_articles)
                                } else {
                                    uiState.feeds.find { it.id == uiState.selectedFeedId }?.title ?: ""
                                }
                            Text(activeTitle)
                        },
                        navigationIcon = {
                            IconButton(onClick = { onOpenDrawer() }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            IconButton(onClick = { isSearchExpanded = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = { viewModel.syncAllFeeds() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Sync")
                            }
                            IconButton(onClick = onSettingsClick) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        },
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddFeedClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_feed))
                }
            },
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (uiState.isLoading) {
                        CircularProgressIndicator(
                            progress = { 0.75f },
                            modifier =
                                Modifier
                                    .align(Alignment.Center)
                                    .size(48.dp)
                                    .graphicsLayer { rotationZ = rotationAngle },
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 4.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    }

                    if (uiState.articles.isEmpty() && !uiState.isLoading) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (uiState.searchQuery.isNotEmpty()) Icons.Default.Search else Icons.AutoMirrored.Filled.List,
                                contentDescription = "No articles",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text =
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        stringResource(
                                            Res.string.no_search_results,
                                        )
                                    } else {
                                        stringResource(Res.string.no_articles_found)
                                    },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text =
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        stringResource(
                                            Res.string.try_different_keyword,
                                        )
                                    } else {
                                        stringResource(Res.string.empty_state_suggestion)
                                    },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(
                                items = uiState.articles,
                                key = { it.id },
                                contentType = { "article" },
                            ) { article ->
                                ArticleItem(
                                    article = article,
                                    onClick = {
                                        viewModel.markArticleAsRead(article.id)
                                        onArticleClick(article)
                                    },
                                )
                            }
                        }
                    }

                    uiState.error?.let { errorMsg ->
                        Snackbar(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                            action = {
                                TextButton(onClick = { viewModel.clearError() }) {
                                    Text(stringResource(Res.string.dismiss))
                                }
                            },
                        ) {
                            Text(errorMsg)
                        }
                    }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleItem(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (article.isBookmarked) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Bookmarked",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp).padding(end = 4.dp),
                    )
                }
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (article.isRead) FontWeight.Normal else FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            val cleanedDescription = article.description.replace(Regex("<[^>]*>"), "").trim()
            
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatMillisToDateString(article.pubDate),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            if (cleanedDescription.isNotBlank()) {
                Text(
                    text = cleanedDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
