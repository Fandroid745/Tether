package com.tether.app.data.network

import com.tether.app.data.network.model.RssFeed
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

        // Pre-process XML to bypass strict namespace parsing issues in xmlutil
        bodyText =
            bodyText.replace(Regex("<content:encoded[^>]*>"), "<contentEncoded>")
                .replace("</content:encoded>", "</contentEncoded>")

        return xmlFormat.decodeFromString(RssFeed.serializer(), bodyText)
    }

    suspend fun fetchHtml(url: String): String {
        return client.get(url).bodyAsText()
    }
}
