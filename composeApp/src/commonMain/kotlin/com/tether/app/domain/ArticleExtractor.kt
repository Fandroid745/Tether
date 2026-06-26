package com.tether.app.domain

expect class ArticleExtractor() {
    fun extractContent(
        url: String,
        html: String,
    ): String?
}
