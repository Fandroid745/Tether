package com.tether.app.ui.reader

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

import com.tether.app.domain.model.ThemeConfig

@Composable
actual fun ReaderWebView(
    contentHtml: String,
    isWebViewMode: Boolean,
    themeConfig: ThemeConfig,
    modifier: Modifier
) {
    val (bgColor, textColor) = when (themeConfig) {
        ThemeConfig.LIGHT -> "#ffffff" to "#1c1b1f"
        ThemeConfig.DARK -> "#121212" to "#e6e1e5"
        ThemeConfig.OLED -> "#000000" to "#ffffff"
    }

    val linkColor = when (themeConfig) {
        ThemeConfig.LIGHT -> "#6750a4"
        else -> "#d0bcff"
    }

    val styledHtml = """
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body {
                    font-family: sans-serif;
                    line-height: 1.6;
                    padding: 16px;
                    color: $textColor;
                    background-color: $bgColor;
                }
                a {
                    color: $linkColor;
                }
                img {
                    max-width: 100%;
                    height: auto;
                    border-radius: 8px;
                }
            </style>
        </head>
        <body>
            $contentHtml
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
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
                    webView.loadDataWithBaseURL("about:blank", styledHtml, "text/html", "UTF-8", null)
                }
            }
        },
        modifier = modifier
    )
}
