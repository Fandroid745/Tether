import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.text.AnnotatedString

fun test(clipboard: Clipboard) {
    // We will let the compiler tell us the methods!
    clipboard.setText(AnnotatedString("test"))
}
