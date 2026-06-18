import java.util.Base64

fun main() {
    val html = "<html><body>Hello World</body></html>"
    val encoded = Base64.getEncoder().encodeToString(html.toByteArray(Charsets.UTF_8))
    println(encoded)
}
