package com.example.data.catalog

import com.example.model.ArabCity
import com.example.model.CalculationMethod
import com.example.model.DonationOrg

object DonationsAndCitiesCatalog {

    val donationCountries = listOf("الكل", "مصر", "السعودية", "الكويت", "الإمارات", "قطر", "دولية")

    val donations: List<DonationOrg> = listOf(
        // مصر
        DonationOrg(
            id = "resala",
            name = "جمعية رسالة للأعمال الخيرية",
            country = "مصر",
            hotline = "19450",
            smsCode = "9598",
            paymentDetails = "بنك مصر • البنك الأهلي المصري • CIB",
            websiteUrl = "https://resala.org",
            description = "كفالة الأيتام، إطعام، قوافل طبية، وتجهيز عرائس في مختلف محافظات مصر."
        ),
        DonationOrg(
            id = "misr_elkheir",
            name = "مؤسسة مصر الخير",
            country = "مصر",
            hotline = "16140",
            smsCode = "9597",
            paymentDetails = "حسابات الصدقة والزكاة في CIB و HSBC",
            websiteUrl = "https://misrelkheir.org",
            description = "تنمية الإنسان في الصحة والتعليم والبحث العلمي والتكافل الاجتماعي."
        ),
        DonationOrg(
            id = "food_bank",
            name = "بنك الطعام المصري",
            country = "مصر",
            hotline = "16060",
            smsCode = "9595",
            paymentDetails = "الحسابات البنكية الرسمية لبنك الطعام المصري",
            websiteUrl = "https://www.efb.eg",
            description = "توفير الغذاء الصحي المستدام للأسر المستحقة ومكافحة الجوع."
        ),
        DonationOrg(
            id = "orman",
            name = "جمعية الأورمان",
            country = "مصر",
            hotline = "19455",
            smsCode = "9594",
            paymentDetails = "فوري كود: 990 • البنك الأهلي • CIB",
            websiteUrl = "https://www.dar-alorman.com",
            description = "دعم القرى الأكثر احتياجاً، عمليات القلب، ومشروعات التمكين الاقتصادي."
        ),
        DonationOrg(
            id = "hospital_57357",
            name = "مستشفى 57357 لعلاج سرطان الأطفال",
            country = "مصر",
            hotline = "19057",
            phoneAlt = "19663",
            smsCode = "57357 / 957357",
            paymentDetails = "فودافون كاش: *9*104# • البنك الأهلي • بنك مصر • CIB",
            websiteUrl = "https://www.57357.org",
            description = "علاج سرطان الأطفال بالمجان وفق أحدث البروتوكولات العالمية."
        ),
        DonationOrg(
            id = "magdi_yacoub",
            name = "مؤسسة مجدي يعقوب للقلب",
            country = "مصر",
            hotline = "19731",
            smsCode = "9698",
            paymentDetails = "الحسابات الرسمية بجميع البنوك المصرية",
            websiteUrl = "https://myf-egypt.org",
            description = "جراحات وعلاج أمراض القلب للأطفال والكبار بالمجان في أسوان."
        ),
        DonationOrg(
            id = "baheya",
            name = "مستشفى بهية للاكتشاف المبكر وعلاج سرطان الثدي",
            country = "مصر",
            hotline = "16602",
            paymentDetails = "التبرع عبر الرقم المختصر والموقع الرسمي والبنوك",
            websiteUrl = "https://www.baheya.org",
            description = "الكشف المبكر والعلاج المجاني للسيدات بدعم متكامل."
        ),
        DonationOrg(
            id = "ahl_masr",
            name = "مستشفى أهل مصر لعلاج الحروق بالمجان",
            country = "مصر",
            hotline = "16863",
            smsCode = "9899",
            paymentDetails = "الحسابات الرسمية وخدمات الدفع الإلكتروني",
            websiteUrl = "https://ahl-masr.ngo",
            description = "أكبر صرح مجاني لعلاج وتأهيل مصابي الحروق."
        ),
        // السعودية
        DonationOrg(
            id = "ehsan",
            name = "منصة إحسان الوطنية للعمل الخيري",
            country = "السعودية",
            hotline = "8001247000",
            smsCode = "5005",
            paymentDetails = "تبرع رقمي موثق بإشراف رسمي كامل",
            websiteUrl = "https://ehsan.sa",
            description = "منصة وطنية لتوصيل التبرعات والزكاة للمستحقين بدقة وموثوقية."
        ),
        DonationOrg(
            id = "sahem",
            name = "مركز الملك سلمان — منصة ساهم",
            country = "السعودية",
            hotline = "+966920008554",
            paymentDetails = "الدفع الإلكتروني الرسمي عبر منصة ساهم",
            websiteUrl = "https://sahem.ksrelief.org",
            description = "إغاثة إنسانية عالمية وطبية وغذائية للدول والشعوب المتضررة."
        ),
        // الكويت
        DonationOrg(
            id = "kuwait_zakat",
            name = "بيت الزكاة الكويتي",
            country = "الكويت",
            hotline = "175",
            whatsapp = "94443366",
            phoneAlt = "22240225",
            paymentDetails = "هاتف الفتاوى الشرعية: 22241814",
            websiteUrl = "https://www.zakathouse.org.kw",
            description = "جمع وتوزيع الزكاة والصدقات والكفالات داخل الكويت وخارجها."
        ),
        // الإمارات
        DonationOrg(
            id = "emirates_rc",
            name = "هيئة الهلال الأحمر الإماراتي",
            country = "الإمارات",
            hotline = "800733",
            phoneAlt = "+97126590321",
            paymentDetails = "الموقع الرسمي وتطبيق الهلال الأحمر الإماراتي",
            websiteUrl = "https://www.emiratesrc.ae",
            description = "أعمال الإغاثة والرعاية الإنسانية وكفالة الأيتام والمشاريع الخيرية."
        ),
        // قطر
        DonationOrg(
            id = "qatar_charity",
            name = "قطر الخيرية",
            country = "قطر",
            hotline = "+97444290000",
            paymentDetails = "التبرع الموثق عبر الموقع الرسمي والقنوات المعتمدة",
            websiteUrl = "https://www.qcharity.org",
            description = "إغاثة عاجلة، مياه، تعليم، صحة، ومشاريع تنموية مستدامة."
        ),
        // دولية
        DonationOrg(
            id = "islamic_relief",
            name = "الإغاثة الإسلامية العالمية",
            country = "دولية",
            hotline = "+441216055555",
            paymentDetails = "تبرعات دولية آمنة وموثقة",
            websiteUrl = "https://www.islamic-relief.org",
            description = "مؤسسة إنسانية دولية تعمل في أكثر من 40 دولة لدعم المحتاجين."
        ),
        DonationOrg(
            id = "unrwa",
            name = "الأونروا — إغاثة اللاجئين الفلسطينيين",
            country = "دولية",
            hotline = "",
            paymentDetails = "البوابة الرسمية للتبرع المباشر",
            websiteUrl = "https://donate.unrwa.org",
            description = "دعم التعليم والصحة والإغاثة الغذائية العاجلة للاجئين الفلسطينيين."
        )
    )

    val arabCities: List<ArabCity> = listOf(
        ArabCity("cairo", "مصر", "القاهرة", 30.0444, 31.2357, 2.0, CalculationMethod.EGYPT),
        ArabCity("alexandria", "مصر", "الإسكندرية", 31.2001, 29.9187, 2.0, CalculationMethod.EGYPT),
        ArabCity("giza", "مصر", "الجيزة", 30.0131, 31.2089, 2.0, CalculationMethod.EGYPT),
        ArabCity("aswan", "مصر", "أسوان", 24.0889, 32.8998, 2.0, CalculationMethod.EGYPT),
        ArabCity("makkah", "السعودية", "مكة المكرمة", 21.4225, 39.8262, 3.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("madinah", "السعودية", "المدينة المنورة", 24.4672, 39.6111, 3.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("riyadh", "السعودية", "الرياض", 24.7136, 46.6753, 3.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("jeddah", "السعودية", "جدة", 21.4858, 39.1925, 3.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("dubai", "الإمارات", "دبي", 25.2048, 55.2708, 4.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("abudhabi", "الإمارات", "أبوظبي", 24.4539, 54.3773, 4.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 3.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("doha", "قطر", "الدوحة", 25.2854, 51.5310, 3.0, CalculationMethod.UMM_AL_QURA),
        ArabCity("amman", "الأردن", "عمّان", 31.9454, 35.9284, 3.0, CalculationMethod.MWL),
        ArabCity("jerusalem", "فلسطين", "القدس", 31.7767, 35.2345, 2.0, CalculationMethod.MWL),
        ArabCity("gaza", "فلسطين", "غزة", 31.5017, 34.4668, 2.0, CalculationMethod.EGYPT),
        ArabCity("baghdad", "العراق", "بغداد", 33.3152, 44.3661, 3.0, CalculationMethod.MWL),
        ArabCity("casablanca", "المغرب", "الدار البيضاء", 33.5731, -7.5898, 1.0, CalculationMethod.MWL),
        ArabCity("rabat", "المغرب", "الرباط", 34.0209, -6.8416, 1.0, CalculationMethod.MWL),
        ArabCity("tunis", "تونس", "تونس", 36.8065, 10.1815, 1.0, CalculationMethod.MWL),
        ArabCity("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 1.0, CalculationMethod.MWL)
    )

    fun cityById(id: String): ArabCity = arabCities.firstOrNull { it.id == id } ?: arabCities.first()
}
