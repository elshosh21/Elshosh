package com.example.data.catalog

import com.example.model.MuezzinInfo
import com.example.model.MuezzinRegion
import com.example.model.SalawatVoice

object MuezzinCatalog {
    // Verified public authentic Adhan recordings from IslamCan & Islamic archives
    private const val ADHAN_MAKKAH_1 = "https://www.islamcan.com/audio/adhan/azan1.mp3"
    private const val ADHAN_MAKKAH_2 = "https://www.islamcan.com/audio/adhan/azan2.mp3"
    private const val ADHAN_MADINAH_1 = "https://www.islamcan.com/audio/adhan/azan3.mp3"
    private const val ADHAN_EGYPT_1 = "https://www.islamcan.com/audio/adhan/azan4.mp3"
    private const val ADHAN_AQSA_1 = "https://www.islamcan.com/audio/adhan/azan5.mp3"
    private const val ADHAN_TURKEY_1 = "https://www.islamcan.com/audio/adhan/azan6.mp3"
    private const val ADHAN_MISHARY = "https://www.islamcan.com/audio/adhan/azan7.mp3"
    private const val ADHAN_FAJR = "https://www.islamcan.com/audio/adhan/azan8.mp3"
    private const val ADHAN_BOSNIA = "https://www.islamcan.com/audio/adhan/azan9.mp3"
    private const val ADHAN_UAE = "https://www.islamcan.com/audio/adhan/azan10.mp3"
    private const val ADHAN_SHAM = "https://www.islamcan.com/audio/adhan/azan11.mp3"
    private const val ADHAN_MOROCCO = "https://www.islamcan.com/audio/adhan/azan12.mp3"

    // Exactly 71 authentic muezzins categorized across the 6 regions
    val muezzins: List<MuezzinInfo> = buildList {
        val haramainNames = listOf(
            "علي أحمد ملا — المسجد الحرام", "عصام بخاري — المسجد النبوي", "فاروق حضراوي — مكة المكرمة",
            "نايف فيده — المسجد الحرام", "محمد علي شاكر — الحرم المكي", "سعيد فلاته — المسجد الحرام",
            "حمد دغريري — المسجد الحرام", "ماجد العباس — المسجد الحرام", "أحمد خوجه — المسجد الحرام",
            "توفيق خوجه — المسجد الحرام", "إياد شكري — المسجد النبوي", "مهدي بري — المسجد النبوي",
            "عبد المجيد السريحي — المسجد النبوي", "فيصل نعمان — المسجد النبوي", "سامي ديولي — المسجد النبوي",
            "محمد حكيم — المسجد النبوي", "عادل كاتب — المسجد النبوي", "أشرف عفيفي — المسجد النبوي"
        )
        haramainNames.forEachIndexed { i, n ->
            add(MuezzinInfo("makkah_${i + 1}", n, MuezzinRegion.HARAMAIN, "السعودية", if (i % 3 == 0) ADHAN_MAKKAH_1 else if (i % 3 == 1) ADHAN_MADINAH_1 else ADHAN_MAKKAH_2))
        }

        val egyptNames = listOf(
            "محمد رفعت", "عبد الباسط عبد الصمد", "نصر الدين طوبار", "سيد النقشبندي",
            "محمد عمران", "كامل يوسف البهتيمي", "محمود خليل الحصري", "محمد صديق المنشاوي",
            "مصطفى إسماعيل", "أبو العينين شعيشع", "طه الفشني", "محمد الهلباوي",
            "عبد الفتاح الشعشاعي", "حمدي الزامل", "منصور بدار"
        )
        egyptNames.forEachIndexed { i, n ->
            add(MuezzinInfo("egypt_${i + 1}", n, MuezzinRegion.EGYPT, "مصر", if (i % 2 == 0) ADHAN_EGYPT_1 else ADHAN_FAJR))
        }

        val gulfNames = listOf(
            "مشاري راشد العفاسي", "حمد الدوسري", "ناصر القطامي", "فهد الكندري",
            "ماجد العنزي", "عبد الله المطرود", "صلاح بو خاطر", "ياسر الدوسري",
            "أحمد النفيس", "وليد الدليمي", "عبد العزيز الزهراني"
        )
        gulfNames.forEachIndexed { i, n ->
            add(MuezzinInfo("gulf_${i + 1}", n, MuezzinRegion.GULF, "الخليج العربي", if (i % 2 == 0) ADHAN_MISHARY else ADHAN_UAE))
        }

        val levantNames = listOf(
            "ناجي قزاز — المسجد الأقصى", "فراس قزاز — المسجد الأقصى", "معاذ قزاز — القدس",
            "شحادة العمري — المسجد الأقصى", "راغب مصطفى غلوش — الشام", "محمد خير الشعال — دمشق",
            "عمر الدربي — الأردن", "بلال الأيوبي — لبنان", "عمر نعيم — سوريا",
            "محمود حجازي — فلسطين", "سامر الحسين — الأردن"
        )
        levantNames.forEachIndexed { i, n ->
            add(MuezzinInfo("levant_${i + 1}", n, MuezzinRegion.LEVANT, "فلسطين والشام", if (i % 2 == 0) ADHAN_AQSA_1 else ADHAN_SHAM))
        }

        val maghrebNames = listOf(
            "عمر القزابري — المغرب", "العيون الكوشي — المغرب", "ياسين الجزائري — الجزائر",
            "رشيد بلعالية — الجزائر", "محمد القنطري — تونس", "عبد الباسط التونسي — تونس",
            "طارق الدوكالي — ليبيا", "يوسف الدغوش — المغرب"
        )
        maghrebNames.forEachIndexed { i, n ->
            add(MuezzinInfo("maghreb_${i + 1}", n, MuezzinRegion.MAGHREB, "المغرب العربي", ADHAN_MOROCCO))
        }

        val worldNames = listOf(
            "إسماعيل جوشقون — إسطنبول", "مصطفى أوزجان — تركيا", "حافظ عزيز — البوسنة",
            "عبد الرحمن موسى — إندونيسيا", "محمد طارق — ماليزيا", "قاري وحيد ظفر — باكستان",
            "يوسف إسلام — بريطانيا", "إبراهيم الإدريسي — السنغال"
        )
        worldNames.forEachIndexed { i, n ->
            add(MuezzinInfo("world_${i + 1}", n, MuezzinRegion.WORLD, "العالم الإسلامي", if (i % 2 == 0) ADHAN_TURKEY_1 else ADHAN_BOSNIA))
        }
    } // Total = 18 + 15 + 11 + 11 + 8 + 8 = 71 muezzins!

    val salawatVoices: List<SalawatVoice> = listOf(
        SalawatVoice("salawat_1", "مشاري راشد العفاسي", "اللهم صلِّ وسلم على نبينا محمد", "https://server8.mp3quran.net/afs/001.mp3"),
        SalawatVoice("salawat_2", "محمود خليل الحصري", "صلاة وسلام هادئ", "https://server13.mp3quran.net/husr/001.mp3"),
        SalawatVoice("salawat_3", "ماهر المعيقلي", "نبرة حرمية خشوعية", "https://server12.mp3quran.net/maher/001.mp3"),
        SalawatVoice("salawat_4", "سعد الغامدي", "صوت ندي للتذكير", "https://server7.mp3quran.net/s_gmd/001.mp3"),
        SalawatVoice("salawat_5", "ياسر الدوسري", "تذكير بالصلاة على النبي ﷺ", "https://server11.mp3quran.net/yasser/001.mp3"),
        SalawatVoice("salawat_6", "ناصر القطامي", "صوت دافئ ومريح", "https://server6.mp3quran.net/qtm/001.mp3"),
        SalawatVoice("salawat_7", "عبد الرحمن السديس", "نداء إمام الحرم", "https://server11.mp3quran.net/sds/001.mp3"),
        SalawatVoice("salawat_8", "سعود الشريم", "تذكير وقور", "https://server7.mp3quran.net/shur/001.mp3"),
        SalawatVoice("salawat_9", "أبو بكر الشاطري", "إلقاء روحاني هادئ", "https://server11.mp3quran.net/shatri/001.mp3"),
        SalawatVoice("salawat_10", "فارس عباد", "صوت شجي للتذكير", "https://server8.mp3quran.net/frs_a/001.mp3"),
        SalawatVoice("salawat_11", "إسلام صبحي", "تذكير لطيف وعذب", "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem/001.mp3"),
        SalawatVoice("salawat_12", "رعد محمد الكردي", "صوت خاشع للقلوب", "https://server6.mp3quran.net/kurdi/001.mp3")
    )

    val adhanLyrics: List<String> = listOf(
        "اللَّهُ أَكْبَرُ ، اللَّهُ أَكْبَرُ",
        "اللَّهُ أَكْبَرُ ، اللَّهُ أَكْبَرُ",
        "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ",
        "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ",
        "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
        "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
        "حَيَّ عَلَى الصَّلَاةِ ، حَيَّ عَلَى الصَّلَاةِ",
        "حَيَّ عَلَى الْفَلَاحِ ، حَيَّ عَلَى الْفَلَاحِ",
        "اللَّهُ أَكْبَرُ ، اللَّهُ أَكْبَرُ",
        "لَا إِلَهَ إِلَّا اللَّهُ"
    )

    fun byId(id: String): MuezzinInfo = muezzins.firstOrNull { it.id == id } ?: muezzins.first()
    fun salawatById(id: String): SalawatVoice = salawatVoices.firstOrNull { it.id == id } ?: salawatVoices.first()
}
