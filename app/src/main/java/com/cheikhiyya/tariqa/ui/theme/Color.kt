package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.ui.graphics.Color
import com.cheikhiyya.tariqa.settings.AppSettings

// ====================================================================
//  تصميمان يختار المستخدم بينهما من الإعدادات:
//   • «الزمرّد والنور» (الجديد): واجهة زمرّدية داكنة + ورق فاتح للقراءة.
//   • «الكلاسيكي» (القديم): خلفية كريمية فاتحة + ترويسة خضراء، مع وضع ليلي.
//  كل لون هنا "getter" يقرأ الإعداد، فتتبدّل الشاشات فورا.
// ====================================================================

private val classic get() = AppSettings.classicDesign
private val night get() = AppSettings.darkMode
private val classicNight get() = classic && night

// ---- ثابتة في التصميمين ----
val Gold = Color(0xFFC9A24B)
val GoldLight = Color(0xFFE4C97A)
val LeafAccent = Color(0xFF3ECF8E)
val CreamFixed = Color(0xFFFBF6EC)   // خلفية دائرة الشعار
val EmeraldDeep = Color(0xFF06251C)
val EmeraldNight = Color(0xFF041A13)

// ---- الأخضر (الأشرطة العلوية والأسطح الملوّنة) ----
val Primary: Color get() = if (classicNight) Color(0xFF0A3326) else Color(0xFF0B3D2E)
val PrimaryLight: Color get() = if (classicNight) Color(0xFF124D39) else Color(0xFF155A43)

// ---- خلفية الشاشات والنصوص ----
val Cream: Color get() = when {
    !classic -> EmeraldDeep
    night -> Color(0xFF0E1814)
    else -> Color(0xFFFBF6EC)
}
val TextDark: Color get() = if (!classic || night) Color(0xFFEFE7D3) else Color(0xFF1E2A24)
val TextMuted: Color get() = when {
    !classic -> Color(0xFF9DB5A9)
    night -> Color(0xFFA7B4AC)
    else -> Color(0xFF5C6B63)
}
val BorderColor: Color get() = when {
    !classic -> Color(0x38E4C97A)
    night -> Color(0xFF2F4239)
    else -> Color(0xFFE3D7BA)
}
val CardBg: Color get() = when {
    !classic -> Color(0xFF0C3227)
    night -> Color(0xFF17241E)
    else -> Color.White
}
val CardDone: Color get() = if (!classic || night) Color(0xFF3A3420) else Color(0xFFF1E9D2)
val CardPlaying: Color get() = if (!classic || night) Color(0xFF1F4A38) else Color(0xFFDCEFE5)
val PrimaryText: Color get() = if (!classic || night) GoldLight else Color(0xFF0B3D2E)

/** خلفية شفافة خفيفة للبطاقات «الزجاجية» ومسارات الحلقات. */
val SubtleFill: Color get() = if (!classic || night) Color.White.copy(alpha = 0.06f) else Color(0x140B3D2E)

// ---- النافذة السفلية (التصميم الجديد) ----
val BarBg: Color get() = if (!classic) EmeraldNight else Primary

// ---- شاشة القراءة (تتبع القراءة الليلية في التصميمين) ----
val ReaderBg: Color get() = if (night) Color(0xFF0E1814) else Color(0xFFFBF7EE)
val ReaderText: Color get() = if (night) Color(0xFFEDE6D6) else Color(0xFF1F2A24)
val ReaderMuted: Color get() = if (night) Color(0xFFA7B4AC) else Color(0xFF7A857E)
val ReaderAccent: Color get() = if (night) GoldLight else Color(0xFF0B3D2E)
val ReaderQuoteBg: Color get() = if (night) Color(0xFF2A2716) else Color(0xFFF3EAD3)
val ReaderCard: Color get() = if (night) Color(0xFF17241E) else Color.White
val ReaderBorder: Color get() = if (night) Color(0xFF2F4239) else Color(0xFFE3D7BA)
