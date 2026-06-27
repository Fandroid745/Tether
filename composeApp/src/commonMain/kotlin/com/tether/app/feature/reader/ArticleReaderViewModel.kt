package com.tether.app.feature.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tether.app.core.network.ArticleExtractor
import com.tether.app.core.network.RssFetcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ExtractionState {
    object Idle : ExtractionState()

    object Extracting : ExtractionState()

    data class Success(val content: String) : ExtractionState()

    object Error : ExtractionState()
}

class ArticleReaderViewModel(
    private val rssFetcher: RssFetcher,
) : ViewModel() {
    private val _extractionState = MutableStateFlow<ExtractionState>(ExtractionState.Idle)
    val extractionState: StateFlow<ExtractionState> = _extractionState.asStateFlow()

    fun extractArticleContent(
        link: String,
        localContent: String,
    ) {
        if (_extractionState.value is ExtractionState.Success || _extractionState.value is ExtractionState.Extracting) {
            return
        }

        if (localContent.length >= 500) {
            _extractionState.value = ExtractionState.Success(localContent)
            return
        }

        _extractionState.value = ExtractionState.Extracting
        viewModelScope.launch {
            try {
                val html = rssFetcher.fetchHtml(link)
                val extractor = ArticleExtractor()
                val extractedContent = extractor.extractContent(link, html)
                if (extractedContent != null && extractedContent.isNotBlank()) {
                    _extractionState.value = ExtractionState.Success(extractedContent)
                } else {
                    _extractionState.value = ExtractionState.Error
                }
            } catch (e: Exception) {
                _extractionState.value = ExtractionState.Error
            }
        }
    }
}
