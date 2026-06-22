package com.tether.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.tether.app.domain.model.Article
import com.tether.app.presentation.viewmodel.FeedListViewModel
import com.tether.app.presentation.viewmodel.ThemeViewModel
import com.tether.app.ui.feed.FeedListScreen
import com.tether.app.ui.reader.ArticleReaderScreen
import com.tether.app.ui.theme.NewsReaderTheme
import org.koin.compose.koinInject
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay

enum class AppScreen {
    FEED_LIST, SETTINGS, APPEARANCE
}

@Composable
fun App() {
    val themeViewModel: ThemeViewModel = koinInject()
    val feedListViewModel: FeedListViewModel = koinInject()
    val themeConfig by themeViewModel.themeConfig.collectAsState()
    var selectedArticle by remember { mutableStateOf<Article?>(null) }
    
    val backStack = remember { mutableStateListOf<Any>(AppScreen.FEED_LIST) }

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
            color = MaterialTheme.colorScheme.background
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
                        AppScreen.SETTINGS -> NavEntry(key) {
                            com.tether.app.ui.settings.SettingsScreen(
                                onNavigateToAppearance = { backStack.add(AppScreen.APPEARANCE) },
                                onBackClick = { backStack.removeLastOrNull() }
                            )
                        }
                        AppScreen.APPEARANCE -> NavEntry(key) {
                            com.tether.app.ui.settings.AppearanceScreen(
                                themeConfig = themeConfig,
                                onUpdateTheme = { themeViewModel.setThemeConfig(it) },
                                onBackClick = { backStack.removeLastOrNull() }
                            )
                        }
                        AppScreen.FEED_LIST -> NavEntry(key) {
                            if (selectedArticle == null) {
                                FeedListScreen(
                                    viewModel = feedListViewModel,
                                    onArticleClick = { article ->
                                        selectedArticle = article
                                    },
                                    onSettingsClick = { backStack.add(AppScreen.SETTINGS) }
                                )
                            } else {
                                ArticleReaderScreen(
                                    article = selectedArticle!!,
                                    onToggleBookmark = { isBookmarked ->
                                        feedListViewModel.toggleBookmark(selectedArticle!!.id, isBookmarked)
                                        // Also update the local state article copy
                                        selectedArticle = selectedArticle!!.copy(isBookmarked = isBookmarked)
                                    },
                                    onBackClick = {
                                        selectedArticle = null
                                    }
                                )
                            }
                        }
                        else -> error("Unknown route")
                    }
                }
            )
        }
    }
}
