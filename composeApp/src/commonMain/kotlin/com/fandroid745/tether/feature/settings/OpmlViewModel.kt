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

package com.fandroid745.tether.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fandroid745.tether.core.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OpmlUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
)

class OpmlViewModel(
    private val feedRepository: FeedRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OpmlUiState())
    val uiState: StateFlow<OpmlUiState> = _uiState

    fun importOpml(opmlContent: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = feedRepository.importOpml(opmlContent)
            if (result.isFailure) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to import OPML: ${result.exceptionOrNull()?.message}") }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun exportOpml(onExport: (String) -> Unit) {
        viewModelScope.launch {
            val content = feedRepository.exportOpml()
            onExport(content)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
