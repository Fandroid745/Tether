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

@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.fandroid745.tether.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.getStringFlow
import com.fandroid745.tether.core.domain.model.Article
import com.fandroid745.tether.core.domain.model.Feed
import com.fandroid745.tether.core.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class FeedListUiState(
    val feeds: List<Feed> = emptyList(),
    val articles: List<Article> = emptyList(),
    val selectedFeedId: Long? = null,
    val showBookmarkedOnly: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val sortAscending: Boolean = false,
)

class FeedListViewModel(
    private val feedRepository: FeedRepository,
    private val settings: ObservableSettings,
) : ViewModel() {
    private val _selectedFeedId = MutableStateFlow<Long?>(null)
    private val _showBookmarkedOnly = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _sortAscending = MutableStateFlow(false)

    private val blockedKeywords: StateFlow<List<String>> =
        settings.getStringFlow("blocked_keywords", "")
            .map { it.split(",").map { kw -> kw.trim() }.filter { kw -> kw.isNotEmpty() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<FeedListUiState> =
        combine(
            feedRepository.getAllFeeds(),
            feedRepository.getAllArticles(),
            _selectedFeedId,
            _showBookmarkedOnly,
            _isLoading,
            _error,
            _searchQuery,
            blockedKeywords,
            _sortAscending,
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val feeds = values[0] as List<Feed>

            @Suppress("UNCHECKED_CAST")
            val articles = values[1] as List<Article>
            val selectedFeed = values[2] as Long?
            val showBookmarkedOnly = values[3] as Boolean
            val isLoading = values[4] as Boolean
            val error = values[5] as String?
            val searchQuery = values[6] as String
            @Suppress("UNCHECKED_CAST")
            val currentBlocked = values[7] as List<String>
            val sortAscending = values[8] as Boolean

            var filteredArticles =
                if (showBookmarkedOnly) {
                    articles.filter { it.isBookmarked }
                } else if (selectedFeed == null) {
                    articles
                } else {
                    articles.filter { it.feedId == selectedFeed }
                }

            if (currentBlocked.isNotEmpty()) {
                filteredArticles = filteredArticles.filter { article ->
                    val combinedText = "${article.title} ${article.description}".lowercase()
                    !currentBlocked.any { keyword -> combinedText.contains(keyword.lowercase()) }
                }
            }

            if (searchQuery.isNotBlank()) {
                filteredArticles =
                    filteredArticles.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                            it.description.contains(searchQuery, ignoreCase = true)
                    }
            }
            
            if (sortAscending) {
                filteredArticles = filteredArticles.sortedBy { it.pubDate }
            } else {
                filteredArticles = filteredArticles.sortedByDescending { it.pubDate }
            }
            
            FeedListUiState(feeds, filteredArticles, selectedFeed, showBookmarkedOnly, isLoading, error, searchQuery, sortAscending)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FeedListUiState(),
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.update { query }
    }

    fun selectFeed(feedId: Long?) {
        _selectedFeedId.update { feedId }
        _showBookmarkedOnly.update { false }
    }

    fun showBookmarks() {
        _selectedFeedId.update { null }
        _showBookmarkedOnly.update { true }
    }

    fun addFeed(url: String) {
        viewModelScope.launch {
            _isLoading.update { true }
            _error.update { null }
            val result = feedRepository.addFeed(url)
            if (result.isFailure) {
                _error.update { result.exceptionOrNull()?.message ?: "Unknown error" }
            }
            _isLoading.update { false }
        }
    }

    fun syncAllFeeds() {
        viewModelScope.launch {
            _isLoading.update { true }
            _error.update { null }
            feedRepository.syncAllFeeds()
            _isLoading.update { false }
        }
    }


    fun markArticleAsRead(articleId: Long) {
        viewModelScope.launch {
            feedRepository.markArticleAsRead(articleId)
        }
    }

    fun toggleBookmark(
        articleId: Long,
        isBookmarked: Boolean,
    ) {
        viewModelScope.launch {
            feedRepository.toggleBookmark(articleId, isBookmarked)
        }
    }


    fun deleteFeed(feedId: Long) {
        viewModelScope.launch {
            feedRepository.deleteFeed(feedId)
            if (_selectedFeedId.value == feedId) {
                _selectedFeedId.value = null
            }
        }
    }

    fun updateFeed(id: Long, title: String, url: String, category: String) {
        viewModelScope.launch {
            feedRepository.updateFeed(id, title, url, category)
        }
    }


    fun clearError() {
        _error.update { null }
    }

    fun deleteOldArticles() {
        viewModelScope.launch {
            // Delete articles older than 30 days
            val thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000
            val threshold = Clock.System.now().toEpochMilliseconds() - thirtyDaysInMillis
            feedRepository.deleteOldArticles(threshold)
        }
    }

    fun toggleSortOrder() {
        _sortAscending.update { !it }
    }
}
