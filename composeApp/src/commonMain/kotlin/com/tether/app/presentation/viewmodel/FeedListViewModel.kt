package com.tether.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tether.app.domain.model.Article
import com.tether.app.domain.model.Feed
import com.tether.app.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedListUiState(
    val feeds: List<Feed> = emptyList(),
    val articles: List<Article> = emptyList(),
    val selectedFeedId: Long? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class FeedListViewModel(
    private val feedRepository: FeedRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _selectedFeedId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<FeedListUiState> = combine(
        feedRepository.getAllFeeds(),
        feedRepository.getAllArticles(),
        _selectedFeedId,
        _isLoading,
        _error
    ) { feeds, articles, selectedFeed, isLoading, error ->
        val filteredArticles = if (selectedFeed == null) {
            articles
        } else {
            articles.filter { it.feedId == selectedFeed }
        }
        FeedListUiState(feeds, filteredArticles, selectedFeed, isLoading, error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FeedListUiState()
    )

    fun selectFeed(feedId: Long?) {
        _selectedFeedId.update { feedId }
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
}
