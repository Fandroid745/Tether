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

package com.fandroid745.tether.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.DrawerState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fandroid745.tether.feature.feed.FeedListUiState
import com.fandroid745.tether.feature.feed.FeedListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.all_articles
import newsreader.composeapp.generated.resources.app_name
import newsreader.composeapp.generated.resources.bookmarks
import newsreader.composeapp.generated.resources.export_opml
import newsreader.composeapp.generated.resources.import_opml
import newsreader.composeapp.generated.resources.subscriptions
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
                    .navigationBarsPadding()
                    .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                FilledIconButton(
                    onClick = {
                        onSettingsClick()
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        modifier = Modifier.size(20.dp),
                    )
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
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = stringResource(Res.string.bookmarks)) },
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
                                FilledIconButton(
                                    onClick = {
                                        viewModel.deleteFeed(feed.id)
                                        if (uiState.selectedFeedId == feed.id) {
                                            viewModel.selectFeed(null)
                                        }
                                    },
                                    modifier = Modifier.size(24.dp),
                                    colors =
                                        IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Feed",
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        },
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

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
