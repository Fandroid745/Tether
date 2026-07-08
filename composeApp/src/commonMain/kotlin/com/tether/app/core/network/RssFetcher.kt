package com.tether.app.core.network

import com.tether.app.core.network.model.RssFeed
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import nl.adaptivity.xmlutil.serialization.XML

class RssFetcher(private val client: HttpClient) {
    private val xmlFormat =
        XML {
            defaultPolicy {
                ignoreUnknownChildren()
            }
        }

    suspend fun fetchRssFeed(url: String): RssFeed {
        val response = client.get(url)
        var bodyText = response.bodyAsText()

        // If it's an Atom feed, translate its tags to RSS 2.0 format on the fly
        if (bodyText.contains("<feed") && !bodyText.contains("<rss")) {
            bodyText = bodyText
                .replace(Regex("<feed[^>]*>"), "<rss><channel>")
                .replace("</feed>", "</channel></rss>")
                .replace(Regex("<entry[^>]*>"), "<item>")
                .replace("</entry>", "</item>")
                .replace(Regex("<published[^>]*>"), "<pubDate>")
                .replace("</published>", "</pubDate>")
                .replace(Regex("<updated[^>]*>"), "<pubDate>")
                .replace("</updated>", "</pubDate>")
                .replace(Regex("<summary[^>]*>"), "<description>")
                .replace("</summary>", "</description>")
                .replace(Regex("<content[^>]*>"), "<contentEncoded>")
                .replace("</content>", "</contentEncoded>")
            
            // For link, Atom uses <link href="url"/> instead of <link>url</link>
            bodyText = bodyText.replace(Regex("""<link[^>]*href=["']([^"']+)["'][^>]*>""")) { matchResult ->
                "<link>${matchResult.groupValues[1]}</link>"
            }
        } else {
            // Pre-process XML to bypass strict namespace parsing issues in xmlutil
            bodyText =
                bodyText.replace(Regex("<content:encoded[^>]*>"), "<contentEncoded>")
                    .replace("</content:encoded>", "</contentEncoded>")
        }

        return xmlFormat.decodeFromString(RssFeed.serializer(), bodyText)
    }

    suspend fun discoverAndFetchRssFeed(url: String): Pair<String, RssFeed> {
        val normalizedUrl = if (!url.startsWith("http")) "https://$url" else url

        return try {
            val feed = fetchRssFeed(normalizedUrl)
            Pair(normalizedUrl, feed)
        } catch (e: Exception) {
            val html = fetchHtml(normalizedUrl)
            val discoveredUrl =
                extractRssUrlFromHtml(html, normalizedUrl)
                    ?: throw Exception("Could not auto-discover an RSS feed at this URL.")
            val feed = fetchRssFeed(discoveredUrl)
            Pair(discoveredUrl, feed)
        }
    }

    private fun extractRssUrlFromHtml(
        html: String,
        baseUrl: String,
    ): String? {
        val linkTagRegex = Regex("""<link[^>]+>""", RegexOption.IGNORE_CASE)
        val typeRegex = Regex("""type=["']application/(rss|atom)\+xml["']""", RegexOption.IGNORE_CASE)
        val hrefRegex = Regex("""href=["']([^"']+)["']""", RegexOption.IGNORE_CASE)

        val linkTags = linkTagRegex.findAll(html)
        for (tagMatch in linkTags) {
            val tag = tagMatch.value
            if (typeRegex.containsMatchIn(tag) && tag.contains("alternate", ignoreCase = true)) {
                val hrefMatch = hrefRegex.find(tag)
                if (hrefMatch != null) {
                    var href = hrefMatch.groupValues[1]
                    if (href.startsWith("//")) {
                        href = "https:$href"
                    } else if (href.startsWith("/")) {
                        val uriRegex = Regex("""^(https?://[^/]+)""")
                        val baseMatch = uriRegex.find(baseUrl)
                        val base = baseMatch?.groupValues?.get(1) ?: baseUrl
                        href = "$base$href"
                    } else if (!href.startsWith("http")) {
                        val base = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
                        href = "$base$href"
                    }
                    return href
                }
            }
        }
        return null
    }

    suspend fun fetchHtml(url: String): String {
        return client.get(url) {
            io.ktor.client.request.header(io.ktor.http.HttpHeaders.UserAgent, "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)")
            io.ktor.client.request.header(io.ktor.http.HttpHeaders.Accept, "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8")
        }.bodyAsText()
    }
}
