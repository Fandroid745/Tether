package com.tether.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tether.app.core.domain.model.ThemeConfig
import com.tether.app.core.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeViewModel(
    private val themeRepository: ThemeRepository,
) : ViewModel() {
    val themeConfig: StateFlow<ThemeConfig> =
        themeRepository.themeConfig
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = ThemeConfig(),
            )

    fun setThemeConfig(config: ThemeConfig) {
        viewModelScope.launch {
            themeRepository.setThemeConfig(config)
        }
    }
}
