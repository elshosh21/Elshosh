package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.catalog.DonationsAndCitiesCatalog
import com.example.data.catalog.KnowledgeCatalog
import com.example.model.NewsSourceTab
import com.example.ui.components.YaqeenCard
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import com.example.viewmodel.YaqeenUiSnapshot
import com.example.viewmodel.YaqeenViewModel

@Composable
fun NewsScreen(
    vm: YaqeenViewModel,
    ui: YaqeenUiSnapshot,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding.calculateBottomPadding())
    ) {
        TabRow(selectedTabIndex = ui.newsTab.ordinal) {
            NewsSourceTab.entries.forEach { tab ->
                Tab(
                    selected = ui.newsTab == tab,
                    onClick = { vm.loadNews(tab, force = false) },
                    modifier = Modifier.testTag("news_tab_${tab.key}"),
                    text = {
                        Text(
                            tab.arabicName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (ui.newsTab == tab) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "مصادر إسلامية موثوقة فقط",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { vm.loadNews(ui.newsTab, force = true) },
                        modifier = Modifier.testTag("news_refresh_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تحديث")
                    }
                }
            }

            if (ui.newsLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator()
                            Text("جارٍ جلب الأخبار الإسلامية...", color = extra.subText)
                        }
                    }
                }
            } else if (ui.newsArticles.isEmpty()) {
                item {
                    YaqeenCard {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = extra.subText, modifier = Modifier.size(40.dp))
                            Text("تعذر جلب الأخبار حالياً", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("تأكد من اتصالك بالإنترنت ثم اضغط تحديث.", style = MaterialTheme.typography.bodySmall, color = extra.subText, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(ui.newsArticles, key = { it.id }) { article ->
                    YaqeenCard(onClick = { vm.openExternalUrl(context, article.articleUrl) }) {
                        Column {
                            if (!article.imageUrl.isNullOrBlank()) {
                                SubcomposeAsyncImage(
                                    model = article.imageUrl,
                                    contentDescription = article.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(175.dp),
                                    error = {
                                        NewsFallbackBanner(article.sourceName)
                                    },
                                    loading = {
                                        NewsFallbackBanner(article.sourceName)
                                    }
                                )
                            } else {
                                NewsFallbackBanner(article.sourceName)
                            }
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            article.sourceName,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (article.publishedAt.isNotBlank()) {
                                        Text(
                                            article.publishedAt.take(16),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.subText
                                        )
                                    }
                                }
                                Text(
                                    article.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (article.summary.isNotBlank()) {
                                    Text(
                                        article.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.subText,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Text("قراءة الخبر من المصدر الرسمي", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
private fun NewsFallbackBanner(sourceName: String) {
    val extra = LocalYaqeenColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
            .padding(16.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(28.dp))
            Text(
                sourceName,
                fontFamily = AmiriQuranFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun DonationsScreen(
    vm: YaqeenViewModel,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current
    var selectedCountry by remember { mutableStateOf("الكل") }

    val filtered = remember(selectedCountry) {
        if (selectedCountry == "الكل") DonationsAndCitiesCatalog.donations
        else DonationsAndCitiesCatalog.donations.filter { it.country == selectedCountry }
    }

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
                    .height(164.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_donations_warm),
                    contentDescription = "التبرعات الموثقة",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text("التبرعات الموثقة", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("جهات خيرية رسمية وموثقة مباشرة دون وسطاء", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DonationsAndCitiesCatalog.donationCountries) { country ->
                    FilterChip(
                        selected = selectedCountry == country,
                        onClick = { selectedCountry = country },
                        label = { Text(country) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { org ->
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(org.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                org.country,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(org.description, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    if (org.paymentDetails.isNotBlank()) {
                        Text("طرق التبرع: ${org.paymentDetails}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (org.hotline.isNotBlank() || org.smsCode.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (org.hotline.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable {
                                        copyToClipboard(context, org.hotline, org.name)
                                        vm.toast("تم نسخ الرقم: ${org.hotline}")
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Text("الخط الساخن: ${org.hotline}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (org.smsCode.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable {
                                        copyToClipboard(context, org.smsCode, "كود رسالة")
                                        vm.toast("تم نسخ كود الرسالة: ${org.smsCode}")
                                    }
                                ) {
                                    Text("رسالة: ${org.smsCode}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                    if (org.whatsapp.isNotBlank()) {
                        Text("واتساب رسمي: ${org.whatsapp}", style = MaterialTheme.typography.labelSmall, color = extra.subText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (org.hotline.isNotBlank()) {
                            Button(
                                onClick = { vm.dialPhone(context, org.hotline) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("اتصال")
                            }
                        }
                        OutlinedButton(
                            onClick = { vm.openExternalUrl(context, org.websiteUrl) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("الموقع الرسمي")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SituationsScreen(
    vm: YaqeenViewModel,
    savedIndices: Set<Int>,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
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
                modifier = Modifier.fillMaxWidth().height(156.dp).clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_situations_banner),
                    contentDescription = "المواقف التعليمية",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))).padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text("25 موقفاً تعليمياً", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("احفظ المواقف الملهمة لتعود إليها في أي وقت", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
        items(KnowledgeCatalog.situations, key = { it.id }) { sit ->
            val saved = savedIndices.contains(sit.id)
            YaqeenCard {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            "${sit.id}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(sit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(sit.content, style = MaterialTheme.typography.bodyMedium, color = extra.subText)
                    }
                    IconButton(
                        onClick = { vm.toggleSavedSituation(sit.id, sit.title) },
                        modifier = Modifier.testTag("situation_save_${sit.id}")
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (saved) "محفوظ" else "حفظ",
                            tint = if (saved) extra.goldAccent else extra.subText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StoriesScreen(bottomPadding: PaddingValues) {
    val extra = LocalYaqeenColors.current
    var expandedId by remember { mutableIntStateOf(1) }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(KnowledgeCatalog.stories, key = { it.id }) { story ->
            val expanded = expandedId == story.id
            YaqeenCard(onClick = { expandedId = if (expanded) -1 else story.id }) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${story.id}. ${story.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = extra.subText
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            story.content,
                            fontFamily = AmiriQuranFamily,
                            fontSize = 20.sp,
                            lineHeight = 32.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShaarawyScreen(
    vm: YaqeenViewModel,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val extra = LocalYaqeenColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) KnowledgeCatalog.shaarawyThoughts
        else KnowledgeCatalog.shaarawyThoughts.filter {
            it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = bottomPadding.calculateBottomPadding())
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في 101 خاطرة...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { item ->
                YaqeenCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(item.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(item.content, fontFamily = AmiriQuranFamily, fontSize = 20.sp, lineHeight = 34.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.source, style = MaterialTheme.typography.labelSmall, color = extra.subText)
                            Row {
                                IconButton(onClick = {
                                    copyToClipboard(context, item.content, item.title)
                                    vm.toast("تم نسخ الخاطرة")
                                }) { Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = extra.subText) }
                                IconButton(onClick = { shareText(context, "${item.content}\n— ${item.source}\nتطبيق يقين") }) {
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

@Composable
fun FatwasScreen(bottomPadding: PaddingValues) {
    val extra = LocalYaqeenColors.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    val categories = remember { listOf("الكل") + KnowledgeCatalog.fatwas.map { it.category }.distinct() }

    val filtered = remember(query, selectedCategory) {
        KnowledgeCatalog.fatwas.filter { f ->
            (selectedCategory == "الكل" || f.category == selectedCategory) &&
                (query.isBlank() || f.title.contains(query) || f.content.contains(query))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = bottomPadding.calculateBottomPadding())
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في 84 فتوى شرعية...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { item ->
                YaqeenCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(item.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(item.source, style = MaterialTheme.typography.labelSmall, color = extra.subText)
                    }
                }
            }
        }
    }
}

@Composable
fun NamesOfAllahScreen(bottomPadding: PaddingValues) {
    val extra = LocalYaqeenColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) KnowledgeCatalog.namesOfAllah
        else KnowledgeCatalog.namesOfAllah.filter { it.name.contains(query) || it.meaning.contains(query) }
    }
    val chunked = remember(filtered) { filtered.chunked(2) }

    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = bottomPadding.calculateBottomPadding())
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في أسماء الله الحسنى (99 اسماً)...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(chunked) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { item ->
                        YaqeenCard(modifier = Modifier.weight(1f)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        "${item.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    item.name,
                                    fontFamily = AmiriQuranFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    item.meaning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.subText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ShahadaScreen(bottomPadding: PaddingValues) {
    val extra = LocalYaqeenColors.current
    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(44.dp))
                    Text(
                        "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ\nوَأَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
                        fontFamily = AmiriQuranFamily,
                        fontSize = 28.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(KnowledgeCatalog.shahadaPillars) { (title, desc) ->
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, fontFamily = AmiriQuranFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun AqeedahScreen(bottomPadding: PaddingValues) {
    val extra = LocalYaqeenColors.current
    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("أركان الإيمان الستة كما وردت في حديث جبريل عليه السلام.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        items(KnowledgeCatalog.aqeedahArticles) { (title, desc) ->
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = extra.goldAccent, modifier = Modifier.size(20.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = extra.subText)
                }
            }
        }
    }
}

@Composable
fun ZakatScreen(bottomPadding: PaddingValues) {
    val extra = LocalYaqeenColors.current
    var weightText by remember { mutableStateOf("") }
    var naturalIrrigation by remember { mutableStateOf(true) } // 10% rain/river vs 5% artificial
    val thresholdKg = 653.0
    val weightKg = weightText.toDoubleOrNull() ?: 0.0
    val rate = if (naturalIrrigation) 0.10 else 0.05
    val dueKg = if (weightKg >= thresholdKg) weightKg * rate else 0.0

    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Yard, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(40.dp))
                    Column {
                        Text("حاسبة زكاة المحاصيل", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("النصاب الافتراضي: 653 كجم تقريباً (خمسة أوسق)", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                    }
                }
            }
        }

        item {
            YaqeenCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { input -> weightText = input.filter { it.isDigit() || it == '.' } },
                        label = { Text("وزن المحصول الصافي (كجم)") },
                        placeholder = { Text("مثال: 1200") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("zakat_weight_input")
                    )

                    Text("طريقة السقي:", style = MaterialTheme.typography.labelLarge, color = extra.subText)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = naturalIrrigation,
                            onClick = { naturalIrrigation = true },
                            label = { Text("سقي طبيعي / مطر (10%)") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !naturalIrrigation,
                            onClick = { naturalIrrigation = false },
                            label = { Text("سقي بآلة / تكلفة (5%)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = if (weightKg >= thresholdKg) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (weightKg >= thresholdKg) extra.goldAccent else extra.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Text(
                        text = if (weightKg == 0.0) "أدخل وزن المحصول لحساب الزكاة"
                        else if (weightKg < thresholdKg) "المحصول لم يبلغ النصاب (653 كجم)"
                        else "مقدار الزكاة الواجب إخراجه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (weightKg >= thresholdKg) {
                        Text(
                            text = "${"%.2f".format(dueKg)} كجم",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "بنسبة ${if (naturalIrrigation) "العُشر (10%)" else "نصف العُشر (5%)"} يوم الحصاد",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.subText
                        )
                    }
                }
            }
        }
    }
}
