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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Filter2
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.GameAndStoreCatalog
import com.example.model.GameModeId
import com.example.model.QuizCategory
import com.example.model.QuizQuestion
import com.example.model.StoreCategory
import com.example.model.StoreItem
import com.example.model.TaskProgressDoc
import com.example.model.UserProfileDoc
import com.example.model.YaqeenRoute
import com.example.data.local.YaqeenPreferences
import com.example.ui.components.YaqeenCard
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold
import com.example.util.PrayerTimeCalculator
import com.example.viewmodel.ActiveQuizConfig
import com.example.viewmodel.YaqeenViewModel
import kotlinx.coroutines.delay

@Composable
fun GameHubScreen(
    vm: YaqeenViewModel,
    prefs: YaqeenPreferences,
    unlockedIds: Set<String>,
    isSignedIn: Boolean,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val today = PrayerTimeCalculator.todayDateKey()
    val dailyLimit = if (unlockedIds.contains("feat_extra_round")) 4 else 3
    val usedToday = if (prefs.dailyRoundsDateKey == today) prefs.dailyRoundsPlayed else 0
    var selectedCategory by remember { mutableStateOf(QuizCategory.ALL) }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp, end = 14.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(32.dp))
                        Text("واحة ألعاب يقين", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(
                        text = if (isSignedIn) "جولات اليوم: $usedToday / $dailyLimit • المرحلة الحالية: ${prefs.endlessCurrentStage}"
                        else "تصفح والعب كضيف — سجّل الدخول بحساب جوجل لحفظ النقاط وفتح المتجر",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Button(
                        onClick = { vm.navigateTo(YaqeenRoute.STORE) },
                        colors = ButtonDefaults.buttonColors(containerColor = YaqeenGold, contentColor = Color(0xFF1A1403)),
                        modifier = Modifier.testTag("games_open_store_btn")
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("المتجر والمهام", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuizCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.arabicName) }
                    )
                }
            }
        }

        items(GameModeId.entries) { mode ->
            val locked = mode.storeItemId != null && !unlockedIds.contains(mode.storeItemId)
            YaqeenCard(
                onClick = { vm.startQuiz(mode, selectedCategory, prefs.endlessCurrentStage) },
                modifier = Modifier.testTag("game_mode_${mode.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (locked) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (locked) Icons.Rounded.Lock
                            else when (mode) {
                                GameModeId.ENDLESS_STAGES -> Icons.Rounded.EmojiEvents
                                GameModeId.PILLARS_ORDER -> Icons.Rounded.Extension
                                else -> Icons.Rounded.SportsEsports
                            },
                            contentDescription = null,
                            tint = if (locked) extra.subText else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(mode.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(mode.description, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                        if (locked) {
                            Text("يُفتح من المتجر مقابل ${mode.storePrice} نقطة", style = MaterialTheme.typography.labelSmall, color = extra.goldAccent, fontWeight = FontWeight.Bold)
                        } else if (mode == GameModeId.ENDLESS_STAGES) {
                            val isBoss = prefs.endlessCurrentStage % 5 == 0
                            Text(
                                if (isBoss) "المرحلة ${prefs.endlessCurrentStage} • مرحلة زعيم!" else "ابدأ من المرحلة ${prefs.endlessCurrentStage}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Icon(
                        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (locked) extra.subText else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun QuizPlayScreen(
    vm: YaqeenViewModel,
    config: ActiveQuizConfig,
    prefs: YaqeenPreferences,
    bottomPadding: PaddingValues
) {
    when (config.mode) {
        GameModeId.PILLARS_ORDER -> OrderingPuzzlePlay(vm, bottomPadding)
        GameModeId.FAITH_MEMORY -> MemoryGamePlay(vm, bottomPadding)
        else -> StandardQuizPlay(vm, config, prefs, bottomPadding)
    }
}

@Composable
private fun StandardQuizPlay(
    vm: YaqeenViewModel,
    config: ActiveQuizConfig,
    prefs: YaqeenPreferences,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    val isEndless = config.mode == GameModeId.ENDLESS_STAGES
    val isBossStage = isEndless && (config.stageNumber % 5 == 0)

    val questions = remember(config) {
        val base = GameAndStoreCatalog.quizQuestions.filter { q ->
            val catOk = config.category == QuizCategory.ALL || q.category == config.category
            when (config.mode) {
                GameModeId.TRUE_FALSE -> q.isTrueFalse
                GameModeId.COMPLETE_VERSE -> q.isVerseCompletion
                GameModeId.GUESS_CLUES -> q.clues.isNotEmpty()
                else -> !q.isTrueFalse && catOk
            }
        }.ifEmpty { GameAndStoreCatalog.quizQuestions.filter { !it.isTrueFalse } }

        val targetCount = if (isEndless) {
            if (isBossStage) 8 else (4 + (config.stageNumber / 2)).coerceIn(4, 12)
        } else 5
        base.shuffled().take(targetCount.coerceAtMost(base.size))
    }

    var qIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var answeredIndex by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }
    var cluesShown by remember { mutableIntStateOf(1) }
    var hiddenOptions by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var freezeSeconds by remember { mutableIntStateOf(0) }

    val currentQ: QuizQuestion? = questions.getOrNull(qIdx)
    val baseTimeSec = remember(qIdx, config.stageNumber, currentQ) {
        val diffBonus = (currentQ?.difficulty ?: 1) * 2
        if (isEndless) (10 + diffBonus + if (isBossStage) 2 else 0).coerceIn(10, 22)
        else (10 + diffBonus).coerceIn(10, 18)
    }
    var remainingSec by remember(qIdx) { mutableIntStateOf(baseTimeSec) }

    // Per-question countdown timer
    LaunchedEffect(qIdx, finished, answeredIndex) {
        if (finished || answeredIndex != null || currentQ == null) return@LaunchedEffect
        remainingSec = baseTimeSec
        while (remainingSec > 0 && answeredIndex == null && !finished) {
            delay(1000L)
            if (freezeSeconds > 0) {
                freezeSeconds--
            } else {
                remainingSec--
            }
        }
        if (remainingSec == 0 && answeredIndex == null && !finished) {
            answeredIndex = -1 // timed out
            streak = 0
        }
    }

    if (finished || currentQ == null) {
        val nextStage = if (isEndless) config.stageNumber + 1 else null
        LaunchedEffect(Unit) {
            vm.recordQuizRoundComplete(config.mode, score, bestStreak, nextStage)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .padding(bottom = bottomPadding.calculateBottomPadding()),
            contentAlignment = Alignment.Center
        ) {
            YaqeenCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = YaqeenGold, modifier = Modifier.size(60.dp))
                    Text("انتهت الجولة!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("النقاط المكتسبة: +$score", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("أفضل سلسلة إجابات صحيحة: $bestStreak", style = MaterialTheme.typography.bodyMedium, color = extra.subText)
                    if (isEndless) {
                        Text("أتممت المرحلة ${config.stageNumber} — استعد للمرحلة ${config.stageNumber + 1}", color = extra.goldAccent, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { vm.navigateTo(YaqeenRoute.GAME_HUB) }) { Text("العودة للألعاب") }
                        Button(onClick = {
                            vm.startQuiz(config.mode, config.category, if (isEndless) config.stageNumber + 1 else 1)
                        }) {
                            Text(if (isEndless) "المرحلة التالية" else "جولة جديدة")
                        }
                    }
                }
            }
        }
        return
    }

    val free5050 = !prefs.freeLifelinesUsed.contains("5050")
    val freeFreeze = !prefs.freeLifelinesUsed.contains("freeze")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .padding(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        if (isBossStage) "زعيم ${config.stageNumber} • ${qIdx + 1}/${questions.size}"
                        else "${config.mode.arabicName} • ${qIdx + 1}/${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    color = if (freezeSeconds > 0) Color(0xFF0EA5E9) else if (remainingSec <= 4) Color(0xFFD64545) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            if (freezeSeconds > 0) Icons.Rounded.AcUnit else Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (freezeSeconds > 0 || remainingSec <= 4) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            if (freezeSeconds > 0) "مجمّد ${freezeSeconds}ث" else "${remainingSec}ث",
                            color = if (freezeSeconds > 0 || remainingSec <= 4) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (remainingSec.toFloat() / baseTimeSec.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = if (remainingSec <= 4) Color(0xFFD64545) else MaterialTheme.colorScheme.primary
            )

            YaqeenCard {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        currentQ.prompt,
                        fontFamily = AmiriQuranFamily,
                        fontSize = 23.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (currentQ.clues.isNotEmpty() && config.mode == GameModeId.GUESS_CLUES) {
                        currentQ.clues.take(cluesShown).forEachIndexed { idx, clue ->
                            Text("تلميح ${idx + 1}: $clue", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        if (cluesShown < currentQ.clues.size && answeredIndex == null) {
                            TextButton(onClick = { cluesShown++ }) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إظهار تلميح إضافي")
                            }
                        }
                    }
                }
            }

            currentQ.options.forEachIndexed { idx, opt ->
                if (hiddenOptions.contains(idx)) return@forEachIndexed
                val isSelected = answeredIndex == idx
                val isCorrect = idx == currentQ.correctIndex
                val bg = when {
                    answeredIndex == null -> MaterialTheme.colorScheme.surface
                    isCorrect -> Color(0xFF10B981)
                    isSelected -> Color(0xFFD64545)
                    else -> MaterialTheme.colorScheme.surface
                }
                val fg = when {
                    answeredIndex != null && (isCorrect || isSelected) -> Color.White
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    color = bg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, if (answeredIndex != null && isCorrect) Color(0xFF10B981) else extra.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = answeredIndex == null) {
                            answeredIndex = idx
                            if (idx == currentQ.correctIndex) {
                                streak++
                                if (streak > bestStreak) bestStreak = streak
                                score += 15 + (remainingSec)
                            } else {
                                streak = 0
                            }
                        }
                        .testTag("quiz_option_$idx")
                ) {
                    Text(
                        opt,
                        color = fg,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (answeredIndex != null) {
                if (currentQ.explanation.isNotBlank()) {
                    Text("معلومة: ${currentQ.explanation}", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                }
                Button(
                    onClick = {
                        if (qIdx + 1 < questions.size) {
                            qIdx++
                            answeredIndex = null
                            hiddenOptions = emptySet()
                            cluesShown = 1
                            freezeSeconds = 0
                        } else {
                            finished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("quiz_next_button")
                ) {
                    Text(if (qIdx + 1 < questions.size) "السؤال التالي" else "عرض النتيجة")
                }
            }
        }

        // Bottom Lifelines Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (answeredIndex == null && currentQ.options.size >= 4 && hiddenOptions.isEmpty()) {
                        vm.consumeLifeline("5050", 25) {
                            val wrong = currentQ.options.indices.filter { it != currentQ.correctIndex }.shuffled().take(2)
                            hiddenOptions = wrong.toSet()
                        }
                    }
                },
                enabled = answeredIndex == null && currentQ.options.size >= 4,
                modifier = Modifier.weight(1f).testTag("lifeline_5050")
            ) {
                Icon(Icons.Rounded.Filter2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (free5050) "50/50 (مجاني)" else "50/50 (25 ن)", maxLines = 1, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = {
                    if (answeredIndex == null && freezeSeconds == 0) {
                        vm.consumeLifeline("freeze", 20) {
                            freezeSeconds = 8
                        }
                    }
                },
                enabled = answeredIndex == null,
                modifier = Modifier.weight(1f).testTag("lifeline_freeze")
            ) {
                Icon(Icons.Rounded.AcUnit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (freeFreeze) "تجميد (مجاني)" else "تجميد (20 ن)", maxLines = 1, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun OrderingPuzzlePlay(vm: YaqeenViewModel, bottomPadding: PaddingValues) {
    val puzzle = remember { GameAndStoreCatalog.orderingPuzzles.random() }
    val pool = remember(puzzle) { mutableStateListOf<String>().apply { addAll(puzzle.itemsInCorrectOrder.shuffled()) } }
    val chosen = remember(puzzle) { mutableStateListOf<String>() }
    var checkedResult by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(puzzle.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("اضغط على العناصر بالترتيب الصحيح:", color = LocalYaqeenColors.current.subText)

        YaqeenCard {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ترتيبك الحالي:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                if (chosen.isEmpty()) Text("لم تختر بعد", color = LocalYaqeenColors.current.subText)
                chosen.forEachIndexed { idx, item ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable(enabled = checkedResult == null) {
                            chosen.remove(item)
                            pool.add(item)
                        }
                    ) {
                        Text("${idx + 1}. $item", fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        pool.toList().forEach { item ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LocalYaqeenColors.current.border),
                modifier = Modifier.fillMaxWidth().clickable(enabled = checkedResult == null) {
                    pool.remove(item)
                    chosen.add(item)
                }
            ) {
                Text(item, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Medium)
            }
        }

        if (chosen.size == puzzle.itemsInCorrectOrder.size && checkedResult == null) {
            Button(
                onClick = {
                    val ok = chosen.toList() == puzzle.itemsInCorrectOrder
                    checkedResult = ok
                    if (ok) vm.recordQuizRoundComplete(GameModeId.PILLARS_ORDER, 45, 4)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("تحقق من الترتيب") }
        }

        checkedResult?.let { ok ->
            Text(
                if (ok) "إجابة صحيحة! أحسنت (+45 نقطة)" else "ترتيب غير مطابق، الصحيح: ${puzzle.itemsInCorrectOrder.joinToString(" ← ")}",
                color = if (ok) Color(0xFF10B981) else Color(0xFFD64545),
                fontWeight = FontWeight.Bold
            )
            Button(onClick = { vm.navigateTo(YaqeenRoute.GAME_HUB) }, modifier = Modifier.fillMaxWidth()) {
                Text("العودة لواحة الألعاب")
            }
        }
    }
}

@Composable
private fun MemoryGamePlay(vm: YaqeenViewModel, bottomPadding: PaddingValues) {
    val cards = remember {
        GameAndStoreCatalog.memoryPairs.take(4).flatMapIndexed { idx, (a, b) ->
            listOf(idx to a, idx to b)
        }.shuffled()
    }
    var firstIdx by remember { mutableStateOf<Int?>(null) }
    var secondIdx by remember { mutableStateOf<Int?>(null) }
    val matchedPairs = remember { mutableStateListOf<Int>() }
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(firstIdx, secondIdx) {
        if (firstIdx != null && secondIdx != null) {
            delay(650)
            if (cards[firstIdx!!].first == cards[secondIdx!!].first) {
                matchedPairs.add(cards[firstIdx!!].first)
                if (matchedPairs.size == 4 && !completed) {
                    completed = true
                    vm.recordQuizRoundComplete(GameModeId.FAITH_MEMORY, 50, 4)
                }
            }
            firstIdx = null
            secondIdx = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("الذاكرة الإيمانية", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("طابق كل سورة بلقبها أو فضلها (${matchedPairs.size}/4)", color = LocalYaqeenColors.current.subText)

        cards.chunked(2).forEachIndexed { rIdx, rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEachIndexed { cIdx, (pairId, label) ->
                    val globalIdx = rIdx * 2 + cIdx
                    val isMatched = matchedPairs.contains(pairId)
                    val isRevealed = isMatched || firstIdx == globalIdx || secondIdx == globalIdx
                    Surface(
                        color = if (isMatched) Color(0xFF10B981) else if (isRevealed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, if (isRevealed) MaterialTheme.colorScheme.primary else LocalYaqeenColors.current.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .clickable(enabled = !isRevealed && secondIdx == null) {
                                if (firstIdx == null) firstIdx = globalIdx else secondIdx = globalIdx
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = if (isRevealed) label else "؟",
                                fontFamily = AmiriQuranFamily,
                                fontSize = if (isRevealed) 18.sp else 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMatched) Color.White else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        if (completed) {
            Button(onClick = { vm.navigateTo(YaqeenRoute.GAME_HUB) }, modifier = Modifier.fillMaxWidth()) {
                Text("رائع (+50 نقطة) — العودة للألعاب")
            }
        }
    }
}

@Composable
fun StoreScreen(
    vm: YaqeenViewModel,
    profile: UserProfileDoc?,
    unlockedIds: Set<String>,
    taskProgress: List<TaskProgressDoc>,
    isSignedIn: Boolean,
    bottomPadding: PaddingValues
) {
    val extra = LocalYaqeenColors.current
    var tabIdx by remember { mutableIntStateOf(0) }
    var previewItem by remember { mutableStateOf<StoreItem?>(null) }
    val today = PrayerTimeCalculator.todayDateKey()

    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = bottomPadding.calculateBottomPadding())
    ) {
        TabRow(selectedTabIndex = tabIdx) {
            Tab(
                selected = tabIdx == 0,
                onClick = { tabIdx = 0 },
                modifier = Modifier.testTag("store_tab_items"),
                text = { Text("المتجر (6 أقسام)", fontWeight = if (tabIdx == 0) FontWeight.Bold else FontWeight.Medium) }
            )
            Tab(
                selected = tabIdx == 1,
                onClick = { tabIdx = 1 },
                modifier = Modifier.testTag("store_tab_tasks"),
                text = { Text("المهام والمكافآت", fontWeight = if (tabIdx == 1) FontWeight.Bold else FontWeight.Medium) }
            )
        }

        if (!isSignedIn) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(14.dp)
            ) {
                Text(
                    "أنت تتصفح كضيف. سجّل الدخول بحساب جوجل من الإعدادات أو حسابي لاكتساب النقاط والشراء واستلام المكافآت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (tabIdx == 0) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                StoreCategory.entries.forEach { cat ->
                    val itemsInCat = GameAndStoreCatalog.storeItems.filter { it.category == cat }
                    item(key = "cat_header_${cat.id}") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("${itemsInCat.size} عناصر", style = MaterialTheme.typography.labelSmall, color = extra.subText)
                            }
                        }
                    }

                    items(itemsInCat, key = { it.id }) { item ->
                        val owned = unlockedIds.contains(item.id)
                        val accent = Color(item.accentHex)
                        YaqeenCard {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.16f)).border(1.5.dp, accent, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (owned) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = accent
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (item.seasonTag.isNotBlank()) {
                                                Surface(color = extra.goldAccent.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                                    Text(item.seasonTag, style = MaterialTheme.typography.labelSmall, color = extra.goldAccent, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                            }
                                        }
                                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                                        Text("يظهر في: ${item.previewLocation}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(onClick = { previewItem = item }) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("معاينة")
                                    }
                                    Button(
                                        onClick = { vm.purchaseItem(item) },
                                        enabled = !owned,
                                        modifier = Modifier.weight(1f).testTag("store_buy_${item.id}")
                                    ) {
                                        if (owned) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("مفتوح في حسابك")
                                        } else {
                                            Icon(Icons.Rounded.Stars, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("فتح بـ ${item.price} نقطة")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val dailyTasks = remember(today) { GameAndStoreCatalog.dailyTasksForDate(today) }
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text("المهام اليومية (تتجدد كل يوم)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                items(dailyTasks, key = { it.key }) { task ->
                    val doc = taskProgress.firstOrNull { it.taskKey == task.key && it.dateKey == today }
                    val prog = if (task.key == "daily_login") 1 else (doc?.progress?.toInt() ?: 0)
                    val claimed = doc?.claimed ?: false
                    TaskRowCard(task.title, task.description, prog, task.target, task.reward, claimed) {
                        vm.claimTask(task.key)
                    }
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("إنجازات يقين الدائمة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = extra.goldAccent)
                }
                items(GameAndStoreCatalog.achievementTasks, key = { it.key }) { task ->
                    val doc = taskProgress.firstOrNull { it.taskKey == task.key && it.dateKey == "ach" }
                    val prog = doc?.progress?.toInt() ?: 0
                    val claimed = doc?.claimed ?: false
                    TaskRowCard(task.title, task.description, prog, task.target, task.reward, claimed) {
                        vm.claimTask(task.key)
                    }
                }
            }
        }
    }

    previewItem?.let { item ->
        AlertDialog(
            onDismissRequest = { previewItem = null },
            title = { Text("معاينة: ${item.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(Color(item.accentHex), Color(item.accentHex).copy(alpha = 0.55f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.title, color = Color.White, fontFamily = AmiriQuranFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(item.description)
                    Text("القسم: ${item.category.arabicName}\nمكان الاستخدام: ${item.previewLocation}\nالسعر: ${item.price} نقطة", style = MaterialTheme.typography.bodySmall, color = extra.subText)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = item
                    previewItem = null
                    vm.purchaseItem(target)
                }) { Text("فتح الآن") }
            },
            dismissButton = { TextButton(onClick = { previewItem = null }) { Text("إغلاق") } }
        )
    }
}

@Composable
private fun TaskRowCard(
    title: String,
    desc: String,
    progress: Int,
    target: Int,
    reward: Int,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val extra = LocalYaqeenColors.current
    val ready = progress >= target && !claimed
    YaqeenCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = if (claimed) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = extra.subText)
                    }
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text("+$reward", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            LinearProgressIndicator(
                progress = { (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$progress / $target", style = MaterialTheme.typography.labelSmall, color = extra.subText)
                Button(
                    onClick = onClaim,
                    enabled = ready,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(if (claimed) "تم الاستلام" else if (ready) "استلام المكافأة" else "قيد الإنجاز")
                }
            }
        }
    }
}
