import kotlinx.datetime.*
import kotlinx.datetime.format.*

fun test() {
    val format = DateTimeComponents.Format {
        byUnicodePattern("EEE, dd MMM yyyy HH:mm:ss Z")
    }
}
