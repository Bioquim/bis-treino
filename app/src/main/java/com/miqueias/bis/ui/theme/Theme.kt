package com.miqueias.bis.ui.theme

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

/**
 * Design Anilha — Material 3 na identidade do ícone: vermelho, preto e branco.
 * Espaçamento na escala 4/8 do guia de design; margem lateral de 16 dp.
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFFD81E26),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF5F0005),
    secondary = Color(0xFF111114),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4E1E6),
    onSecondaryContainer = Color(0xFF111114),
    tertiary = Color(0xFF5B5B66),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4E1E6),
    onTertiaryContainer = Color(0xFF111114),
    background = Color(0xFFFAF7F7),
    onBackground = Color(0xFF111114),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111114),
    surfaceVariant = Color(0xFFF0EBEB),
    onSurfaceVariant = Color(0xFF5B5457),
    outline = Color(0xFFD8CFCF),
    outlineVariant = Color(0xFFE8E0E0)
)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF6B61),
    onPrimary = Color(0xFF5F0005),
    primaryContainer = Color(0xFF8C1116),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFF111114),
    secondaryContainer = Color(0xFF2B2B30),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFFC9C4CC),
    onTertiary = Color(0xFF111114),
    tertiaryContainer = Color(0xFF2B2B30),
    onTertiaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFF0D0D0F),
    onBackground = Color(0xFFF7F2F2),
    surface = Color(0xFF17171A),
    onSurface = Color(0xFFF7F2F2),
    surfaceVariant = Color(0xFF232328),
    onSurfaceVariant = Color(0xFFC9C0C2),
    outline = Color(0xFF4A4448),
    outlineVariant = Color(0xFF332E31)
)
)

private val BisTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
)

private val BisShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/** Gradiente vermelho do card do próximo treino (igual nos dois temas). */
val HeroGradientTop = Color(0xFFE6212A)
val HeroGradientBottom = Color(0xFF111114)

/**
 * themeMode: "sistema" (padrão), "claro" ou "escuro" — salvo nas preferências
 * do app e trocado na tela Plano (seção Aparência).
 */
@Composable
fun AnilhaTheme(themeMode: String = "sistema", content: @Composable () -> Unit) {
    val darkTheme = when (themeMode) {
        "claro" -> false
        "escuro" -> true
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BisTypography,
        shapes = BisShapes,
        content = content
    )
}
