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

package com.fandroid745.tether.core.domain.repository

import com.fandroid745.tether.core.domain.model.Article
import com.fandroid745.tether.core.domain.model.Feed
import com.fandroid745.tether.core.domain.model.ThemeConfig
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun getAllFeeds(): Flow<List<Feed>>

    fun getArticlesForFeed(feedId: Long): Flow<List<Article>>

    fun getAllArticles(): Flow<List<Article>>

    suspend fun getArticleById(id: Long): Article?

    suspend fun addFeed(url: String): Result<Feed>

    suspend fun deleteFeed(feedId: Long)

    suspend fun updateFeed(id: Long, title: String, url: String, category: String)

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

    suspend fun deleteOldArticles(thresholdMillis: Long)

    suspend fun updateArticleContent(articleId: Long, content: String)
}

interface ThemeRepository {
    val themeConfig: Flow<ThemeConfig>

    suspend fun setThemeConfig(config: ThemeConfig)
}
