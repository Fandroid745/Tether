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

package com.fandroid745.tether.core.domain.model

data class Feed(
    val id: Long,
    val title: String,
    val url: String,
    val link: String,
    val description: String,
    val unreadCount: Int = 0,
    val category: String? = null,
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
