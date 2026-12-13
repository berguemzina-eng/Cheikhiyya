package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.ui.graphics.Color
import com.cheikhiyya.tariqa.settings.AppSettings

// ====================================================================
//  تصميم «الزمرّد والنور»
//  - واجهة التطبيق: زمرّدي داكن مع ذهبي (ثابتة).
//  - شاشة القراءة: ورق فاتح مريح، أو داكن إذا فُعّلت «القراءة الليلية».
// ====================================================================

// ---- هوية الطريقة ----
val Gold = Color(0xFFC9A24B)
val GoldLight = Color(0xFFE4C97A)
val LeafAccent = Color(0xFF3ECF8E)

// الأخضر الزمرّدي (الأشرطة والأسطح الملوّنة)
val Primary = Color(0xFF0B3D2E)
val PrimaryLight = Color(0xFF155A43)

// خلفية دائرة الشعار: فاتحة دائما حتى يظهر الشعار بوضوح
val CreamFixed = Color(0xFFFBF6EC)

// ---- ألوان واجهة التطبيق (زمرّدية) ----
val EmeraldDeep = Color(0xFF06251C)    // خلفية الشاشات
val EmeraldNight = Color(0xFF041A13)   // الشريط السفلي
val Cream: Color = EmeraldDeep          // (الاسم القديم: خلفية الشاشات)
val TextDark = Color(0xFFEFE7D3)        // النص الأساسي (عاجي)
val TextMuted = Color(0xFF9DB5A9)       // نص ثانوي
val BorderColor = Color(0x38E4C97A)     // حدود ذهبية شفافة
val CardBg = Color(0xFF0C3227)          // بطاقة «زجاجية»
val CardDone = Color(0xFF3A3420)        // بطاقة مكتملة / محددة
val CardPlaying = Color(0xFF1F4A38)     // البيت الذي يُتلى الآن
val PrimaryText = GoldLight             // عناوين وأيقونات بلون الطريقة

// ---- ألوان شاشة القراءة (تتبع إعداد القراءة الليلية) ----
private val night get() = AppSettings.darkMode

val ReaderBg: Color get() = if (night) Color(0xFF0E1814) else Color(0xFFFBF7EE)
val ReaderText: Color get() = if (night) Color(0xFFEDE6D6) else Color(0xFF1F2A24)
val ReaderMuted: Color get() = if (night) Color(0xFFA7B4AC) else Color(0xFF7A857E)
val ReaderAccent: Color get() = if (night) GoldLight else Primary
val ReaderQuoteBg: Color get() = if (night) Color(0xFF2A2716) else Color(0xFFF3EAD3)
val ReaderCard: Color get() = if (night) Color(0xFF17241E) else Color.White
val ReaderBorder: Color get() = if (night) Color(0xFF2F4239) else Color(0xFFE3D7BA)
