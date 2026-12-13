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
 * خط «أميري» (طابع المخطوطات) للنصوص الصوفية: الأبيات، الأذكار، المقالات.
 * ملفات الخط تُنزَّل أثناء البناء على GitHub إلى res/font. إن لم توجد،
 * نستعمل خط النسخ الافتراضي للهاتف، ويبقى التطبيق يعمل.
 */
val LocalSufiFont = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

@Suppress("DiscouragedApi")
private fun loadAmiri(context: android.content.Context): FontFamily {
    val res = context.resources
    val pkg = context.packageName
    val regular = res.getIdentifier("amiri_regular", "font", pkg)
    val bold = res.getIdentifier("amiri_bold", "font", pkg)
    if (regular == 0) return FontFamily.Serif
    val fonts = mutableListOf(Font(regular, FontWeight.Normal))
    if (bold != 0) fonts += Font(bold, FontWeight.Bold)
    return FontFamily(fonts)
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
    val sufi = remember { loadAmiri(context) }

    // حجم الخط: مقياس خط الهاتف × الاختيار المحفوظ داخل التطبيق
    val base = LocalDensity.current
    val scaledDensity = Density(base.density, base.fontScale * AppSettings.fontScale)

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalSufiFont provides sufi,
    ) {
        MaterialTheme(
            colorScheme = when {
                !AppSettings.classicDesign -> EmeraldScheme
                AppSettings.darkMode -> ClassicDarkScheme
                else -> ClassicLightScheme
            },
            typography = CheikhiyyaTypography,
            content = content,
        )
    }
}
