package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.AzkarCatalog
import com.example.data.catalog.KnowledgeCatalog
import com.example.data.catalog.MuezzinCatalog
import com.example.data.local.YaqeenPreferences
import com.example.model.LibraryCategory
import com.example.model.LibrarySection
import com.example.ui.components.YaqeenCard
import com.example.ui.components.YaqeenSwitch
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import com.example.viewmodel.YaqeenViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    vm: YaqeenViewModel,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current
    var selectedSection by remember { mutableStateOf(LibrarySection.AZKAR) }
    var activeCategory by remember { mutableStateOf<LibraryCategory?>(null) }
    val itemCounts = remember { mutableStateMapOf<String, Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding.calculateBottomPadding())
    ) {
        if (activeCategory == null) {
            TabRow(
                selectedTabIndex = selectedSection.ordinal,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                LibrarySection.entries.forEach { sec ->
                    Tab(
                        selected = selectedSection == sec,
                        onClick = { selectedSection = sec },
                        modifier = Modifier.testTag("library_tab_${sec.id}"),
                        text = {
                            Text(
                                sec.arabicName,
                                fontWeight = if (selectedSection == sec) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            val categories = AzkarCatalog.categories.filter { it.section == selectedSection }
            val chunked = remember(categories) { categories.chunked(2) }

            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when (selectedSection) {
                                    LibrarySection.AZKAR -> Icons.Rounded.WbSunny
                                    LibrarySection.DUAS -> Icons.Rounded.VolunteerActivism
                                    LibrarySection.HADITHS -> Icons.Rounded.MenuBook
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = when (selectedSection) {
                                    LibrarySection.AZKAR -> "حصن المسلم اليومي — اختر القسم لمتابعة العدّ والترديد"
                                    LibrarySection.DUAS -> "أدعية قرآنية ونبوية مأثورة في مختلف الأحوال"
                                    LibrarySection.HADITHS -> "أحاديث نبوية صحيحة مرتبة حسب الموضوع"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Grid squares of categories
                items(chunked) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, extra.border),
                                shadowElevation = if (extra.isDark) 0.dp else 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.05f)
                                    .clickable { activeCategory = cat }
                                    .testTag("library_cat_${cat.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = YaqeenGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = cat.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${cat.items.size} نصوص",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            val cat = activeCategory!!
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { activeCategory = null },
                            modifier = Modifier.testTag("library_back_categories")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("الأقسام")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                    }
                }

                itemsIndexed(cat.items) { idx, item ->
                    val key = "${cat.id}_$idx"
                    val count = itemCounts[key] ?: 0
                    val done = count >= item.targetCount
                    YaqeenCard(
                        onClick = {
                            if (count < item.targetCount) {
                                itemCounts[key] = count + 1
                                if (count + 1 == item.targetCount) {
                                    vm.bumpTaskProgress("azkar_5", 1)
                                }
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = item.text,
                                fontFamily = AmiriQuranFamily,
                                fontSize = 21.sp,
                                lineHeight = 36.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.benefit.isNotBlank()) {
                                Text(
                                    text = "الفضل: ${item.benefit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = item.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.subText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (done) Color(0xFF10B981) else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (done) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = if (done) "تمت القراءة" else "التكرار: $count / ${item.targetCount}",
                                            color = if (done) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        copyToClipboard(context, item.text, "ذكر من يقين")
                                        vm.toast("تم نسخ النص")
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = extra.subText)
                                    }
                                    IconButton(onClick = {
                                        shareText(context, "${item.text}\n(${item.source})\n— تطبيق يقين")
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = extra.subText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TasbeehScreen(
    vm: YaqeenViewModel,
    prefs: YaqeenPreferences,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val haptic = LocalHapticFeedback.current
    val khushuUnlocked = vm.isItemUnlocked("feat_khushu_chime")
    var goldenFlash by remember { mutableStateOf(false) }
    var bounce by remember { mutableStateOf(false) }

    val toneGen = remember {
        try { ToneGenerator(AudioManager.STREAM_MUSIC, 65) } catch (_: Exception) { null }
    }
    DisposableEffect(Unit) {
        onDispose { try { toneGen?.release() } catch (_: Exception) {} }
    }

    LaunchedEffect(goldenFlash) {
        if (goldenFlash) {
            delay(500)
            goldenFlash = false
        }
    }
    LaunchedEffect(bounce) {
        if (bounce) {
            delay(140)
            bounce = false
        }
    }

    val currentOption = AzkarCatalog.tasbeehOptions.getOrElse(prefs.tasbeehZikrIndex) { AzkarCatalog.tasbeehOptions.first() }
    val scale by animateFloatAsState(if (bounce) 0.93f else 1f, animationSpec = spring(), label = "tasbeeh_scale")
    val ringColor by animateColorAsState(
        if (goldenFlash) YaqeenGold else MaterialTheme.colorScheme.primary,
        label = "tasbeeh_ring"
    )
    val progress = (prefs.tasbeehCount.toFloat() / currentOption.second.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(AzkarCatalog.tasbeehOptions) { idx, (label, target) ->
                    FilterChip(
                        selected = idx == prefs.tasbeehZikrIndex,
                        onClick = { vm.changeTasbeehZikr(idx) },
                        label = { Text(label.take(22) + if (label.length > 22) "..." else "") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        item {
            YaqeenCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = currentOption.first,
                        fontFamily = AmiriQuranFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "الهدف في الدورة: ${currentOption.second} • مجموع اليوم: ${prefs.tasbeehTotalToday}",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.subText
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                if (goldenFlash) YaqeenGold.copy(alpha = 0.35f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .border(8.dp, ringColor, CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        bounce = true
                        val nextCount = prefs.tasbeehCount + 1
                        if (nextCount % 33 == 0 && khushuUnlocked) {
                            goldenFlash = true
                            try { toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 200) } catch (_: Exception) {}
                        }
                        vm.incrementTasbeeh()
                    }
                    .testTag("tasbeeh_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${prefs.tasbeehCount}",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "من ${currentOption.second}",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.subText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "اضغط للتسبيح (${(progress * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { vm.resetTasbeeh() },
                    modifier = Modifier.testTag("tasbeeh_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("تصفير الدورة")
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.clickable {
                        if (!khushuUnlocked) vm.promptLockedStoreItem("feat_khushu_chime")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (khushuUnlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (khushuUnlocked) YaqeenGold else extra.subText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (khushuUnlocked) "نغمة الخشوع مفعلة" else "نغمة الخشوع (المتجر)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SalawatScreen(
    vm: YaqeenViewModel,
    prefs: YaqeenPreferences,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val scope = rememberCoroutineScope()
    val counts = listOf(3, 6, 12, 24)

    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "﴿إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ﴾",
                        fontFamily = AmiriQuranFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = YaqeenGold
                    )
                    Text(
                        text = "اختر صوت الشيخ للتذكير بالصلاة على النبي ﷺ وحدد عدد التذكيرات اليومية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("التذكير الصوتي التلقائي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("إشعار وتذكير هادئ بالصلاة على محمد ﷺ", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                        YaqeenSwitch(
                            checked = prefs.salawatAutoEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch {
                                    vm.prefsManager.saveSalawatConfig(prefs.salawatVoiceId, prefs.salawatPerDay, enabled)
                                    vm.toast(if (enabled) "تم تفعيل التذكير الدوري بالصلاة على النبي ﷺ" else "تم إيقاف التذكير الدوري")
                                }
                            },
                            testTag = "salawat_auto_switch"
                        )
                    }

                    Text("عدد التذكيرات اليومية:", style = MaterialTheme.typography.labelLarge, color = extra.subText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        counts.forEach { cnt ->
                            FilterChip(
                                selected = prefs.salawatPerDay == cnt,
                                onClick = {
                                    scope.launch {
                                        vm.prefsManager.saveSalawatConfig(prefs.salawatVoiceId, cnt, prefs.salawatAutoEnabled)
                                    }
                                },
                                label = { Text("$cnt مرات") }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val voice = MuezzinCatalog.salawatById(prefs.salawatVoiceId)
                            vm.audioController.playStream("صلِّ على محمد ﷺ", voice.reciterName, voice.audioUrl, isLiveRadio = false)
                            vm.logNotification("صلِّ على محمد ﷺ", "اللهم صلِّ وسلم على نبينا محمد — بصوت ${voice.reciterName}", "salawat")
                            vm.bumpTaskProgress("salawat_2", 1)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("salawat_test_now_button")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تشغيل التذكير الآن")
                    }
                }
            }
        }

        item {
            Text("اختر الصوت المفضل (12 قارئاً)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(MuezzinCatalog.salawatVoices) { voice ->
            val selected = voice.id == prefs.salawatVoiceId
            YaqeenCard(
                onClick = {
                    scope.launch {
                        vm.prefsManager.saveSalawatConfig(voice.id, prefs.salawatPerDay, prefs.salawatAutoEnabled)
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) Icons.Rounded.GraphicEq else Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = if (selected) Color.White else extra.subText
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(voice.reciterName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(voice.label, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                    IconButton(onClick = {
                        vm.audioController.playStream("صلِّ على محمد ﷺ", voice.reciterName, voice.audioUrl, isLiveRadio = false)
                        vm.bumpTaskProgress("salawat_2", 1)
                    }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "معاينة", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun FastingScreen(
    vm: YaqeenViewModel,
    prefs: YaqeenPreferences,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val scope = rememberCoroutineScope()

    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_fasting_ramadan),
                    contentDescription = "الصيام",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.78f))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(color = Color(0xFF10B981), shape = RoundedCornerShape(10.dp)) {
                            Text(
                                "مجاني بالكامل 100%",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "دليل وجداول الصيام",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "رمضان، الست من شوال، الاثنين والخميس، الأيام البيض، عاشوراء وعرفة",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        item {
            YaqeenCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تذكير أيام الصيام المستحبة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("تنبيه مساء الأحد والأربعاء وليالي الأيام البيض", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                    YaqeenSwitch(
                        checked = prefs.fastingRemindersEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch {
                                vm.prefsManager.setFastingReminders(enabled)
                                vm.toast(if (enabled) "تم تفعيل تذكير الصيام المجاني" else "تم إيقاف تذكير الصيام")
                            }
                        },
                        testTag = "fasting_reminder_switch"
                    )
                }
            }
        }

        items(KnowledgeCatalog.fastingSchedules) { item ->
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = extra.goldAccent)
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                item.daysHighlight,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("التوقيت: ${item.timingNote}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    Text("الفضل: ${item.rewardNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

internal fun copyToClipboard(context: Context, text: String, label: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

internal fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة عبر"))
}
