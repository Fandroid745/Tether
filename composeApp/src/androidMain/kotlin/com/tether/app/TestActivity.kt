package com.tether.app

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity

class TestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView =
            WebView(this).apply {
                webViewClient = WebViewClient()
            }
        setContentView(webView)
        val styledHtml =
            """
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: sans-serif;
                        line-height: 1.6;
                        padding: 16px;
                        color: #e6e1e5;
                        background-color: #121212;
                    }
                    a { color: #d0bcff; }
                </style>
            </head>
            <body>
                <a href="https://news.ycombinator.com/item?id=48584135">Comments</a>
            </body>
            </html>
            """.trimIndent()
        webView.loadDataWithBaseURL("about:blank", styledHtml, "text/html", "UTF-8", null)
    }
}
