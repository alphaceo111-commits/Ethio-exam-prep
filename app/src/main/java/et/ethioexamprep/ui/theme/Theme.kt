package et.ethioexamprep.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF0B2D78)
private val Gold = Color(0xFFD6A63D)
private val Ivory = Color(0xFFF7FAFF)
private val Charcoal = Color(0xFF071B4A)

@Composable
fun EthioExamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            onPrimary = Charcoal,
            secondary = Color(0xFF70A7FF),
            background = Charcoal,
            surface = Green,
            onSurface = Ivory,
            onBackground = Ivory
        ),
        content = content
    )
}
