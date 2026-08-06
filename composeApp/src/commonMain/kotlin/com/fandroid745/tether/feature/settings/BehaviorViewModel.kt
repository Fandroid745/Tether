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
import com.russhwolf.settings.ObservableSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BehaviorConfig(
    val openInReaderMode: Boolean = true,
    val saveForOffline: Boolean = false
)

class BehaviorViewModel(
    private val settings: ObservableSettings
) : ViewModel() {
    private val _config = MutableStateFlow(
        BehaviorConfig(
            openInReaderMode = settings.getBoolean("behavior_open_in_reader_mode", true),
            saveForOffline = settings.getBoolean("behavior_save_for_offline", false)
        )
    )
    val config: StateFlow<BehaviorConfig> = _config.asStateFlow()

    fun updateOpenInReaderMode(value: Boolean) {
        settings.putBoolean("behavior_open_in_reader_mode", value)
        _config.update { it.copy(openInReaderMode = value) }
    }

    fun updateSaveForOffline(value: Boolean) {
        settings.putBoolean("behavior_save_for_offline", value)
        _config.update { it.copy(saveForOffline = value) }
    }
}
