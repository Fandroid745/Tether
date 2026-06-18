import com.tether.app.data.network.model.RssFeed
import nl.adaptivity.xmlutil.serialization.XML
import java.io.File

fun main() {
    val xmlText = """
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

    val xmlFormat = XML {
        defaultPolicy {
            ignoreUnknownChildren()
        }
    }
    try {
        val feed = xmlFormat.decodeFromString(RssFeed.serializer(), xmlText)
        println("SUCCESS: contentEncoded = " + feed.channel?.item?.firstOrNull()?.contentEncoded)
    } catch (e: Exception) {
        println("ERROR: " + e.message)
    }
}
