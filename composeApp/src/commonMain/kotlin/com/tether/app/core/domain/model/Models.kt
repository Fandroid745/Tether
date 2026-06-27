package com.tether.app.core.domain.model

data class Feed(
    val id: Long,
    val title: String,
    val url: String,
    val link: String,
    val description: String,
    val unreadCount: Int = 0,
)

data class Article(
    val id: Long,
    val feedId: Long,
    val title: String,
    val link: String,
    val description: String,
    val content: String?,
    val pubDate: Long,
    val imageUrl: String?,
    val isRead: Boolean = false,
    val isBookmarked: Boolean = false,
)

enum class ThemeMode {
    SYSTEM_DEFAULT,
    LIGHT,
    DARK,
}

data class ThemeConfig(
    val themeMode: ThemeMode = ThemeMode.SYSTEM_DEFAULT,
    val useDynamicColor: Boolean = true,
    val useBlackTheme: Boolean = false,
    val seedColorHex: String? = null,
)
