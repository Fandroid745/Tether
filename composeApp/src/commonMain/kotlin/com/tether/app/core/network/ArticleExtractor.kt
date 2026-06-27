package com.tether.app.core.network

expect class ArticleExtractor() {
    fun extractContent(
        url: String,
        html: String,
    ): String?
}
