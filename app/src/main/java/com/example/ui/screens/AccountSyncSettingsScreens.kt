package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.catalog.GameAndStoreCatalog
import com.example.data.local.LocalNotificationEntity
import com.example.data.local.YaqeenPreferences
import com.example.model.IslamicAlarmConfig
import com.example.model.IslamicAlarmType
import com.example.model.SafeBackupDoc
import com.example.model.StoreCategory
import com.example.model.UserProfileDoc
import com.example.model.YaqeenRoute
import com.example.ui.components.YaqeenCard
import com.example.ui.components.YaqeenSwitch
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import com.example.ui.theme.YaqeenThemeId
import com.example.util.onGoogleSignInClicked
import com.example.util.signOutYaqeen
import com.example.viewmodel.YaqeenViewModel
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    vm: YaqeenViewModel,
    profile: UserProfileDoc?,
    unlockedIds: Set<String>,
    isSignedIn: Boolean,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val extra = LocalYaqeenColors.current

    if (!isSignedIn) {
        Box(
            modifier = Modifier.fillMaxSize().padding(20.dp).padding(bottom = bottomPadding.calculateBottomPadding()),
            contentAlignment = Alignment.Center
        ) {
            YaqeenCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                    Text("أنت تتصفح كضيف", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "سجّل الدخول بحساب جوجل لتخصيص ملفك الشخصي، وحفظ النقاط والمهام، ومزامنة بياناتك عبر السحابة.",
                        textAlign = TextAlign.Center,
                        color = extra.subText
                    )
                    Button(
                        onClick = {
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { vm.onSignedInSuccess() },
                                onAuthError = { vm.toast(it) },
                                scope = scope
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("account_google_signin_btn")
                    ) {
                        Text("تسجيل الدخول بحساب جوجل")
                    }
                }
            }
        }
        return
    }

    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio ?: "") }
    var location by remember(profile?.location) { mutableStateOf(profile?.location ?: "") }
    var badgeTitle by remember(profile?.badgeTitle) { mutableStateOf(profile?.badgeTitle ?: "") }
    var photoUrl by remember(profile?.photoUrl) { mutableStateOf(profile?.photoUrl ?: "") }
    var bannerUrl by remember(profile?.bannerUrl) { mutableStateOf(profile?.bannerUrl ?: "") }
    var activeIconId by remember(profile?.activeIconId) { mutableStateOf(profile?.activeIconId) }

    val ownedIcons = remember(unlockedIds) {
        GameAndStoreCatalog.storeItems.filter { it.category == StoreCategory.ICONS && unlockedIds.contains(it.id) }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
                    .then(
                        if (unlockedIds.contains("feat_golden_frame")) Modifier.border(2.5.dp, YaqeenGold, RoundedCornerShape(22.dp))
                        else Modifier
                    )
            ) {
                if (bannerUrl.startsWith("https://")) {
                    AsyncImage(model = bannerUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
                }
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).border(2.dp, YaqeenGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUrl.startsWith("https://")) {
                            AsyncImage(model = photoUrl, contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                    }
                    Column {
                        Text(name.ifBlank { "عضو يقين" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        if (badgeTitle.isNotBlank()) {
                            Text(badgeTitle, style = MaterialTheme.typography.labelMedium, color = YaqeenGold)
                        }
                    }
                }
            }
        }

        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم الظاهر") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("نبذة قصيرة") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("المدينة / الدولة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = badgeTitle, onValueChange = { badgeTitle = it }, label = { Text("اللقب") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = photoUrl, onValueChange = { photoUrl = it }, label = { Text("رابط الصورة الشخصية (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bannerUrl, onValueChange = { bannerUrl = it }, label = { Text("رابط صورة الغلاف (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    if (ownedIcons.isNotEmpty()) {
                        Text("شاراتك وأيقوناتك المفتوحة:", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ownedIcons) { iconItem ->
                                FilterChip(
                                    selected = activeIconId == iconItem.id,
                                    onClick = { activeIconId = iconItem.id },
                                    label = { Text(iconItem.title) }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { vm.saveProfile(name, bio, location, badgeTitle, photoUrl, bannerUrl, activeIconId) },
                        modifier = Modifier.fillMaxWidth().testTag("account_save_button")
                    ) {
                        Text("حفظ التعديلات")
                    }
                }
            }
        }
    }
}

@Composable
fun SyncScreen(
    vm: YaqeenViewModel,
    backups: List<SafeBackupDoc>,
    statusMsg: String?,
    isSignedIn: Boolean,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                        Column {
                            Text("المزامنة والاسترجاع الآمن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(if (isSignedIn) "متصل بالسحابة" else "يتطلب تسجيل الدخول", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                    }
                    Text(
                        "حفاظاً على النزاهة، تستثني النسخ الاحتياطية النقاط والمشتريات والمهام المستلمة بالكامل، وتقتصر على الملف الشخصي والمفضلة وآخر موضع استماع.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.subText
                    )
                    if (!statusMsg.isNullOrBlank()) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                            Text(statusMsg, color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                    Button(
                        onClick = { vm.exportSafeBackup() },
                        enabled = isSignedIn,
                        modifier = Modifier.fillMaxWidth().testTag("sync_export_button")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("إنشاء نسخة احتياطية آمنة الآن")
                    }
                }
            }
        }

        item {
            Text("النسخ المحفوظة (${backups.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (backups.isEmpty()) {
            item {
                YaqeenCard {
                    Text(
                        "لا توجد نسخ احتياطية محفوظة بعد.",
                        modifier = Modifier.padding(18.dp),
                        color = extra.subText
                    )
                }
            }
        } else {
            items(backups, key = { it.id }) { b ->
                YaqeenCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.displayName.ifBlank { "نسخة احتياطية" }, fontWeight = FontWeight.Bold)
                            Text("المفضلة: ${b.favoriteIds.size} • المواقف: ${b.savedSituationIds.size} • سورة ${b.lastListenSurahId}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                        OutlinedButton(onClick = { vm.restoreSafeBackup(b) }) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("استرجاع")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    vm: YaqeenViewModel,
    prefs: YaqeenPreferences,
    items: List<LocalNotificationEntity>,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val scope = rememberCoroutineScope()
    val intervals = listOf(15, 30, 60, 120)

    LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تذكير الأدعية الدوري", fontWeight = FontWeight.Bold)
                            Text("كل ${prefs.duaPeriodicMinutes} دقيقة", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                        YaqeenSwitch(
                            checked = prefs.duaPeriodicEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { vm.prefsManager.saveDuaPeriodic(prefs.duaPeriodicMinutes, enabled) }
                            },
                            testTag = "dua_periodic_switch"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        intervals.forEach { m ->
                            FilterChip(
                                selected = prefs.duaPeriodicMinutes == m,
                                onClick = { scope.launch { vm.prefsManager.saveDuaPeriodic(m, prefs.duaPeriodicEnabled) } },
                                label = { Text("$m د") }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("سجل الإشعارات (${items.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = { vm.markNotificationsRead() }) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = "تعليم كمقروء")
                    }
                    IconButton(onClick = { vm.clearNotifications() }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "مسح السجل", tint = Color(0xFFD64545))
                    }
                }
            }
        }

        if (items.isEmpty()) {
            item {
                YaqeenCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Notifications, contentDescription = null, tint = extra.subText, modifier = Modifier.size(38.dp))
                        Text("لا توجد إشعارات حالياً", color = extra.subText)
                    }
                }
            }
        } else {
            items(items, key = { it.id }) { n ->
                YaqeenCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(n.title, fontWeight = FontWeight.Bold, color = if (n.readFlag) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary)
                        Text(n.body, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    vm: YaqeenViewModel,
    prefs: YaqeenPreferences,
    profile: UserProfileDoc?,
    isSignedIn: Boolean,
    onSignedOut: () -> Unit,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val extra = LocalYaqeenColors.current

    var editingAlarm by remember { mutableStateOf<IslamicAlarmConfig?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Clickable Profile Card + Sign-Out button right beneath it
        item {
            YaqeenCard(onClick = { vm.navigateTo(YaqeenRoute.ACCOUNT) }, modifier = Modifier.testTag("settings_profile_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isSignedIn) (profile?.displayName?.ifBlank { "عضو يقين" } ?: "عضو يقين") else "ضيف يقين",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (isSignedIn) "اضغط لتعديل ملفك الشخصي والمزامنة" else "اضغط لتسجيل الدخول بحساب جوجل",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.subText
                        )
                    }
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = if (isSignedIn) Color(0xFF10B981) else extra.subText)
                }
            }
            if (isSignedIn) {
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        signOutYaqeen(credentialManager, scope) {
                            vm.toast("تم تسجيل الخروج بنجاح")
                            onSignedOut()
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD64545)),
                    border = BorderStroke(1.dp, Color(0xFFD64545).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().testTag("settings_signout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تسجيل الخروج")
                }
            } else {
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { vm.onSignedInSuccess() },
                            onAuthError = { vm.toast(it) },
                            scope = scope
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("settings_google_signin_btn")
                ) {
                    Text("تسجيل الدخول بحساب جوجل")
                }
            }
        }

        // Appearance & 6 Themes
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("الوضع الليلي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        YaqeenSwitch(checked = prefs.darkTheme, onCheckedChange = { vm.toggleDarkTheme(it) }, testTag = "settings_dark_mode_switch")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = extra.goldAccent)
                        Text("الثيمات (6 أنماط نهارية وليلية)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(YaqeenThemeId.entries) { tid ->
                            val unlocked = vm.isThemeUnlocked(tid)
                            val active = prefs.themeId == tid
                            Surface(
                                color = if (active) tid.previewColor else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(if (active) 2.dp else 1.dp, if (active) YaqeenGold else tid.previewColor),
                                modifier = Modifier.clickable { vm.selectTheme(tid) }.testTag("theme_chip_${tid.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!unlocked) Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.subText, modifier = Modifier.size(14.dp))
                                    Text(
                                        tid.arabicName,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Audio & General preferences
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("التلاوة والتنبيهات العامة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SettingSwitchRow("تشغيل السورة التالية تلقائياً", prefs.autoPlayNextSurah, "settings_autoplay_switch") {
                        scope.launch { vm.prefsManager.setAutoPlayNext(it) }
                    }
                    SettingSwitchRow("حفظ آخر موضع استماع", prefs.saveLastPosition, "settings_savepos_switch") {
                        scope.launch { vm.prefsManager.setSaveLastPosition(it) }
                    }
                    SettingSwitchRow("تفعيل الإشعارات", prefs.notificationsEnabled, "settings_notif_switch") {
                        scope.launch { vm.prefsManager.setNotificationsEnabled(it) }
                    }
                    Text("مدة التقديم والتأخير (ثانية):", style = MaterialTheme.typography.labelLarge, color = extra.subText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 30).forEach { sec ->
                            FilterChip(
                                selected = prefs.skipSeconds == sec,
                                onClick = { scope.launch { vm.prefsManager.setSkipSeconds(sec) } },
                                label = { Text("$sec ث") }
                            )
                        }
                    }
                    Text("اللغة: العربية (RTL بالكامل)", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                }
            }
        }

        // All 8 Islamic Alarms
        item {
            Text("المنبهات الإسلامية (8 منبهات)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        items(IslamicAlarmType.entries) { alarmType ->
            val cfg = prefs.alarms[alarmType] ?: IslamicAlarmConfig(alarmType)
            YaqeenCard {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { editingAlarm = cfg }.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = if (cfg.enabled) Color(0xFF10B981) else extra.subText)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(alarmType.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        val detail = if (alarmType == IslamicAlarmType.SALAWAT_PERIODIC) {
                            "كل ${cfg.intervalMinutes} دقيقة • ${cfg.toneName}"
                        } else {
                            "${"%02d:%02d".format(cfg.hour, cfg.minute)} • ${cfg.toneName}"
                        }
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                    YaqeenSwitch(
                        checked = cfg.enabled,
                        onCheckedChange = { vm.updateAlarm(cfg.copy(enabled = it)) },
                        testTag = "alarm_switch_${alarmType.id}"
                    )
                }
            }
        }

        // Quick Links & Info
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickSettingLink("المزامنة والاسترجاع الآمن", Icons.Rounded.CloudSync) { vm.navigateTo(YaqeenRoute.SYNC) }
                    QuickSettingLink("التنزيلات بدون إنترنت", Icons.Rounded.Download) { vm.navigateTo(YaqeenRoute.DOWNLOADS) }
                    QuickSettingLink("إعدادات الأذان والمؤذنين", Icons.Rounded.Alarm) { vm.navigateTo(YaqeenRoute.ADHAN) }
                    QuickSettingLink("مشاركة تطبيق يقين", Icons.Rounded.Share) {
                        shareText(context, "تطبيق «يقين» الإسلامي الشامل — القرآن الكريم، الأذان، القبلة، الأذكار، الصيام المجاني والألعاب الهادفة (الإصدار 1.0.0).")
                    }
                    QuickSettingLink("سياسة الخصوصية", Icons.Rounded.PrivacyTip) { showPrivacyDialog = true }
                    QuickSettingLink("عن تطبيق يقين (1.0.0)", Icons.Rounded.Info) { showAboutDialog = true }
                }
            }
        }
    }

    editingAlarm?.let { cfg ->
        var hour by remember(cfg) { mutableIntStateOf(cfg.hour) }
        var minute by remember(cfg) { mutableIntStateOf(cfg.minute) }
        var interval by remember(cfg) { mutableIntStateOf(cfg.intervalMinutes) }
        AlertDialog(
            onDismissRequest = { editingAlarm = null },
            title = { Text(cfg.type.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (cfg.type == IslamicAlarmType.SALAWAT_PERIODIC) {
                        Text("تكرار كل:")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60, 120).forEach { m ->
                                FilterChip(selected = interval == m, onClick = { interval = m }, label = { Text("$m د") })
                            }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("الساعة", style = MaterialTheme.typography.labelSmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { hour = (hour + 23) % 24 }) { Text("-") }
                                    Text("%02d".format(hour), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    TextButton(onClick = { hour = (hour + 1) % 24 }) { Text("+") }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("الدقيقة", style = MaterialTheme.typography.labelSmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { minute = (minute + 55) % 60 }) { Text("-") }
                                    Text("%02d".format(minute), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    TextButton(onClick = { minute = (minute + 5) % 60 }) { Text("+") }
                                }
                            }
                        }
                    }
                    Text("النغمة: ${cfg.toneName}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.updateAlarm(cfg.copy(hour = hour, minute = minute, intervalMinutes = interval, enabled = true))
                    editingAlarm = null
                }) { Text("حفظ وتفعيل") }
            },
            dismissButton = { TextButton(onClick = { editingAlarm = null }) { Text("إلغاء") } }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("سياسة الخصوصية") },
            text = {
                Text("يحترم تطبيق «يقين» خصوصيتك بالكامل. التطبيق خالٍ من الإعلانات ولا يبيع بياناتك. تسجيلات تأكيد الصلاة الصوتية تُحفظ محلياً على جهازك فقط. عند تسجيل الدخول بحساب جوجل تُحفظ بيانات حسابك وتقدمك بشكل آمن.")
            },
            confirmButton = { Button(onClick = { showPrivacyDialog = false }) { Text("حسناً") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("يقين • الإصدار 1.0.0", fontFamily = AmiriQuranFamily) },
            text = {
                Text("تطبيق إسلامي عربي متكامل بدون إعلانات يجمع المصحف الشريف، إذاعات القرآن، الأذان، القبلة، الأذكار، الصيام المجاني، الأخبار الإسلامية الموثقة، وواحة ألعاب معرفية هادفة.")
            },
            confirmButton = { Button(onClick = { showAboutDialog = false }) { Text("إغلاق") } }
        )
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, tag: String, onChanged: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        YaqeenSwitch(checked = checked, onCheckedChange = onChanged, testTag = tag)
    }
}

@Composable
private fun QuickSettingLink(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
