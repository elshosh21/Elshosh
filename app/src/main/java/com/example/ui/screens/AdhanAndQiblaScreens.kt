package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.catalog.DonationsAndCitiesCatalog
import com.example.data.catalog.MuezzinCatalog
import com.example.data.local.YaqeenPreferences
import com.example.model.CalculationMethod
import com.example.model.ComputedPrayer
import com.example.model.MuezzinRegion
import com.example.model.PrayerSetting
import com.example.model.PrayerType
import com.example.service.CompassSensorHelper
import com.example.ui.components.YaqeenCard
import com.example.ui.components.YaqeenSwitch
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import com.example.util.PrayerTimeCalculator
import com.google.android.gms.location.LocationServices
import java.util.TimeZone

@SuppressLint("MissingPermission")
@Composable
fun AdhanScreen(
    prefs: YaqeenPreferences,
    prayers: List<ComputedPrayer>,
    worldMuezzinsUnlocked: Boolean,
    adhanThemesUnlocked: Boolean,
    onSelectCity: (String) -> Unit,
    onGpsUpdated: (Double, Double, Double) -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onUpdatePrayerSetting: (PrayerSetting) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onSelectAdhanTheme: (String) -> Unit,
    onPromptLocked: (String) -> Unit,
    onTestTts: (PrayerType) -> Unit,
    onPreviewAdhan: (PrayerType, String) -> Unit,
    onConfirmPrayer: (PrayerType) -> Unit,
    onScheduleAll: () -> Unit,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current
    var selectedMuezzinRegion by remember { mutableStateOf(MuezzinRegion.HARAMAIN) }
    var activeTab by remember { mutableStateOf(0) } // 0 المواقيت، 1 المؤذنون (71)، 2 الموقع والحساب

    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
        val granted = map[Manifest.permission.ACCESS_FINE_LOCATION] == true || map[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            try {
                LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        val tz = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
                        onGpsUpdated(loc.latitude, loc.longitude, tz)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text("جدول الصلوات") })
                FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("المؤذنون (71)") })
                FilterChip(selected = activeTab == 2, onClick = { activeTab = 2 }, label = { Text("الموقع والحساب") })
            }
        }

        if (activeTab == 0) {
            item {
                YaqeenCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("التذكير قبل الصلاة بـ 5 دقائق بصوت عربي ناطق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("ينبهك التطبيق قبل الفجر والشروق والظهر والعصر والمغرب والعشاء بـ 5 دقائق.", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onTestTts(PrayerType.FAJR) }, modifier = Modifier.weight(1f).testTag("test_tts_button")) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("تجربة التنبيه")
                            }
                            OutlinedButton(onClick = onScheduleAll, modifier = Modifier.weight(1f)) {
                                Text("جدولة الكل")
                            }
                        }
                    }
                }
            }

            // PrayerScheduleTable (all 6 prayers!)
            items(prayers, key = { it.prayer.key }) { cp ->
                val setting = prefs.prayerSettings[cp.prayer] ?: PrayerSetting(cp.prayer)
                YaqeenCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(cp.prayer.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (cp.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Text(cp.formattedTime, style = MaterialTheme.typography.headlineSmall, color = if (cp.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { onTestTts(cp.prayer) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "تجربة نطق ${cp.prayer.arabicName}")
                                }
                                IconButton(onClick = { onPreviewAdhan(cp.prayer, setting.muezzinId) }) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = "معاينة شاشة الأذان", tint = extra.goldAccent)
                                }
                                if (cp.prayer != PrayerType.SUNRISE) {
                                    IconButton(onClick = { onConfirmPrayer(cp.prayer) }) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "تأكيد الصلاة", tint = Color(0xFF10B981))
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("تنبيه قبل 5 دقائق (صوت ناطق)", style = MaterialTheme.typography.bodySmall)
                            YaqeenSwitch(
                                checked = setting.alertBefore5Min,
                                onCheckedChange = { onUpdatePrayerSetting(setting.copy(alertBefore5Min = it)) }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("الأذان / التنبيه الرئيسي", style = MaterialTheme.typography.bodySmall)
                            YaqeenSwitch(
                                checked = setting.adhanEnabled,
                                onCheckedChange = { onUpdatePrayerSetting(setting.copy(adhanEnabled = it)) }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("تعديل يدوي: ${setting.manualOffsetMin} دقيقة", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                            Row {
                                IconButton(onClick = { onUpdatePrayerSetting(setting.copy(manualOffsetMin = (setting.manualOffsetMin - 1).coerceIn(-30, 30))) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "تقليل دقيقة")
                                }
                                IconButton(onClick = { onUpdatePrayerSetting(setting.copy(manualOffsetMin = (setting.manualOffsetMin + 1).coerceIn(-30, 30))) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "زيادة دقيقة")
                                }
                            }
                        }
                    }
                }
            }

            // Fullscreen Adhan Theme preview selector
            item {
                Text("خلفيات شاشة الأذان الكاملة", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                val themes = listOf(
                    Triple("kaaba", "الكعبة المشرفة (مجاني)", false),
                    Triple("aqsa", "المسجد الأقصى", true),
                    Triple("nabawi", "المسجد النبوي", true),
                    Triple("fajr", "أفق الفجر", true),
                    Triple("night", "مسجد ليلي", true)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themes) { (key, label, locked) ->
                        val isLocked = locked && !adhanThemesUnlocked
                        FilterChip(
                            selected = prefs.adhanVideoTheme == key,
                            onClick = {
                                if (isLocked) onPromptLocked("feat_adhan_themes")
                                else onSelectAdhanTheme(key)
                            },
                            label = { Text(label) },
                            leadingIcon = if (isLocked) ({ Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) }) else null
                        )
                    }
                }
            }
        } else if (activeTab == 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MuezzinRegion.entries) { reg ->
                        val locked = reg.lockedByStore && !worldMuezzinsUnlocked
                        FilterChip(
                            selected = selectedMuezzinRegion == reg,
                            onClick = {
                                if (locked) onPromptLocked("muezzins_world")
                                else selectedMuezzinRegion = reg
                            },
                            label = { Text(reg.arabicName) },
                            leadingIcon = if (locked) ({ Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) }) else null
                        )
                    }
                }
            }
            val list = MuezzinCatalog.muezzins.filter { it.region == selectedMuezzinRegion }
            items(list, key = { it.id }) { m ->
                val selected = prefs.selectedMuezzinId == m.id
                YaqeenCard(onClick = { onSelectMuezzin(m.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = if (selected) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(m.country, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                        IconButton(onClick = { onPreviewAdhan(PrayerType.FAJR, m.id) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "سماع الأذان", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            item {
                YaqeenCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تحديد الموقع الجغرافي", style = MaterialTheme.typography.titleMedium)
                        Text("الموقع الحالي: ${prefs.customCityName}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        Button(
                            onClick = {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine) {
                                    LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc ->
                                        if (loc != null) {
                                            val tz = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
                                            onGpsUpdated(loc.latitude, loc.longitude, tz)
                                        }
                                    }
                                } else {
                                    locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تحديد موقعي تلقائياً")
                        }
                    }
                }
            }
            item {
                Text("طريقة الحساب", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalculationMethod.entries.forEach { method ->
                        val active = prefs.calculationMethod == method
                        YaqeenCard(onClick = { onSelectMethod(method) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(method.arabicName, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                                if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                            }
                        }
                    }
                }
            }
            item { Text("اختيار من المدن العربية", style = MaterialTheme.typography.titleMedium) }
            items(DonationsAndCitiesCatalog.arabCities, key = { it.id }) { city ->
                val active = prefs.cityId == city.id && !prefs.useGpsLocation
                YaqeenCard(onClick = { onSelectCity(city.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${city.name} — ${city.country}", fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                        if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                    }
                }
            }
        }
    }
}

@Composable
fun QiblaScreen(prefs: YaqeenPreferences, bottomPadding: PaddingValues) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current
    val sensorHelper = remember(context) { CompassSensorHelper(context) }
    val azimuth by sensorHelper.azimuthDegrees.collectAsState()
    val qiblaBearing = remember(prefs.customLat, prefs.customLng) {
        PrayerTimeCalculator.qiblaBearingDegrees(prefs.customLat, prefs.customLng).toFloat()
    }
    val delta = ((qiblaBearing - azimuth) + 360f) % 360f
    val aligned = delta < 8f || delta > 352f

    DisposableEffect(Unit) {
        sensorHelper.start()
        onDispose { sensorHelper.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = bottomPadding.calculateBottomPadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("اتجاه القبلة الشريفة", style = MaterialTheme.typography.headlineSmall)
        Text("${prefs.customCityName} • زاوية الكعبة ${qiblaBearing.toInt()}°", style = MaterialTheme.typography.bodyMedium, color = extra.subText)

        Box(
            modifier = Modifier.size(270.dp),
            contentAlignment = Alignment.Center
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val borderColor = if (aligned) Color(0xFF10B981) else extra.border
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = borderColor, radius = radius - 4f, style = Stroke(width = 8f))
                drawCircle(color = primaryColor.copy(alpha = 0.08f), radius = radius - 16f)

                // Rotate Qibla pointer relative to device heading
                rotate(degrees = delta, pivot = center) {
                    val arrow = Path().apply {
                        moveTo(center.x, center.y - radius + 24f)
                        lineTo(center.x - 18f, center.y + 10f)
                        lineTo(center.x, center.y - 6f)
                        lineTo(center.x + 18f, center.y + 10f)
                        close()
                    }
                    drawPath(arrow, color = if (aligned) Color(0xFF10B981) else YaqeenGold)
                    drawCircle(color = Color(0xFF07120D), radius = 14f, center = Offset(center.x, center.y - radius + 24f))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Explore, contentDescription = "القبلة", tint = if (aligned) Color(0xFF10B981) else extra.goldAccent, modifier = Modifier.size(34.dp))
                Text("${delta.toInt()}°", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        Surface(
            color = if (aligned) Color(0xFF10B981).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (aligned) Color(0xFF10B981) else extra.border)
        ) {
            Text(
                text = if (!sensorHelper.hasHardwareCompass) {
                    "زاوية القبلة الدقيقة من موقعك هي ${qiblaBearing.toInt()}° باتجاه الشمال الشرقي/الجنوب الشرقي (المستشعر المغناطيسي غير متوفر على هذا الجهاز)."
                } else if (aligned) {
                    "أنت الآن باتجاه القبلة الشريفة"
                } else {
                    "أدِر الجهاز أفقياً حتى يتطابق السهم الذهبي مع علامة الكعبة"
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp),
                fontWeight = if (aligned) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun CalendarScreen(
    prefs: YaqeenPreferences,
    onOffsetChange: (Int) -> Unit,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val hijri = PrayerTimeCalculator.gregorianToHijri(offsetDays = prefs.hijriOffsetDays)
    val greg = PrayerTimeCalculator.gregorianFormattedAr()
    val occasions = remember(hijri.year) { PrayerTimeCalculator.islamicOccasionsForYear(hijri.year) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YaqeenCard {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(hijri.formatted(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Text(greg, style = MaterialTheme.typography.titleMedium, color = extra.subText)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("تعديل فرق اليوم الهجري:", style = MaterialTheme.typography.bodySmall)
                        IconButton(onClick = { onOffsetChange((prefs.hijriOffsetDays - 1).coerceIn(-3, 3)) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص يوم")
                        }
                        Text("${prefs.hijriOffsetDays} يوم", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onOffsetChange((prefs.hijriOffsetDays + 1).coerceIn(-3, 3)) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة يوم")
                        }
                    }
                }
            }
        }
        item { Text("المناسبات الإسلامية لعام ${hijri.year} هـ", style = MaterialTheme.typography.titleLarge) }
        items(occasions) { (title, dateStr) ->
            YaqeenCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                        Text(dateStr, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
