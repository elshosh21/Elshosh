package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RadioCatalog
import com.example.data.local.DownloadedSurahEntity
import com.example.data.local.LocalFavoriteEntity
import com.example.data.local.YaqeenPreferences
import com.example.model.RadioRegion
import com.example.model.RadioStation
import com.example.ui.components.YaqeenCard
import com.example.ui.theme.LocalYaqeenColors

@Composable
fun MushafRecitersScreen(
    prefs: YaqeenPreferences,
    favorites: List<LocalFavoriteEntity>,
    onSelectReciter: (String) -> Unit,
    onToggleFavorite: (String, String, String) -> Unit,
    onResumeLast: () -> Unit,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    var query by remember { mutableStateOf("") }
    var filterFavOnly by remember { mutableStateOf(false) }

    val filtered = remember(query, filterFavOnly, favorites) {
        QuranCatalog.reciters.filter { r ->
            val matchText = query.isBlank() || r.name.contains(query) || r.country.contains(query)
            val matchFav = !filterFavOnly || favorites.any { it.favKey == "reciter_${r.id}" }
            matchText && matchFav
        }
    }

    val lastReciter = QuranCatalog.reciterById(prefs.lastListenReciterId)
    val lastSurah = QuranCatalog.surahByNumber(prefs.lastListenSurahNumber)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Resume Last Listening Position Card
        item {
            YaqeenCard(onClick = onResumeLast) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "متابعة", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("متابعة آخر تلاوة", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text("سورة ${lastSurah.arabicName} • ${lastReciter.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن قارئ أو دولة...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("mushaf_search_input")
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !filterFavOnly, onClick = { filterFavOnly = false }, label = { Text("جميع القراء (${QuranCatalog.reciters.size})") })
                FilterChip(selected = filterFavOnly, onClick = { filterFavOnly = true }, label = { Text("المفضلة فقط") })
            }
        }

        items(filtered, key = { it.id }) { reciter ->
            val isFav = favorites.any { it.favKey == "reciter_${reciter.id}" }
            YaqeenCard(onClick = { onSelectReciter(reciter.id) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(reciter.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${reciter.riwayah} • ${reciter.country} • ${reciter.styleTag}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                    IconButton(onClick = { onToggleFavorite(reciter.id, reciter.name, reciter.riwayah) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "مفضلة",
                            tint = if (isFav) Color(0xFFD64545) else extra.subText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SurahsScreen(
    reciterId: String,
    downloads: List<DownloadedSurahEntity>,
    favorites: List<LocalFavoriteEntity>,
    downloadingKey: String?,
    onPlaySurah: (Int) -> Unit,
    onDownloadSurah: (Int) -> Unit,
    onToggleFavorite: (Int, String) -> Unit,
    bottomPadding: PaddingValues
) {
    val reciter = QuranCatalog.reciterById(reciterId)
    val extra = LocalYaqeenColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        QuranCatalog.surahs.filter { query.isBlank() || it.arabicName.contains(query) || it.number.toString() == query.trim() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(reciter.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${reciter.riwayah} • 114 سورة كاملة • تشغيل متصل تلقائي", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered, key = { it.number }) { surah ->
            val dlKey = "${reciter.id}_${surah.number}"
            val isDownloaded = downloads.any { it.downloadKey == dlKey }
            val isDownloading = downloadingKey == dlKey
            val isFav = favorites.any { it.favKey == "surah_$dlKey" }

            YaqeenCard(onClick = { onPlaySurah(surah.number) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${surah.number}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("سورة ${surah.arabicName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${surah.revelationPlace} • ${surah.ayahsCount} آية • ~${surah.approxDurationMin} د", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                    IconButton(onClick = { onToggleFavorite(surah.number, surah.arabicName) }) {
                        Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "مفضلة", tint = if (isFav) Color(0xFFD64545) else extra.subText)
                    }
                    IconButton(onClick = { if (!isDownloaded) onDownloadSurah(surah.number) }) {
                        when {
                            isDownloading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            isDownloaded -> Icon(Icons.Rounded.CheckCircle, contentDescription = "محمّلة", tint = Color(0xFF10B981))
                            else -> Icon(Icons.Rounded.Download, contentDescription = "تنزيل بدون إنترنت", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RadiosScreen(
    favorites: List<LocalFavoriteEntity>,
    onPlayRadio: (RadioStation) -> Unit,
    onToggleFavorite: (RadioStation) -> Unit,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    var selectedRegion by remember { mutableStateOf<RadioRegion?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selectedRegion == null) {
            item {
                Text("اختر القسم أو الدولة", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RadioRegion.entries.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { region ->
                                val count = RadioCatalog.stationsByRegion(region).size
                                YaqeenCard(
                                    modifier = Modifier.weight(1f).testTag("radio_region_${region.id}"),
                                    onClick = { selectedRegion = region }
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Public, contentDescription = region.arabicName, tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Text(region.arabicName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        Text("$count إذاعات", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val stations = RadioCatalog.stationsByRegion(selectedRegion!!)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedRegion!!.arabicName, style = MaterialTheme.typography.titleLarge)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { selectedRegion = null }
                    ) {
                        Text("كل الأقسام", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            items(stations, key = { it.id }) { st ->
                val isFav = favorites.any { it.favKey == "radio_${st.id}" }
                YaqeenCard(onClick = { onPlayRadio(st) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(st.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(st.description, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                        IconButton(onClick = { onToggleFavorite(st) }) {
                            Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "مفضلة", tint = if (isFav) Color(0xFFD64545) else extra.subText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadsScreen(
    downloads: List<DownloadedSurahEntity>,
    onPlay: (DownloadedSurahEntity) -> Unit,
    onDelete: (DownloadedSurahEntity) -> Unit,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val totalMb = downloads.sumOf { it.sizeBytes } / (1024.0 * 1024.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            YaqeenCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("السور المحمّلة بدون إنترنت", style = MaterialTheme.typography.titleMedium)
                        Text("${downloads.size} ملفات محلية", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text(String.format("%.1f ميجابايت", totalMb), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (downloads.isEmpty()) {
            item {
                YaqeenCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = extra.subText, modifier = Modifier.size(44.dp))
                        Text("لا توجد سور محمّلة بعد", style = MaterialTheme.typography.titleMedium)
                        Text("يمكنك تنزيل أي سورة من قسم المصحف للاستماع إليها بدون إنترنت.", style = MaterialTheme.typography.bodySmall, color = extra.subText, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(downloads, key = { it.downloadKey }) { dl ->
                YaqeenCard(onClick = { onPlay(dl) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("سورة ${dl.surahName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${dl.reciterName} • ${"%.1f".format(dl.sizeBytes / (1024.0 * 1024.0))} MB", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        }
                        IconButton(onClick = { onDelete(dl) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = Color(0xFFD64545))
                        }
                    }
                }
            }
        }
    }
}
