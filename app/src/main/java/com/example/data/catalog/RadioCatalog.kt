package com.example.data.catalog

import com.example.model.RadioRegion
import com.example.model.RadioStation

object RadioCatalog {
    val stations: List<RadioStation> = listOf(
        // 1. مصر
        RadioStation("eg_cairo", "إذاعة القرآن الكريم من القاهرة", RadioRegion.EGYPT, "https://stream.radiojar.com/8s5u5tpdtwzuv", "البث المباشر لإذاعة القاهرة"),
        RadioStation("eg_9090", "راديو 9090 — قرآن وذكر", RadioRegion.EGYPT, "https://9090streaming.mobtada.com/9090FMEGYPT", "بث مصري مباشر"),
        RadioStation("eg_husary", "الشيخ محمود خليل الحصري", RadioRegion.EGYPT, "https://backup.qurango.net/radio/mahmoud_khalil_alhussary", "تلاوات مرتلة على مدار الساعة"),
        RadioStation("eg_abdulbasit", "الشيخ عبد الباسط عبد الصمد", RadioRegion.EGYPT, "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad", "المصحف المجود"),
        RadioStation("eg_minshawi", "الشيخ محمد صديق المنشاوي", RadioRegion.EGYPT, "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi", "تلاوات خاشعة"),
        RadioStation("eg_banna", "الشيخ محمود علي البنا", RadioRegion.EGYPT, "https://backup.qurango.net/radio/mahmoud_ali__albanna", "تلاوات مصرية أصيلة"),
        RadioStation("eg_mustafa", "الشيخ مصطفى إسماعيل", RadioRegion.EGYPT, "https://backup.qurango.net/radio/mustafa_ismail", "روائع التلاوات"),

        // 2. السعودية والحرمين
        RadioStation("sa_makkah", "إذاعة القرآن من السعودية", RadioRegion.SAUDI, "https://stream.radiojar.com/0tpy1h0kxtzuv", "بث مباشر من المملكة"),
        RadioStation("sa_sudais", "الشيخ عبد الرحمن السديس", RadioRegion.SAUDI, "https://backup.qurango.net/radio/abdulrahman_alsudaes", "إمام المسجد الحرام"),
        RadioStation("sa_shuraim", "الشيخ سعود الشريم", RadioRegion.SAUDI, "https://backup.qurango.net/radio/saud_alshuraim", "تلاوات الحرم المكي"),
        RadioStation("sa_maher", "الشيخ ماهر المعيقلي", RadioRegion.SAUDI, "https://backup.qurango.net/radio/maher", "تلاوات عذبة"),
        RadioStation("sa_yasser", "الشيخ ياسر الدوسري", RadioRegion.SAUDI, "https://backup.qurango.net/radio/yasser_aldosari", "إمام الحرم المكي"),
        RadioStation("sa_ghamdi", "الشيخ سعد الغامدي", RadioRegion.SAUDI, "https://backup.qurango.net/radio/saad_alghamdi", "ختمة كاملة مرتلة"),

        // 3. المغرب العربي
        RadioStation("mg_qazabri", "الشيخ عمر القزابري — ورش", RadioRegion.MAGHREB, "https://backup.qurango.net/radio/omar_alqazabri", "رواية ورش عن نافع"),
        RadioStation("mg_kouchi", "الشيخ العيون الكوشي — ورش", RadioRegion.MAGHREB, "https://backup.qurango.net/radio/aloyoon_alkoshi", "تلاوة مغربية خاشعة"),
        RadioStation("mg_yasin", "الشيخ ياسين الجزائري — ورش", RadioRegion.MAGHREB, "https://backup.qurango.net/radio/yassen_al_jazairi", "تلاوة جزائرية"),
        RadioStation("mg_dokka", "إذاعة القرآن — تونس والمغرب", RadioRegion.MAGHREB, "https://backup.qurango.net/radio/abdulaziz_alahmad", "بث مغاربي مباشر"),

        // 4. الخليج العربي
        RadioStation("gl_mishary", "الشيخ مشاري راشد العفاسي", RadioRegion.GULF, "https://backup.qurango.net/radio/mishary_alafasi", "تلاوات الكويت المباشرة"),
        RadioStation("gl_khalid", "الشيخ خالد الجليل", RadioRegion.GULF, "https://backup.qurango.net/radio/khalid_aljileel", "تلاوات مؤثرة"),
        RadioStation("gl_nasser", "الشيخ ناصر القطامي", RadioRegion.GULF, "https://backup.qurango.net/radio/nasser_alqatami", "تلاوات يومية"),
        RadioStation("gl_idris", "الشيخ إدريس أبكر", RadioRegion.GULF, "https://backup.qurango.net/radio/idrees_abkr", "بث مباشر"),

        // 5. الشام والعراق واليمن
        RadioStation("lv_raad", "الشيخ رعد محمد الكردي", RadioRegion.LEVANT, "https://backup.qurango.net/radio/raad_al_kurdi", "العراق وكردستان"),
        RadioStation("lv_fares", "الشيخ فارس عباد", RadioRegion.LEVANT, "https://backup.qurango.net/radio/fares_abbad", "اليمن"),
        RadioStation("lv_rifai", "الشيخ هاني الرفاعي", RadioRegion.LEVANT, "https://backup.qurango.net/radio/hani_arrifai", "تلاوات خاشعة"),
        RadioStation("lv_shami", "تلاوات بلاد الشام وفلسطين", RadioRegion.LEVANT, "https://backup.qurango.net/radio/ahmad_alajmy", "بث متواصل"),

        // 6. التفسير والفتاوى والرقية
        RadioStation("tf_tafsir", "إذاعة التفسير الميسر", RadioRegion.TAFSIR, "https://backup.qurango.net/radio/tafseer", "شرح وتفسير آيات القرآن"),
        RadioStation("tf_ruqyah", "إذاعة الرقية الشرعية", RadioRegion.TAFSIR, "https://backup.qurango.net/radio/roqiah", "آيات السكينة والشفاء"),
        RadioStation("tf_fatwa", "إذاعة الفتاوى العامة", RadioRegion.TAFSIR, "https://backup.qurango.net/radio/fatawa", "فتاوى العلماء الموثقة"),
        RadioStation("tf_adkar_m", "إذاعة أذكار الصباح", RadioRegion.TAFSIR, "https://backup.qurango.net/radio/athkar_sabah", "أذكار يومية مرتلة"),
        RadioStation("tf_adkar_e", "إذاعة أذكار المساء", RadioRegion.TAFSIR, "https://backup.qurango.net/radio/athkar_masa", "طمأنينة المساء"),

        // 7. إذاعات وترجمات عالمية
        RadioStation("tr_en", "القرآن مترجم — الإنجليزية", RadioRegion.TRANSLATIONS, "https://backup.qurango.net/radio/translation_quran_english_bs", "ترجمة معاني القرآن"),
        RadioStation("tr_fr", "القرآن مترجم — الفرنسية", RadioRegion.TRANSLATIONS, "https://backup.qurango.net/radio/translation_quran_french", "ترجمة فرنسية"),
        RadioStation("tr_tr", "القرآن مترجم — التركية", RadioRegion.TRANSLATIONS, "https://backup.qurango.net/radio/translation_quran_turkish", "ترجمة تركية"),
        RadioStation("tr_ur", "القرآن مترجم — الأردية", RadioRegion.TRANSLATIONS, "https://backup.qurango.net/radio/translation_quran_urdu", "ترجمة أردية"),

        // 8. قراء العالم الإسلامي
        RadioStation("wr_shatri", "الشيخ أبو بكر الشاطري", RadioRegion.WORLD_RECITERS, "https://backup.qurango.net/radio/shaik_abu_bakr_al_shatri", "تلاوة متواصلة"),
        RadioStation("wr_zain", "الشيخ الزين محمد أحمد", RadioRegion.WORLD_RECITERS, "https://backup.qurango.net/radio/alzain_mohammad_ahmad", "السودان"),
        RadioStation("wr_noreen", "الشيخ نورين محمد صديق", RadioRegion.WORLD_RECITERS, "https://backup.qurango.net/radio/noreen_siddiq", "السودان"),
        RadioStation("wr_muhaisny", "الشيخ محمد المحيسني", RadioRegion.WORLD_RECITERS, "https://backup.qurango.net/radio/mohammed_almohisny", "تلاوات مؤثرة")
    )

    fun stationsByRegion(region: RadioRegion): List<RadioStation> = stations.filter { it.region == region }
}
