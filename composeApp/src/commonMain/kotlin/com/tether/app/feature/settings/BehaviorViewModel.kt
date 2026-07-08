 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
package com.tether.app.feature.settings

import androidx.lifecycle.ViewModel
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.boolean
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
