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

package com.fandroid745.tether.feature.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fandroid745.tether.core.domain.repository.FeedRepository
import com.fandroid745.tether.core.network.ArticleExtractor
import com.fandroid745.tether.core.network.RssFetcher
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
    private val feedRepository: FeedRepository,
) : ViewModel() {
    private val _extractionState = MutableStateFlow<ExtractionState>(ExtractionState.Idle)
    val extractionState: StateFlow<ExtractionState> = _extractionState.asStateFlow()

    fun extractArticleContent(
        articleId: Long,
        link: String,
        localContent: String,
        saveForOffline: Boolean,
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
                    if (saveForOffline) {
                        feedRepository.updateArticleContent(articleId, extractedContent)
                    }
                } else {
                    _extractionState.value = ExtractionState.Error
                }
            } catch (e: Exception) {
                _extractionState.value = ExtractionState.Error
            }
        }
    }
}
