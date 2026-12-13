package com.cheikhiyya.tariqa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.cheikhiyya.tariqa.nav.RootNavigation
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.screens.SplashScreen
import com.cheikhiyya.tariqa.ui.theme.TariqaCheikhiyyaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // تحميل الإعدادات المحفوظة (الوضع الليلي، حجم الخط، العدادات)
        AppSettings.init(this)
        com.cheikhiyya.tariqa.util.Reminders.schedule(this)
        // شريط الحالة بأيقونات فاتحة فوق الخلفية الزمرّدية
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(0xFF041A13.toInt()),
        )
        setContent {
            // Toda la interfaz se fuerza a derecha-a-izquierda (árabe),
            // sin depender de la configuración regional del teléfono.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                TariqaCheikhiyyaTheme {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var showSplash by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
    } else {
        RootNavigation()
    }
}
