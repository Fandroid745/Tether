package com.tether.app.ui.feed

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tether.app.domain.model.Article
import com.tether.app.presentation.viewmodel.FeedListViewModel
import kotlinx.coroutines.launch
import newsreader.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedListScreen(
    viewModel: FeedListViewModel = koinInject(),
    onArticleClick: (Article) -> Unit,
    onSettingsClick: () -> Unit,
    onDiscoverClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var showAddFeedDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var opmlExportContent by remember { mutableStateOf("") }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .width(320.dp)
                            .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(Res.string.app_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        item {
                            NavigationDrawerItem(
                                icon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.List,
                                        contentDescription = stringResource(Res.string.all_articles),
                                    )
                                },
                                label = { Text(stringResource(Res.string.all_articles)) },
                                selected = uiState.selectedFeedId == null && !uiState.showBookmarkedOnly,
                                onClick = {
                                    viewModel.selectFeed(null)
                                    scope.launch { drawerState.close() }
                                },
                            )
                        }

                        item {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Outlined.BookmarkBorder, contentDescription = stringResource(Res.string.bookmarks)) },
                                label = { Text(stringResource(Res.string.bookmarks)) },
                                selected = uiState.showBookmarkedOnly,
                                onClick = {
                                    viewModel.showBookmarks()
                                    scope.launch { drawerState.close() }
                                },
                            )
                        }

                        item {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                text = stringResource(Res.string.subscriptions),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }

                        items(
                            items = uiState.feeds,
                            key = { it.id },
                            contentType = { "feed" },
                        ) { feed ->
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = feed.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                selected = uiState.selectedFeedId == feed.id && !uiState.showBookmarkedOnly,
                                onClick = {
                                    viewModel.selectFeed(feed.id)
                                    scope.launch { drawerState.close() }
                                },
                                badge = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (feed.unreadCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                                Text(
                                                    text = feed.unreadCount.toString(),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                viewModel.deleteFeed(feed.id)
                                                if (uiState.selectedFeedId == feed.id) {
                                                    viewModel.selectFeed(null)
                                                }
                                            },
                                            modifier = Modifier.size(24.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Feed",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    OutlinedButton(
                        onClick = { showAddFeedDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(Res.string.add_feed))
                    }

                    TextButton(
                        onClick = {
                            scope.launch { drawerState.close() }
                            onDiscoverClick()
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                    ) {
                        Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Discover Feeds")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(Res.string.import_opml))
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.exportOpml { content ->
                                    opmlExportContent = content
                                    showExportDialog = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(Res.string.export_opml))
                        }
                    }
                }
            }
        },
    ) {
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
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.syncAllFeeds() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Sync")
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddFeedDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_feed))
                }
            },
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text(stringResource(Res.string.search_articles)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            progress = 0.75f,
                            modifier =
                                Modifier
                                    .align(Alignment.Center)
                                    .size(48.dp)
                                    .rotate(rotationAngle),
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

    if (showAddFeedDialog) {
        var feedUrl by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddFeedDialog = false },
            title = { Text(stringResource(Res.string.add_feed)) },
            text = {
                OutlinedTextField(
                    value = feedUrl,
                    onValueChange = { feedUrl = it },
                    label = { Text(stringResource(Res.string.rss_feed_url)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (feedUrl.isNotBlank()) {
                        viewModel.addFeed(feedUrl)
                    }
                    showAddFeedDialog = false
                }) {
                    Text(stringResource(Res.string.add))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFeedDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    if (showImportDialog) {
        var opmlText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(stringResource(Res.string.import_opml)) },
            text = {
                Column {
                    Text(
                        text = stringResource(Res.string.import_opml_description),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    OutlinedTextField(
                        value = opmlText,
                        onValueChange = { opmlText = it },
                        label = { Text(stringResource(Res.string.opml_content)) },
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (opmlText.isNotBlank()) {
                        viewModel.importOpml(opmlText)
                    }
                    showImportDialog = false
                }) {
                    Text(stringResource(Res.string.import_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(stringResource(Res.string.export_opml)) },
            text = {
                Column {
                    Text(
                        text = stringResource(Res.string.export_opml_description),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    OutlinedTextField(
                        value = opmlExportContent,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(Res.string.exported_opml)) },
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    clipboardManager.setText(AnnotatedString(opmlExportContent))
                    showExportDialog = false
                }) {
                    Text(stringResource(Res.string.copy_and_close))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(stringResource(Res.string.close))
                }
            },
        )
    }
}

@Composable
fun ArticleItem(
    article: Article,
    onClick: () -> Unit,
) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable(onClick = onClick),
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = article.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
