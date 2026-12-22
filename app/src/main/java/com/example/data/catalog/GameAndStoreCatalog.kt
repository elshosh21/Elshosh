package com.example.data.catalog

import com.example.model.OrderingPuzzle
import com.example.model.QuizCategory
import com.example.model.QuizQuestion
import com.example.model.StoreCategory
import com.example.model.StoreItem
import com.example.model.TaskDefinition

object GameAndStoreCatalog {

    val storeItems: List<StoreItem> = listOf(
        // 1. الألعاب
        StoreItem("game_complete_verse", "لعبة أكمل الآية", "تحدى حفظك وإتقانك لكتاب الله عبر إكمال الآيات الكريمة.", StoreCategory.GAMES, 360, "واحة ألعاب يقين", accentHex = 0xFF065F46),
        StoreItem("game_faith_memory", "لعبة الذاكرة الإيمانية", "طابق أزواج السور وأسماء الله ومعانيها بتركيز وسرعة.", StoreCategory.GAMES, 750, "واحة ألعاب يقين", accentHex = 0xFF0F766E),
        StoreItem("game_pillars_order", "لعبة الترتيب والأركان", "رتب أركان الإيمان والأحداث النبوية بالترتيب الصحيح.", StoreCategory.GAMES, 900, "واحة ألعاب يقين", accentHex = 0xFF1D4ED8),
        StoreItem("game_guess_clues", "لعبة خمّن من التلميحات", "اكتشف السورة أو الصحابي من خلال تلميحات ذكية متدرجة.", StoreCategory.GAMES, 1100, "واحة ألعاب يقين", accentHex = 0xFF9A7716),

        // 2. حزم المراحل
        StoreItem("pack_seerah", "حزمة السيرة والصحابة", "مراحل إضافية غنية بمواقف السيرة النبوية والصحابة الكرام.", StoreCategory.STAGE_PACKS, 440, "مراحل يقين اللامحدودة", accentHex = 0xFF8D5524),
        StoreItem("pack_quran", "حزمة القرآن والتلاوة", "أسئلة متعمقة في علوم القرآن وأسباب النزول والمتشابهات.", StoreCategory.STAGE_PACKS, 880, "مراحل يقين اللامحدودة", accentHex = 0xFF065F46),
        StoreItem("pack_prophets", "حزمة قصص الأنبياء", "رحلة معرفية ممتعة عبر قصص الأنبياء والرسل عليهم السلام.", StoreCategory.STAGE_PACKS, 1050, "مراحل يقين اللامحدودة", accentHex = 0xFF0F766E),
        StoreItem("pack_fiqh", "حزمة الفقه والعبادات", "مراحل متقدمة في أحكام الصلاة والصيام والزكاة والمعاملات.", StoreCategory.STAGE_PACKS, 1250, "مراحل يقين اللامحدودة", accentHex = 0xFF1E3A8A),

        // 3. أيقونات وشارات
        StoreItem("icon_fajr_crescent", "هلال الفجر", "أيقونة رمزية أنيقة لملفك الشخصي.", StoreCategory.ICONS, 280, "حسابي والملف الشخصي", accentHex = 0xFF0F766E),
        StoreItem("icon_hidayah_lamp", "مصباح الهداية", "شارة دافئة تضيء بطاقة حسابك.", StoreCategory.ICONS, 340, "حسابي والملف الشخصي", accentHex = 0xFFB58A1B),
        StoreItem("icon_ruby_star", "نجمة الياقوت", "نجمة إسلامية ثمانية براقة.", StoreCategory.ICONS, 390, "حسابي والملف الشخصي", accentHex = 0xFF9F1239),
        StoreItem("icon_mastery_crown", "تاج الإتقان", "وسام التميز في تحديات يقين.", StoreCategory.ICONS, 950, "حسابي والملف الشخصي", accentHex = 0xFFD4AF37),
        StoreItem("icon_haramain_dome", "قبة الحرمين", "شارة روحانية مستوحاة من الحرمين الشريفين.", StoreCategory.ICONS, 1150, "حسابي والملف الشخصي", accentHex = 0xFF065F46),
        StoreItem("icon_streak_flame", "شعلة المداومة", "لأصحاب الهمة والاستمرارية اليومية.", StoreCategory.ICONS, 1300, "حسابي والملف الشخصي", accentHex = 0xFFD97706),
        StoreItem("icon_yaqeen_gem", "جوهرة اليقين", "شارة نادرة للمتفوقين.", StoreCategory.ICONS, 1750, "حسابي والملف الشخصي", "الموسم 2", accentHex = 0xFF1D4ED8),
        StoreItem("icon_himmah_key", "مفتاح الهمة", "أرقى شارات الموسم الثاني.", StoreCategory.ICONS, 2000, "حسابي والملف الشخصي", "الموسم 2", accentHex = 0xFF7C3AED),

        // 4. ميزات التطبيق
        StoreItem("feat_wisdom_export", "تصدير صورة بشارة اليوم", "حفظ بشارة اليوم بدقة 1080×1080 مع نفس الخلفية المعروضة وإطار أنيق.", StoreCategory.FEATURES, 290, "الرئيسية ← بشارة اليوم", accentHex = 0xFF065F46),
        StoreItem("feat_khushu_chime", "نغمة الخشوع للمسبحة", "رنة هادئة ووميض ذهبي عند إتمام كل 33 تسبيحة.", StoreCategory.FEATURES, 320, "المسبحة الإلكترونية", accentHex = 0xFFB58A1B),
        StoreItem("feat_sleep_timer", "مؤقت النوم التلقائي", "إيقاف التلاوة أو الإذاعة تلقائياً بعد مدة تختارها.", StoreCategory.FEATURES, 380, "مشغل الصوت الدائم", accentHex = 0xFF1E3A8A),
        StoreItem("feat_adhan_themes", "ثيمات شاشة الأذان الإضافية", "فتح 4 خلفيات إضافية لشاشة الأذان الكاملة (الأقصى، النبوي، الفجر، الليلي).", StoreCategory.FEATURES, 850, "شاشة الأذان الكاملة", accentHex = 0xFF0F766E),
        StoreItem("feat_golden_frame", "إطار النور الذهبي", "إطار ذهبي فاخر يحيط ببطاقة حسابك وبشارة اليوم.", StoreCategory.FEATURES, 980, "حسابي • بشارة اليوم", accentHex = 0xFFD4AF37),
        StoreItem("feat_extra_round", "جولة يومية إضافية", "يرفع حد جولات «تحدي يقين» اليومية من 3 إلى 4 جولات.", StoreCategory.FEATURES, 1450, "واحة ألعاب يقين", accentHex = 0xFF4D6B2A),
        StoreItem("feat_companion_medal", "وسام رفيق يقين", "وسام خاص يظهر في بطاقة ملفك الشخصي.", StoreCategory.FEATURES, 1850, "حسابي والملف الشخصي", accentHex = 0xFF8D5524),
        StoreItem("feat_title_zakir", "لقب «قلب ذاكر»", "لقب مميز يظهر أسفل اسمك في حسابك.", StoreCategory.FEATURES, 2400, "حسابي والملف الشخصي", "الموسم 2", accentHex = 0xFF9A7716),

        // 5. الثيمات
        StoreItem("theme_royal_gold", "الذهب المكي", "ثيم فاخر بدرجات الذهب العتيق والعاج الدافئ (نهاري وليلي).", StoreCategory.THEMES, 1100, "المظهر والثيمات", accentHex = 0xFFB58A1B),
        StoreItem("theme_makkah_sand", "نور الحرمين", "ثيم رملي هادئ مستوحى من نور صحن الحرم (نهاري وليلي).", StoreCategory.THEMES, 1200, "المظهر والثيمات", accentHex = 0xFF8D5524),
        StoreItem("theme_quds_teal", "أقصى الفيروز", "ثيم فيروزي نقي مستوحى من قبة الأقصى والفسيفساء (نهاري وليلي).", StoreCategory.THEMES, 1350, "المظهر والثيمات", accentHex = 0xFF0F766E),
        StoreItem("theme_madinah_olive", "زيتون المدينة", "ثيم زيتوني مبارك يريح العين (نهاري وليلي).", StoreCategory.THEMES, 1450, "المظهر والثيمات", accentHex = 0xFF4D6B2A),
        StoreItem("theme_damascus_night", "الليل الدمشقي", "ثيم أزرق ليلي رصين بتباين عالٍ (نهاري وليلي).", StoreCategory.THEMES, 1600, "المظهر والثيمات", accentHex = 0xFF1E3A8A),

        // 6. المؤذنون
        StoreItem("muezzins_world", "مؤذنو دول العالم", "فتح مكتبة مؤذني العالم الإسلامي (تركيا، البوسنة، ماليزيا، باكستان، وغيرها).", StoreCategory.MUEZZINS, 950, "الأذان ← مكتبة المؤذنين", accentHex = 0xFF065F46)
    )

    val dailyLoginTask = TaskDefinition("daily_login", "هدية الدخول اليومي", "افتح التطبيق وسجّل حضورك اليومي", 1, 10, false)

    val dailyTaskPool: List<TaskDefinition> = listOf(
        TaskDefinition("listen_2", "الاستماع لتلاوتين", "استمع لسورتين من المصحف الشريف", 2, 65),
        TaskDefinition("challenge_1", "تحدي يقين اليومي", "أكمل جولة في مسابقة تحدي يقين", 1, 110),
        TaskDefinition("games_4", "4 جولات ألعاب", "العب 4 جولات في واحة ألعاب يقين", 4, 130),
        TaskDefinition("stages_3", "3 مراحل متتالية", "تجاوز 3 مراحل في تحدي اللامحدود", 3, 120),
        TaskDefinition("mushaf_2", "المصحف مرتين", "تصفح واستمع من المصحف مرتين", 2, 60),
        TaskDefinition("tasbeeh_50", "50 تسبيحة", "سبّح الله 50 مرة في المسبحة", 50, 85),
        TaskDefinition("tasbeeh_99", "99 تسبيحة", "أتمم 99 تسبيحة في يومك", 99, 140),
        TaskDefinition("azkar_5", "5 أذكار", "أنجز 5 أذكار من المكتبة الإسلامية", 5, 85),
        TaskDefinition("news_2", "الأخبار الإسلامية", "اطّلع على خبرين إسلاميين اليوم", 2, 50),
        TaskDefinition("names_2", "أسماء الله الحسنى", "تأمل في أسماء الله مرتين", 2, 55),
        TaskDefinition("salawat_2", "صلِّ على النبي ﷺ", "استمع أو فعّل التذكير مرتين", 2, 60),
        TaskDefinition("streak_4", "سلسلة 4 إجابات صحيحة", "أجب عن 4 أسئلة متتالية بدقة", 4, 105)
    )

    val achievementTasks: List<TaskDefinition> = listOf(
        TaskDefinition("ach_first_fav", "أول مفضلة", "أضف أول قارئ أو سورة أو إذاعة للمفضلة", 1, 80, true),
        TaskDefinition("ach_streak_3", "مداومة 3 أيام", "واصل الدخول 3 أيام متتالية", 3, 100, true),
        TaskDefinition("ach_streak_7", "مداومة 7 أيام", "واصل الدخول 7 أيام متتالية", 7, 220, true),
        TaskDefinition("ach_first_unlock", "أول فتح من المتجر", "افتح أول ميزة أو ثيم أو لعبة", 1, 120, true),
        TaskDefinition("ach_5_items", "5 مقتنيات", "اجمع 5 عناصر من متجر يقين", 5, 280, true),
        TaskDefinition("ach_12_rounds", "بطل 12 جولة", "أكمل 12 جولة ألعاب", 12, 260, true),
        TaskDefinition("ach_30_rounds", "أسطورة 30 جولة", "أكمل 30 جولة ألعاب", 30, 520, true)
    )

    fun dailyTasksForDate(dateKey: String): List<TaskDefinition> {
        val seed = dateKey.hashCode().toLong()
        val shuffled = dailyTaskPool.sortedBy { ((it.key.hashCode().toLong() * 31L + seed) and 0x7fffffffL) }
        return listOf(dailyLoginTask) + shuffled.take(6)
    }

    val quizQuestions: List<QuizQuestion> = listOf(
        // القرآن الكريم
        QuizQuestion("q1", QuizCategory.QURAN, 1, "ما هي السورة التي تسمى «قلب القرآن»؟", listOf("يس", "الرحمن", "الملك", "الكهف"), 0, "سورة يس مكيّة وآياتها 83 آية."),
        QuizQuestion("q2", QuizCategory.QURAN, 1, "كم عدد سور القرآن الكريم؟", listOf("110 سورة", "114 سورة", "120 سورة", "99 سورة"), 1),
        QuizQuestion("q3", QuizCategory.QURAN, 2, "ما السورة الوحيدة التي تبدأ بدون البسملة؟", listOf("الأنفال", "التوبة", "الحديد", "يونس"), 1),
        QuizQuestion("q4", QuizCategory.QURAN, 2, "ما أطول آية في القرآن الكريم؟", listOf("آية الكرسي", "آية المواريث", "آية الدين", "آية الوضوء"), 2, "الآية 282 من سورة البقرة."),
        QuizQuestion("q5", QuizCategory.QURAN, 3, "ما السورة التي ذكر فيها البسملة مرتين؟", listOf("النمل", "القصص", "الشعراء", "فاطر"), 0),
        QuizQuestion("q6", QuizCategory.QURAN, 1, "أكمل الآية: ﴿أَلَا بِذِكْرِ اللَّهِ ... الْقُلُوبُ﴾", listOf("تَطْمَئِنُّ", "تَنْشَرِحُ", "تَسْتَقِيمُ", "تَنْبِضُ"), 0, isVerseCompletion = true),
        QuizQuestion("q7", QuizCategory.QURAN, 2, "أكمل الآية: ﴿فَإِنَّ مَعَ الْعُسْرِ ...﴾", listOf("فَرَجًا", "يُسْرًا", "صَبْرًا", "نَصْرًا"), 1, isVerseCompletion = true),
        QuizQuestion("q8", QuizCategory.QURAN, 2, "أكمل الآية: ﴿وَلَسَوْفَ يُعْطِيكَ رَبُّكَ ...﴾", listOf("فَتَشْكُرَ", "فَتَحْمَدَ", "فَتَرْضَى", "فَتَسْعَدَ"), 2, isVerseCompletion = true),
        QuizQuestion("q9", QuizCategory.QURAN, 3, "أكمل الآية: ﴿وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ ...﴾", listOf("نُورًا", "مَخْرَجًا", "سَبِيلًا", "فَلَاحًا"), 1, isVerseCompletion = true),

        // السيرة والصحابة
        QuizQuestion("s1", QuizCategory.SEERAH, 1, "من أول من آمن بالنبي ﷺ من الرجال؟", listOf("عمر بن الخطاب", "أبو بكر الصديق", "عثمان بن عفان", "خالد بن الوليد"), 1),
        QuizQuestion("s2", QuizCategory.SEERAH, 1, "في أي عام هجري وقعت غزوة بدر الكبرى؟", listOf("الأول", "الثاني", "الثالث", "الخامس"), 1),
        QuizQuestion("s3", QuizCategory.SEERAH, 2, "من الصحابي الملقب بـ «أمين هذه الأمة»؟", listOf("معاذ بن جبل", "أبو عبيدة بن الجراح", "مصعب بن عمير", "بلال بن رباح"), 1, clues = listOf("من العشرة المبشرين بالجنة", "قاد الجيوش في بلاد الشام", "لقبه النبي ﷺ بأمين الأمة")),
        QuizQuestion("s4", QuizCategory.SEERAH, 2, "من أول سفير في الإسلام أرسله النبي ﷺ إلى المدينة؟", listOf("مصعب بن عمير", "سعد بن معاذ", "علي بن أبي طالب", "سلمان الفارسي"), 0, clues = listOf("كان من أنعم شباب مكة", "أُرسل لتعليم أهل يثرب القرآن", "استشهد في غزوة أحد")),
        QuizQuestion("s5", QuizCategory.SEERAH, 3, "من الصحابي الذي أشار بحفر الخندق يوم الأحزاب؟", listOf("عمر بن الخطاب", "سلمان الفارسي", "حذيفة بن اليمان", "الزبير بن العوام"), 1, clues = listOf("رحل طويلاً بحثاً عن الحق", "أصله من بلاد فارس", "قال عنه النبي ﷺ: منا أهل البيت")),

        // الأنبياء والقصص
        QuizQuestion("p1", QuizCategory.PROPHETS, 1, "من النبي الذي أُلقي في النار فجعلها الله برداً وسلاماً؟", listOf("موسى", "إبراهيم", "يونس", "نوح"), 1),
        QuizQuestion("p2", QuizCategory.PROPHETS, 1, "من النبي الذي لبث في بطن الحوت؟", listOf("يوسف", "يونس", "أيوب", "داود"), 1, clues = listOf("لقّب بذي النون", "دعا ربه: لا إله إلا أنت سبحانك إني كنت من الظالمين", "أُرسل إلى أهل نينوى")),
        QuizQuestion("p3", QuizCategory.PROPHETS, 2, "كم سنة لبث نوح عليه السلام يدعو قومه؟", listOf("500 سنة", "750 سنة", "950 سنة", "1000 سنة"), 2),
        QuizQuestion("p4", QuizCategory.PROPHETS, 2, "من النبي الذي ألان الله له الحديد؟", listOf("داود", "سليمان", "عيسى", "إسماعيل"), 0),
        QuizQuestion("p5", QuizCategory.PROPHETS, 3, "ما اسم الغلام الذي عُرف بحلمه وبناء السد في قصص القرآن؟", listOf("ذو القرنين", "طالوت", "لقمان", "عزير"), 0),

        // العبادات والفقه
        QuizQuestion("f1", QuizCategory.FIQH, 1, "كم عدد ركعات صلاة المغرب المفروضة؟", listOf("ركعتان", "3 ركعات", "4 ركعات", "5 ركعات"), 1),
        QuizQuestion("f2", QuizCategory.FIQH, 1, "ما الركن الأول من أركان الإسلام؟", listOf("الصلاة", "الصوم", "الشهادتان", "الزكاة"), 2),
        QuizQuestion("f3", QuizCategory.FIQH, 2, "كم تبلغ نسبة زكاة المحاصيل المسقية بالمطر؟", listOf("2.5%", "5%", "10%", "20%"), 2),
        QuizQuestion("f4", QuizCategory.FIQH, 2, "ما هي الأيام البيض في الشهر الهجري؟", listOf("1 و 2 و 3", "13 و 14 و 15", "27 و 28 و 29", "10 و 11 و 12"), 1),
        QuizQuestion("f5", QuizCategory.FIQH, 3, "ما حكم صلاة عيد الفطر عند جمهور العلماء؟", listOf("ركن", "سنة مؤكدة", "مباحة", "واجب كفائي"), 1),

        // صح أم خطأ
        QuizQuestion("tf1", QuizCategory.QURAN, 1, "سورة الفاتحة تسمى «أم الكتاب» و«السبع المثاني».", listOf("صح", "خطأ"), 0, isTrueFalse = true),
        QuizQuestion("tf2", QuizCategory.QURAN, 1, "سورة الإخلاص عدد آياتها خمس آيات.", listOf("صح", "خطأ"), 1, "عدد آياتها أربع آيات.", isTrueFalse = true),
        QuizQuestion("tf3", QuizCategory.SEERAH, 1, "وُلد النبي محمد ﷺ في عام الفيل بمكة المكرمة.", listOf("صح", "خطأ"), 0, isTrueFalse = true),
        QuizQuestion("tf4", QuizCategory.FIQH, 2, "صلاة الشروق تُحسب من الصلوات الخمس المفروضة.", listOf("صح", "خطأ"), 1, "الصلوات الخمس: الفجر، الظهر، العصر، المغرب، العشاء.", isTrueFalse = true),
        QuizQuestion("tf5", QuizCategory.PROPHETS, 1, "نبي الله موسى عليه السلام هو كليم الله.", listOf("صح", "خطأ"), 0, isTrueFalse = true),
        QuizQuestion("tf6", QuizCategory.FIQH, 2, "نصاب زكاة المحاصيل الافتراضي يقارب 653 كجم.", listOf("صح", "خطأ"), 0, isTrueFalse = true)
    )

    val orderingPuzzles: List<OrderingPuzzle> = listOf(
        OrderingPuzzle("ord1", "رتّب أركان الإسلام الخمسة", listOf("الشهادتان", "إقام الصلاة", "إيتاء الزكاة", "صوم رمضان", "حج البيت")),
        OrderingPuzzle("ord2", "رتّب الصلوات اليومية من الفجر للعشاء", listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")),
        OrderingPuzzle("ord3", "رتّب الخلفاء الراشدين زمنياً", listOf("أبو بكر الصديق", "عمر بن الخطاب", "عثمان بن عفان", "علي بن أبي طالب")),
        OrderingPuzzle("ord4", "رتّب خطوات الوضوء الصحيحة", listOf("النية وغسل الكفين", "المضمضة والاستنشاق", "غسل الوجه واليدين للمرفقين", "مسح الرأس", "غسل الرجلين"))
    )

    val memoryPairs: List<Pair<String, String>> = listOf(
        "الفاتحة" to "أم الكتاب",
        "يس" to "قلب القرآن",
        "الرحمن" to "عروس القرآن",
        "الإخلاص" to "تعدل ثلث القرآن",
        "الكهف" to "نور يوم الجمعة",
        "الملك" to "المنجية المانعة"
    )
}
