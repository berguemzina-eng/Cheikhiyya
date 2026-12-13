package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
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

private val EmeraldScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Primary,
    secondary = GoldLight,
    onSecondary = Primary,
    background = EmeraldDeep,
    onBackground = TextDark,
    surface = EmeraldDeep,
    onSurface = TextDark,
    surfaceVariant = CardBg,
    onSurfaceVariant = TextMuted,
    surfaceContainer = EmeraldNight,
    outline = BorderColor,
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
            colorScheme = EmeraldScheme,
            typography = CheikhiyyaTypography,
            content = content,
        )
    }
}
