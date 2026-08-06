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

package com.fandroid745.tether

import com.fandroid745.tether.data.network.model.RssFeed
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
