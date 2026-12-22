package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.catalog.QuranCatalog
import com.example.model.GameModeId
import com.example.model.YaqeenRoute
import com.example.ui.components.AdhanOverlayModal
import com.example.ui.components.FullAudioPlayerSheet
import com.example.ui.components.LockedFeatureDialog
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.PrayerOathModal
import com.example.ui.components.YaqeenAppHeader
import com.example.ui.components.YaqeenBottomNav
import com.example.ui.components.YaqeenSideDrawer
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdhanScreen
import com.example.ui.screens.AqeedahScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DailyPlanScreen
import com.example.ui.screens.DonationsScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.FastingScreen
import com.example.ui.screens.FatwasScreen
import com.example.ui.screens.GameHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MushafRecitersScreen
import com.example.ui.screens.NamesOfAllahScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.RadiosScreen
import com.example.ui.screens.SalawatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShaarawyScreen
import com.example.ui.screens.ShahadaScreen
import com.example.ui.screens.SituationsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.SurahsScreen
import com.example.ui.screens.SyncScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.screens.YaqeenAuthGateScreen
import com.example.ui.screens.YaqeenSplashScreen
import com.example.ui.screens.ZakatScreen
import com.example.ui.theme.YaqeenTheme
import com.example.util.attemptAutoSignIn
import com.example.viewmodel.ActiveQuizConfig
import com.example.viewmodel.YaqeenViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: YaqeenViewModel = viewModel()
            YaqeenRootApp(vm = vm)
        }
    }
}

@Composable
private fun YaqeenRootApp(vm: YaqeenViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by vm.prefs.collectAsState()
    val authUser by vm.authUser.collectAsState()
    val ui by vm.ui.collectAsState()
    val profile by vm.profile.collectAsState()
    val unlockedItems by vm.unlockedItems.collectAsState()
    val taskProgress by vm.taskProgress.collectAsState()
    val backups by vm.backups.collectAsState()
    val downloads by vm.downloads.collectAsState()
    val favorites by vm.localFavorites.collectAsState()
    val notifications by vm.notifications.collectAsState()
    val savedSituations by vm.savedSituations.collectAsState()
    val todayPrayerRecords by vm.todayPrayerRecords.collectAsState()
    val todayHabits by vm.todayHabits.collectAsState()
    val nowPlaying by vm.nowPlaying.collectAsState()
    val computedPrayers by vm.computedPrayers.collectAsState()

    val isSignedIn = authUser != null
    val unlockedIds = remember(unlockedItems, isSignedIn) {
        if (isSignedIn) unlockedItems.map { it.storeItemId }.toSet() else emptySet()
    }
    val savedSituationIndices = remember(savedSituations) {
        savedSituations.map { it.situationIndex }.toSet()
    }
    val unreadNotifCount = remember(notifications) {
        notifications.count { !it.readFlag }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    // Non-blocking auto sign-in & Android 13+ notification permission request
    val credentialManager = remember(context) { CredentialManager.create(context) }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { vm.onSignedInSuccess() },
            onUnauthenticated = {},
            scope = scope
        )
    }

    YaqeenTheme(themeId = prefs.themeId, darkTheme = prefs.darkTheme) {
        if (ui.isSplashVisible) {
            YaqeenSplashScreen(onFinished = { vm.dismissSplash() })
            return@YaqeenTheme
        }

        if (!prefs.onboardingCompleted && !isSignedIn) {
            YaqeenAuthGateScreen(
                onSignedIn = { vm.onSignedInSuccess() },
                onContinueGuest = { vm.continueAsGuest() }
            )
            return@YaqeenTheme
        }

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val rootRoutes = remember {
            setOf(
                YaqeenRoute.HOME,
                YaqeenRoute.DAILY_PLAN,
                YaqeenRoute.MUSHAF,
                YaqeenRoute.SETTINGS,
                YaqeenRoute.GAME_HUB
            )
        }
        val showBackButton = ui.currentRoute !in rootRoutes
        // STRICT RULE: Points badge shown ONLY inside Games & Store AND ONLY for signed-in users
        val showPointsBadge = isSignedIn && ui.currentRoute in setOf(
            YaqeenRoute.GAME_HUB,
            YaqeenRoute.QUIZ_PLAY,
            YaqeenRoute.STORE
        )

        BackHandler(
            enabled = drawerState.isOpen || ui.showFullPlayer || ui.showAdhanOverlay || ui.currentRoute != YaqeenRoute.HOME
        ) {
            if (drawerState.isOpen) {
                scope.launch { drawerState.close() }
            } else {
                vm.navigateBack()
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                YaqeenSideDrawer(
                    currentRoute = ui.currentRoute,
                    displayName = profile?.displayName?.ifBlank { "عضو يقين" } ?: "عضو يقين",
                    isSignedIn = isSignedIn,
                    onSelectRoute = { vm.navigateTo(it) },
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    YaqeenAppHeader(
                        title = ui.currentRoute.arabicTitle,
                        showBackButton = showBackButton,
                        showPointsBadge = showPointsBadge,
                        points = if (isSignedIn) (profile?.points ?: 0L) else 0L,
                        unreadNotificationsCount = unreadNotifCount,
                        onMenuOrBack = {
                            if (showBackButton) vm.navigateBack()
                            else scope.launch { drawerState.open() }
                        },
                        onNotificationsClick = { vm.navigateTo(YaqeenRoute.NOTIFICATIONS) },
                        onPointsClick = { vm.navigateTo(YaqeenRoute.STORE) }
                    )
                },
                bottomBar = {
                    Column {
                        MiniAudioPlayerBar(
                            nowPlaying = nowPlaying,
                            skipSeconds = prefs.skipSeconds,
                            onTogglePlay = { vm.audioController.togglePlayPause() },
                            onSkipBack = { vm.audioController.skipBy(-prefs.skipSeconds) },
                            onSkipForward = { vm.audioController.skipBy(prefs.skipSeconds) },
                            onClose = { vm.audioController.stop() },
                            onExpand = { vm.setShowFullPlayer(true) }
                        )
                        YaqeenBottomNav(
                            currentRoute = ui.currentRoute,
                            onNavigate = { route -> vm.navigateTo(route, clearStack = route == YaqeenRoute.HOME) }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                ) {
                    val bottomPad = PaddingValues(bottom = innerPadding.calculateBottomPadding())
                    when (ui.currentRoute) {
                        YaqeenRoute.HOME -> HomeScreen(
                            prayers = computedPrayers,
                            prayerRecords = todayPrayerRecords,
                            prefs = prefs,
                            wisdomIdx = ui.currentWisdomIdx,
                            favorites = favorites,
                            onConfirmPrayer = { vm.openPrayerOath(it) },
                            onNextWisdom = { vm.nextWisdomCard() },
                            onToggleWisdomFavorite = { id, text ->
                                vm.toggleFavorite("wisdom", id, "بشارة اليوم", text)
                            },
                            onExportWisdom = { wisdom, bgRes ->
                                vm.exportCurrentWisdomImage(context, wisdom, bgRes)
                            },
                            onNavigate = { vm.navigateTo(it) },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.DAILY_PLAN -> DailyPlanScreen(
                            habits = todayHabits,
                            prayerRecords = todayPrayerRecords,
                            onToggleHabit = { id, done -> vm.toggleDailyHabit(id, done) },
                            onConfirmPrayer = { vm.openPrayerOath(it) },
                            onNavigate = { vm.navigateTo(it) },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.MUSHAF -> MushafRecitersScreen(
                            prefs = prefs,
                            favorites = favorites,
                            onSelectReciter = { vm.openReciterSurahs(it) },
                            onToggleFavorite = { id, name, riwayah ->
                                vm.toggleFavorite("reciter", id, name, riwayah)
                            },
                            onResumeLast = {
                                vm.playSurah(
                                    prefs.lastListenReciterId,
                                    prefs.lastListenSurahNumber,
                                    prefs.lastListenPositionMs
                                )
                            },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.SURAHS -> SurahsScreen(
                            reciterId = ui.selectedReciterId,
                            downloads = downloads,
                            favorites = favorites,
                            downloadingKey = ui.downloadingSurahKey,
                            onPlaySurah = { num -> vm.playSurah(ui.selectedReciterId, num) },
                            onDownloadSurah = { num -> vm.downloadSurah(ui.selectedReciterId, num) },
                            onToggleFavorite = { num, name ->
                                val reciter = QuranCatalog.reciterById(ui.selectedReciterId)
                                vm.toggleFavorite("surah", "${reciter.id}_$num", "سورة $name", reciter.name, reciter.buildSurahUrl(num))
                            },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.RADIOS -> RadiosScreen(
                            favorites = favorites,
                            onPlayRadio = { st ->
                                vm.audioController.playStream(st.name, st.description, st.streamUrl, isLiveRadio = true)
                            },
                            onToggleFavorite = { st ->
                                vm.toggleFavorite("radio", st.id, st.name, st.region.arabicName, st.streamUrl)
                            },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.DOWNLOADS -> DownloadsScreen(
                            downloads = downloads,
                            onPlay = { dl -> vm.playSurah(dl.reciterId, dl.surahNumber) },
                            onDelete = { vm.deleteDownload(it) },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.ADHAN -> AdhanScreen(
                            prefs = prefs,
                            prayers = computedPrayers,
                            worldMuezzinsUnlocked = unlockedIds.contains("muezzins_world"),
                            adhanThemesUnlocked = unlockedIds.contains("feat_adhan_themes"),
                            onSelectCity = { vm.selectCity(it) },
                            onGpsUpdated = { lat, lng, tz -> vm.setGpsCoordinates(lat, lng, tz) },
                            onSelectMethod = { method -> scope.launch { vm.prefsManager.setCalculationMethod(method) } },
                            onUpdatePrayerSetting = { vm.updatePrayerSetting(it) },
                            onSelectMuezzin = { id -> scope.launch { vm.prefsManager.setMuezzinId(id) } },
                            onSelectAdhanTheme = { theme -> scope.launch { vm.prefsManager.setAdhanVideoTheme(theme) } },
                            onPromptLocked = { vm.promptLockedStoreItem(it) },
                            onTestTts = { vm.testPrePrayerTts(it) },
                            onPreviewAdhan = { prayer, mId -> vm.triggerAdhanPreview(prayer, mId) },
                            onConfirmPrayer = { vm.openPrayerOath(it) },
                            onScheduleAll = { vm.scheduleAllPrayerAlarms() },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.QIBLA -> QiblaScreen(prefs = prefs, bottomPadding = bottomPad)

                        YaqeenRoute.CALENDAR -> CalendarScreen(
                            prefs = prefs,
                            onOffsetChange = { off -> scope.launch { vm.prefsManager.setHijriOffset(off) } },
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.LIBRARY -> LibraryScreen(vm = vm, bottomPadding = bottomPad)
                        YaqeenRoute.TASBEEH -> TasbeehScreen(vm = vm, prefs = prefs, bottomPadding = bottomPad)
                        YaqeenRoute.SALAWAT -> SalawatScreen(vm = vm, prefs = prefs, bottomPadding = bottomPad)
                        YaqeenRoute.FASTING -> FastingScreen(vm = vm, prefs = prefs, bottomPadding = bottomPad)
                        YaqeenRoute.NEWS -> NewsScreen(vm = vm, ui = ui, bottomPadding = bottomPad)
                        YaqeenRoute.DONATIONS -> DonationsScreen(vm = vm, bottomPadding = bottomPad)
                        YaqeenRoute.SITUATIONS -> SituationsScreen(vm = vm, savedIndices = savedSituationIndices, bottomPadding = bottomPad)
                        YaqeenRoute.STORIES -> StoriesScreen(bottomPadding = bottomPad)
                        YaqeenRoute.SHAARAWY -> ShaarawyScreen(vm = vm, bottomPadding = bottomPad)
                        YaqeenRoute.FATWAS -> FatwasScreen(bottomPadding = bottomPad)
                        YaqeenRoute.NAMES_OF_ALLAH -> NamesOfAllahScreen(bottomPadding = bottomPad)
                        YaqeenRoute.SHAHADA -> ShahadaScreen(bottomPadding = bottomPad)
                        YaqeenRoute.AQEEDAH -> AqeedahScreen(bottomPadding = bottomPad)
                        YaqeenRoute.ZAKAT -> ZakatScreen(bottomPadding = bottomPad)

                        YaqeenRoute.GAME_HUB -> GameHubScreen(
                            vm = vm,
                            prefs = prefs,
                            unlockedIds = unlockedIds,
                            isSignedIn = isSignedIn,
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.QUIZ_PLAY -> QuizPlayScreen(
                            vm = vm,
                            config = ui.activeQuiz ?: ActiveQuizConfig(GameModeId.YAQEEN_CHALLENGE),
                            prefs = prefs,
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.STORE -> StoreScreen(
                            vm = vm,
                            profile = profile,
                            unlockedIds = unlockedIds,
                            taskProgress = taskProgress,
                            isSignedIn = isSignedIn,
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.ACCOUNT -> AccountScreen(
                            vm = vm,
                            profile = profile,
                            unlockedIds = unlockedIds,
                            isSignedIn = isSignedIn,
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.SYNC -> SyncScreen(
                            vm = vm,
                            backups = backups,
                            statusMsg = ui.syncStatusMessage,
                            isSignedIn = isSignedIn,
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.NOTIFICATIONS -> NotificationsScreen(
                            vm = vm,
                            prefs = prefs,
                            items = notifications,
                            bottomPadding = bottomPad
                        )

                        YaqeenRoute.SETTINGS -> SettingsScreen(
                            vm = vm,
                            prefs = prefs,
                            profile = profile,
                            isSignedIn = isSignedIn,
                            onSignedOut = { vm.navigateTo(YaqeenRoute.HOME, clearStack = true) },
                            bottomPadding = bottomPad
                        )
                    }
                }
            }
        }

        // Global Modals
        ui.lockedDialogItem?.let { item ->
            LockedFeatureDialog(
                item = item,
                onGoToStore = {
                    vm.dismissLockedDialog()
                    vm.navigateTo(YaqeenRoute.STORE)
                },
                onDismiss = { vm.dismissLockedDialog() }
            )
        }

        ui.prayerOathTarget?.let { prayer ->
            PrayerOathModal(
                prayer = prayer,
                onConfirmed = { path, dur -> vm.confirmPrayerWithOath(prayer, path, dur) },
                onDismiss = { vm.closePrayerOath() }
            )
        }

        if (ui.showAdhanOverlay) {
            AdhanOverlayModal(
                prayer = ui.adhanOverlayPrayer,
                muezzinId = ui.adhanOverlayMuezzinId,
                themeKey = prefs.adhanVideoTheme,
                onDismiss = { vm.dismissAdhanOverlay() }
            )
        }

        if (ui.showFullPlayer) {
            val isFav = favorites.any { it.itemId == "${nowPlaying.reciterId}_${nowPlaying.surahNumber}" || it.audioUrl == nowPlaying.audioUrl }
            FullAudioPlayerSheet(
                nowPlaying = nowPlaying,
                skipSeconds = prefs.skipSeconds,
                isFavorite = isFav,
                sleepTimerUnlocked = unlockedIds.contains("feat_sleep_timer"),
                onTogglePlay = { vm.audioController.togglePlayPause() },
                onSeek = { vm.audioController.seekTo(it) },
                onSkipBack = { vm.audioController.skipBy(-prefs.skipSeconds) },
                onSkipForward = { vm.audioController.skipBy(prefs.skipSeconds) },
                onToggleFavorite = {
                    if (nowPlaying.isLiveRadio) {
                        vm.toggleFavorite("radio", nowPlaying.title, nowPlaying.title, nowPlaying.subtitle, nowPlaying.audioUrl)
                    } else if (nowPlaying.surahNumber in 1..114) {
                        vm.toggleFavorite("surah", "${nowPlaying.reciterId}_${nowPlaying.surahNumber}", nowPlaying.title, nowPlaying.subtitle, nowPlaying.audioUrl)
                    }
                },
                onDownload = {
                    if (nowPlaying.reciterId.isNotBlank() && nowPlaying.surahNumber in 1..114) {
                        vm.downloadSurah(nowPlaying.reciterId, nowPlaying.surahNumber)
                    }
                },
                onSetSleepTimer = { vm.setSleepTimer(it) },
                onDismiss = { vm.setShowFullPlayer(false) }
            )
        }
    }
}
