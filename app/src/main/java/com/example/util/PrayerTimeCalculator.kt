package com.example.util

import com.example.model.CalculationMethod
import com.example.model.ComputedPrayer
import com.example.model.PrayerSetting
import com.example.model.PrayerType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val MAKKAH_LAT = 21.4225
    private const val MAKKAH_LNG = 39.8262

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double = (a - 360.0 * floor(a / 360.0))
    private fun fixHour(h: Double): Double = (h - 24.0 * floor(h / 24.0))

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun computePrayers(
        lat: Double,
        lng: Double,
        tzHours: Double,
        method: CalculationMethod,
        settings: Map<PrayerType, PrayerSetting>,
        calendar: Calendar = Calendar.getInstance()
    ): List<ComputedPrayer> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - lng / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))

        val noon = fixHour(12.0 + tzHours - lng / 15.0 - eqT)

        fun hourAngle(angleDeg: Double): Double {
            val cosVal = (sin(degToRad(angleDeg)) - sin(degToRad(lat)) * sin(degToRad(decl))) /
                (cos(degToRad(lat)) * cos(degToRad(decl)))
            val clamped = cosVal.coerceIn(-0.9999, 0.9999)
            return radToDeg(acos(clamped)) / 15.0
        }

        val sunriseH = noon - hourAngle(-0.833)
        val sunsetH = noon + hourAngle(-0.833)
        val fajrH = noon - hourAngle(-method.fajrAngle)
        val asrAngle = radToDeg(atan2(1.0, 1.0 + tan(degToRad(kotlin.math.abs(lat - decl)))))
        val asrH = noon + hourAngle(asrAngle)
        val ishaH = if (method.ishaIntervalMin > 0) {
            sunsetH + method.ishaIntervalMin / 60.0
        } else {
            noon + hourAngle(-method.ishaAngle)
        }

        val rawMap = listOf(
            PrayerType.FAJR to fajrH,
            PrayerType.SUNRISE to sunriseH,
            PrayerType.DHUHR to noon + (2.0 / 60.0),
            PrayerType.ASR to asrH,
            PrayerType.MAGHRIB to sunsetH + (1.0 / 60.0),
            PrayerType.ISHA to ishaH
        )

        val nowMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val computed = rawMap.map { (type, hours) ->
            val offset = settings[type]?.manualOffsetMin ?: 0
            val totalMin = ((hours * 60.0).toInt() + offset + 1440) % 1440
            val h = totalMin / 60
            val m = totalMin % 60
            ComputedPrayer(
                prayer = type,
                hour = h,
                minute = m,
                totalMinutes = totalMin,
                formattedTime = formatTime12Ar(h, m)
            )
        }

        val nextIdx = computed.indexOfFirst { it.totalMinutes > nowMinutes }.let { if (it == -1) 0 else it }
        return computed.mapIndexed { idx, p -> p.copy(isNext = idx == nextIdx) }
    }

    fun nextPrayerCountdown(prayers: List<ComputedPrayer>, now: Calendar = Calendar.getInstance()): Pair<ComputedPrayer, String> {
        val next = prayers.firstOrNull { it.isNext } ?: prayers.first()
        val nowSec = now.get(Calendar.HOUR_OF_DAY) * 3600 + now.get(Calendar.MINUTE) * 60 + now.get(Calendar.SECOND)
        var targetSec = next.totalMinutes * 60
        if (targetSec <= nowSec) targetSec += 24 * 3600
        val diff = targetSec - nowSec
        val hh = diff / 3600
        val mm = (diff % 3600) / 60
        val ss = diff % 60
        return next to String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)
    }

    fun formatTime12Ar(hour24: Int, minute: Int): String {
        val period = if (hour24 < 12) "ص" else "م"
        val h12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, minute, period)
    }

    fun qiblaBearingDegrees(lat: Double, lng: Double): Double {
        val phi1 = degToRad(lat)
        val phi2 = degToRad(MAKKAH_LAT)
        val deltaLambda = degToRad(MAKKAH_LNG - lng)
        val y = sin(deltaLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(deltaLambda)
        val bearing = radToDeg(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun calculateLastThirdNight(maghrib: ComputedPrayer, fajr: ComputedPrayer): Pair<Int, Int> {
        var nightMin = fajr.totalMinutes - maghrib.totalMinutes
        if (nightMin <= 0) nightMin += 1440
        val startMin = (maghrib.totalMinutes + (nightMin * 2) / 3) % 1440
        return (startMin / 60) to (startMin % 60)
    }

    // Standard Tabular/Kuwaiti Hijri conversion with manual day offset
    data class HijriDate(val day: Int, val month: Int, val year: Int, val monthName: String) {
        fun formatted(): String = "$day $monthName $year هـ"
    }

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun gregorianToHijri(calendar: Calendar = Calendar.getInstance(), offsetDays: Int = 0): HijriDate {
        val cal = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offsetDays) }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val jd = julianDate(y, m, d).toLong()
        val l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        val l2 = l - 10631L * n + 354L
        val j = ((10985L - l2) / 5316L) * ((50L * l2) / 17719L) + (l2 / 5670L) * ((43L * l2) / 15238L)
        val l3 = l2 - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l3) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l3 - (709L * hMonth) / 24L).toInt().coerceIn(1, 30)
        val hYear = (30L * n + j - 30L).toInt()
        return HijriDate(hDay, hMonth, hYear, hijriMonths[hMonth - 1])
    }

    fun gregorianFormattedAr(calendar: Calendar = Calendar.getInstance()): String {
        val days = listOf("", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
        val months = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
        val dayName = days[calendar.get(Calendar.DAY_OF_WEEK)]
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = months[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "$dayName، $day $month $year م"
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    fun islamicOccasionsForYear(year: Int): List<Pair<String, String>> = listOf(
        "رأس السنة الهجرية" to "1 محرم $year هـ",
        "يوم عاشوراء" to "10 محرم $year هـ",
        "المولد النبوي الشريف" to "12 ربيع الأول $year هـ",
        "ذكرى الإسراء والمعراج" to "27 رجب $year هـ",
        "ليلة النصف من شعبان" to "15 شعبان $year هـ",
        "بداية شهر رمضان المبارك" to "1 رمضان $year هـ",
        "ليلة القدر (الوتر)" to "27 رمضان $year هـ",
        "عيد الفطر المبارك" to "1 شوال $year هـ",
        "يوم عرفة" to "9 ذو الحجة $year هـ",
        "عيد الأضحى المبارك" to "10 ذو الحجة $year هـ"
    )
}
