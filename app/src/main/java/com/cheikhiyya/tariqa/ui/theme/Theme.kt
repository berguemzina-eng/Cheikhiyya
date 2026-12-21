package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.settings.AppSettings

/**
 * خط العناوين المختار في fonts.txt (TITLE). يُنزَّل أثناء البناء على GitHub
 * إلى res/font. إن لم يوجد نستعمل خط الهاتف، ويبقى التطبيق يعمل.
 */
val LocalSufiFont = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

/** خط النصوص المختار في fonts.txt (BODY). */
val LocalBodyFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

/** يطبّق خط النصوص على كل أنماط Material، فيصير الخط الافتراضي لكل التطبيق. */
private fun typographyWith(font: FontFamily): Typography {
    val t = CheikhiyyaTypography
    return Typography(
        displayLarge = t.displayLarge.copy(fontFamily = font),
        displayMedium = t.displayMedium.copy(fontFamily = font),
        displaySmall = t.displaySmall.copy(fontFamily = font),
        headlineLarge = t.headlineLarge.copy(fontFamily = font),
        headlineMedium = t.headlineMedium.copy(fontFamily = font),
        headlineSmall = t.headlineSmall.copy(fontFamily = font),
        titleLarge = t.titleLarge.copy(fontFamily = font),
        titleMedium = t.titleMedium.copy(fontFamily = font),
        titleSmall = t.titleSmall.copy(fontFamily = font),
        bodyLarge = t.bodyLarge.copy(fontFamily = font),
        bodyMedium = t.bodyMedium.copy(fontFamily = font),
        bodySmall = t.bodySmall.copy(fontFamily = font),
        labelLarge = t.labelLarge.copy(fontFamily = font),
        labelMedium = t.labelMedium.copy(fontFamily = font),
        labelSmall = t.labelSmall.copy(fontFamily = font),
    )
}

@Suppress("DiscouragedApi")
/**
 * يحمّل خطاً نزّله البناء من fonts.txt: <prefix>_regular و<prefix>_bold.
 * الخطوط المتغيّرة الوزن تأخذ الوزن من variationSettings، والعادية تتجاهلها.
 */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
@Suppress("DiscouragedApi")
private fun loadFamily(context: android.content.Context, prefix: String, fallback: FontFamily): FontFamily {
    val res = context.resources
    val pkg = context.packageName
    val regular = res.getIdentifier("${prefix}_regular", "font", pkg)
    if (regular == 0) return fallback
    val bold = res.getIdentifier("${prefix}_bold", "font", pkg).takeIf { it != 0 } ?: regular
    fun w(id: Int, weight: Int) = Font(
        id, FontWeight(weight),
        variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(
            androidx.compose.ui.text.font.FontVariation.weight(weight)
        )
    )
    return FontFamily(w(regular, 400), w(regular, 500), w(bold, 600), w(bold, 700))
}

private val CheikhiyyaTypography = Typography(
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
)

private val ClassicLightScheme = lightColorScheme(
    primary = Color(0xFF0B3D2E),
    onPrimary = Color(0xFFFBF6EC),
    secondary = Gold,
    onSecondary = Color(0xFF0B3D2E),
    background = Color(0xFFFBF6EC),
    onBackground = Color(0xFF1E2A24),
    surface = Color(0xFFFBF6EC),
    onSurface = Color(0xFF1E2A24),
)

private val ClassicDarkScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF0A3326),
    secondary = Gold,
    onSecondary = Color(0xFF0A3326),
    background = Color(0xFF0E1814),
    onBackground = Color(0xFFEDE6D6),
    surface = Color(0xFF0E1814),
    onSurface = Color(0xFFEDE6D6),
    surfaceVariant = Color(0xFF17241E),
    onSurfaceVariant = Color(0xFFA7B4AC),
)

private val EmeraldScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF0B3D2E),
    secondary = GoldLight,
    onSecondary = Color(0xFF0B3D2E),
    background = EmeraldDeep,
    onBackground = Color(0xFFEFE7D3),
    surface = EmeraldDeep,
    onSurface = Color(0xFFEFE7D3),
    surfaceVariant = Color(0xFF0C3227),
    onSurfaceVariant = Color(0xFF9DB5A9),
    surfaceContainer = EmeraldNight,
    outline = Color(0x38E4C97A),
)

@Composable
fun TariqaCheikhiyyaTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val sufi = remember { loadFamily(context, "title", FontFamily.Serif) }
    val body = remember { loadFamily(context, "body", FontFamily.Default) }
    val typography = remember(body) { typographyWith(body) }

    // حجم الخط: مقياس خط الهاتف × الاختيار المحفوظ داخل التطبيق
    val base = LocalDensity.current
    val scaledDensity = Density(base.density, base.fontScale * AppSettings.fontScale)

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalSufiFont provides sufi,
        LocalBodyFont provides body,
    ) {
        MaterialTheme(
            colorScheme = when {
                !AppSettings.classicDesign -> EmeraldScheme
                AppSettings.darkMode -> ClassicDarkScheme
                else -> ClassicLightScheme
            },
            typography = typography,
            content = content,
        )
    }
}
