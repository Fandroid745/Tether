package com.tether.app

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.russhwolf.settings.ObservableSettings
import com.tether.app.core.designsystem.components.AppDrawer
import com.tether.app.core.designsystem.theme.NewsReaderTheme
import com.tether.app.core.domain.model.Article
import com.tether.app.core.util.SystemBackHandler
import com.tether.app.core.util.isMobilePlatform
import com.tether.app.core.util.setTextKmp
import com.tether.app.feature.feed.AddFeedDialog
import com.tether.app.feature.feed.ExportOpmlDialog
import com.tether.app.feature.feed.FeedListScreen
import com.tether.app.feature.feed.FeedListViewModel
import com.tether.app.feature.feed.ImportOpmlDialog
import com.tether.app.feature.onboarding.OnboardingScreen
import com.tether.app.feature.reader.ArticleReaderScreen
import com.tether.app.feature.settings.AppearanceScreen
import com.tether.app.feature.settings.SettingsScreen
import com.tether.app.feature.settings.ThemeViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

enum class AppScreen {
    ONBOARDING,
    FEED_LIST,
    SETTINGS,
    APPEARANCE,
}

@Composable
fun App() {
    val themeViewModel: ThemeViewModel = koinInject()
    val feedListViewModel: FeedListViewModel = koinInject()
    val themeConfig by themeViewModel.themeConfig.collectAsState()
    var selectedArticle by remember { mutableStateOf<Article?>(null) }

    val settings: ObservableSettings = koinInject()
    var hasCompletedOnboarding by remember { mutableStateOf(settings.getBoolean("onboarding_completed", false)) }

    val initialScreen = if (hasCompletedOnboarding || !isMobilePlatform()) AppScreen.FEED_LIST else AppScreen.ONBOARDING
    val backStack = remember { mutableStateListOf<Any>(initialScreen) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val feedListUiState by feedListViewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current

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
            SystemBackHandler(enabled = backStack.size > 1 || selectedArticle != null) {
                if (selectedArticle != null) {
                    selectedArticle = null
                } else {
                    backStack.removeLastOrNull()
                }
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = drawerState.isOpen || (backStack.lastOrNull() == AppScreen.FEED_LIST && selectedArticle == null),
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
                            feedListViewModel.exportOpml { content ->
                                opmlExportContent = content
                                showExportDialog = true
                            }
                            scope.launch { drawerState.close() }
                        },
                        onSettingsClick = {
                            if (!backStack.contains(AppScreen.SETTINGS)) {
                                backStack.add(AppScreen.SETTINGS)
                            }
                            scope.launch { drawerState.close() }
                        }
                    )
                },
            ) {
                NavDisplay(
                    backStack = backStack,
                    onBack = {
                        if (selectedArticle != null) {
                            selectedArticle = null
                        } else {
                            backStack.removeLastOrNull()
                        }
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
                            AppScreen.FEED_LIST ->
                                NavEntry(key) {
                                    AnimatedContent(
                                        targetState = selectedArticle,
                                        transitionSpec = {
                                            if (targetState != null) {
                                                slideInHorizontally(
                                                    initialOffsetX = { fullWidth -> fullWidth },
                                                    animationSpec = tween(300),
                                                ) togetherWith
                                                    slideOutHorizontally(
                                                        targetOffsetX = { fullWidth -> -fullWidth / 3 },
                                                        animationSpec = tween(300),
                                                    )
                                            } else {
                                                slideInHorizontally(
                                                    initialOffsetX = { fullWidth -> -fullWidth / 3 },
                                                    animationSpec = tween(300),
                                                ) togetherWith
                                                    slideOutHorizontally(
                                                        targetOffsetX = { fullWidth -> fullWidth },
                                                        animationSpec = tween(300),
                                                    )
                                            }
                                        },
                                    ) { article ->
                                        if (article == null) {
                                            FeedListScreen(
                                                viewModel = feedListViewModel,
                                                onArticleClick = { clickedArticle ->
                                                    selectedArticle = clickedArticle
                                                },
                                                onSettingsClick = { backStack.add(AppScreen.SETTINGS) },
                                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                                onAddFeedClick = { showAddFeedDialog = true },
                                            )
                                        } else {
                                            ArticleReaderScreen(
                                                article = article,
                                                onToggleBookmark = { isBookmarked ->
                                                    feedListViewModel.toggleBookmark(article.id, isBookmarked)
                                                    // Also update the local state article copy
                                                    selectedArticle = article.copy(isBookmarked = isBookmarked)
                                                },
                                                onBackClick = {
                                                    selectedArticle = null
                                                },
                                            )
                                        }
                                    }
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
                        feedListViewModel.importOpml(opmlText)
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
