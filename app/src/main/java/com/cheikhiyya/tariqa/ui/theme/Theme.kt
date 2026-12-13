package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.settings.AppSettings

private val CheikhiyyaTypography = Typography(
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun TariqaCheikhiyyaTheme(content: @Composable () -> Unit) {
    val colorScheme = if (AppSettings.darkMode) {
        darkColorScheme(
            primary = Gold,
            onPrimary = Primary,
            secondary = Gold,
            onSecondary = Primary,
            background = Cream,
            onBackground = TextDark,
            surface = Cream,
            onSurface = TextDark,
            surfaceVariant = CardBg,
            onSurfaceVariant = TextMuted,
        )
    } else {
        lightColorScheme(
            primary = Primary,
            onPrimary = Cream,
            secondary = Gold,
            onSecondary = Primary,
            background = Cream,
            onBackground = TextDark,
            surface = Cream,
            onSurface = TextDark,
        )
    }

    // حجم الخط: نضرب مقياس خط الهاتف في الاختيار المحفوظ داخل التطبيق،
    // فيكبر أو يصغر كل نص (sp) في كل الشاشات دفعة واحدة.
    val base = LocalDensity.current
    val scaledDensity = Density(base.density, base.fontScale * AppSettings.fontScale)

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CheikhiyyaTypography,
            content = content,
        )
    }
}
