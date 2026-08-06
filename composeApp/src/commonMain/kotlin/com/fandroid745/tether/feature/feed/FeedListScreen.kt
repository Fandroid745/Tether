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

package com.fandroid745.tether.feature.feed

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fandroid745.tether.core.domain.model.Article
import com.fandroid745.tether.core.util.formatMillisToDateString
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.add_feed
import newsreader.composeapp.generated.resources.all_articles
import newsreader.composeapp.generated.resources.bookmarks
import newsreader.composeapp.generated.resources.cd_back
import newsreader.composeapp.generated.resources.cd_clear_search
import newsreader.composeapp.generated.resources.cd_menu
import newsreader.composeapp.generated.resources.cd_more_options
import newsreader.composeapp.generated.resources.cd_search
import newsreader.composeapp.generated.resources.dismiss
import newsreader.composeapp.generated.resources.empty_state_suggestion
import newsreader.composeapp.generated.resources.no_articles_found
import newsreader.composeapp.generated.resources.no_search_results
import newsreader.composeapp.generated.resources.search_articles
import newsreader.composeapp.generated.resources.try_different_keyword
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedListScreen(
    onArticleClick: (Article) -> Unit,
    onOpenDrawer: () -> Unit,
    onAddFeedClick: () -> Unit,
    onFeedSuggestionsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedListViewModel = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var isSearchExpanded by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    var showMenu by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }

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
                                colors =
                                    TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                isSearchExpanded = false
                                viewModel.updateSearchQuery("")
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.cd_back))
                            }
                        },
                        actions = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = stringResource(Res.string.cd_clear_search))
                                }
                            }
                        },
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
                                Icon(Icons.Default.Menu, contentDescription = stringResource(Res.string.cd_menu))
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { isSearchExpanded = true }
                            ) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(Res.string.cd_search))
                            }
                            Box {
                                IconButton(
                                    onClick = { showMenu = true }
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(Res.string.cd_more_options))
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Force Refresh") },
                                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            viewModel.syncAllFeeds()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (uiState.sortAscending) "Sort: Oldest First" else "Sort: Newest First") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            viewModel.toggleSortOrder()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete Old Articles") },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            viewModel.deleteOldArticles()
                                        }
                                    )
                                }
                            }
                        },
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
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
                                feedTitle = uiState.feeds.find { it.id == article.feedId }?.title,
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

        if (showAddSheet) {
            @OptIn(ExperimentalMaterial3Api::class)
            ModalBottomSheet(
                onDismissRequest = { showAddSheet = false },
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    ListItem(
                        headlineContent = { Text("Add Custom Feed") },
                        leadingContent = { Icon(Icons.Default.Add, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showAddSheet = false
                            onAddFeedClick()
                        }
                    )
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    ListItem(
                        headlineContent = { Text("Browse Suggested Feeds") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showAddSheet = false
                            onFeedSuggestionsClick()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleItem(
    article: Article,
    feedTitle: String?,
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
                Column(modifier = Modifier.weight(1f)) {
                    if (feedTitle != null) {
                        Text(
                            text = feedTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (article.isRead) FontWeight.Normal else FontWeight.Bold,
                        lineHeight = 22.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            val cleanedDescription = article.description.replace(Regex("<[^>]*>"), "").trim()

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatMillisToDateString(article.pubDate),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 2.dp),
            )

            if (cleanedDescription.isNotBlank()) {
                Text(
                    text = cleanedDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
