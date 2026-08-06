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
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.getStringFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class KeywordsViewModel(
    private val settings: ObservableSettings,
) : ViewModel() {

    val blockedKeywords: StateFlow<List<String>> =
        settings.getStringFlow("blocked_keywords", "")
            .map { it.split(",").map { kw -> kw.trim() }.filter { kw -> kw.isNotEmpty() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addBlockedKeyword(keyword: String) {
        val current = settings.getString("blocked_keywords", "")
        val currentList = current.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        if (!currentList.contains(keyword)) {
            currentList.add(keyword)
            settings.putString("blocked_keywords", currentList.joinToString(","))
        }
    }

    fun removeBlockedKeyword(keyword: String) {
        val current = settings.getString("blocked_keywords", "")
        val currentList = current.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        if (currentList.contains(keyword)) {
            currentList.remove(keyword)
            settings.putString("blocked_keywords", currentList.joinToString(","))
        }
    }
}
