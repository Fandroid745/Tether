package com.tether.app.core.network.model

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
