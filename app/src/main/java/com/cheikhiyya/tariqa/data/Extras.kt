package com.cheikhiyya.tariqa.data

// ====================================================================
//  الإصدار 2.2: المواسم والمناسبات، خريطة الزوايا، حكمة اليوم،
//  معجم المصطلحات الصوفية.
// ====================================================================

// ===================== المواسم والمناسبات =====================

/**
 * مناسبة في التقويم.
 *  - هجرية ثابتة: [hijriMonth] (1..12) و[hijriDay].
 *  - أو موسم تقريبي يُعلن تاريخه كل سنة: [gregorianMonth] و[approxText].
 */
data class Occasion(
    val title: String,
    val place: String = "",
    val note: String = "",
    val hijriMonth: Int = 0,
    val hijriDay: Int = 0,
    val gregorianMonth: Int = 0,
    val approxText: String = "",
    val isMawsim: Boolean = false,
    val articleId: String? = null,
)

// كل ما يلي مذكور في موقع الطريقة www.cheikhiyya.com فقط.
val MAWASIM: List<Occasion> = listOf(
    Occasion(
        title = "موسم سيدي الشيخ عبد القادر بن محمد",
        place = "الزاوية البوعمامية الشيخية — عين بني مطهر، المغرب",
        note = "دعوة عامة من الطريقة الشيخية الشاذلية في شخص شيخها سيدي حمزة بوعمامة لحضور موسم المؤسس (انعقد مثلا يومي الجمعة والسبت 20 و21 يوليوز 2018م).",
        gregorianMonth = 7,
        approxText = "يوليوز — يُعلن الموعد كل سنة",
        isMawsim = true,
        articleId = "zawiya_bouamamiya",
    ),
    Occasion(
        title = "موسم سيدي الشيخ بالأبيض",
        place = "ضريح المؤسس — الأبيض سيدي الشيخ، الجزائر",
        note = "ضريحه بالأبيض مشهور يزار، ويقام عليه موسم سنوي يجتمع فيه مقاديم وفقراء وأحباب الشيخ.",
        approxText = "موسم سنوي — يُعلن الموعد كل سنة",
        isMawsim = true,
        articleId = "wafat_sidi_cheikh",
    ),
    Occasion(
        title = "موسم سيدي الحاج أبي حفص",
        place = "الأبيض سيدي الشيخ — بجوار والده",
        note = "ضريحه مشهور يزار ويتبرك به، ويقام عليه موسم سنوي كبير.",
        approxText = "موسم سنوي — يُعلن الموعد كل سنة",
        isMawsim = true,
        articleId = "shuyukh_baad_sidi_abdelkader",
    ),
    Occasion(
        title = "موسم سيدي أحمد بن الشيخ",
        place = "جرادة، المغرب",
        note = "ضريحه مشهور يزار بمدينة جرادة، ويقام عليه موسم سنوي.",
        approxText = "موسم سنوي — يُعلن الموعد كل سنة",
        isMawsim = true,
        articleId = "sidi_ahmed_ben_cheikh",
    ),
)

val ISLAMIC_OCCASIONS: List<Occasion> = listOf(
    Occasion(
        "المولد النبوي الشريف",
        note = "يحتفل فقراء الطريقة الشيخية بالمولد النبوي الشريف بالمواعظ والدروس ومجالس الذكر.",
        hijriMonth = 3,
        hijriDay = 12,
    ),
)

// ===================== خريطة الزوايا =====================

data class ZawiyaPlace(
    val title: String,
    val place: String,
    val country: String,
    val articleId: String?,
    val mapsQuery: String,
)

val ZAWIYA_PLACES: List<ZawiyaPlace> = listOf(
    ZawiyaPlace("الزاوية المركزية وضريح سيدي الشيخ", "الأبيض سيدي الشيخ، البيض", "الجزائر", "zawiya_markaziya", "ضريح سيدي الشيخ الأبيض سيدي الشيخ"),
    ZawiyaPlace("زاوية بريزينة (سيدي الحاج الدين)", "بريزينة، البيض", "الجزائر", "zawiya_brizina", "Brezina El Bayadh"),
    ZawiyaPlace("زاوية الموحدين", "الرقاصة، البيض", "الجزائر", "zawiya_mowahidin", "Rogassa El Bayadh"),
    ZawiyaPlace("زاوية عين سخونة", "عين السخونة، سعيدة", "الجزائر", "zawiya_ain_skhouna", "Ain Skhouna Saida"),
    ZawiyaPlace("زاوية متليلي", "متليلي الشعانبة، غرداية", "الجزائر", "zawiya_matlili", "Metlili Ghardaia"),
    ZawiyaPlace("زاوية عسلة", "عسلة، النعامة", "الجزائر", "zawiya_3asla", "Asla Naama"),
    ZawiyaPlace("زاوية تلمسان", "تلمسان", "الجزائر", "zawiya_tlemcen", "الزاوية الشيخية تلمسان"),
    ZawiyaPlace("زاوية سيدي التاج بلحرمة", "الحصيبة، سيدي بلعباس", "الجزائر", "zawiya_sidi_taj", "Hassaiba Sidi Bel Abbes"),
    ZawiyaPlace("زاوية واد الناموس", "واد الناموس، بشار", "الجزائر", "zawiya_oued_namous", "Oued Namous Bechar"),
    ZawiyaPlace("زاوية بني ونيف (سيدي سليمان بن أبي سماحة)", "بني ونيف، بشار", "الجزائر", "zawiya_bni_wanif", "Beni Ounif"),
    ZawiyaPlace("زاوية سيدي الحاج إبراهيم", "تالة، أوقروت، أدرار", "الجزائر", "zawiya_sidi_brahim", "Aougrout Adrar"),
    ZawiyaPlace("زاوية بوينان", "بوينان، البليدة", "الجزائر", "zawiya_boynan", "Bouinan Blida"),
    ZawiyaPlace("زاوية معسكر", "معسكر", "الجزائر", "zawiya_m3askar", "زاوية سيدي الشيخ معسكر"),
    ZawiyaPlace("الزاوية البوعمامية الشيخية", "عين بني مطهر، جرادة", "المغرب", "zawiya_bouamamiya", "الزاوية البوعمامية عين بني مطهر"),
    ZawiyaPlace("جامع سيدي أحمد بن الشيخ", "قرب عين بني مطهر", "المغرب", "jama3_sidi_ahmed", "Ain Beni Mathar"),
    ZawiyaPlace("زاوية سيدي محمد عبد الله", "ضواحي جرادة", "المغرب", "zawiya_sidi_mohamed", "Jerada"),
    ZawiyaPlace("زاوية فجيج", "فجيج", "المغرب", "zawiya_fguig", "Figuig"),
    ZawiyaPlace("زاوية وجدة", "وجدة", "المغرب", "zawiya_oujda", "الزاوية الشيخية وجدة"),
)

// ===================== حكمة اليوم =====================

data class Hikma(val text: String, val author: String)

val HIKAM: List<Hikma> = listOf(
    Hikma("وحال لها حوى الأصول بأسرها، طريقة أسلاف بيضاء نقية", "سيدي الشيخ — الياقوتة"),
    Hikma("فهذي فصولها وشرط كمالها منوط بعلم ثم حلم وحكمة", "سيدي الشيخ — الياقوتة"),
    Hikma("أوصيكم بتقوى الله، ولزوم السنة، والتناصح، والقيام بأمر الزاوية وإسعاف ذوي الحاجات", "وصية سيدي الشيخ لأبنائه (بالمعنى)"),
    Hikma("العبد وما في يده إلا لسيده", "سيدي الحاج أبو حفص، جوابا لوالده سيدي الشيخ"),
    Hikma("نوصيكم يا الذاكرين الله الله، بها فازوا الرجال في علم التذكير", "من أبيات سيدي الحاج الطيب، كان يرددها سيدي عبد الحاكم"),
    Hikma("طريقي إلى الرحمان حاوي المذاهب، وحائز قصب السبق أعلى المراتب", "القاضي سيدي محمد عبد الله الجراري"),
    Hikma("ما رأيت للقلب أنفع من ذكر الصالحين", "سيدي محمد بن يونس"),
    Hikma("إن لم نكن صالحين، فإنا نحب الصالحين", "الفضيل بن عياض"),
    Hikma("الإحسان أن تعبد الله كأنك تراه، فإن لم تكن تراه فإنه يراك", "حديث شريف"),
    Hikma("اللهم اجعلنا في الدنيا مهتدين، ومن الحلال مرزوقين، ومن الحرام محفوظين", "من دعاء ختم الورد"),
)

fun hikmaOfTheDay(epochDay: Long): Hikma = HIKAM[((epochDay * 7) % HIKAM.size).toInt()]
