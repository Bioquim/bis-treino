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
 * Design BiS — fundo claro quente, cards brancos arredondados e vermelho
 * como cor de destaque (o mesmo vermelho do design-alvo enviado pelo usuário).
 * O tema escuro é a versão escura do mesmo design.
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFFBE3A2B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFADCD7),
    onPrimaryContainer = Color(0xFF7A1F16),
    secondary = Color(0xFF8C6D2F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E3C0),
    onSecondaryContainer = Color(0xFF4A3608),
    tertiary = Color(0xFF0F4C5C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5EDEA),
    onTertiaryContainer = Color(0xFF0B3B47),
    background = Color(0xFFF5F1EC),
    onBackground = Color(0xFF1D1B19),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1D1B19),
    surfaceVariant = Color(0xFFEFE8DF),
    onSurfaceVariant = Color(0xFF6E675F),
    outline = Color(0xFFD8CFC4),
    outlineVariant = Color(0xFFE8E0D6)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE0654F),
    onPrimary = Color(0xFF3A0E08),
    primaryContainer = Color(0xFF5A241C),
    onPrimaryContainer = Color(0xFFFADCD7),
    secondary = Color(0xFFC9A961),
    onSecondary = Color(0xFF241A05),
    secondaryContainer = Color(0xFF3D3118),
    onSecondaryContainer = Color(0xFFF3E3C0),
    tertiary = Color(0xFF7FB3C0),
    onTertiary = Color(0xFF0B2E38),
    tertiaryContainer = Color(0xFF1E3A40),
    onTertiaryContainer = Color(0xFFD5EDEA),
    background = Color(0xFF17120F),
    onBackground = Color(0xFFF5EFE9),
    surface = Color(0xFF241C18),
    onSurface = Color(0xFFF5EFE9),
    surfaceVariant = Color(0xFF33291F),
    onSurfaceVariant = Color(0xFFB8A99B),
    outline = Color(0xFF57493C),
    outlineVariant = Color(0xFF3A2F26)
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
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Gradiente vermelho do card do próximo treino (igual nos dois temas). */
val HeroGradientTop = Color(0xFFC0392B)
val HeroGradientBottom = Color(0xFF7A1F16)

/**
 * themeMode: "sistema" (padrão), "claro" ou "escuro" — salvo nas preferências
 * do app e trocado na tela Plano (seção Aparência).
 */
@Composable
fun BiSTheme(themeMode: String = "sistema", content: @Composable () -> Unit) {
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
