package studio.credson.syntaxdex.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun SyntaxDexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF7B2FBE),
            secondary = Color(0xFF00BFFF),
            background = Color(0xFF0D0D1A),
            surface = Color(0xFF1A1A2E),
            onPrimary = Color(0xFFE8E8F0),
            onBackground = Color(0xFFE8E8F0),
            onSurface = Color(0xFFE8E8F0)
        ),
        typography = SyntaxDexTypography,
        content = content
    )
}
