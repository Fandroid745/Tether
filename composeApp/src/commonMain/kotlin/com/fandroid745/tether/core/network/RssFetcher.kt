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

package com.fandroid745.tether.core.network

import com.fandroid745.tether.core.network.model.RssFeed
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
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

        // Pre-process XML to bypass strict namespace parsing issues in xmlutil
        bodyText =
            bodyText.replace(Regex("<content:encoded[^>]*>"), "<contentEncoded>")
                .replace("</content:encoded>", "</contentEncoded>")
                .replace(Regex("<dc:date[^>]*>"), "<pubDate>")
                .replace("</dc:date>", "</pubDate>")
                .replace(Regex("<updated[^>]*>"), "<pubDate>")
                .replace("</updated>", "</pubDate>")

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
            header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
            header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
        }.bodyAsText()
    }
}
