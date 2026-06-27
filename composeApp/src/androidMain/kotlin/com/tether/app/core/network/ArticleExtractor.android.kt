package com.tether.app.core.network

import net.dankito.readability4j.Readability4J

actual class ArticleExtractor {
    actual fun extractContent(
        url: String,
        html: String,
    ): String? {
        return try {
            val readability = Readability4J(url, html)
            val article = readability.parse()
            article.content
        } catch (e: Exception) {
            null
        }
    }
}
