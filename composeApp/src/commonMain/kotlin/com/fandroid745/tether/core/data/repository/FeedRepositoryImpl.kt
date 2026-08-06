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

package com.fandroid745.tether.core.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.fandroid745.tether.core.domain.model.Article
import com.fandroid745.tether.core.domain.model.Feed
import com.fandroid745.tether.core.domain.repository.FeedRepository
import com.fandroid745.tether.core.network.RssFetcher
import com.fandroid745.tether.core.util.parseRssDateStringToMillis
import com.fandroid745.tether.database.ArticleEntity
import com.fandroid745.tether.database.RssDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FeedRepositoryImpl(
    private val database: RssDatabase,
    private val fetcher: RssFetcher,
    private val ioDispatcher: CoroutineDispatcher,
) : FeedRepository {
    override fun getAllFeeds(): Flow<List<Feed>> {
        return database.rssDatabaseQueries.selectAllFeeds()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { list ->
                list.map {
                    Feed(
                        id = it.id,
                        title = it.title,
                        url = it.url,
                        link = it.link,
                        description = it.description,
                        unreadCount = it.unreadCount?.toInt() ?: 0,
                        category = it.category,
                    )
                }
            }
    }

    override fun getArticlesForFeed(feedId: Long): Flow<List<Article>> {
        return database.rssDatabaseQueries.selectArticlesByFeed(feedId)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { list -> list.map { it.toDomainModel() } }
    }

    override fun getAllArticles(): Flow<List<Article>> {
        return database.rssDatabaseQueries.selectAllArticles()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { list -> list.map { it.toDomainModel() } }
    }

    override suspend fun getArticleById(id: Long): Article? =
        withContext(ioDispatcher) {
            database.rssDatabaseQueries.selectArticleById(id).executeAsOneOrNull()?.toDomainModel()
        }

    override suspend fun addFeed(url: String): Result<Feed> =
        withContext(ioDispatcher) {
            try {
                val (resolvedUrl, fetchedFeed) = fetcher.discoverAndFetchRssFeed(url)
                val channel = fetchedFeed.channel ?: throw Exception("Invalid RSS feed: missing channel")

                val title = (channel.title ?: resolvedUrl).cleanHtmlText()
                val link = channel.link ?: resolvedUrl
                val description = channel.description ?: ""

                database.rssDatabaseQueries.insertFeed(title, resolvedUrl, link, description, null)
                val feedEntity = database.rssDatabaseQueries.selectFeedByUrl(resolvedUrl).executeAsOne()

                val domainFeed =
                    Feed(
                        id = feedEntity.id,
                        title = feedEntity.title,
                        url = feedEntity.url,
                        link = feedEntity.link,
                        description = feedEntity.description,
                        unreadCount = 0,
                        category = feedEntity.category,
                    )

                // Initial Sync
                syncFeed(domainFeed)

                Result.success(domainFeed)
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun deleteFeed(feedId: Long) =
        withContext(ioDispatcher) {
            database.rssDatabaseQueries.deleteFeed(feedId)
        }

    override suspend fun updateFeed(id: Long, title: String, url: String, category: String) =
        withContext(ioDispatcher) {
            database.rssDatabaseQueries.updateFeed(title, url, category.ifBlank { null }, id)
        }

    override suspend fun syncFeed(feed: Feed): Result<Unit> =
        withContext(ioDispatcher) {
            try {
                val fetchedFeed = fetcher.fetchRssFeed(feed.url)
                val items = fetchedFeed.channel?.item ?: emptyList()

                database.transaction {
                    items.forEach { item ->
                        val title = (item.title ?: "No Title").cleanHtmlText()
                        val link = item.link ?: ""
                        val description = item.description?.decodeHtmlEntities() ?: ""
                        val content = item.contentEncoded?.decodeHtmlEntities()
                        val pubDateStr = item.pubDate
                        val pubDate = pubDateStr?.let { parseRssDateStringToMillis(it) } ?: System.currentTimeMillis()
                        val imageUrl = item.enclosure?.url

                        database.rssDatabaseQueries.insertArticle(
                            feedId = feed.id,
                            title = title,
                            link = link,
                            description = description,
                            content = content,
                            pubDate = pubDate,
                            imageUrl = imageUrl,
                            isRead = 0,
                        )
                    }
                }
                Result.success(Unit)
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun syncAllFeeds(): Result<Unit> =
        withContext(ioDispatcher) {
            try {
                val feeds = database.rssDatabaseQueries.selectAllFeeds().executeAsList()
                feeds.forEach { feed ->
                    syncFeed(
                        Feed(
                            id = feed.id,
                            title = feed.title,
                            url = feed.url,
                            link = feed.link,
                            description = feed.description,
                            unreadCount = 0,
                            category = feed.category,
                        ),
                    )
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun markArticleAsRead(articleId: Long) =
        withContext(ioDispatcher) {
            database.rssDatabaseQueries.markArticleRead(articleId)
        }

    override suspend fun toggleBookmark(
        articleId: Long,
        isBookmarked: Boolean,
    ) = withContext(ioDispatcher) {
        database.rssDatabaseQueries.toggleBookmark(if (isBookmarked) 1L else 0L, articleId)
    }

    override fun getBookmarkedArticles(): Flow<List<Article>> {
        return database.rssDatabaseQueries.selectBookmarkedArticles()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { list -> list.map { it.toDomainModel() } }
    }

    override suspend fun importOpml(opmlContent: String): Result<Unit> =
        withContext(ioDispatcher) {
            try {
                val urlRegex = Regex("""xmlUrl="([^"]+)"""")
                val matches = urlRegex.findAll(opmlContent)
                matches.forEach { match ->
                    val url = match.groupValues[1]
                    addFeed(url)
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun exportOpml(): String =
        withContext(ioDispatcher) {
            val feeds = database.rssDatabaseQueries.selectAllFeeds().executeAsList()
            val builder = StringBuilder()
            builder.appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
            builder.appendLine("<opml version=\"1.0\">")
            builder.appendLine("  <head>")
            builder.appendLine("    <title>NewsReader Subscriptions</title>")
            builder.appendLine("  </head>")
            builder.appendLine("  <body>")
            feeds.forEach { feed ->
                // Escape XML entities simply
                val title = feed.title.replace("&", "&amp;").replace("<", "&lt;")
                val xmlUrl = feed.url.replace("&", "&amp;").replace("\"", "&quot;")
                builder.appendLine("    <outline text=\"$title\" title=\"$title\" type=\"rss\" xmlUrl=\"$xmlUrl\" />")
            }
            builder.appendLine("  </body>")
            builder.appendLine("</opml>")
            builder.toString()
        }

    override suspend fun deleteOldArticles(thresholdMillis: Long) {
        withContext(ioDispatcher) {
            database.rssDatabaseQueries.deleteOldArticles(thresholdMillis)
        }
    }

    override suspend fun updateArticleContent(articleId: Long, content: String) {
        withContext(ioDispatcher) {
            database.rssDatabaseQueries.updateArticleContent(content, articleId)
        }
    }

    private fun ArticleEntity.toDomainModel() =
        Article(
            id = id,
            feedId = feedId,
            title = title,
            link = link,
            description = description,
            content = content,
            pubDate = pubDate,
            imageUrl = imageUrl,
            isRead = isRead == 1L,
            isBookmarked = isBookmarked == 1L,
        )

    private fun String.cleanHtmlText(): String {
        return this.replace(Regex("<[^>]*>"), "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .trim()
    }

    private fun String.decodeHtmlEntities(): String {
        return this.replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&#x2F;", "/")
            .replace("&amp;", "&") // Always decode amp last to avoid double-decoding errors
    }
}
