package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.catalog.MuezzinCatalog
import com.example.model.AudioNowPlaying
import com.example.model.PrayerType
import com.example.model.StoreItem
import com.example.model.YaqeenRoute
import com.example.service.VoiceOathRecorder
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import kotlinx.coroutines.delay

@Composable
fun YaqeenSideDrawer(
    currentRoute: YaqeenRoute,
    displayName: String,
    isSignedIn: Boolean,
    onSelectRoute: (YaqeenRoute) -> Unit,
    onClose: () -> Unit
) {
    val extra = LocalYaqeenColors.current
    val items: List<Triple<YaqeenRoute, String, ImageVector>> = listOf(
        Triple(YaqeenRoute.MUSHAF, "المصحف الشريف", Icons.Rounded.MenuBook),
        Triple(YaqeenRoute.RADIOS, "إذاعات القرآن", Icons.Rounded.Radio),
        Triple(YaqeenRoute.ADHAN, "الأذان والمواقيت", Icons.Rounded.Alarm),
        Triple(YaqeenRoute.QIBLA, "اتجاه القبلة", Icons.Rounded.Explore),
        Triple(YaqeenRoute.LIBRARY, "الأذكار والأدعية والأحاديث", Icons.Rounded.LibraryBooks),
        Triple(YaqeenRoute.TASBEEH, "المسبحة الإلكترونية", Icons.Rounded.TouchApp),
        Triple(YaqeenRoute.SALAWAT, "صلِّ على محمد ﷺ", Icons.Rounded.Favorite),
        Triple(YaqeenRoute.FASTING, "الصيام (مجاني)", Icons.Rounded.NightsStay),
        Triple(YaqeenRoute.NEWS, "الأخبار الإسلامية", Icons.Rounded.Newspaper),
        Triple(YaqeenRoute.NAMES_OF_ALLAH, "أسماء الله الحسنى", Icons.Rounded.AutoAwesome),
        Triple(YaqeenRoute.CALENDAR, "التقويم الهجري", Icons.Rounded.CalendarMonth),
        Triple(YaqeenRoute.SHAHADA, "الشهادتان", Icons.Rounded.Verified),
        Triple(YaqeenRoute.AQEEDAH, "المعتقد والعقيدة", Icons.Rounded.Shield),
        Triple(YaqeenRoute.FATWAS, "الفتاوى الشرعية", Icons.Rounded.Gavel),
        Triple(YaqeenRoute.SHAARAWY, "خواطر الشعراوي", Icons.Rounded.FormatQuote),
        Triple(YaqeenRoute.SITUATIONS, "المواقف التعليمية", Icons.Rounded.School),
        Triple(YaqeenRoute.STORIES, "القصص الدينية", Icons.Rounded.Book),
        Triple(YaqeenRoute.DONATIONS, "التبرعات الموثقة", Icons.Rounded.VolunteerActivism),
        Triple(YaqeenRoute.ZAKAT, "زكاة المحاصيل", Icons.Rounded.Yard),
        Triple(YaqeenRoute.STORE, "المتجر والمهام", Icons.Rounded.Storefront),
        Triple(YaqeenRoute.DOWNLOADS, "التنزيلات", Icons.Rounded.Download),
        Triple(YaqeenRoute.NOTIFICATIONS, "الإشعارات", Icons.Rounded.Notifications),
        Triple(YaqeenRoute.SYNC, "المزامنة والاسترجاع", Icons.Rounded.CloudSync),
        Triple(YaqeenRoute.ACCOUNT, "حسابي", Icons.Rounded.Person),
        Triple(YaqeenRoute.SETTINGS, "الإعدادات", Icons.Rounded.Settings)
    )

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(296.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "يقين",
                        fontFamily = AmiriQuranFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = YaqeenGold
                    )
                    Text(
                        text = if (isSignedIn) displayName else "ضيف يقين",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "الإصدار 1.0.0 • بدون إعلانات",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            items.forEach { (route, label, icon) ->
                val active = currentRoute == route
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable {
                            onClose()
                            onSelectRoute(route)
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (active) MaterialTheme.colorScheme.primary else extra.subText,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun LockedFeatureDialog(
    item: StoreItem,
    onGoToStore: () -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalYaqeenColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = "مقفول", tint = extra.goldAccent, modifier = Modifier.size(28.dp))
            }
        },
        title = { Text("ميزة مقفولة: ${item.title}", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.description, style = MaterialTheme.typography.bodyMedium)
                Text("مكان التفعيل: ${item.previewLocation}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, extra.goldAccent)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("السعر في المتجر:", style = MaterialTheme.typography.titleSmall)
                        Text("${item.price} نقطة", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onGoToStore,
                modifier = Modifier.testTag("locked_dialog_store_btn")
            ) {
                Text("الانتقال للمتجر")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

/**
 * Prayer confirmation voice oath modal using real MediaRecorder.
 */
@Composable
fun PrayerOathModal(
    prayer: PrayerType,
    onConfirmed: (filePath: String, durationSec: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val recorder = remember { VoiceOathRecorder(context) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isRecording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var recordedResult by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (!granted) errorMsg = "نحتاج إذن الميكروفون لتسجيل تأكيد الصلاة الصوتي"
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            seconds = 0
            while (isRecording) {
                delay(1000L)
                seconds++
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { recorder.releaseRecorder() }
    }

    Dialog(onDismissRequest = onDismiss) {
        YaqeenCard(modifier = Modifier.padding(4.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                Text(
                    text = "تأكيد صلاة ${prayer.arabicName} بصدق",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "سجّل مقطعاً صوتياً قصيراً تقسم فيه بصدق أمام الله أنك أديت صلاة ${prayer.arabicName} في وقتها.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalYaqeenColors.current.subText,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "«أُقسم بالله العظيم أنني صليت صلاة ${prayer.arabicName} بصدق»",
                        fontFamily = AmiriQuranFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = Color(0xFFD64545), style = MaterialTheme.typography.bodySmall)
                }

                if (isRecording) {
                    Text("جارٍ التسجيل... $seconds ثانية", color = Color(0xFFD64545), fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            isRecording = false
                            recordedResult = recorder.stopRecording()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD64545)),
                        modifier = Modifier.testTag("oath_stop_button")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إيقاف التسجيل")
                    }
                } else {
                    Button(
                        onClick = {
                            if (!hasPermission) {
                                launcher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                val res = recorder.startRecording(prayer.key)
                                if (res.isSuccess) {
                                    errorMsg = null
                                    recordedResult = null
                                    isRecording = true
                                } else {
                                    errorMsg = "تعذر تشغيل الميكروفون، تأكد من الإذن"
                                }
                            }
                        },
                        modifier = Modifier.testTag("oath_record_button")
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (recordedResult == null) "ابدأ تسجيل القسم الصوتي" else "إعادة التسجيل")
                    }
                }

                recordedResult?.let { (path, dur) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                        Text("تم تسجيل الصوت ($dur ثوانٍ)", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onConfirmed(path, dur) },
                        modifier = Modifier.fillMaxWidth().testTag("oath_confirm_button")
                    ) {
                        Text("تأكيد وحفظ الصلاة")
                    }
                }

                TextButton(onClick = onDismiss) { Text("إلغاء") }
            }
        }
    }
}

/**
 * Full-screen Adhan overlay with animated mosque theme backgrounds and synced lyrics.
 */
@Composable
fun AdhanOverlayModal(
    prayer: PrayerType,
    muezzinId: String,
    themeKey: String,
    onDismiss: () -> Unit
) {
    val muezzin = MuezzinCatalog.byId(muezzinId)
    var lyricIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            lyricIdx = (lyricIdx + 1) % MuezzinCatalog.adhanLyrics.size
        }
    }
    val gradient = when (themeKey) {
        "aqsa" -> listOf(Color(0xFF0A2E36), Color(0xFF115E59), Color(0xFF061A1E))
        "nabawi" -> listOf(Color(0xFF082E1C), Color(0xFF15803D), Color(0xFF03140B))
        "fajr" -> listOf(Color(0xFF1D2246), Color(0xFF534078), Color(0xFF8C5D49))
        "night" -> listOf(Color(0xFF050814), Color(0xFF172554), Color(0xFF02040A))
        else -> listOf(Color(0xFF041C14), Color(0xFF0A4D3C), Color(0xFF020E0A)) // Kaaba free default
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradient))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(64.dp))
                Text("حان الآن وقت صلاة ${prayer.arabicName}", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text("بصوت: ${muezzin.name}", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, YaqeenGold.copy(alpha = 0.6f))
                ) {
                    AnimatedContent(
                        targetState = MuezzinCatalog.adhanLyrics[lyricIdx],
                        label = "adhan_lyric"
                    ) { line ->
                        Text(
                            text = line,
                            fontFamily = AmiriQuranFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = YaqeenGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(18.dp)
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = YaqeenGold, contentColor = Color(0xFF1A1403))
                ) {
                    Text("إغلاق الأذان", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Full expanded audio player sheet with seek bar, skip, download, favorite, and sleep timer.
 */
@Composable
fun FullAudioPlayerSheet(
    nowPlaying: AudioNowPlaying,
    skipSeconds: Int,
    isFavorite: Boolean,
    sleepTimerUnlocked: Boolean,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onSkipBack: () -> Unit,
    onSkipForward: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownload: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalYaqeenColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(extra.heroStart, extra.heroEnd, MaterialTheme.colorScheme.background)))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp)
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopStart)) {
                Icon(Icons.Rounded.Close, contentDescription = "تصغير المشغل", tint = Color.White)
            }
            Column(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .border(2.dp, YaqeenGold, RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (nowPlaying.isLiveRadio) Icons.Rounded.Radio else Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = YaqeenGold,
                        modifier = Modifier.size(72.dp)
                    )
                }
                Text(nowPlaying.title, fontFamily = AmiriQuranFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                Text(nowPlaying.subtitle, style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.85f))

                if (!nowPlaying.isLiveRadio && nowPlaying.durationMs > 0L) {
                    Slider(
                        value = nowPlaying.positionMs.toFloat().coerceIn(0f, nowPlaying.durationMs.toFloat()),
                        onValueChange = { onSeek(it.toLong()) },
                        valueRange = 0f..nowPlaying.durationMs.toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatMs(nowPlaying.positionMs), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                        Text(formatMs(nowPlaying.durationMs), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                    }
                } else if (nowPlaying.isLiveRadio) {
                    Surface(color = Color(0xFFD64545), shape = RoundedCornerShape(12.dp)) {
                        Text("بث مباشر", color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!nowPlaying.isLiveRadio) {
                        IconButton(onClick = onSkipBack) {
                            Icon(Icons.Rounded.FastRewind, contentDescription = "رجوع", tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                    }
                    Surface(
                        color = YaqeenGold,
                        shape = CircleShape,
                        modifier = Modifier.size(68.dp).clickable(onClick = onTogglePlay)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل/إيقاف",
                                tint = Color(0xFF1A1403),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    if (!nowPlaying.isLiveRadio) {
                        IconButton(onClick = onSkipForward) {
                            Icon(Icons.Rounded.FastForward, contentDescription = "تقديم", tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onToggleFavorite,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = if (isFavorite) YaqeenGold else Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isFavorite) "بالمفضلة" else "مفضلة", color = Color.White)
                    }
                    if (!nowPlaying.isLiveRadio && nowPlaying.surahNumber in 1..114) {
                        OutlinedButton(
                            onClick = onDownload,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("تنزيل", color = Color.White)
                        }
                    }
                }

                // Sleep Timer selector
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (sleepTimerUnlocked) "مؤقت النوم التلقائي" else "مؤقت النوم التلقائي (من المتجر)",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "إيقاف", 15 to "15 د", 30 to "30 د", 60 to "60 د").forEach { (mins, label) ->
                            val selected = nowPlaying.sleepTimerMinutes == mins && mins > 0
                            Surface(
                                color = if (selected) YaqeenGold else Color.Black.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) YaqeenGold else Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier.clickable { onSetSleepTimer(mins) }
                            ) {
                                Text(
                                    label,
                                    color = if (selected) Color(0xFF1A1403) else Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}
