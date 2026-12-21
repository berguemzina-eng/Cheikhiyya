package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.CardBg
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.IslamicDivider
import com.cheikhiyya.tariqa.ui.theme.Primary
import com.cheikhiyya.tariqa.ui.theme.PrimaryText
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { /* إن رُفض الإذن تبقى التذكيرات مفعّلة لكنها لا تظهر حتى يُسمح بها */ }

    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }

    Scaffold(
        topBar = { CheikhiyyaTopBar(title = "الإعدادات", onBack = onBack) },
        containerColor = Cream,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ===== التصميم =====
            SettingsCard(icon = Icons.Filled.Palette, title = "تصميم التطبيق") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DesignOption(
                        title = "الزمرّد والنور",
                        subtitle = "الثاني",
                        background = com.cheikhiyya.tariqa.ui.theme.EmeraldDeep,
                        selected = !AppSettings.classicDesign,
                        modifier = Modifier.weight(1f),
                    ) { AppSettings.updateClassicDesign(false) }
                    DesignOption(
                        title = "الكلاسيكي",
                        subtitle = "الافتراضي",
                        background = Primary,
                        selected = AppSettings.classicDesign,
                        modifier = Modifier.weight(1f),
                    ) { AppSettings.updateClassicDesign(true) }
                }
            }

            // ===== التذكير بالورد =====
            SettingsCard(icon = Icons.Filled.Notifications, title = "التذكير بالورد والمناسبات") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "إشعار صباحا ومساء بالورد، وتنبيه قبل المولد النبوي وفي شهر موسم الطريقة",
                        color = TextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = AppSettings.remindersEnabled,
                        onCheckedChange = { on ->
                            if (on && android.os.Build.VERSION.SDK_INT >= 33 &&
                                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
                                android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            }
                            AppSettings.updateReminders(on)
                            com.cheikhiyya.tariqa.util.Reminders.schedule(context)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Primary, checkedTrackColor = Gold),
                    )
                }
                if (AppSettings.remindersEnabled) {
                    TimeRow("ورد الصباح", AppSettings.morningMinutes) { m ->
                        AppSettings.updateReminders(true, morning = m)
                        com.cheikhiyya.tariqa.util.Reminders.schedule(context)
                    }
                    TimeRow("ورد المساء", AppSettings.eveningMinutes) { m ->
                        AppSettings.updateReminders(true, evening = m)
                        com.cheikhiyya.tariqa.util.Reminders.schedule(context)
                    }
                }
            }

            // ===== الوضع الليلي =====
            SettingsCard(icon = Icons.Filled.DarkMode, title = "القراءة الليلية") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "صفحات القراءة بخلفية داكنة مريحة للعين ليلا (يمكن تبديلها أيضا من زر القمر في المقال)",
                        color = TextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = AppSettings.darkMode,
                        onCheckedChange = { AppSettings.updateDarkMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Primary,
                            checkedTrackColor = Gold,
                        ),
                    )
                }
            }

            // ===== نوع الخط =====
            val ctx = LocalContext.current
            remember { com.cheikhiyya.tariqa.ui.theme.FontCatalog.load(ctx) }
            val catalog = com.cheikhiyya.tariqa.ui.theme.FontCatalog
            if (catalog.titleFonts.isNotEmpty() || catalog.bodyFonts.isNotEmpty()) {
                SettingsCard(icon = Icons.Filled.FontDownload, title = "نوع الخط") {
                    if (catalog.titleFonts.isNotEmpty()) {
                        FontPicker(
                            label = "خط العناوين",
                            sample = "الطريقة الشيخية",
                            fonts = catalog.titleFonts,
                            selected = catalog.resolveTitle(AppSettings.titleFont),
                            onSelect = { AppSettings.updateTitleFont(it) },
                        )
                    }
                    if (catalog.bodyFonts.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        FontPicker(
                            label = "خط النصوص",
                            sample = "بدأت بحمد الله",
                            fonts = catalog.bodyFonts,
                            selected = catalog.resolveBody(AppSettings.bodyFont),
                            onSelect = { AppSettings.updateBodyFont(it) },
                        )
                    }
                    TextButton(onClick = {
                        AppSettings.updateTitleFont("")
                        AppSettings.updateBodyFont("")
                    }) { Text("الخطوط الأصلية", color = PrimaryText) }
                }
            }

            // ===== حجم الخط =====
            SettingsCard(icon = Icons.Filled.TextFields, title = "حجم الخط") {
                val percent = (AppSettings.fontScale * 100).toInt()
                Text("$percent%", color = PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Slider(
                    value = AppSettings.fontScale,
                    onValueChange = { AppSettings.updateFontScale(it) },
                    valueRange = AppSettings.MIN_FONT_SCALE..AppSettings.MAX_FONT_SCALE,
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold),
                )
                Text(
                    "بـدأت بـحـمـد الله قـصـدا لـنـجـح مـا ... أروم مـن اسـتـفـتـاح نـظـم الـقـصـيـدة",
                    color = TextDark,
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { AppSettings.updateFontScale(1f) }) {
                    Text("الحجم الأصلي", color = PrimaryText)
                }
            }

            // ===== العدادات =====
            SettingsCard(icon = Icons.Filled.Refresh, title = "عدادات الأذكار") {
                Text(
                    "تُحفظ عدادات المسبحة وحزب الفلاح والحضرة تلقائيا حتى بعد إغلاق التطبيق.",
                    color = TextMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { confirmReset = true }) {
                    Text(if (resetDone) "تم التصفير ✓" else "تصفير كل العدادات", color = PrimaryText, fontWeight = FontWeight.SemiBold)
                }
            }

            // ===== حول التطبيق =====
            SettingsCard(icon = Icons.Filled.Info, title = "حول التطبيق") {
                Text(
                    "تطبيق الطريقة الشيخية الشاذلية — يعمل بالكامل بدون إنترنت.",
                    color = TextDark,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (versionName.isNotEmpty()) {
                    Text("الإصدار $versionName", color = TextMuted, fontSize = 12.sp)
                }
            }

            IslamicDivider(modifier = Modifier.padding(vertical = 4.dp))
            Spacer(Modifier.height(12.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("تصفير العدادات") },
            text = { Text("هل تريد إرجاع كل عدادات الأذكار إلى الصفر؟") },
            confirmButton = {
                TextButton(onClick = {
                    AppSettings.resetCounters()
                    resetDone = true
                    confirmReset = false
                }) { Text("نعم", color = PrimaryText) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("إلغاء", color = TextMuted) }
            },
            containerColor = CardBg,
            titleContentColor = TextDark,
            textContentColor = TextDark,
        )
    }
}

@Composable
private fun SettingsCard(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg, RoundedCornerShape(14.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, color = TextDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun FontPicker(
    label: String,
    sample: String,
    fonts: List<com.cheikhiyya.tariqa.ui.theme.AppFont>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val context = LocalContext.current
    Text(
        label,
        color = TextMuted,
        fontSize = 13.sp,
        textAlign = TextAlign.Right,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        fonts.forEach { font ->
            val isSel = font.slug == selected
            val family = remember(font.slug) {
                com.cheikhiyya.tariqa.ui.theme.FontCatalog.family(context, font.slug, androidx.compose.ui.text.font.FontFamily.Default)
            }
            val shape = RoundedCornerShape(12.dp)
            Column(
                modifier = Modifier
                    .width(112.dp)
                    .background(if (isSel) Primary else Cream, shape)
                    .border(if (isSel) 2.dp else 1.dp, if (isSel) Gold else BorderColor, shape)
                    .clickable { onSelect(font.slug) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    sample,
                    fontFamily = family,
                    color = if (isSel) com.cheikhiyya.tariqa.ui.theme.GoldLight else TextDark,
                    fontSize = 17.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (isSel) "✓ ${font.label}" else font.label,
                    color = if (isSel) androidx.compose.ui.graphics.Color(0xFFEFE7D3) else TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DesignOption(
    title: String,
    subtitle: String,
    background: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .background(background, shape)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) Gold else BorderColor, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, color = com.cheikhiyya.tariqa.ui.theme.GoldLight, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
        Text(
            if (selected) "✓ مفعّل" else subtitle,
            color = androidx.compose.ui.graphics.Color(0xFFEFE7D3),
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun TimeRow(label: String, minutes: Int, onChange: (Int) -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                android.app.TimePickerDialog(
                    context,
                    { _, h, m -> onChange(h * 60 + m) },
                    minutes / 60,
                    minutes % 60,
                    true,
                ).show()
            }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TextDark, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(
            "%02d:%02d".format(minutes / 60, minutes % 60),
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
