package com.tether.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.russhwolf.settings.ObservableSettings
import com.tether.app.domain.model.Article
import com.tether.app.presentation.viewmodel.FeedListViewModel
import com.tether.app.presentation.viewmodel.ThemeViewModel
import com.tether.app.ui.feed.FeedListScreen
import com.tether.app.ui.onboarding.OnboardingScreen
import com.tether.app.ui.reader.ArticleReaderScreen
import com.tether.app.ui.theme.NewsReaderTheme
import com.tether.app.utils.isMobilePlatform
import org.koin.compose.koinInject

enum class AppScreen {
    ONBOARDING,
    FEED_LIST,
    SETTINGS,
    APPEARANCE,
    DISCOVER,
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
            BackHandler(enabled = backStack.size > 1 || selectedArticle != null) {
                if (selectedArticle != null) {
                    selectedArticle = null
                } else {
                    backStack.removeLastOrNull()
                }
            }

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
                        AppScreen.DISCOVER ->
                            NavEntry(key) {
                                com.tether.app.ui.discover.DiscoverScreen(
                                    onAddFeed = { url ->
                                        feedListViewModel.addFeed(url)
                                        backStack.removeLastOrNull()
                                    },
                                    onBackClick = { backStack.removeLastOrNull() },
                                )
                            }
                        AppScreen.SETTINGS ->
                            NavEntry(key) {
                                com.tether.app.ui.settings.SettingsScreen(
                                    onNavigateToAppearance = { backStack.add(AppScreen.APPEARANCE) },
                                    onBackClick = { backStack.removeLastOrNull() },
                                )
                            }
                        AppScreen.APPEARANCE ->
                            NavEntry(key) {
                                com.tether.app.ui.settings.AppearanceScreen(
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
                                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                                    },
                                ) { article ->
                                    if (article == null) {
                                        FeedListScreen(
                                            viewModel = feedListViewModel,
                                            onArticleClick = { clickedArticle ->
                                                selectedArticle = clickedArticle
                                            },
                                            onSettingsClick = { backStack.add(AppScreen.SETTINGS) },
                                            onDiscoverClick = { backStack.add(AppScreen.DISCOVER) },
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
    }
}
