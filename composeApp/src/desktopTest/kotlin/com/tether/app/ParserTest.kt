package com.tether.app

import com.tether.app.data.network.model.RssFeed
import nl.adaptivity.xmlutil.serialization.XML
import org.junit.Test
import kotlin.test.assertNotNull

class ParserTest {
    @Test
    fun testContentEncodedParsing() {
        val xmlText =
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:content="http://purl.org/rss/1.0/modules/content/">
                <channel>
                    <title>Test Feed</title>
                    <item>
                        <title>Test Article</title>
                        <link>http://example.com</link>
                        <description>Short summary</description>
                        <content:encoded><![CDATA[<p>Full article body</p>]]></content:encoded>
                    </item>
                </channel>
            </rss>
            """.trimIndent()

        val xmlFormat =
            XML {
                defaultPolicy {
                    ignoreUnknownChildren()
                }
            }
        val feed = xmlFormat.decodeFromString(RssFeed.serializer(), xmlText)
        println("PARSED CONTENT ENCODED: " + feed.channel?.item?.firstOrNull()?.contentEncoded)
        assertNotNull(feed.channel?.item?.firstOrNull()?.contentEncoded)
    }
}
