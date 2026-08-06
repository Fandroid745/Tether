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

package com.fandroid745.tether

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.russhwolf.settings.ObservableSettings
import com.fandroid745.tether.core.designsystem.components.AppDrawer
import com.fandroid745.tether.core.designsystem.theme.NewsReaderTheme
import com.fandroid745.tether.core.domain.model.Article
import com.fandroid745.tether.core.util.isMobilePlatform
import com.fandroid745.tether.core.util.setTextKmp
import com.fandroid745.tether.feature.feed.AddFeedDialog
import com.fandroid745.tether.feature.feed.ExportOpmlDialog
import com.fandroid745.tether.feature.feed.FeedListScreen
import com.fandroid745.tether.feature.feed.FeedListViewModel
import com.fandroid745.tether.feature.feed.ImportOpmlDialog
import com.fandroid745.tether.feature.onboarding.OnboardingScreen
import com.fandroid745.tether.feature.reader.ArticleReaderScreen
import com.fandroid745.tether.feature.settings.AboutScreen
import com.fandroid745.tether.feature.settings.AppearanceScreen
import com.fandroid745.tether.feature.settings.BehaviorScreen
import com.fandroid745.tether.feature.settings.BehaviorViewModel
import com.fandroid745.tether.feature.settings.BlockedKeywordsScreen
import com.fandroid745.tether.feature.settings.ManageFeedsScreen
import com.fandroid745.tether.feature.settings.SettingsScreen
import com.fandroid745.tether.feature.settings.ThemeViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

sealed interface AppScreen {
    data object ONBOARDING : AppScreen
    data object FEED_LIST : AppScreen
    data object SETTINGS : AppScreen
    data object APPEARANCE : AppScreen
    data object MANAGE_FEEDS : AppScreen
    data object BEHAVIOR : AppScreen
    data object ABOUT : AppScreen
    data object KEYWORDS : AppScreen
    data object FEED_SUGGESTIONS : AppScreen
    data class READER(val article: Article) : AppScreen
}

@Composable
fun App() {
    val themeViewModel: ThemeViewModel = koinInject()
    val feedListViewModel: FeedListViewModel = koinInject()
    val opmlViewModel: com.fandroid745.tether.feature.settings.OpmlViewModel = koinInject()
    val behaviorViewModel: BehaviorViewModel = koinInject()
    val themeConfig by themeViewModel.themeConfig.collectAsState()

    val settings: ObservableSettings = koinInject()
    var hasCompletedOnboarding by remember { mutableStateOf(settings.getBoolean("onboarding_completed", false)) }

    val initialScreen: AppScreen = if (hasCompletedOnboarding || !isMobilePlatform()) AppScreen.FEED_LIST else AppScreen.ONBOARDING
    val backStack = remember { mutableStateListOf<AppScreen>(initialScreen) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val feedListUiState by feedListViewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var showAddFeedDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var opmlExportContent by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        feedListViewModel.syncAllFeeds()
        while (true) {
            kotlinx.coroutines.delay(15 * 60 * 1000L) // 15 minutes
            feedListViewModel.syncAllFeeds()
        }
    }

    NewsReaderTheme(themeConfig = themeConfig) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {

            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = drawerState.isOpen || backStack.lastOrNull() == AppScreen.FEED_LIST,
                drawerContent = {
                    AppDrawer(
                        uiState = feedListUiState,
                        viewModel = feedListViewModel,
                        drawerState = drawerState,
                        scope = scope,
                        onAddFeedClick = {
                            showAddFeedDialog = true
                            scope.launch { drawerState.close() }
                        },
                        onImportClick = {
                            showImportDialog = true
                            scope.launch { drawerState.close() }
                        },
                        onExportClick = {
                            opmlViewModel.exportOpml { content ->
                                opmlExportContent = content
                                showExportDialog = true
                            }
                            scope.launch { drawerState.close() }
                        },
                        onSettingsClick = {
                            backStack.add(AppScreen.SETTINGS)
                            scope.launch { drawerState.close() }
                        }
                    )
                },
            ) {
                NavDisplay(
                    backStack = backStack,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    transitionSpec = {
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> fullWidth },
                            animationSpec = tween(300),
                        ) togetherWith
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -fullWidth / 3 },
                                animationSpec = tween(300),
                            )
                    },
                    popTransitionSpec = {
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> -fullWidth / 3 },
                            animationSpec = tween(300),
                        ) togetherWith
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(300),
                            )
                    },
                    predictivePopTransitionSpec = {
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> -fullWidth / 3 },
                            animationSpec = tween(300),
                        ) togetherWith
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(300),
                            )
                    },
                    entryProvider = { key ->
                        when (key) {
                            AppScreen.ONBOARDING ->
                                NavEntry(key) {
                                    OnboardingScreen(
                                        onFinishOnboarding = {
                                            settings.putBoolean("onboarding_completed", true)
                                            hasCompletedOnboarding = true
                                            backStack.clear()
                                            backStack.add(AppScreen.FEED_LIST)
                                        },
                                    )
                                }
                            AppScreen.SETTINGS ->
                                NavEntry(key) {
                                    SettingsScreen(
                                        onNavigateToAppearance = { backStack.add(AppScreen.APPEARANCE) },
                                        onNavigateToManageFeeds = { backStack.add(AppScreen.MANAGE_FEEDS) },
                                        onNavigateToBehavior = { backStack.add(AppScreen.BEHAVIOR) },
                                        onNavigateToAbout = { backStack.add(AppScreen.ABOUT) },
                                        onBackClick = { backStack.removeLastOrNull() },
                                    )
                                }
                            AppScreen.APPEARANCE ->
                                NavEntry(key) {
                                    AppearanceScreen(
                                        themeConfig = themeConfig,
                                        onUpdateTheme = { themeViewModel.setThemeConfig(it) },
                                        onBackClick = { backStack.removeLastOrNull() },
                                    )
                                }
                            AppScreen.MANAGE_FEEDS ->
                                NavEntry(key) {
                                    ManageFeedsScreen(
                                        viewModel = feedListViewModel,
                                        onBackClick = { backStack.removeLastOrNull() },
                                        onNavigateToKeywords = { backStack.add(AppScreen.KEYWORDS) },
                                    )
                                }
                            AppScreen.BEHAVIOR ->
                                NavEntry(key) {
                                    BehaviorScreen(
                                        viewModel = behaviorViewModel,
                                        onBackClick = { backStack.removeLastOrNull() },
                                    )
                                }
                            AppScreen.ABOUT ->
                                NavEntry(key) {
                                    AboutScreen(
                                        onBackClick = { backStack.removeLastOrNull() },
                                    )
                                }
                            AppScreen.KEYWORDS ->
                                NavEntry(key) {
                                    BlockedKeywordsScreen(
                                        onBackClick = { backStack.removeLastOrNull() },
                                    )
                                }
                            AppScreen.FEED_LIST ->
                                NavEntry(key) {
                                    FeedListScreen(
                                        viewModel = feedListViewModel,
                                        onArticleClick = { clickedArticle ->
                                            backStack.add(AppScreen.READER(clickedArticle))
                                        },
                                        onOpenDrawer = { scope.launch { drawerState.open() } },
                                        onAddFeedClick = { showAddFeedDialog = true },
                                        onFeedSuggestionsClick = { backStack.add(AppScreen.FEED_SUGGESTIONS) },
                                    )
                                }
                            AppScreen.FEED_SUGGESTIONS ->
                                NavEntry(key) {
                                    com.fandroid745.tether.feature.feed.FeedSuggestionsScreen(
                                        onBackClick = { backStack.removeLastOrNull() },
                                        onAddFeed = { url ->
                                            feedListViewModel.addFeed(url)
                                            backStack.removeLastOrNull()
                                        }
                                    )
                                }
                            is AppScreen.READER ->
                                NavEntry(key) {
                                    ArticleReaderScreen(
                                        article = key.article,
                                        onToggleBookmark = { isBookmarked ->
                                            feedListViewModel.toggleBookmark(key.article.id, isBookmarked)
                                        },
                                        onBackClick = {
                                            backStack.removeLastOrNull()
                                        },
                                    )
                                }
                            else -> error("Unknown route")
                        }
                    },
                )
            }

            if (showAddFeedDialog) {
                AddFeedDialog(
                    onDismiss = { showAddFeedDialog = false },
                    onConfirm = { feedUrl ->
                        feedListViewModel.addFeed(feedUrl)
                        showAddFeedDialog = false
                    },
                )
            }

            if (showImportDialog) {
                ImportOpmlDialog(
                    onDismiss = { showImportDialog = false },
                    onConfirm = { opmlText ->
                        opmlViewModel.importOpml(opmlText)
                        showImportDialog = false
                    },
                )
            }

            if (showExportDialog) {
                ExportOpmlDialog(
                    opmlContent = opmlExportContent,
                    onDismiss = { showExportDialog = false },
                    onCopy = {
                        scope.launch {
                            clipboard.setTextKmp(opmlExportContent)
                        }
                        showExportDialog = false
                    },
                )
            }
        }
    }
}
