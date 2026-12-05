package com.exemplo.meuapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ARENA+ — identidade visual oficial
// Roxo elétrico #8B00FF, roxo secundário #6500CC, preto #08080D,
// card #14141D, branco #FFFFFF, cinza #A5A5B5.
val ArenaPurple = Color(0xFF8B00FF)
val ArenaPurpleDark = Color(0xFF6500CC)
val ArenaBlack = Color(0xFF08080D)
val ArenaCard = Color(0xFF14141D)
val ArenaWhite = Color(0xFFFFFFFF)
val ArenaGrey = Color(0xFFA5A5B5)
val ArenaLiveRed = Color(0xFFE53935)

private val ArenaColorScheme = darkColorScheme(
    primary = ArenaPurple,
    secondary = ArenaPurpleDark,
    tertiary = ArenaPurple,
    background = ArenaBlack,
    surface = ArenaCard,
    surfaceVariant = Color(0xFF1E1E2A),
    onPrimary = ArenaWhite,
    onSecondary = ArenaWhite,
    onBackground = ArenaWhite,
    onSurface = ArenaWhite,
    error = ArenaLiveRed
)

private val ArenaTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = ArenaWhite),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = ArenaWhite),
    titleLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = ArenaWhite),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ArenaWhite),
    titleSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ArenaWhite),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, color = ArenaWhite),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = ArenaWhite),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, color = ArenaGrey),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ArenaWhite),
    labelMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ArenaWhite)
)

@Composable
fun MeuAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ArenaColorScheme, typography = ArenaTypography, content = content)
}

// Alias com o nome da marca, para uso futuro.
@Composable
fun ArenaTheme(content: @Composable () -> Unit) {
    MeuAppTheme(content)
}
