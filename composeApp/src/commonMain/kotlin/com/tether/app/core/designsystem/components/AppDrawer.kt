package com.tether.app.core.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tether.app.feature.feed.FeedListUiState
import com.tether.app.feature.feed.FeedListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import newsreader.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppDrawer(
    uiState: FeedListUiState,
    viewModel: FeedListViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope,
    onAddFeedClick: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    ModalDrawerSheet {
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .width(320.dp)
                    .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                IconButton(onClick = {
                    onSettingsClick()
                    scope.launch { drawerState.close() }
                }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item(contentType = "all_articles_nav") {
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

                item(contentType = "bookmarks_nav") {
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

                item(contentType = "divider") {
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
                onClick = onAddFeedClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(Res.string.add_feed))
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onImportClick,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(Res.string.import_opml))
                }
                OutlinedButton(
                    onClick = onExportClick,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(Res.string.export_opml))
                }
            }
        }
    }
}
