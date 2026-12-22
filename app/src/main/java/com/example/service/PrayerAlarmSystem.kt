package com.example.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.MuezzinCatalog
import com.example.model.ComputedPrayer
import com.example.model.PrayerType
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.YaqeenGold
import com.example.ui.theme.YaqeenTheme
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

object PrayerAlarmScheduler {
    const val CHANNEL_ADHAN = "yaqeen_adhan_channel"
    const val CHANNEL_PRE_PRAYER = "yaqeen_pre_prayer_channel"
    const val CHANNEL_REMINDERS = "yaqeen_reminders_channel"

    const val ACTION_PRE_PRAYER = "com.example.yaqeen.PRE_PRAYER"
    const val ACTION_ADHAN = "com.example.yaqeen.ADHAN"
    const val ACTION_REMINDER = "com.example.yaqeen.REMINDER"
    const val EXTRA_PRAYER_KEY = "prayer_key"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ADHAN, "الأذان ومواقيت الصلاة", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "تنبيهات دخول وقت الصلاة وشاشة الأذان"
                enableVibration(true)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PRE_PRAYER, "تذكير قبل الصلاة بـ 5 دقائق", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "تنبيه لطيف ونطق صوتي عربي قبل موعد كل صلاة بـ 5 دقائق"
                enableVibration(true)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, "الأذكار والتذكيرات الإسلامية", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "منبهات الأذكار وصلِّ على محمد ﷺ وختم القرآن"
            }
        )
    }

    fun scheduleDailyPrayers(context: Context, prayers: List<ComputedPrayer>) {
        ensureNotificationChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()

        prayers.forEachIndexed { idx, p ->
            // 5-min pre-prayer alert
            val preCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, p.hour)
                set(Calendar.MINUTE, p.minute)
                set(Calendar.SECOND, 0)
                add(Calendar.MINUTE, -5)
                if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            val preIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_PRE_PRAYER
                putExtra(EXTRA_PRAYER_KEY, p.prayer.key)
            }
            val prePi = PendingIntent.getBroadcast(
                context,
                1000 + idx,
                preIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setExactSafe(alarmManager, preCal.timeInMillis, prePi)

            // Exact prayer time Adhan (except sunrise which gets chime notification)
            val adhanCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, p.hour)
                set(Calendar.MINUTE, p.minute)
                set(Calendar.SECOND, 0)
                if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            val adhanIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_ADHAN
                putExtra(EXTRA_PRAYER_KEY, p.prayer.key)
            }
            val adhanPi = PendingIntent.getBroadcast(
                context,
                2000 + idx,
                adhanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setExactSafe(alarmManager, adhanCal.timeInMillis, adhanPi)
        }
    }

    private fun setExactSafe(am: AlarmManager, triggerMs: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            }
        } catch (_: SecurityException) {
            am.set(AlarmManager.RTC_WAKEUP, triggerMs, pi)
        }
    }

    fun triggerPrePrayerAlertNow(context: Context, prayer: PrayerType) {
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openPi = PendingIntent.getActivity(
            context,
            901,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_PRE_PRAYER)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("تذكير قبل الصلاة بـ 5 دقائق")
            .setContentText(prayer.ttsPhrase)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .build()
        nm.notify(prayer.ordinal + 500, notification)

        // Gentle chime + Arabic TTS speech
        try {
            val tone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(context, tone)?.play()
        } catch (_: Exception) {
        }
        speakArabic(context, prayer.ttsPhrase)
    }

    fun speakArabic(context: Context, phrase: String) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("ar", "EG"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale("ar", "SA"))
                }
                tts?.setSpeechRate(0.92f)
                tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "yaqeen_tts_${System.currentTimeMillis()}")
            }
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerAlarmScheduler.ensureNotificationChannels(context)
        val prayerKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY)
        val prayer = PrayerType.entries.firstOrNull { it.key == prayerKey } ?: PrayerType.FAJR
        when (intent.action) {
            PrayerAlarmScheduler.ACTION_PRE_PRAYER -> {
                PrayerAlarmScheduler.triggerPrePrayerAlertNow(context, prayer)
            }
            PrayerAlarmScheduler.ACTION_ADHAN -> {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val fullIntent = Intent(context, AdhanFullscreenActivity::class.java).apply {
                    putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY, prayer.key)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                val fullPi = PendingIntent.getActivity(
                    context,
                    777 + prayer.ordinal,
                    fullIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notif = NotificationCompat.Builder(context, PrayerAlarmScheduler.CHANNEL_ADHAN)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("حان الآن وقت ${prayer.arabicName}")
                    .setContentText("حيّ على الصلاة • حيّ على الفلاح")
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setFullScreenIntent(fullPi, true)
                    .setAutoCancel(true)
                    .build()
                nm.notify(prayer.ordinal + 700, notif)
            }
            PrayerAlarmScheduler.ACTION_REMINDER -> {
                val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_TITLE) ?: "تذكير من يقين"
                val body = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_BODY) ?: "ألا بذكر الله تطمئن القلوب"
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val notif = NotificationCompat.Builder(context, PrayerAlarmScheduler.CHANNEL_REMINDERS)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setAutoCancel(true)
                    .build()
                nm.notify((System.currentTimeMillis() % 10000).toInt(), notif)
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            PrayerAlarmScheduler.ensureNotificationChannels(context)
        }
    }
}

class AdhanFullscreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        val prayerKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY)
        val prayer = PrayerType.entries.firstOrNull { it.key == prayerKey } ?: PrayerType.FAJR

        setContent {
            YaqeenTheme(darkTheme = true) {
                AdhanFullscreenContent(prayer = prayer, onDismiss = { finish() })
            }
        }
    }
}

@Composable
private fun AdhanFullscreenContent(prayer: PrayerType, onDismiss: () -> Unit) {
    var lyricIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4200L)
            lyricIdx = (lyricIdx + 1) % MuezzinCatalog.adhanLyrics.size
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF031711), Color(0xFF064E3B), Color(0xFF020B08))))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = "الأذان",
                tint = YaqeenGold,
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "حان الآن وقت صلاة ${prayer.arabicName}",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = MuezzinCatalog.adhanLyrics[lyricIdx],
                fontFamily = AmiriQuranFamily,
                fontSize = 30.sp,
                lineHeight = 46.sp,
                color = YaqeenGold,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = YaqeenGold, contentColor = Color(0xFF1A1403))
            ) {
                Text("إغلاق شاشة الأذان", fontWeight = FontWeight.Bold)
            }
        }
    }
}
