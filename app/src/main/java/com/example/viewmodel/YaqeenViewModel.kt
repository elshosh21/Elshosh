package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.YaqeenApplication
import com.example.data.catalog.AzkarCatalog
import com.example.data.catalog.DonationsAndCitiesCatalog
import com.example.data.catalog.GameAndStoreCatalog
import com.example.data.catalog.KnowledgeCatalog
import com.example.data.catalog.MuezzinCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.local.DailyHabitEntity
import com.example.data.local.DownloadedSurahEntity
import com.example.data.local.LocalFavoriteEntity
import com.example.data.local.LocalNotificationEntity
import com.example.data.local.PrayerRecordEntity
import com.example.data.local.SavedSituationEntity
import com.example.data.local.YaqeenPreferences
import com.example.data.remote.FirestoreRepository
import com.example.model.AudioNowPlaying
import com.example.model.CalculationMethod
import com.example.model.ComputedPrayer
import com.example.model.DailyWisdom
import com.example.model.GameModeId
import com.example.model.IslamicAlarmConfig
import com.example.model.IslamicAlarmType
import com.example.model.NewsArticle
import com.example.model.NewsSourceTab
import com.example.model.PrayerSetting
import com.example.model.PrayerType
import com.example.model.QuizCategory
import com.example.model.SafeBackupDoc
import com.example.model.StoreItem
import com.example.model.TaskProgressDoc
import com.example.model.UnlockedItemDoc
import com.example.model.UserProfileDoc
import com.example.model.YaqeenRoute
import com.example.service.PrayerAlarmScheduler
import com.example.ui.theme.YaqeenThemeId
import com.example.util.PrayerTimeCalculator
import com.example.util.WisdomImageExporter
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

data class ActiveQuizConfig(
    val mode: GameModeId,
    val category: QuizCategory = QuizCategory.ALL,
    val stageNumber: Int = 1
)

data class YaqeenUiSnapshot(
    val isSplashVisible: Boolean = true,
    val currentRoute: YaqeenRoute = YaqeenRoute.HOME,
    val selectedReciterId: String = "mishary",
    val activeQuiz: ActiveQuizConfig? = null,
    val prayerOathTarget: PrayerType? = null,
    val showAdhanOverlay: Boolean = false,
    val adhanOverlayPrayer: PrayerType = PrayerType.FAJR,
    val adhanOverlayMuezzinId: String = "makkah_1",
    val lockedDialogItem: StoreItem? = null,
    val showFullPlayer: Boolean = false,
    val currentWisdomIdx: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % AzkarCatalog.dailyWisdoms.size,
    val newsTab: NewsSourceTab = NewsSourceTab.ISLAMIC_NEWS,
    val newsLoading: Boolean = false,
    val newsArticles: List<NewsArticle> = emptyList(),
    val downloadingSurahKey: String? = null,
    val toastMessage: String? = null,
    val syncStatusMessage: String? = null
)

class YaqeenViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as YaqeenApplication
    private val dao = app.database.dao()
    val prefsManager = app.preferences
    val audioController = app.audioController
    private val newsRepo = app.newsRepository
    private val firestoreRepo by lazy { FirestoreRepository(app) }

    private val _authUser = MutableStateFlow<FirebaseUser?>(Firebase.auth.currentUser)
    val authUser: StateFlow<FirebaseUser?> = _authUser.asStateFlow()

    private val _ui = MutableStateFlow(YaqeenUiSnapshot())
    val ui: StateFlow<YaqeenUiSnapshot> = _ui.asStateFlow()

    private val _profile = MutableStateFlow<UserProfileDoc?>(null)
    val profile: StateFlow<UserProfileDoc?> = _profile.asStateFlow()

    private val _unlockedItems = MutableStateFlow<List<UnlockedItemDoc>>(emptyList())
    val unlockedItems: StateFlow<List<UnlockedItemDoc>> = _unlockedItems.asStateFlow()

    private val _taskProgress = MutableStateFlow<List<TaskProgressDoc>>(emptyList())
    val taskProgress: StateFlow<List<TaskProgressDoc>> = _taskProgress.asStateFlow()

    private val _backups = MutableStateFlow<List<SafeBackupDoc>>(emptyList())
    val backups: StateFlow<List<SafeBackupDoc>> = _backups.asStateFlow()

    val prefs: StateFlow<YaqeenPreferences> = prefsManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, YaqeenPreferences())

    val downloads: StateFlow<List<DownloadedSurahEntity>> = dao.observeDownloads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val localFavorites: StateFlow<List<LocalFavoriteEntity>> = dao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<LocalNotificationEntity>> = dao.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSituations: StateFlow<List<SavedSituationEntity>> = dao.observeSavedSituations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPrayerRecords: StateFlow<List<PrayerRecordEntity>> = dao.observePrayerRecordsForDate(PrayerTimeCalculator.todayDateKey())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayHabits: StateFlow<List<DailyHabitEntity>> = dao.observeDailyHabits(PrayerTimeCalculator.todayDateKey())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nowPlaying: StateFlow<AudioNowPlaying> = audioController.nowPlaying

    val computedPrayers: StateFlow<List<ComputedPrayer>> = prefs.combine(
        MutableStateFlow(Unit)
    ) { p, _ ->
        val prayers = PrayerTimeCalculator.computePrayers(
            lat = p.customLat,
            lng = p.customLng,
            tzHours = p.customTzHours,
            method = p.calculationMethod,
            settings = p.prayerSettings
        )
        prayers
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        PrayerTimeCalculator.computePrayers(30.0444, 31.2357, 2.0, CalculationMethod.EGYPT, emptyMap())
    )

    private var cloudListenersJob: Job? = null
    private val navStack = ArrayDeque<YaqeenRoute>()

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        _authUser.value = user
        if (user != null) {
            attachCloudListeners(user.uid)
        } else {
            detachCloudListeners()
        }
    }

    init {
        Firebase.auth.addAuthStateListener(authListener)
        audioController.connect()
        audioController.onPositionCheckpoint = { reciterId, surahNum, posMs ->
            if (prefs.value.saveLastPosition) {
                viewModelScope.launch {
                    prefsManager.saveLastListen(reciterId, surahNum, posMs)
                    if (_authUser.value != null) {
                        firestoreRepo.syncLastListeningPosition(reciterId, surahNum, posMs)
                    }
                }
            }
        }
        audioController.onSurahStarted = { _, _ ->
            bumpTaskProgress("listen_2", 1)
            bumpTaskProgress("mushaf_2", 1)
        }

        viewModelScope.launch {
            prefs.collect { p ->
                audioController.autoPlayNextSurah = p.autoPlayNextSurah
            }
        }

        _authUser.value?.let { attachCloudListeners(it.uid) }
        loadNews(NewsSourceTab.ISLAMIC_NEWS, force = false)
    }

    private fun attachCloudListeners(uid: String) {
        cloudListenersJob?.cancel()
        cloudListenersJob = viewModelScope.launch {
            val initRes = firestoreRepo.ensureUserProfile()
            initRes.getOrNull()?.let { doc ->
                _profile.value = doc
                prefsManager.setThemeId(YaqeenThemeId.fromKey(doc.activeTheme))
            }
            launch {
                firestoreRepo.observeProfile(uid)
                    .catch { if (it is CancellationException) throw it }
                    .collect { doc ->
                        _profile.value = doc
                    }
            }
            launch {
                firestoreRepo.observeUnlockedItems(uid)
                    .catch { if (it is CancellationException) throw it }
                    .collect { _unlockedItems.value = it }
            }
            launch {
                firestoreRepo.observeTaskProgress(uid)
                    .catch { if (it is CancellationException) throw it }
                    .collect { _taskProgress.value = it }
            }
            launch {
                firestoreRepo.observeBackups(uid)
                    .catch { if (it is CancellationException) throw it }
                    .collect { _backups.value = it }
            }
            launch {
                firestoreRepo.observeSavedSituations(uid)
                    .catch { if (it is CancellationException) throw it }
                    .collect { docs ->
                        docs.forEach { d ->
                            dao.upsertSavedSituation(SavedSituationEntity(d.situationIndex.toInt(), d.title))
                        }
                    }
            }
        }
    }

    private fun detachCloudListeners() {
        cloudListenersJob?.cancel()
        cloudListenersJob = null
        _profile.value = null
        _unlockedItems.value = emptyList()
        _taskProgress.value = emptyList()
        _backups.value = emptyList()
    }

    override fun onCleared() {
        Firebase.auth.removeAuthStateListener(authListener)
        detachCloudListeners()
        super.onCleared()
    }

    // --- Navigation ---
    fun dismissSplash() {
        _ui.value = _ui.value.copy(isSplashVisible = false)
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            prefsManager.setOnboardingDone(guest = true)
            toast("مرحباً بك في يقين كضيف • سجّل الدخول لحفظ النقاط والمزامنة")
        }
    }

    fun onSignedInSuccess() {
        viewModelScope.launch {
            prefsManager.setOnboardingDone(guest = false)
            toast("أهلاً بك في يقين — تم تفعيل حسابك والمزامنة السحابية")
        }
    }

    fun navigateTo(route: YaqeenRoute, clearStack: Boolean = false) {
        val current = _ui.value.currentRoute
        if (clearStack) {
            navStack.clear()
        } else if (current != route) {
            navStack.addLast(current)
        }
        _ui.value = _ui.value.copy(currentRoute = route, showFullPlayer = false)
        when (route) {
            YaqeenRoute.NEWS -> bumpTaskProgress("news_2", 1)
            YaqeenRoute.NAMES_OF_ALLAH -> bumpTaskProgress("names_2", 1)
            YaqeenRoute.SALAWAT -> bumpTaskProgress("salawat_2", 1)
            YaqeenRoute.MUSHAF -> bumpTaskProgress("mushaf_2", 1)
            else -> Unit
        }
    }

    fun navigateBack(): Boolean {
        if (_ui.value.showFullPlayer) {
            _ui.value = _ui.value.copy(showFullPlayer = false)
            return true
        }
        if (_ui.value.showAdhanOverlay) {
            dismissAdhanOverlay()
            return true
        }
        if (navStack.isNotEmpty()) {
            val prev = navStack.removeLast()
            _ui.value = _ui.value.copy(currentRoute = prev)
            return true
        }
        if (_ui.value.currentRoute != YaqeenRoute.HOME) {
            _ui.value = _ui.value.copy(currentRoute = YaqeenRoute.HOME)
            return true
        }
        return false
    }

    fun openReciterSurahs(reciterId: String) {
        _ui.value = _ui.value.copy(selectedReciterId = reciterId)
        navigateTo(YaqeenRoute.SURAHS)
    }

    fun startQuiz(mode: GameModeId, category: QuizCategory = QuizCategory.ALL, stage: Int = prefs.value.endlessCurrentStage) {
        val lockedId = mode.storeItemId
        if (lockedId != null && !isItemUnlocked(lockedId)) {
            promptLockedStoreItem(lockedId)
            return
        }
        _ui.value = _ui.value.copy(activeQuiz = ActiveQuizConfig(mode, category, stage))
        navigateTo(YaqeenRoute.QUIZ_PLAY)
    }

    // --- Store & Points (Signed-in ONLY!) ---
    val isSignedIn: Boolean get() = _authUser.value != null
    val currentPoints: Long get() = if (isSignedIn) (_profile.value?.points ?: 0L) else 0L

    fun isItemUnlocked(storeItemId: String): Boolean {
        if (!isSignedIn) return false
        return _unlockedItems.value.any { it.storeItemId == storeItemId }
    }

    fun isThemeUnlocked(themeId: YaqeenThemeId): Boolean {
        if (themeId == YaqeenThemeId.EMERALD) return true
        return isItemUnlocked("theme_${themeId.key}")
    }

    fun promptLockedStoreItem(storeItemId: String) {
        val item = GameAndStoreCatalog.storeItems.firstOrNull { it.id == storeItemId } ?: return
        _ui.value = _ui.value.copy(lockedDialogItem = item)
    }

    fun dismissLockedDialog() {
        _ui.value = _ui.value.copy(lockedDialogItem = null)
    }

    fun purchaseItem(item: StoreItem) {
        if (!isSignedIn) {
            toast("سجّل الدخول بحساب جوجل أولاً للشراء من المتجر")
            return
        }
        if (isItemUnlocked(item.id)) {
            toast("هذا العنصر مفتوح بالفعل في حسابك")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.purchaseStoreItem(item)
            if (res.isSuccess) {
                toast("مبارك! تم فتح «${item.title}» بنجاح")
                bumpTaskProgress("ach_first_unlock", 1)
                bumpTaskProgress("ach_5_items", 1)
                if (item.category.id == "themes") {
                    val themeKey = item.id.removePrefix("theme_")
                    selectTheme(YaqeenThemeId.fromKey(themeKey))
                }
            } else {
                toast(res.exceptionOrNull()?.message ?: "رصيدك الحالي لا يكفي لهذا العنصر")
            }
        }
    }

    fun selectTheme(themeId: YaqeenThemeId) {
        if (!isThemeUnlocked(themeId)) {
            promptLockedStoreItem("theme_${themeId.key}")
            return
        }
        viewModelScope.launch {
            prefsManager.setThemeId(themeId)
            if (isSignedIn) firestoreRepo.updateActiveTheme(themeId)
            toast("تم تطبيق ثيم ${themeId.arabicName}")
        }
    }

    fun toggleDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefsManager.setDarkTheme(dark) }
    }

    // --- Tasks & Rewards ---
    fun bumpTaskProgress(taskKey: String, delta: Int) {
        if (!isSignedIn) return
        val today = PrayerTimeCalculator.todayDateKey()
        val taskDef = (GameAndStoreCatalog.dailyTasksForDate(today) + GameAndStoreCatalog.achievementTasks)
            .firstOrNull { it.key == taskKey } ?: return
        val dateKey = if (taskDef.isAchievement) "ach" else today
        val existing = _taskProgress.value.firstOrNull { it.taskKey == taskKey && it.dateKey == dateKey }
        val newProgress = ((existing?.progress?.toInt() ?: 0) + delta).coerceAtMost(taskDef.target)
        viewModelScope.launch {
            firestoreRepo.upsertTaskProgress(
                taskKey = taskKey,
                dateKey = dateKey,
                progress = newProgress,
                target = taskDef.target,
                reward = taskDef.reward,
                claimed = existing?.claimed ?: false
            )
        }
    }

    fun claimTask(taskKey: String) {
        if (!isSignedIn) {
            toast("سجّل الدخول لاستلام مكافآت المهام")
            return
        }
        val today = PrayerTimeCalculator.todayDateKey()
        val def = (GameAndStoreCatalog.dailyTasksForDate(today) + GameAndStoreCatalog.achievementTasks)
            .firstOrNull { it.key == taskKey } ?: return
        val dateKey = if (def.isAchievement) "ach" else today
        val existing = _taskProgress.value.firstOrNull { it.taskKey == taskKey && it.dateKey == dateKey }
        val progress = if (def.key == "daily_login") 1 else (existing?.progress?.toInt() ?: 0)
        if (existing?.claimed == true) {
            toast("تم استلام هذه المكافأة مسبقاً")
            return
        }
        if (progress < def.target) {
            toast("أكمل المطلوب أولاً لاستلام المكافأة")
            return
        }
        viewModelScope.launch {
            val ptRes = firestoreRepo.adjustPoints(def.reward.toLong())
            if (ptRes.isSuccess) {
                firestoreRepo.upsertTaskProgress(taskKey, dateKey, def.target, def.target, def.reward, claimed = true)
                toast("تم إضافة +${def.reward} نقطة لحسابك!")
            } else {
                toast("تعذر استلام المكافأة الآن")
            }
        }
    }

    fun recordQuizRoundComplete(mode: GameModeId, earnedPoints: Int, bestStreak: Int, stageReached: Int? = null) {
        val today = PrayerTimeCalculator.todayDateKey()
        val curPrefs = prefs.value
        val curDaily = if (curPrefs.dailyRoundsDateKey == today) curPrefs.dailyRoundsPlayed + 1 else 1
        viewModelScope.launch {
            prefsManager.recordDailyRound(today, curDaily, maxOf(curPrefs.bestQuizStreak, bestStreak))
            if (stageReached != null) prefsManager.setEndlessStage(stageReached)
            if (isSignedIn) {
                val safeEarned = earnedPoints.coerceIn(0, 220).toLong()
                firestoreRepo.adjustPoints(safeEarned, roundsIncrement = 1L)
                bumpTaskProgress("games_4", 1)
                bumpTaskProgress("ach_12_rounds", 1)
                bumpTaskProgress("ach_30_rounds", 1)
                if (mode == GameModeId.YAQEEN_CHALLENGE) bumpTaskProgress("challenge_1", 1)
                if (mode == GameModeId.ENDLESS_STAGES) bumpTaskProgress("stages_3", 1)
                if (bestStreak >= 4) bumpTaskProgress("streak_4", 4)
                toast("أحسنت! تم إضافة +$safeEarned نقطة")
            }
        }
    }

    fun consumeLifeline(lifelineId: String, cost: Int, onAllowed: () -> Unit) {
        val used = prefs.value.freeLifelinesUsed
        if (!used.contains(lifelineId)) {
            viewModelScope.launch {
                prefsManager.markFreeLifelineUsed(lifelineId, used)
                toast("استخدامك الأول مجاني!")
                onAllowed()
            }
            return
        }
        if (!isSignedIn) {
            toast("سجّل الدخول لاستخدام وسائل المساعدة بالنقاط")
            return
        }
        if (currentPoints < cost) {
            toast("رصيد النقاط غير كافٍ ($cost نقطة)")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.adjustPoints(-cost.toLong())
            if (res.isSuccess) {
                onAllowed()
            } else {
                toast("تعذر خصم النقاط")
            }
        }
    }

    // --- Audio & Downloads ---
    fun playSurah(reciterId: String, surahNumber: Int, resumePosMs: Long = 0L) {
        val reciter = QuranCatalog.reciterById(reciterId)
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val dl = downloads.value.firstOrNull { it.downloadKey == "${reciterId}_$surahNumber" }
        audioController.playSurah(
            reciterId = reciter.id,
            reciterName = reciter.name,
            surahNumber = surah.number,
            surahName = surah.arabicName,
            audioUrl = reciter.buildSurahUrl(surah.number),
            startPositionMs = resumePosMs,
            localFilePath = dl?.localPath
        )
    }

    fun downloadSurah(reciterId: String, surahNumber: Int) {
        val key = "${reciterId}_$surahNumber"
        if (_ui.value.downloadingSurahKey != null) return
        val reciter = QuranCatalog.reciterById(reciterId)
        val surah = QuranCatalog.surahByNumber(surahNumber)
        viewModelScope.launch {
            _ui.value = _ui.value.copy(downloadingSurahKey = key)
            val res = audioController.downloadSurahOffline(reciterId, surahNumber, reciter.buildSurahUrl(surahNumber))
            _ui.value = _ui.value.copy(downloadingSurahKey = null)
            res.onSuccess { (path, sizeBytes) ->
                dao.upsertDownload(
                    DownloadedSurahEntity(
                        downloadKey = key,
                        reciterId = reciter.id,
                        reciterName = reciter.name,
                        surahNumber = surah.number,
                        surahName = surah.arabicName,
                        localPath = path,
                        sizeBytes = sizeBytes
                    )
                )
                toast("تم تحميل سورة ${surah.arabicName} للعمل بدون إنترنت")
            }.onFailure {
                toast("تعذر التحميل حالياً — تأكد من اتصال الإنترنت")
            }
        }
    }

    fun deleteDownload(item: DownloadedSurahEntity) {
        viewModelScope.launch {
            try { File(item.localPath).delete() } catch (_: Exception) {}
            dao.deleteDownload(item.downloadKey)
            toast("تم حذف التنزيل")
        }
    }

    fun setShowFullPlayer(show: Boolean) {
        _ui.value = _ui.value.copy(showFullPlayer = show)
    }

    fun setSleepTimer(minutes: Int) {
        if (minutes > 0 && !isItemUnlocked("feat_sleep_timer")) {
            promptLockedStoreItem("feat_sleep_timer")
            return
        }
        audioController.setSleepTimer(minutes)
        toast(if (minutes > 0) "تم ضبط مؤقت النوم بعد $minutes دقيقة" else "تم إلغاء مؤقت النوم")
    }

    // --- Favorites & Situations ---
    fun toggleFavorite(itemType: String, itemId: String, title: String, subtitle: String = "", audioUrl: String = "") {
        val key = "${itemType}_$itemId"
        val exists = localFavorites.value.any { it.favKey == key }
        viewModelScope.launch {
            if (exists) {
                dao.deleteFavorite(key)
                if (isSignedIn) firestoreRepo.syncFavorite(itemType, itemId, title, subtitle, audioUrl, add = false)
                toast("تمت الإزالة من المفضلة")
            } else {
                dao.upsertFavorite(LocalFavoriteEntity(key, itemType, itemId, title, subtitle, audioUrl))
                if (isSignedIn) {
                    firestoreRepo.syncFavorite(itemType, itemId, title, subtitle, audioUrl, add = true)
                    bumpTaskProgress("ach_first_fav", 1)
                }
                toast("تمت الإضافة إلى المفضلة")
            }
        }
    }

    fun toggleSavedSituation(index: Int, title: String) {
        val exists = savedSituations.value.any { it.situationIndex == index }
        viewModelScope.launch {
            if (exists) {
                dao.deleteSavedSituation(index)
                if (isSignedIn) firestoreRepo.syncSavedSituation(index, title, save = false)
            } else {
                dao.upsertSavedSituation(SavedSituationEntity(index, title))
                if (isSignedIn) firestoreRepo.syncSavedSituation(index, title, save = true)
            }
        }
    }

    // --- Prayers, Adhan & Oath ---
    fun openPrayerOath(prayer: PrayerType) {
        _ui.value = _ui.value.copy(prayerOathTarget = prayer)
    }

    fun closePrayerOath() {
        _ui.value = _ui.value.copy(prayerOathTarget = null)
    }

    fun confirmPrayerWithOath(prayer: PrayerType, filePath: String, durationSec: Int) {
        val today = PrayerTimeCalculator.todayDateKey()
        viewModelScope.launch {
            dao.upsertPrayerRecord(
                PrayerRecordEntity(
                    recordKey = "${today}_${prayer.key}",
                    dateKey = today,
                    prayerKey = prayer.key,
                    oathRecorded = true,
                    oathFilePath = filePath,
                    oathDurationSec = durationSec
                )
            )
            dao.insertNotification(
                LocalNotificationEntity(
                    title = "تقبل الله صلاتك",
                    body = "تم تسجيل صلاة ${prayer.arabicName} بتأكيد صوتي صادق.",
                    kind = "prayer"
                )
            )
            if (isSignedIn) {
                firestoreRepo.logPrayer(today, prayer.key, true, durationSec)
            }
            _ui.value = _ui.value.copy(prayerOathTarget = null)
            toast("تقبل الله طاعتك — تم توثيق صلاة ${prayer.arabicName}")
        }
    }

    fun triggerAdhanPreview(prayer: PrayerType, muezzinId: String = prefs.value.selectedMuezzinId) {
        val m = MuezzinCatalog.byId(muezzinId)
        audioController.playStream("أذان ${prayer.arabicName}", m.name, m.audioUrl, isLiveRadio = false, isAdhan = true)
        _ui.value = _ui.value.copy(showAdhanOverlay = true, adhanOverlayPrayer = prayer, adhanOverlayMuezzinId = muezzinId)
    }

    fun dismissAdhanOverlay() {
        _ui.value = _ui.value.copy(showAdhanOverlay = false)
        if (nowPlaying.value.isAdhan) audioController.stop()
    }

    fun testPrePrayerTts(prayer: PrayerType) {
        PrayerAlarmScheduler.triggerPrePrayerAlertNow(app, prayer)
        viewModelScope.launch {
            dao.insertNotification(
                LocalNotificationEntity(title = "تنبيه قبل الصلاة بـ 5 دقائق", body = prayer.ttsPhrase, kind = "tts")
            )
        }
        toast("جارٍ نطق التنبيه: ${prayer.ttsPhrase}")
    }

    fun scheduleAllPrayerAlarms() {
        PrayerAlarmScheduler.scheduleDailyPrayers(app, computedPrayers.value)
        toast("تم تفعيل جدولة تنبيهات الصلوات والأذان")
    }

    fun updatePrayerSetting(setting: PrayerSetting) {
        viewModelScope.launch {
            prefsManager.savePrayerSetting(setting, prefs.value.prayerSettings)
            PrayerAlarmScheduler.scheduleDailyPrayers(app, computedPrayers.value)
        }
    }

    fun selectCity(cityId: String) {
        val c = DonationsAndCitiesCatalog.cityById(cityId)
        viewModelScope.launch {
            prefsManager.setLocation(c.id, c.name, c.latitude, c.longitude, c.timeZoneOffsetHours, useGps = false)
            prefsManager.setCalculationMethod(c.defaultMethod)
            toast("تم ضبط الموقع إلى ${c.name}")
        }
    }

    fun setGpsCoordinates(lat: Double, lng: Double, tzHours: Double) {
        viewModelScope.launch {
            prefsManager.setLocation("gps", "موقعي الحالي", lat, lng, tzHours, useGps = true)
            toast("تم تحديث موقعك الجغرافي تلقائياً")
        }
    }

    fun updateAlarm(config: IslamicAlarmConfig) {
        viewModelScope.launch {
            prefsManager.saveAlarm(config, prefs.value.alarms)
        }
    }

    // --- Tasbeeh & Daily Habits ---
    fun incrementTasbeeh() {
        val today = PrayerTimeCalculator.todayDateKey()
        val p = prefs.value
        val target = AzkarCatalog.tasbeehOptions.getOrNull(p.tasbeehZikrIndex)?.second ?: 33
        val newCount = (p.tasbeehCount + 1).let { if (it > target) 1 else it }
        val newTotal = if (p.tasbeehDateKey == today) p.tasbeehTotalToday + 1 else 1
        viewModelScope.launch {
            prefsManager.saveTasbeeh(newCount, newTotal, p.tasbeehZikrIndex, today)
            if (isSignedIn) {
                bumpTaskProgress("tasbeeh_50", 1)
                bumpTaskProgress("tasbeeh_99", 1)
            }
        }
    }

    fun resetTasbeeh() {
        val today = PrayerTimeCalculator.todayDateKey()
        val p = prefs.value
        viewModelScope.launch {
            prefsManager.saveTasbeeh(0, if (p.tasbeehDateKey == today) p.tasbeehTotalToday else 0, p.tasbeehZikrIndex, today)
        }
    }

    fun changeTasbeehZikr(index: Int) {
        val today = PrayerTimeCalculator.todayDateKey()
        val p = prefs.value
        viewModelScope.launch {
            prefsManager.saveTasbeeh(0, if (p.tasbeehDateKey == today) p.tasbeehTotalToday else 0, index, today)
        }
    }

    fun toggleDailyHabit(habitId: String, done: Boolean) {
        val today = PrayerTimeCalculator.todayDateKey()
        viewModelScope.launch {
            dao.upsertDailyHabit(DailyHabitEntity("${today}_$habitId", today, habitId, done))
        }
    }

    // --- News ---
    fun loadNews(tab: NewsSourceTab, force: Boolean) {
        _ui.value = _ui.value.copy(newsTab = tab, newsLoading = true)
        viewModelScope.launch {
            val articles = newsRepo.fetchNews(tab, force)
            _ui.value = _ui.value.copy(newsLoading = false, newsArticles = articles)
        }
    }

    // --- Profile & Safe Sync ---
    fun saveProfile(name: String, bio: String, location: String, badgeTitle: String, photoUrl: String, bannerUrl: String, iconId: String?) {
        if (!isSignedIn) {
            toast("سجّل الدخول لتعديل الملف الشخصي")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.updateProfileDetails(name, bio, location, badgeTitle, photoUrl, bannerUrl, iconId)
            if (res.isSuccess) toast("تم تحديث ملفك الشخصي بنجاح")
            else toast("تعذر حفظ التغييرات")
        }
    }

    fun exportSafeBackup() {
        if (!isSignedIn) {
            toast("سجّل الدخول لتصدير نسخة احتياطية سحابية")
            return
        }
        val prof = _profile.value ?: return
        viewModelScope.launch {
            val favIds = localFavorites.value.map { it.itemId }
            val sitIds = savedSituations.value.map { "sit_${it.situationIndex}" }
            val res = firestoreRepo.exportSafeBackup(prof, favIds, sitIds)
            if (res.isSuccess) {
                _ui.value = _ui.value.copy(syncStatusMessage = "تم حفظ نسخة احتياطية آمنة (بدون النقاط والمشتريات)")
                toast("تم تصدير النسخة الاحتياطية بنجاح")
            } else {
                toast("تعذر تصدير النسخة الاحتياطية")
            }
        }
    }

    fun restoreSafeBackup(backup: SafeBackupDoc) {
        if (!isSignedIn) return
        viewModelScope.launch {
            val res = firestoreRepo.restoreSafeBackup(backup)
            if (res.isSuccess) {
                prefsManager.saveLastListen(backup.lastListenReciterId, backup.lastListenSurahId.toInt(), backup.lastListenPositionMs)
                _ui.value = _ui.value.copy(syncStatusMessage = "تم استرجاع بيانات الملف الشخصي وآخر موضع استماع فقط (النقاط والمشتريات محمية)")
                toast("تم الاسترجاع الآمن بنجاح")
            } else {
                toast("تعذر الاسترجاع حالياً")
            }
        }
    }

    // --- Daily Wisdom Export (Actual Background Image!) ---
    fun exportCurrentWisdomImage(context: Context, wisdom: DailyWisdom, backgroundResId: Int) {
        if (!isItemUnlocked("feat_wisdom_export")) {
            promptLockedStoreItem("feat_wisdom_export")
            return
        }
        viewModelScope.launch {
            val bitmap = WisdomImageExporter.exportWisdomBitmap(
                context = context,
                wisdom = wisdom,
                backgroundResId = backgroundResId,
                hasGoldenFrame = isItemUnlocked("feat_golden_frame")
            )
            val saved = WisdomImageExporter.saveToGallery(context, bitmap)
            WisdomImageExporter.shareBitmap(context, bitmap)
            toast(if (saved) "تم حفظ بشارة اليوم بدقة 1080×1080 بنجاح" else "تم تجهيز الصورة للمشاركة")
        }
    }

    fun openExternalUrl(context: Context, url: String) {
        try {
            if (url.startsWith("https://") || url.startsWith("http://")) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        } catch (_: Exception) {
            toast("تعذر فتح الرابط")
        }
    }

    fun dialPhone(context: Context, number: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        } catch (_: Exception) {
            toast("تعذر فتح تطبيق الاتصال")
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch { dao.markAllNotificationsRead() }
    }

    fun clearNotifications() {
        viewModelScope.launch { dao.clearNotifications() }
    }

    fun toast(msg: String) {
        Toast.makeText(app, msg, Toast.LENGTH_SHORT).show()
        _ui.value = _ui.value.copy(toastMessage = msg)
    }

    fun nextWisdomCard() {
        val total = AzkarCatalog.dailyWisdoms.size
        _ui.value = _ui.value.copy(currentWisdomIdx = (_ui.value.currentWisdomIdx + 1) % total)
    }

    fun logNotification(title: String, body: String, kind: String = "reminder") {
        viewModelScope.launch { dao.insertNotification(LocalNotificationEntity(title = title, body = body, kind = kind)) }
    }
}
