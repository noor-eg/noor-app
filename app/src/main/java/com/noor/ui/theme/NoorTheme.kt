package com.noor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object NoorColors {
    val ToolbarDark = Color(0xFF1A1A1D)
    val SurfaceDark = Color(0xFF121212)
    val HeaderBgDark = Color(0xFF232327)
    val TitleDark = Color(0xFFEDEDED)
    val SubtitleDark = Color(0xFF9E9E9E)
    val DividerDark = Color(0x22FFFFFF)
    val Gold = Color(0xFFE2AF56)
}

private val NoorDarkColors = darkColorScheme(
    primary = NoorColors.Gold,
    secondary = Color(0xFF1F6FB2),
    background = NoorColors.SurfaceDark,
    surface = NoorColors.ToolbarDark,
    onPrimary = Color.Black,
    onBackground = NoorColors.TitleDark,
    onSurface = NoorColors.TitleDark,
    onSurfaceVariant = NoorColors.SubtitleDark,
    surfaceVariant = NoorColors.HeaderBgDark,
    outlineVariant = NoorColors.DividerDark
)

@Composable
fun NoorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoorDarkColors,
        content = content
    )
}
