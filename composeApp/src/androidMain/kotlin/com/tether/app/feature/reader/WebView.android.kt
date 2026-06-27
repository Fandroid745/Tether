package com.tether.app.feature.reader

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.tether.app.core.domain.model.ThemeConfig

@Composable
actual fun ReaderWebView(
    contentHtml: String,
    isWebViewMode: Boolean,
    themeConfig: ThemeConfig,
    modifier: Modifier,
    onPageLoaded: () -> Unit,
) {
    // Removed redundant HTML wrapper, contentHtml is already fully styled in common module

    AndroidView(
        factory = { context ->
            android.webkit.WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                
                settings.apply {
                    loadsImagesAutomatically = true
                    cacheMode = android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK
                    domStorageEnabled = true
                    databaseEnabled = true
                }
                setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

                webViewClient =
                    object : android.webkit.WebViewClient() {
                        override fun onPageFinished(
                            view: android.webkit.WebView?,
                            url: String?,
                        ) {
                            super.onPageFinished(view, url)
                            onPageLoaded()
                        }
                    }
            }
        },
        update = { webView ->
            // Use the explicit flag to determine rendering mode
            val isUrl = isWebViewMode

            // Enable JS/DOM Storage only when loading full web URLs
            webView.settings.javaScriptEnabled = isUrl
            webView.settings.domStorageEnabled = isUrl

            val tagKey = 1076293482
            val lastContent = webView.getTag(tagKey) as? String
            if (lastContent != contentHtml) {
                webView.setTag(tagKey, contentHtml)
                if (isUrl) {
                    webView.loadUrl(contentHtml)
                } else {
                    webView.loadDataWithBaseURL("about:blank", contentHtml, "text/html", "UTF-8", null)
                }
            }
        },
        modifier = modifier,
    )
}
