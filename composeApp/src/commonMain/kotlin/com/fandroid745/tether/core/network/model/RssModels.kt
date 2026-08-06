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

package com.fandroid745.tether.core.network.model

import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.serialization.XmlElement
import nl.adaptivity.xmlutil.serialization.XmlSerialName

@Suppress("UnsafeOptInUsageError")
@Serializable
@XmlSerialName("rss", namespace = "", prefix = "")
data class RssFeed(
    val channel: RssChannel? = null,
)

@Suppress("UnsafeOptInUsageError")
@Serializable
@XmlSerialName("channel", namespace = "", prefix = "")
data class RssChannel(
    @XmlElement(true) val title: String? = null,
    @XmlElement(true) val link: String? = null,
    @XmlElement(true) val description: String? = null,
    @XmlElement(true) val item: List<RssItem> = emptyList(),
)

@Suppress("UnsafeOptInUsageError")
@Serializable
@XmlSerialName("item", namespace = "", prefix = "")
data class RssItem(
    @XmlElement(true) val title: String? = null,
    @XmlElement(true) val link: String? = null,
    @XmlElement(true) val description: String? = null,
    @XmlElement(true) val pubDate: String? = null,
    @XmlElement(true) @XmlSerialName("contentEncoded") val contentEncoded: String? = null,
    @XmlElement(true) val enclosure: Enclosure? = null,
)

@Suppress("UnsafeOptInUsageError")
@Serializable
@XmlSerialName("enclosure", namespace = "", prefix = "")
data class Enclosure(
    val url: String? = null,
    val type: String? = null,
)
