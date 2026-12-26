package et.ethioexamprep.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF123D31)
private val Gold = Color(0xFFD6A63D)
private val Ivory = Color(0xFFF4F1E8)
private val Charcoal = Color(0xFF18221F)

@Composable
fun EthioExamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            onPrimary = Charcoal,
            secondary = Color(0xFF8DB7A2),
            background = Charcoal,
            surface = Green,
            onSurface = Ivory,
            onBackground = Ivory
        ),
        content = content
    )
}
