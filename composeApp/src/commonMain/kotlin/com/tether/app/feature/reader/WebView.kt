package com.tether.app.feature.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tether.app.core.domain.model.ThemeConfig

@Composable
expect fun ReaderWebView(
    contentHtml: String,
    isWebViewMode: Boolean,
    themeConfig: ThemeConfig,
    modifier: Modifier = Modifier,
    onPageLoaded: () -> Unit = {},
)
