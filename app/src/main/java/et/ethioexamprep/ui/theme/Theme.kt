package et.ethioexamprep.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF0B2D78)
private val Gold = Color(0xFFD6A63D)
private val Paper = Color(0xFFF5F7FC)
private val Ink = Color(0xFF13264D)
private val MutedBlue = Color(0xFF5E6D88)
private val SoftBlue = Color(0xFFE9EEFA)

@Composable
fun EthioExamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy,
            onPrimary = Color.White,
            primaryContainer = SoftBlue,
            onPrimaryContainer = Ink,
            secondary = Gold,
            onSecondary = Ink,
            secondaryContainer = Color(0xFFFFF2C8),
            onSecondaryContainer = Ink,
            background = Paper,
            onBackground = Ink,
            surface = Color.White,
            onSurface = Ink,
            surfaceVariant = SoftBlue,
            onSurfaceVariant = MutedBlue,
            outline = Color(0xFFCCD6E8),
            error = Color(0xFFB3261E)
        ),
        content = content
    )
}
