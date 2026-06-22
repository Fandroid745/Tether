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

@Composable
fun App() {
    val themeViewModel: ThemeViewModel = koinInject()
    val feedListViewModel: FeedListViewModel = koinInject()
    val themeConfig by themeViewModel.themeConfig.collectAsState()
    var selectedArticle by remember { mutableStateOf<Article?>(null) }
    var showSettings by remember { mutableStateOf(false) }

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
            if (showSettings) {
                com.tether.app.ui.settings.SettingsScreen(
                    themeConfig = themeConfig,
                    onUpdateTheme = { themeViewModel.setThemeConfig(it) },
                    onBackClick = { showSettings = false }
                )
            } else if (selectedArticle == null) {
                FeedListScreen(
                    viewModel = feedListViewModel,
                    onArticleClick = { article ->
                        selectedArticle = article
                    },
                    onSettingsClick = { showSettings = true }
                )
            } else {
                ArticleReaderScreen(
                    article = selectedArticle!!,
                    onBackClick = {
                        selectedArticle = null
                    }
                )
            }
        }
    }
}
