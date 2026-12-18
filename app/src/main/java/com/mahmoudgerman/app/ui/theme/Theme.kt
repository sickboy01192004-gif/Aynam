package com.mahmoudgerman.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

// Brand & editorial surface tokens
val BrandTeal = Color(0xFF183D3D)
val BrandTealBright = Color(0xFF285C5C)
val BrandTealDarkMode = Color(0xFF63CFCB)
val BrandGold = Color(0xFFE09F3E)
val BrandGoldSoft = Color(0xFFFDF3E1)
val BrandGoldSoftDark = Color(0xFF3A2C14)

val IvoryCanvas = Color(0xFFFAF7F2)
val IvorySurfaceVariant = Color(0xFFF1ECE3)
val PureCard = Color(0xFFFFFFFF)
val WarmBorder = Color(0xFFE8E0D2)
val InkText = Color(0xFF1A1F21)
val MutedInk = Color(0xFF5F6B6E)

val DarkCanvas = Color(0xFF111517)
val DarkSurface = Color(0xFF1B2124)
val DarkSurfaceVariant = Color(0xFF252D31)
val DarkBorder = Color(0xFF2F393E)
val DarkInkText = Color(0xFFF2EFE9)
val DarkMutedInk = Color(0xFFA2AFB2)

// Semantic German Article Colors (Bauhaus gender coding)
val DerCobalt = Color(0xFF1D63DC)
val DerTintLight = Color(0xFFE8F0FE)
val DerTintDark = Color(0xFF182A4A)
val DerOnTintDark = Color(0xFF8AB4FF)

val DieCrimson = Color(0xFFD6335C)
val DieTintLight = Color(0xFFFDECEF)
val DieTintDark = Color(0xFF471C28)
val DieOnTintDark = Color(0xFFFF8AA6)

val DasEmerald = Color(0xFF0D8A6A)
val DasTintLight = Color(0xFFE6F6F1)
val DasTintDark = Color(0xFF12362D)
val DasOnTintDark = Color(0xFF6EE0BF)

val SuccessGreen = Color(0xFF15803D)
val SuccessTintLight = Color(0xFFE7F7ED)
val SuccessTintDark = Color(0xFF143521)

@Immutable
data class ArticleColorPalette(
    val der: Color,
    val derContainer: Color,
    val die: Color,
    val dieContainer: Color,
    val das: Color,
    val dasContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val success: Color,
    val successContainer: Color,
    val cardBorder: Color,
    val imageBackdrop: Color
)

private val LightArticlePalette = ArticleColorPalette(
    der = DerCobalt,
    derContainer = DerTintLight,
    die = DieCrimson,
    dieContainer = DieTintLight,
    das = DasEmerald,
    dasContainer = DasTintLight,
    gold = BrandGold,
    goldContainer = BrandGoldSoft,
    success = SuccessGreen,
    successContainer = SuccessTintLight,
    cardBorder = WarmBorder,
    imageBackdrop = IvoryCanvas
)

private val DarkArticlePalette = ArticleColorPalette(
    der = DerOnTintDark,
    derContainer = DerTintDark,
    die = DieOnTintDark,
    dieContainer = DieTintDark,
    das = DasOnTintDark,
    dasContainer = DasTintDark,
    gold = Color(0xFFF4B858),
    goldContainer = BrandGoldSoftDark,
    success = Color(0xFF5EE38A),
    successContainer = SuccessTintDark,
    cardBorder = DarkBorder,
    imageBackdrop = Color(0xFFF6F2EA) // keeps gouache cream illustration seamless in dark mode
)

val LocalArticleColors = staticCompositionLocalOf { LightArticlePalette }

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val GermanFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5E6E5),
    onPrimaryContainer = BrandTeal,
    secondary = BrandGold,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = BrandGoldSoft,
    onSecondaryContainer = Color(0xFF5E3C00),
    tertiary = DasEmerald,
    onTertiary = Color.White,
    tertiaryContainer = DasTintLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = IvoryCanvas,
    onBackground = InkText,
    surface = PureCard,
    onSurface = InkText,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = MutedInk,
    surfaceContainerLowest = PureCard,
    surfaceContainerLow = Color(0xFFF7F3EC),
    surfaceContainer = IvorySurfaceVariant,
    surfaceContainerHigh = Color(0xFFEAE3D8),
    outline = Color(0xFFCFC6B8),
    outlineVariant = WarmBorder,
    error = DieCrimson,
    onError = Color.White,
    errorContainer = DieTintLight,
    onErrorContainer = Color(0xFF7D112C)
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandTealDarkMode,
    onPrimary = Color(0xFF042625),
    primaryContainer = Color(0xFF1D4545),
    onPrimaryContainer = Color(0xFFBDF0EE),
    secondary = Color(0xFFF4B858),
    onSecondary = Color(0xFF332100),
    secondaryContainer = BrandGoldSoftDark,
    onSecondaryContainer = Color(0xFFFCD99D),
    tertiary = DasOnTintDark,
    onTertiary = Color(0xFF043025),
    tertiaryContainer = DasTintDark,
    onTertiaryContainer = DasOnTintDark,
    background = DarkCanvas,
    onBackground = DarkInkText,
    surface = DarkSurface,
    onSurface = DarkInkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedInk,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = Color(0xFF161B1D),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    outline = Color(0xFF475459),
    outlineVariant = DarkBorder,
    error = DieOnTintDark,
    onError = Color(0xFF4A0A1B),
    errorContainer = DieTintDark,
    onErrorContainer = DieOnTintDark
)

val MahmoudTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

val MahmoudShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MahmoudGermanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val articleColors = if (darkTheme) DarkArticlePalette else LightArticlePalette

    CompositionLocalProvider(LocalArticleColors provides articleColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MahmoudTypography,
            shapes = MahmoudShapes,
            content = content
        )
    }
}
