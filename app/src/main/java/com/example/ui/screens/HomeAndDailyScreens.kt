package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.AzkarCatalog
import com.example.data.local.DailyHabitEntity
import com.example.data.local.LocalFavoriteEntity
import com.example.data.local.PrayerRecordEntity
import com.example.data.local.YaqeenPreferences
import com.example.model.ComputedPrayer
import com.example.model.PrayerType
import com.example.model.YaqeenRoute
import com.example.ui.components.YaqeenCard
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    prayers: List<ComputedPrayer>,
    prayerRecords: List<PrayerRecordEntity>,
    prefs: YaqeenPreferences,
    wisdomIdx: Int,
    favorites: List<LocalFavoriteEntity>,
    onConfirmPrayer: (PrayerType) -> Unit,
    onNextWisdom: () -> Unit,
    onToggleWisdomFavorite: (String, String) -> Unit,
    onExportWisdom: (com.example.model.DailyWisdom, Int) -> Unit,
    onNavigate: (YaqeenRoute) -> Unit,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current
    var countdown by remember { mutableStateOf("00:00:00") }
    var nextPrayer by remember(prayers) { mutableStateOf(prayers.firstOrNull { it.isNext } ?: prayers.first()) }

    LaunchedEffect(prayers) {
        while (true) {
            val (np, cd) = PrayerTimeCalculator.nextPrayerCountdown(prayers)
            nextPrayer = np
            countdown = cd
            delay(1000L)
        }
    }

    val hijri = remember(prefs.hijriOffsetDays) {
        PrayerTimeCalculator.gregorianToHijri(offsetDays = prefs.hijriOffsetDays)
    }
    val wisdom = AzkarCatalog.dailyWisdoms[wisdomIdx % AzkarCatalog.dailyWisdoms.size]
    val wisdomBgRes = R.drawable.img_dawn_wisdom
    val isWisdomFav = favorites.any { it.favKey == "wisdom_${wisdom.id}" }
    val nextConfirmed = prayerRecords.any { it.prayerKey == nextPrayer.prayer.key }

    val quickTiles: List<Triple<YaqeenRoute, String, ImageVector>> = listOf(
        Triple(YaqeenRoute.MUSHAF, "المصحف", Icons.Rounded.MenuBook),
        Triple(YaqeenRoute.ADHAN, "الأذان", Icons.Rounded.Alarm),
        Triple(YaqeenRoute.RADIOS, "الإذاعات", Icons.Rounded.Radio),
        Triple(YaqeenRoute.QIBLA, "القبلة", Icons.Rounded.Explore),
        Triple(YaqeenRoute.LIBRARY, "الأذكار", Icons.Rounded.LibraryBooks),
        Triple(YaqeenRoute.TASBEEH, "المسبحة", Icons.Rounded.TouchApp),
        Triple(YaqeenRoute.SALAWAT, "صلِّ على النبي", Icons.Rounded.Favorite),
        Triple(YaqeenRoute.FASTING, "الصيام", Icons.Rounded.NightsStay),
        Triple(YaqeenRoute.NEWS, "الأخبار", Icons.Rounded.Newspaper),
        Triple(YaqeenRoute.DONATIONS, "التبرعات", Icons.Rounded.VolunteerActivism),
        Triple(YaqeenRoute.NAMES_OF_ALLAH, "أسماء الله", Icons.Rounded.AutoAwesome),
        Triple(YaqeenRoute.CALENDAR, "التقويم", Icons.Rounded.CalendarMonth),
        Triple(YaqeenRoute.SHAARAWY, "الشعراوي", Icons.Rounded.FormatQuote),
        Triple(YaqeenRoute.FATWAS, "الفتاوى", Icons.Rounded.Gavel),
        Triple(YaqeenRoute.SITUATIONS, "المواقف", Icons.Rounded.School),
        Triple(YaqeenRoute.STORIES, "القصص", Icons.Rounded.Book),
        Triple(YaqeenRoute.SHAHADA, "الشهادتان", Icons.Rounded.Verified),
        Triple(YaqeenRoute.AQEEDAH, "العقيدة", Icons.Rounded.Shield),
        Triple(YaqeenRoute.ZAKAT, "زكاة المحاصيل", Icons.Rounded.Yard),
        Triple(YaqeenRoute.STORE, "المتجر والمهام", Icons.Rounded.Storefront),
        Triple(YaqeenRoute.GAME_HUB, "الألعاب", Icons.Rounded.SportsEsports)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // PrayerHeroCard
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth().testTag("prayer_hero_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${prefs.customCityName} • ${hijri.formatted()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = "الصلاة القادمة",
                                style = MaterialTheme.typography.labelMedium,
                                color = YaqeenGold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = nextPrayer.prayer.arabicName,
                                    fontFamily = AmiriQuranFamily,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = nextPrayer.formattedTime,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = YaqeenGold
                                )
                            }
                            Surface(
                                color = Color.Black.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, YaqeenGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = countdown,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Button(
                            onClick = { onConfirmPrayer(nextPrayer.prayer) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (nextConfirmed) Color(0xFF10B981) else YaqeenGold,
                                contentColor = if (nextConfirmed) Color.White else Color(0xFF1A1403)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("home_confirm_prayer_btn")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (nextConfirmed) "تم تأكيد صلاة ${nextPrayer.prayer.arabicName}" else "سجّلت أداء صلاة ${nextPrayer.prayer.arabicName} (تأكيد صوتي)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // DailyWisdomCard with real dawn Islamic image!
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, extra.goldAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().testTag("daily_wisdom_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = wisdomBgRes),
                        contentDescription = "خلفية الفجر الإسلامية لبشارة اليوم",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x8804120D),
                                        Color(0xBB04120D),
                                        Color(0xE004120D)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = YaqeenGold.copy(alpha = 0.22f), shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "بشارة اليوم • ${wisdom.kind}",
                                    color = YaqeenGold,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = onNextWisdom) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "بشارة أخرى", tint = Color.White)
                            }
                        }

                        Text(
                            text = wisdom.text,
                            fontFamily = AmiriQuranFamily,
                            fontSize = 24.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = wisdom.source,
                            color = YaqeenGold,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = wisdom.reflection,
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("wisdom", "${wisdom.text}\n${wisdom.source}\nتطبيق يقين"))
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = Color.White)
                            }
                            IconButton(onClick = { onToggleWisdomFavorite(wisdom.id, wisdom.text) }) {
                                Icon(
                                    imageVector = if (isWisdomFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "حفظ بالمفضلة",
                                    tint = if (isWisdomFav) YaqeenGold else Color.White
                                )
                            }
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${wisdom.text}\n${wisdom.source}\n${wisdom.reflection}\n— تطبيق يقين 1.0.0")
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة بشارة اليوم"))
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = Color.White)
                            }
                            IconButton(
                                onClick = { onExportWisdom(wisdom, wisdomBgRes) },
                                modifier = Modifier.testTag("wisdom_export_btn")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = "تنزيل صورة 1080×1080", tint = YaqeenGold)
                            }
                        }
                    }
                }
            }
        }

        // Quick Access Title
        item {
            Text(
                text = "أقسام يقين",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // 3-column Quick Access Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickTiles.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (route, label, icon) ->
                            YaqeenCard(
                                modifier = Modifier.weight(1f).testTag("tile_${route.route}"),
                                onClick = { onNavigate(route) }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyPlanScreen(
    habits: List<DailyHabitEntity>,
    prayerRecords: List<PrayerRecordEntity>,
    onToggleHabit: (String, Boolean) -> Unit,
    onConfirmPrayer: (PrayerType) -> Unit,
    onNavigate: (YaqeenRoute) -> Unit,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val dailyItems = listOf(
        Triple("morning_azkar", "أذكار الصباح", YaqeenRoute.LIBRARY),
        Triple("quran_ward", "ورد القرآن الكريم اليومي", YaqeenRoute.MUSHAF),
        Triple("duha", "صلاة الضحى", YaqeenRoute.ADHAN),
        Triple("evening_azkar", "أذكار المساء", YaqeenRoute.LIBRARY),
        Triple("tasbeeh_100", "100 تسبيحة واستغفار", YaqeenRoute.TASBEEH),
        Triple("salawat", "الصلاة على النبي ﷺ", YaqeenRoute.SALAWAT),
        Triple("sleep_azkar", "أذكار النوم", YaqeenRoute.LIBRARY)
    )
    val doneCount = dailyItems.count { (id, _, _) -> habits.any { it.habitId == id && it.done } } + prayerRecords.size
    val totalCount = dailyItems.size + PrayerType.entries.size - 1 // exclude sunrise from 5 fards
    val pct = (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("تقدم برنامجك الإيماني اليوم", style = MaterialTheme.typography.titleMedium)
                        Text("${(pct * 100).toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF10B981)
                    )
                    Text("أتممت $doneCount من $totalCount عملاً يومياً اليوم", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                }
            }
        }
        item { Text("الصلوات الخمس", style = MaterialTheme.typography.titleMedium) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrayerType.entries.filter { it != PrayerType.SUNRISE }.forEach { pt ->
                    val confirmed = prayerRecords.any { it.prayerKey == pt.key }
                    Surface(
                        color = if (confirmed) Color(0xFF10B981) else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (confirmed) Color(0xFF10B981) else extra.border),
                        modifier = Modifier.weight(1f).clickable { onConfirmPrayer(pt) }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = pt.arabicName,
                                tint = if (confirmed) Color.White else extra.subText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                pt.arabicName,
                                color = if (confirmed) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        item { Text("الأعمال والأوراد اليومية", style = MaterialTheme.typography.titleMedium) }
        items(dailyItems.size) { idx ->
            val (id, title, targetRoute) = dailyItems[idx]
            val done = habits.any { it.habitId == id && it.done }
            YaqeenCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = done,
                        onCheckedChange = { onToggleHabit(id, it) },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF10B981))
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f).clickable { onNavigate(targetRoute) }
                    )
                    Text(
                        text = "فتح",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onNavigate(targetRoute) }.padding(8.dp)
                    )
                }
            }
        }
    }
}
