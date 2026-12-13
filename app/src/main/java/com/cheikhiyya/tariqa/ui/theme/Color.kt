package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.ui.graphics.Color
import com.cheikhiyya.tariqa.settings.AppSettings

// الألوان تتبدل تلقائيا بين الوضع النهاري والوضع الليلي.
// كل لون "getter" يقرأ AppSettings.darkMode، فتُعاد رسم الشاشات فور
// تغيير الإعداد دون الحاجة لتعديل كل شاشة على حدة.

private val dark get() = AppSettings.darkMode

// ثابتة في الوضعين (هوية الطريقة: الأخضر والذهبي)
val Primary: Color get() = if (dark) Color(0xFF0A3326) else Color(0xFF0B3D2E)
val PrimaryLight: Color get() = if (dark) Color(0xFF124D39) else Color(0xFF155A43)
val Gold = Color(0xFFC9A24B)
val GoldLight = Color(0xFFE4C97A)
val LeafAccent = Color(0xFF3ECF8E) // verde esmeralda brillante، لعقد "شجرة السلسلة"

// خلفية دائرة الشعار: تبقى فاتحة دائما حتى يظهر الشعار بوضوح
val CreamFixed = Color(0xFFFBF6EC)

// تتغير في الوضع الليلي
val Cream: Color get() = if (dark) Color(0xFF0E1814) else Color(0xFFFBF6EC)
val TextDark: Color get() = if (dark) Color(0xFFEDE6D6) else Color(0xFF1E2A24)
val TextMuted: Color get() = if (dark) Color(0xFFA7B4AC) else Color(0xFF5C6B63)
val BorderColor: Color get() = if (dark) Color(0xFF2F4239) else Color(0xFFE3D7BA)

// خلفية البطاقات (كانت أبيض ثابت)
val CardBg: Color get() = if (dark) Color(0xFF17241E) else Color.White

// خلفية البطاقة المكتملة / المحددة
val CardDone: Color get() = if (dark) Color(0xFF3A331C) else Color(0xFFF1E9D2)

// تمييز البيت الذي يُتلى الآن في الياقوتة
val CardPlaying: Color get() = if (dark) Color(0xFF1F4A38) else Color(0xFFDCEFE5)

// نص/أيقونات بلون الطريقة فوق الخلفية العادية: أخضر نهارا، ذهبي فاتح ليلا
val PrimaryText: Color get() = if (dark) GoldLight else Color(0xFF0B3D2E)
