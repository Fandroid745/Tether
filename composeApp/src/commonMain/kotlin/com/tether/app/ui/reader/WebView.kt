package com.tether.app.ui.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tether.app.domain.model.ThemeConfig

@Composable
expect fun ReaderWebView(
    contentHtml: String,
    isWebViewMode: Boolean,
    themeConfig: ThemeConfig,
    modifier: Modifier = Modifier,
    onPageLoaded: () -> Unit = {},
)
