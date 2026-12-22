package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CalculationMethod
import com.example.model.IslamicAlarmConfig
import com.example.model.IslamicAlarmType
import com.example.model.PrayerAlertMode
import com.example.model.PrayerSetting
import com.example.model.PrayerType
import com.example.ui.theme.YaqeenThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.yaqeenDataStore by preferencesDataStore(name = "yaqeen_prefs")

data class YaqeenPreferences(
    val onboardingCompleted: Boolean = false,
    val guestMode: Boolean = false,
    val darkTheme: Boolean = false,
    val themeId: YaqeenThemeId = YaqeenThemeId.EMERALD,
    val autoPlayNextSurah: Boolean = true,
    val saveLastPosition: Boolean = true,
    val skipSeconds: Int = 10,
    val notificationsEnabled: Boolean = true,
    val cityId: String = "cairo",
    val customLat: Double = 30.0444,
    val customLng: Double = 31.2357,
    val customCityName: String = "القاهرة",
    val customTzHours: Double = 2.0,
    val useGpsLocation: Boolean = false,
    val calculationMethod: CalculationMethod = CalculationMethod.EGYPT,
    val hijriOffsetDays: Int = 0,
    val selectedMuezzinId: String = "makkah_1",
    val adhanVideoTheme: String = "kaaba",
    val lastListenReciterId: String = "mishary",
    val lastListenSurahNumber: Int = 1,
    val lastListenPositionMs: Long = 0L,
    val tasbeehCount: Int = 0,
    val tasbeehTotalToday: Int = 0,
    val tasbeehZikrIndex: Int = 0,
    val tasbeehDateKey: String = "",
    val salawatVoiceId: String = "salawat_1",
    val salawatPerDay: Int = 6,
    val salawatAutoEnabled: Boolean = false,
    val duaPeriodicMinutes: Int = 60,
    val duaPeriodicEnabled: Boolean = false,
    val prayerSettings: Map<PrayerType, PrayerSetting> = PrayerType.entries.associateWith { PrayerSetting(it) },
    val alarms: Map<IslamicAlarmType, IslamicAlarmConfig> = IslamicAlarmType.entries.associateWith { IslamicAlarmConfig(it) },
    val fastingRemindersEnabled: Boolean = false,
    val freeLifelinesUsed: Set<String> = emptySet(),
    val endlessCurrentStage: Int = 1,
    val dailyRoundsDateKey: String = "",
    val dailyRoundsPlayed: Int = 0,
    val bestQuizStreak: Int = 0
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val THEME_ID = stringPreferencesKey("theme_id")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val SAVE_LAST_POS = booleanPreferencesKey("save_last_pos")
        val SKIP_SECONDS = intPreferencesKey("skip_seconds")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val CITY_ID = stringPreferencesKey("city_id")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LNG = doublePreferencesKey("custom_lng")
        val CUSTOM_CITY = stringPreferencesKey("custom_city")
        val CUSTOM_TZ = doublePreferencesKey("custom_tz")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val MUEZZIN_ID = stringPreferencesKey("muezzin_id")
        val ADHAN_VIDEO_THEME = stringPreferencesKey("adhan_video_theme")
        val LAST_RECITER = stringPreferencesKey("last_reciter")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_POS_MS = longPreferencesKey("last_pos_ms")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_TODAY = intPreferencesKey("tasbeeh_today")
        val TASBEEH_ZIKR_IDX = intPreferencesKey("tasbeeh_zikr_idx")
        val TASBEEH_DATE = stringPreferencesKey("tasbeeh_date")
        val SALAWAT_VOICE = stringPreferencesKey("salawat_voice")
        val SALAWAT_PER_DAY = intPreferencesKey("salawat_per_day")
        val SALAWAT_AUTO = booleanPreferencesKey("salawat_auto")
        val DUA_INTERVAL = intPreferencesKey("dua_interval")
        val DUA_ENABLED = booleanPreferencesKey("dua_enabled")
        val PRAYER_SETTINGS_JSON = stringPreferencesKey("prayer_settings_json")
        val ALARMS_JSON = stringPreferencesKey("alarms_json")
        val FASTING_REMINDERS = booleanPreferencesKey("fasting_reminders")
        val FREE_LIFELINES_JSON = stringPreferencesKey("free_lifelines_json")
        val ENDLESS_STAGE = intPreferencesKey("endless_stage")
        val DAILY_ROUNDS_DATE = stringPreferencesKey("daily_rounds_date")
        val DAILY_ROUNDS_COUNT = intPreferencesKey("daily_rounds_count")
        val BEST_STREAK = intPreferencesKey("best_streak")
    }

    val preferencesFlow: Flow<YaqeenPreferences> = context.yaqeenDataStore.data.map { prefs ->
        val theme = YaqeenThemeId.fromKey(prefs[Keys.THEME_ID])
        val calc = CalculationMethod.entries.firstOrNull { it.id == prefs[Keys.CALC_METHOD] } ?: CalculationMethod.EGYPT
        YaqeenPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            guestMode = prefs[Keys.GUEST_MODE] ?: false,
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            themeId = theme,
            autoPlayNextSurah = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            saveLastPosition = prefs[Keys.SAVE_LAST_POS] ?: true,
            skipSeconds = prefs[Keys.SKIP_SECONDS] ?: 10,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            cityId = prefs[Keys.CITY_ID] ?: "cairo",
            customLat = prefs[Keys.CUSTOM_LAT] ?: 30.0444,
            customLng = prefs[Keys.CUSTOM_LNG] ?: 31.2357,
            customCityName = prefs[Keys.CUSTOM_CITY] ?: "القاهرة",
            customTzHours = prefs[Keys.CUSTOM_TZ] ?: 2.0,
            useGpsLocation = prefs[Keys.USE_GPS] ?: false,
            calculationMethod = calc,
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            selectedMuezzinId = prefs[Keys.MUEZZIN_ID] ?: "makkah_1",
            adhanVideoTheme = prefs[Keys.ADHAN_VIDEO_THEME] ?: "kaaba",
            lastListenReciterId = prefs[Keys.LAST_RECITER] ?: "mishary",
            lastListenSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            lastListenPositionMs = prefs[Keys.LAST_POS_MS] ?: 0L,
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTotalToday = prefs[Keys.TASBEEH_TODAY] ?: 0,
            tasbeehZikrIndex = prefs[Keys.TASBEEH_ZIKR_IDX] ?: 0,
            tasbeehDateKey = prefs[Keys.TASBEEH_DATE] ?: "",
            salawatVoiceId = prefs[Keys.SALAWAT_VOICE] ?: "salawat_1",
            salawatPerDay = prefs[Keys.SALAWAT_PER_DAY] ?: 6,
            salawatAutoEnabled = prefs[Keys.SALAWAT_AUTO] ?: false,
            duaPeriodicMinutes = prefs[Keys.DUA_INTERVAL] ?: 60,
            duaPeriodicEnabled = prefs[Keys.DUA_ENABLED] ?: false,
            prayerSettings = decodePrayerSettings(prefs[Keys.PRAYER_SETTINGS_JSON]),
            alarms = decodeAlarms(prefs[Keys.ALARMS_JSON]),
            fastingRemindersEnabled = prefs[Keys.FASTING_REMINDERS] ?: false,
            freeLifelinesUsed = decodeStringSet(prefs[Keys.FREE_LIFELINES_JSON]),
            endlessCurrentStage = prefs[Keys.ENDLESS_STAGE] ?: 1,
            dailyRoundsDateKey = prefs[Keys.DAILY_ROUNDS_DATE] ?: "",
            dailyRoundsPlayed = prefs[Keys.DAILY_ROUNDS_COUNT] ?: 0,
            bestQuizStreak = prefs[Keys.BEST_STREAK] ?: 0
        )
    }

    suspend fun setOnboardingDone(guest: Boolean) {
        context.yaqeenDataStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.GUEST_MODE] = guest
        }
    }

    suspend fun setDarkTheme(dark: Boolean) = edit { it[Keys.DARK_THEME] = dark }
    suspend fun setThemeId(themeId: YaqeenThemeId) = edit { it[Keys.THEME_ID] = themeId.key }
    suspend fun setAutoPlayNext(enabled: Boolean) = edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    suspend fun setSaveLastPosition(enabled: Boolean) = edit { it[Keys.SAVE_LAST_POS] = enabled }
    suspend fun setSkipSeconds(seconds: Int) = edit { it[Keys.SKIP_SECONDS] = seconds }
    suspend fun setNotificationsEnabled(enabled: Boolean) = edit { it[Keys.NOTIFICATIONS] = enabled }
    suspend fun setCalculationMethod(method: CalculationMethod) = edit { it[Keys.CALC_METHOD] = method.id }
    suspend fun setHijriOffset(days: Int) = edit { it[Keys.HIJRI_OFFSET] = days.coerceIn(-3, 3) }
    suspend fun setMuezzinId(id: String) = edit { it[Keys.MUEZZIN_ID] = id }
    suspend fun setAdhanVideoTheme(theme: String) = edit { it[Keys.ADHAN_VIDEO_THEME] = theme }
    suspend fun setFastingReminders(enabled: Boolean) = edit { it[Keys.FASTING_REMINDERS] = enabled }

    suspend fun setLocation(cityId: String, name: String, lat: Double, lng: Double, tzHours: Double, useGps: Boolean) {
        edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.CUSTOM_CITY] = name
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LNG] = lng
            it[Keys.CUSTOM_TZ] = tzHours
            it[Keys.USE_GPS] = useGps
        }
    }

    suspend fun saveLastListen(reciterId: String, surahNumber: Int, positionMs: Long) {
        edit {
            it[Keys.LAST_RECITER] = reciterId
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_POS_MS] = positionMs
        }
    }

    suspend fun saveTasbeeh(count: Int, totalToday: Int, zikrIdx: Int, dateKey: String) {
        edit {
            it[Keys.TASBEEH_COUNT] = count
            it[Keys.TASBEEH_TODAY] = totalToday
            it[Keys.TASBEEH_ZIKR_IDX] = zikrIdx
            it[Keys.TASBEEH_DATE] = dateKey
        }
    }

    suspend fun saveSalawatConfig(voiceId: String, perDay: Int, autoEnabled: Boolean) {
        edit {
            it[Keys.SALAWAT_VOICE] = voiceId
            it[Keys.SALAWAT_PER_DAY] = perDay
            it[Keys.SALAWAT_AUTO] = autoEnabled
        }
    }

    suspend fun saveDuaPeriodic(intervalMin: Int, enabled: Boolean) {
        edit {
            it[Keys.DUA_INTERVAL] = intervalMin
            it[Keys.DUA_ENABLED] = enabled
        }
    }

    suspend fun savePrayerSetting(setting: PrayerSetting, existing: Map<PrayerType, PrayerSetting>) {
        val updated = existing.toMutableMap().apply { put(setting.prayer, setting) }
        edit { it[Keys.PRAYER_SETTINGS_JSON] = encodePrayerSettings(updated) }
    }

    suspend fun saveAlarm(config: IslamicAlarmConfig, existing: Map<IslamicAlarmType, IslamicAlarmConfig>) {
        val updated = existing.toMutableMap().apply { put(config.type, config) }
        edit { it[Keys.ALARMS_JSON] = encodeAlarms(updated) }
    }

    suspend fun markFreeLifelineUsed(lifelineId: String, existing: Set<String>) {
        val updated = existing + lifelineId
        edit { it[Keys.FREE_LIFELINES_JSON] = JSONArray(updated.toList()).toString() }
    }

    suspend fun setEndlessStage(stage: Int) = edit { it[Keys.ENDLESS_STAGE] = stage.coerceAtLeast(1) }

    suspend fun recordDailyRound(dateKey: String, count: Int, bestStreak: Int) {
        edit {
            it[Keys.DAILY_ROUNDS_DATE] = dateKey
            it[Keys.DAILY_ROUNDS_COUNT] = count
            it[Keys.BEST_STREAK] = bestStreak
        }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.yaqeenDataStore.edit(block)
    }

    private fun encodePrayerSettings(map: Map<PrayerType, PrayerSetting>): String {
        val root = JSONObject()
        map.forEach { (type, s) ->
            root.put(
                type.key,
                JSONObject()
                    .put("before5", s.alertBefore5Min)
                    .put("adhan", s.adhanEnabled)
                    .put("iqamah", s.iqamahMinutesAfter)
                    .put("mode", s.alertMode.id)
                    .put("offset", s.manualOffsetMin)
                    .put("muezzin", s.muezzinId)
            )
        }
        return root.toString()
    }

    private fun decodePrayerSettings(raw: String?): Map<PrayerType, PrayerSetting> {
        val defaults = PrayerType.entries.associateWith { PrayerSetting(it) }.toMutableMap()
        if (raw.isNullOrBlank()) return defaults
        return try {
            val root = JSONObject(raw)
            PrayerType.entries.forEach { type ->
                val obj = root.optJSONObject(type.key) ?: return@forEach
                val mode = PrayerAlertMode.entries.firstOrNull { it.id == obj.optString("mode") } ?: PrayerAlertMode.ADHAN
                defaults[type] = PrayerSetting(
                    prayer = type,
                    alertBefore5Min = obj.optBoolean("before5", true),
                    adhanEnabled = obj.optBoolean("adhan", true),
                    iqamahMinutesAfter = obj.optInt("iqamah", 15),
                    alertMode = mode,
                    manualOffsetMin = obj.optInt("offset", 0),
                    muezzinId = obj.optString("muezzin", "makkah_1")
                )
            }
            defaults
        } catch (_: Exception) {
            defaults
        }
    }

    private fun encodeAlarms(map: Map<IslamicAlarmType, IslamicAlarmConfig>): String {
        val root = JSONObject()
        map.forEach { (type, a) ->
            root.put(
                type.id,
                JSONObject()
                    .put("enabled", a.enabled)
                    .put("hour", a.hour)
                    .put("minute", a.minute)
                    .put("interval", a.intervalMinutes)
                    .put("tone", a.toneName)
            )
        }
        return root.toString()
    }

    private fun decodeAlarms(raw: String?): Map<IslamicAlarmType, IslamicAlarmConfig> {
        val defaults = IslamicAlarmType.entries.associateWith { IslamicAlarmConfig(it) }.toMutableMap()
        if (raw.isNullOrBlank()) return defaults
        return try {
            val root = JSONObject(raw)
            IslamicAlarmType.entries.forEach { type ->
                val obj = root.optJSONObject(type.id) ?: return@forEach
                defaults[type] = IslamicAlarmConfig(
                    type = type,
                    enabled = obj.optBoolean("enabled", false),
                    hour = obj.optInt("hour", type.defaultHour),
                    minute = obj.optInt("minute", type.defaultMinute),
                    intervalMinutes = obj.optInt("interval", 60),
                    toneName = obj.optString("tone", type.defaultTone)
                )
            }
            defaults
        } catch (_: Exception) {
            defaults
        }
    }

    private fun decodeStringSet(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }
}
