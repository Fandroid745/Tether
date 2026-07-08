package com.tether.app.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tether.app.core.domain.model.Article
import com.tether.app.core.domain.model.Feed
import com.tether.app.core.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedListUiState(
    val feeds: List<Feed> = emptyList(),
    val articles: List<Article> = emptyList(),
    val selectedFeedId: Long? = null,
    val showBookmarkedOnly: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
)

class FeedListViewModel(
    private val feedRepository: FeedRepository,
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _selectedFeedId = MutableStateFlow<Long?>(null)
    private val _showBookmarkedOnly = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _blockedKeywords = MutableStateFlow<List<String>>(emptyList())
    val blockedKeywords: StateFlow<List<String>> = _blockedKeywords

    val uiState: StateFlow<FeedListUiState> =
        combine(
            feedRepository.getAllFeeds(),
            feedRepository.getAllArticles(),
            _selectedFeedId,
            _showBookmarkedOnly,
            _isLoading,
            _error,
            _searchQuery,
            _blockedKeywords,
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
            val blockedKeywords = values[7] as List<String>

            var filteredArticles =
                if (showBookmarkedOnly) {
                    articles.filter { it.isBookmarked }
                } else if (selectedFeed == null) {
                    articles
                } else {
                    articles.filter { it.feedId == selectedFeed }
                }

            if (searchQuery.isNotBlank()) {
                filteredArticles =
                    filteredArticles.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                            it.description.contains(searchQuery, ignoreCase = true)
                    }
            }

            if (blockedKeywords.isNotEmpty()) {
                filteredArticles =
                    filteredArticles.filter { article ->
                        blockedKeywords.none { keyword ->
                            article.title.contains(keyword as CharSequence, ignoreCase = true) ||
                                article.description.contains(keyword as CharSequence, ignoreCase = true)
                        }
                    }
            }

            FeedListUiState(feeds, filteredArticles, selectedFeed, showBookmarkedOnly, isLoading, error, searchQuery)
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

    fun deleteFeed(feedId: Long) {
        viewModelScope.launch {
            feedRepository.deleteFeed(feedId)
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

    fun importOpml(opmlContent: String) {
        viewModelScope.launch {
            _isLoading.update { true }
            _error.update { null }
            val result = feedRepository.importOpml(opmlContent)
            if (result.isFailure) {
                _error.update { "Failed to import OPML: ${result.exceptionOrNull()?.message}" }
            }
            _isLoading.update { false }
        }
    }

    fun exportOpml(onExport: (String) -> Unit) {
        viewModelScope.launch {
            val content = feedRepository.exportOpml()
            onExport(content)
        }
    }

    fun clearError() {
        _error.update { null }
    }

    fun addBlockedKeyword(keyword: String) {
        _blockedKeywords.update { it + keyword }
    }

    fun removeBlockedKeyword(keyword: String) {
        _blockedKeywords.update { it - keyword }
    }
}
