import java.io.File
import java.net.URL

fun main() {
    val xmlText = URL("https://news.ycombinator.com/rss").readText()
    println(xmlText.take(500))
}
