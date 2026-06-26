package com.tether.app.domain.repository

import com.tether.app.domain.model.Article
import com.tether.app.domain.model.Feed
import com.tether.app.domain.model.ThemeConfig
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun getAllFeeds(): Flow<List<Feed>>

    fun getArticlesForFeed(feedId: Long): Flow<List<Article>>

    fun getAllArticles(): Flow<List<Article>>

    suspend fun getArticleById(id: Long): Article?

    suspend fun addFeed(url: String): Result<Feed>

    suspend fun deleteFeed(feedId: Long)

    suspend fun syncFeed(feed: Feed): Result<Unit>

    suspend fun syncAllFeeds(): Result<Unit>

    suspend fun markArticleAsRead(articleId: Long)

    suspend fun toggleBookmark(
        articleId: Long,
        isBookmarked: Boolean,
    )

    fun getBookmarkedArticles(): Flow<List<Article>>

    suspend fun importOpml(opmlContent: String): Result<Unit>

    suspend fun exportOpml(): String
}

interface ThemeRepository {
    val themeConfig: Flow<ThemeConfig>

    suspend fun setThemeConfig(config: ThemeConfig)
}
