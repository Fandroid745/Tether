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

package com.fandroid745.tether.feature.reader

import android.graphics.Color
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.fandroid745.tether.core.domain.model.ThemeConfig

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
            WebView(context).apply {
                setBackgroundColor(Color.TRANSPARENT)

                settings.apply {
                    loadsImagesAutomatically = true
                    cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                    domStorageEnabled = true
                    databaseEnabled = true
                }
                setLayerType(View.LAYER_TYPE_HARDWARE, null)

                webViewClient =
                    object : WebViewClient() {
                        override fun onPageFinished(
                            view: WebView?,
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
