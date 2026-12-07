package com.prokodev.trava.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object TravaBrand {
    val primary = Color(0xFF9C27B0)
    val deep = Color(0xFF7B1FA2)
}

internal object Space {
    val tight = 4.dp
    val small = 8.dp
    val item = 12.dp
    val margin = 16.dp
    val section = 24.dp
    val large = 32.dp
    val touch = 48.dp
}

private val LightColors = lightColorScheme(
    primary = TravaBrand.primary, onPrimary = Color.White,
    primaryContainer = Color(0xFFE7C7F0), onPrimaryContainer = Color(0xFF4A1858),
    secondary = TravaBrand.deep, onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3B2E4), onSecondaryContainer = Color(0xFF432352),
    background = Color(0xFFEEE5F5), onBackground = Color(0xFF261A2E),
    surface = Color(0xFFEEE5F5), onSurface = Color(0xFF261A2E),
    surfaceContainerLowest = Color(0xFFFCF7FF), surfaceContainerLow = Color(0xFFF8F1FC),
    surfaceContainer = Color(0xFFE6D6EF), surfaceContainerHigh = Color(0xFFDAC9E7),
    surfaceContainerHighest = Color(0xFFD3BEDE),
    surfaceVariant = Color(0xFFDAC9E7), onSurfaceVariant = Color(0xFF56465F),
    outline = Color(0xFF796683), outlineVariant = Color(0xFFC4B0D0),
    error = Color(0xFFB3261E), onError = Color.White,
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFE2A6F2), onPrimary = Color(0xFF3E004D),
    primaryContainer = Color(0xFF562463), onPrimaryContainer = Color(0xFFF7D8FF),
    secondary = Color(0xFFD8B8E6), onSecondary = Color(0xFF3D234B),
    secondaryContainer = Color(0xFF4D3655), onSecondaryContainer = Color(0xFFF1DCF7),
    background = Color(0xFF161218), onBackground = Color(0xFFEAE1EC),
    surface = Color(0xFF161218), onSurface = Color(0xFFEAE1EC),
    surfaceContainerLowest = Color(0xFF110E13), surfaceContainerLow = Color(0xFF1D181F),
    surfaceContainer = Color(0xFF211B24), surfaceContainerHigh = Color(0xFF2C2430),
    surfaceContainerHighest = Color(0xFF382F3D),
    surfaceVariant = Color(0xFF2C2430), onSurfaceVariant = Color(0xFFCFC2D3),
    outline = Color(0xFFA294A7), outlineVariant = Color(0xFF4D4452),
    error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
)

private fun type(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontSize = size.sp, lineHeight = lineHeight.sp, fontWeight = weight)

private val TextStyles = Typography(
    headlineMedium = type(28, 36, FontWeight.SemiBold),
    headlineSmall = type(24, 32, FontWeight.SemiBold),
    titleLarge = type(20, 28, FontWeight.SemiBold),
    titleMedium = type(16, 24, FontWeight.SemiBold),
    bodyLarge = type(16, 24), bodyMedium = type(14, 20),
    labelMedium = type(12, 16, FontWeight.Medium),
)

@Composable
fun TraVaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = TextStyles,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}
