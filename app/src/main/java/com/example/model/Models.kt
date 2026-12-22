package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class YaqeenRoute(val route: String, val arabicTitle: String) {
    HOME("home", "يقين"),
    DAILY_PLAN("daily_plan", "برنامجي اليومي"),
    GAME_HUB("game_hub", "واحة ألعاب يقين"),
    MUSHAF("mushaf", "المصحف الشريف"),
    SURAHS("surahs", "السور الكريمة"),
    SETTINGS("settings", "الإعدادات"),
    ADHAN("adhan", "الأذان والمواقيت"),
    RADIOS("radios", "إذاعات القرآن"),
    LIBRARY("library", "المكتبة الإسلامية"),
    TASBEEH("tasbeeh", "المسبحة الإلكترونية"),
    SALAWAT("salawat", "صلِّ على محمد ﷺ"),
    FASTING("fasting", "الصيام"),
    NEWS("news", "الأخبار الإسلامية"),
    DONATIONS("donations", "التبرعات الموثقة"),
    SITUATIONS("situations", "المواقف التعليمية"),
    STORIES("stories", "قصص دينية"),
    SHAARAWY("shaarawy", "خواطر الشعراوي"),
    FATWAS("fatwas", "الفتاوى الشرعية"),
    NAMES_OF_ALLAH("names_of_allah", "أسماء الله الحسنى"),
    QIBLA("qibla", "اتجاه القبلة"),
    CALENDAR("calendar", "التقويم الهجري"),
    SHAHADA("shahada", "الشهادتان"),
    AQEEDAH("aqeedah", "المعتقد والعقيدة"),
    ZAKAT("zakat", "زكاة المحاصيل"),
    DOWNLOADS("downloads", "التنزيلات"),
    NOTIFICATIONS("notifications", "الإشعارات"),
    STORE("store", "المتجر والمهام"),
    ACCOUNT("account", "حسابي"),
    SYNC("sync", "المزامنة والاسترجاع"),
    QUIZ_PLAY("quiz_play", "تحدي المعرفة")
}

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val ayahsCount: Int,
    val revelationPlace: String,
    val approxDurationMin: Int
)

data class ReciterInfo(
    val id: String,
    val name: String,
    val riwayah: String,
    val country: String,
    val serverBaseUrl: String,
    val styleTag: String = "مرتل"
) {
    fun buildSurahUrl(surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return if (serverBaseUrl.endsWith("/")) "$serverBaseUrl$padded.mp3" else "$serverBaseUrl/$padded.mp3"
    }
}

enum class RadioRegion(val id: String, val arabicName: String) {
    EGYPT("egypt", "مصر"),
    SAUDI("saudi", "السعودية والحرمين"),
    MAGHREB("maghreb", "المغرب العربي"),
    GULF("gulf", "الخليج العربي"),
    LEVANT("levant", "الشام والعراق واليمن"),
    TAFSIR("tafsir", "التفسير والفتاوى والرقية"),
    TRANSLATIONS("translations", "إذاعات وترجمات عالمية"),
    WORLD_RECITERS("world_reciters", "قراء العالم الإسلامي")
}

data class RadioStation(
    val id: String,
    val name: String,
    val region: RadioRegion,
    val streamUrl: String,
    val description: String = "بث مباشر على مدار الساعة"
)

enum class MuezzinRegion(val id: String, val arabicName: String, val lockedByStore: Boolean = false) {
    HARAMAIN("haramain", "الحرمين والسعودية", false),
    EGYPT("egypt", "مصر", false),
    GULF("gulf", "الخليج العربي", false),
    LEVANT("levant", "فلسطين والشام", false),
    MAGHREB("maghreb", "المغرب العربي", false),
    WORLD("world", "العالم الإسلامي", true)
}

data class MuezzinInfo(
    val id: String,
    val name: String,
    val region: MuezzinRegion,
    val country: String,
    val audioUrl: String
)

data class SalawatVoice(
    val id: String,
    val reciterName: String,
    val label: String,
    val audioUrl: String
)

enum class LibrarySection(val id: String, val arabicName: String) {
    AZKAR("azkar", "الأذكار"),
    DUAS("duas", "الأدعية"),
    HADITHS("hadiths", "الأحاديث")
}

data class LibraryCategory(
    val id: String,
    val section: LibrarySection,
    val title: String,
    val subtitle: String,
    val items: List<ZikrItem>
)

data class ZikrItem(
    val text: String,
    val source: String,
    val targetCount: Int = 1,
    val benefit: String = ""
)

data class DailyWisdom(
    val id: String,
    val kind: String,
    val text: String,
    val source: String,
    val reflection: String
)

data class AllahNameItem(
    val number: Int,
    val name: String,
    val meaning: String
)

data class TextEntryItem(
    val id: Int,
    val title: String,
    val category: String,
    val content: String,
    val source: String = ""
)

data class DonationOrg(
    val id: String,
    val name: String,
    val country: String,
    val hotline: String,
    val smsCode: String = "",
    val whatsapp: String = "",
    val phoneAlt: String = "",
    val paymentDetails: String = "",
    val websiteUrl: String,
    val description: String
)

data class ArabCity(
    val id: String,
    val country: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double,
    val defaultMethod: CalculationMethod
)

enum class CalculationMethod(val id: String, val arabicName: String, val fajrAngle: Double, val ishaAngle: Double, val ishaIntervalMin: Int = 0) {
    EGYPT("egypt", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    UMM_AL_QURA("umm_al_qura", "أم القرى — مكة المكرمة", 18.5, 0.0, 90),
    MWL("mwl", "رابطة العالم الإسلامي", 18.0, 17.0),
    KARACHI("karachi", "جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0),
    ISNA("isna", "الجمعية الإسلامية لأمريكا الشمالية", 15.0, 15.0)
}

enum class PrayerType(val key: String, val arabicName: String, val ttsPhrase: String) {
    FAJR("fajr", "الفجر", "اقتربت صلاة الفجر"),
    SUNRISE("sunrise", "الشروق", "اقتربت صلاة الشروق"),
    DHUHR("dhuhr", "الظهر", "اقتربت صلاة الظهر"),
    ASR("asr", "العصر", "اقتربت صلاة العصر"),
    MAGHRIB("maghrib", "المغرب", "اقتربت صلاة المغرب"),
    ISHA("isha", "العشاء", "اقتربت صلاة العشاء")
}

enum class PrayerAlertMode(val id: String, val arabicName: String) {
    ADHAN("adhan", "أذان كامل"),
    TONE("tone", "نغمة تنبيه"),
    SILENT("silent", "صامت")
}

data class PrayerSetting(
    val prayer: PrayerType,
    val alertBefore5Min: Boolean = true,
    val adhanEnabled: Boolean = true,
    val iqamahMinutesAfter: Int = 15,
    val alertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val manualOffsetMin: Int = 0,
    val muezzinId: String = "makkah_1"
)

data class ComputedPrayer(
    val prayer: PrayerType,
    val hour: Int,
    val minute: Int,
    val totalMinutes: Int,
    val formattedTime: String,
    val isNext: Boolean = false
)

enum class NewsSourceTab(val key: String, val arabicName: String, val feedUrls: List<String>) {
    ISLAMIC_NEWS(
        "islamic_news",
        "الأخبار الإسلامية",
        listOf(
            "https://www.islamweb.net/ar/rss/news.xml",
            "https://islamonline.net/feed/"
        )
    ),
    AZHAR(
        "azhar",
        "الأزهر والإفتاء",
        listOf(
            "https://www.dar-alifta.org/ar/Rss",
            "https://www.azhar.eg/rss"
        )
    ),
    HARAMAIN(
        "haramain",
        "الحرمين والقرآن",
        listOf(
            "https://www.islamweb.net/ar/rss/fatwa.xml",
            "https://islamqa.info/ar/rss"
        )
    )
}

data class NewsArticle(
    val id: String,
    val tab: NewsSourceTab,
    val title: String,
    val summary: String,
    val sourceName: String,
    val articleUrl: String,
    val imageUrl: String? = null,
    val publishedAt: String = ""
)

enum class IslamicAlarmType(val id: String, val title: String, val defaultHour: Int, val defaultMinute: Int, val defaultTone: String) {
    SUNRISE("sunrise", "منبه الشروق", 5, 55, "نغمة الفجر الهادئة"),
    DUA("dua", "منبه الأدعية", 10, 0, "جرس إسلامي لطيف"),
    MORNING_AZKAR("morning_azkar", "منبه أذكار الصباح", 6, 30, "نسمة الصباح"),
    EVENING_AZKAR("evening_azkar", "منبه أذكار المساء", 16, 45, "سكون المساء"),
    QURAN_KHATM("quran_khatm", "منبه ختم القرآن", 20, 30, "رنة التلاوة"),
    KAHF_FRIDAY("kahf_friday", "منبه سورة الكهف (كل جمعة)", 9, 0, "نفحة الجمعة"),
    QIYAM_LAST_THIRD("qiyam", "منبه قيام الثلث الأخير من الليل", 3, 15, "نداء السحر"),
    SALAWAT_PERIODIC("salawat_periodic", "منبه صلِّ على محمد ﷺ الدوري", 0, 60, "صوت الشيخ المختار")
}

data class IslamicAlarmConfig(
    val type: IslamicAlarmType,
    val enabled: Boolean = false,
    val hour: Int = type.defaultHour,
    val minute: Int = type.defaultMinute,
    val intervalMinutes: Int = 60,
    val toneName: String = type.defaultTone
)

enum class StoreCategory(val id: String, val arabicName: String) {
    GAMES("games", "الألعاب"),
    STAGE_PACKS("stage_packs", "حزم المراحل"),
    ICONS("icons", "أيقونات وشارات"),
    FEATURES("features", "ميزات التطبيق"),
    THEMES("themes", "الثيمات"),
    MUEZZINS("muezzins", "المؤذنون")
}

data class StoreItem(
    val id: String,
    val title: String,
    val description: String,
    val category: StoreCategory,
    val price: Int,
    val previewLocation: String,
    val seasonTag: String = "",
    val accentHex: Long = 0xFF065F46
)

enum class GameModeId(val id: String, val arabicName: String, val description: String, val storeItemId: String? = null, val storePrice: Int = 0) {
    YAQEEN_CHALLENGE("yaqeen_challenge", "تحدي يقين", "مسابقة يومية شاملة (3 جولات يومياً)", null, 0),
    TRUE_FALSE("true_false", "صح أم خطأ", "تحقق من صحة المعلومات الدينية بسرعة", null, 0),
    COMPLETE_VERSE("complete_verse", "أكمل الآية", "أكمل الآيات القرآنية الكريمة بدقة", "game_complete_verse", 360),
    FAITH_MEMORY("faith_memory", "الذاكرة الإيمانية", "طابق أزواج الأسماء والسور والمعاني", "game_faith_memory", 750),
    PILLARS_ORDER("pillars_order", "الترتيب والأركان", "رتب الأركان والأحداث النبوية بشكل صحيح", "game_pillars_order", 900),
    GUESS_CLUES("guess_clues", "خمّن من التلميحات", "اعرف الصحابي أو السورة من التلميحات", "game_guess_clues", 1100),
    ENDLESS_STAGES("endless_stages", "مراحل يقين اللامحدودة", "مراحل متدرجة مع مرحلة زعيم كل 5 مراحل", null, 0)
}

enum class QuizCategory(val id: String, val arabicName: String) {
    ALL("all", "شامل"),
    QURAN("quran", "القرآن الكريم"),
    SEERAH("seerah", "السيرة والصحابة"),
    PROPHETS("prophets", "الأنبياء والقصص"),
    FIQH("fiqh", "العبادات والفقه")
}

data class QuizQuestion(
    val id: String,
    val category: QuizCategory,
    val difficulty: Int, // 1 سهل, 2 متوسط, 3 صعب
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = "",
    val clues: List<String> = emptyList(),
    val isTrueFalse: Boolean = false,
    val isVerseCompletion: Boolean = false
)

data class OrderingPuzzle(
    val id: String,
    val title: String,
    val itemsInCorrectOrder: List<String>
)

data class TaskDefinition(
    val key: String,
    val title: String,
    val description: String,
    val target: Int,
    val reward: Int,
    val isAchievement: Boolean = false
)

data class AudioNowPlaying(
    val title: String = "",
    val subtitle: String = "",
    val audioUrl: String = "",
    val isLiveRadio: Boolean = false,
    val isAdhan: Boolean = false,
    val reciterId: String = "",
    val surahNumber: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val sleepTimerMinutes: Int = 0,
    val sleepTimerRemainingSec: Int = 0
)

data class PrayerRecord(
    val dateKey: String,
    val prayer: PrayerType,
    val oathRecorded: Boolean,
    val oathFilePath: String,
    val oathDurationSec: Int
)

data class FastingScheduleItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timingNote: String,
    val rewardNote: String,
    val daysHighlight: String
)

// --- Firestore Models (Strictly @Keep, @IgnoreExtraProperties, defaults, no "id" written) ---

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val bannerUrl: String? = null,
    val bio: String? = null,
    val location: String? = null,
    val badgeTitle: String? = null,
    val activeTheme: String = "emerald",
    val activeIconId: String? = null,
    val points: Long = 100L,
    val totalRoundsPlayed: Long = 0L,
    val loginStreak: Long = 1L,
    val lastLoginDate: String = "",
    val lastListenReciterId: String = "mishary",
    val lastListenSurahId: Long = 1L,
    val lastListenPositionMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "surah",
    val itemId: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val audioUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedSituationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val situationIndex: Long = 0L,
    val title: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UnlockedItemDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val storeItemId: String = "",
    val category: String = "features",
    val cost: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskKey: String = "",
    val dateKey: String = "",
    val progress: Long = 0L,
    val target: Long = 1L,
    val reward: Long = 0L,
    val claimed: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrayerLogDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val prayerName: String = "fajr",
    val oathRecorded: Boolean = false,
    val oathDurationSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafeBackupDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String? = null,
    val location: String? = null,
    val badgeTitle: String? = null,
    val lastListenReciterId: String = "mishary",
    val lastListenSurahId: Long = 1L,
    val lastListenPositionMs: Long = 0L,
    val favoriteIds: List<String> = emptyList(),
    val savedSituationIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)
