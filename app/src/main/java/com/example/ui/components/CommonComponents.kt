package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioNowPlaying
import com.example.model.YaqeenRoute
import com.example.ui.theme.LocalYaqeenColors
import com.example.ui.theme.YaqeenGold

/**
 * Custom crisp switch used across ALL pages:
 * Clear gray with strong border when OFF, vivid Emerald (#10B981) when ON.
 */
@Composable
fun YaqeenSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "yaqeen_switch"
) {
    val extra = LocalYaqeenColors.current
    val trackColor = if (checked) extra.switchOnTrack else extra.switchOffTrack
    val borderColor = if (checked) extra.switchOnTrack else extra.switchOffBorder

    Box(
        modifier = modifier
            .testTag(testTag)
            .size(width = 52.dp, height = 48.dp)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(trackColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterStart else Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/**
 * Fixed top bar with statusBarsPadding.
 * Points counter ONLY appears at top-left inside Games & Store for signed-in users.
 */
@Composable
fun YaqeenAppHeader(
    title: String,
    showBackButton: Boolean,
    showPointsBadge: Boolean,
    points: Long,
    unreadNotificationsCount: Int,
    onMenuOrBack: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPointsClick: () -> Unit
) {
    val extra = LocalYaqeenColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMenuOrBack,
                    modifier = Modifier.testTag(if (showBackButton) "header_back_button" else "header_menu_button")
                ) {
                    Icon(
                        imageVector = if (showBackButton) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Menu,
                        contentDescription = if (showBackButton) "رجوع" else "القائمة الجانبية",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                )

                if (showPointsBadge) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, extra.goldAccent),
                        modifier = Modifier
                            .clickable(onClick = onPointsClick)
                            .padding(end = 4.dp)
                            .testTag("header_points_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stars,
                                contentDescription = "النقاط",
                                tint = extra.goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$points",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("header_notifications_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "الإشعارات",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        if (unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(extra.border.copy(alpha = 0.65f))
            )
        }
    }
}

/**
 * Floating 5-tab BottomNav with raised emerald/gold center Games button.
 */
@Composable
fun YaqeenBottomNav(
    currentRoute: YaqeenRoute,
    onNavigate: (YaqeenRoute) -> Unit
) {
    val extra = LocalYaqeenColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = "الرئيسية",
                    icon = Icons.Rounded.Home,
                    selected = currentRoute == YaqeenRoute.HOME,
                    onClick = { onNavigate(YaqeenRoute.HOME) },
                    modifier = Modifier.weight(1f).testTag("nav_home")
                )
                BottomNavItem(
                    label = "يومي",
                    icon = Icons.Rounded.CalendarToday,
                    selected = currentRoute == YaqeenRoute.DAILY_PLAN,
                    onClick = { onNavigate(YaqeenRoute.DAILY_PLAN) },
                    modifier = Modifier.weight(1f).testTag("nav_daily")
                )
                Spacer(modifier = Modifier.width(68.dp))
                BottomNavItem(
                    label = "المصحف",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    selected = currentRoute == YaqeenRoute.MUSHAF || currentRoute == YaqeenRoute.SURAHS,
                    onClick = { onNavigate(YaqeenRoute.MUSHAF) },
                    modifier = Modifier.weight(1f).testTag("nav_mushaf")
                )
                BottomNavItem(
                    label = "الإعدادات",
                    icon = Icons.Rounded.Settings,
                    selected = currentRoute == YaqeenRoute.SETTINGS,
                    onClick = { onNavigate(YaqeenRoute.SETTINGS) },
                    modifier = Modifier.weight(1f).testTag("nav_settings")
                )
            }
        }

        // Raised center emerald/gold Games button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-16).dp)
                .size(62.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(extra.heroStart, extra.heroEnd)
                    )
                )
                .border(2.5.dp, YaqeenGold, CircleShape)
                .clickable { onNavigate(YaqeenRoute.GAME_HUB) }
                .testTag("nav_games"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = "واحة ألعاب يقين",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "الألعاب",
                    color = YaqeenGold,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (selected) MaterialTheme.colorScheme.primary else LocalYaqeenColors.current.subText
    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

/**
 * Persistent mini audio player bar positioned above BottomNav.
 */
@Composable
fun MiniAudioPlayerBar(
    nowPlaying: AudioNowPlaying,
    skipSeconds: Int,
    onTogglePlay: () -> Unit,
    onSkipBack: () -> Unit,
    onSkipForward: () -> Unit,
    onClose: () -> Unit,
    onExpand: () -> Unit
) {
    val extra = LocalYaqeenColors.current
    AnimatedVisibility(
        visible = nowPlaying.title.isNotBlank(),
        enter = slideInVertically { it },
        exit = slideOutVertically { it }
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, extra.border),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .clickable(onClick = onExpand)
                .testTag("mini_audio_bar")
        ) {
            Column {
                if (!nowPlaying.isLiveRadio && nowPlaying.durationMs > 0L) {
                    val progress = (nowPlaying.positionMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(2.5.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = extra.border.copy(alpha = 0.4f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nowPlaying.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = nowPlaying.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.subText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (nowPlaying.sleepTimerRemainingSec > 0) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = extra.goldAccent, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "${nowPlaying.sleepTimerRemainingSec / 60} د",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.goldAccent
                                )
                            }
                        }
                    }
                    if (!nowPlaying.isLiveRadio) {
                        IconButton(onClick = onSkipBack) {
                            Icon(Icons.Rounded.FastRewind, contentDescription = "رجوع $skipSeconds ثانية", modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.testTag("mini_audio_toggle")
                    ) {
                        Icon(
                            imageVector = if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (nowPlaying.isPlaying) "إيقاف" else "تشغيل",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    if (!nowPlaying.isLiveRadio) {
                        IconButton(onClick = onSkipForward) {
                            Icon(Icons.Rounded.FastForward, contentDescription = "تقديم $skipSeconds ثانية", modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق المشغل", modifier = Modifier.size(18.dp), tint = extra.subText)
                    }
                }
            }
        }
    }
}

@Composable
fun YaqeenCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val extra = LocalYaqeenColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, extra.border),
        shadowElevation = if (extra.isDark) 0.dp else 2.dp
    ) {
        content()
    }
}
