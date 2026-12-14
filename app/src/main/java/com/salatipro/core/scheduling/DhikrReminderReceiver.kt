package com.salatipro.core.scheduling

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.salatipro.MainActivity
import com.salatipro.R
import com.salatipro.core.notifications.NotificationHelper
import com.salatipro.domain.model.AuthenticDhikrCatalog
import com.salatipro.domain.model.DhikrAlertStyle
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class DhikrReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.createChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val quietStart = intent.getIntExtra(EXTRA_QUIET_START, -1)
        val quietEnd = intent.getIntExtra(EXTRA_QUIET_END, -1)
        if (quietStart in 0..23 && quietEnd in 0..23 &&
            DhikrReminderScheduler.isQuietHour(LocalTime.now().hour, quietStart, quietEnd)
        ) {
            return
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastSentText = prefs.getString(KEY_LAST_SENT_TEXT, "") ?: ""
        val avoidRepeat = intent.getBooleanExtra(EXTRA_AVOID_REPEAT, true)
        val pool = intent.getStringArrayListExtra(EXTRA_ROTATION_POOL)
            ?.filter { it.isNotBlank() }
            ?: AuthenticDhikrCatalog.ALL.map { it.text }

        // Strictly clean title "اذكر الله" with ZERO app name inserted
        val title = intent.getStringExtra(EXTRA_TITLE)?.takeIf { it.isNotBlank() } ?: "اذكر الله"
        var text = intent.getStringExtra(EXTRA_TEXT)?.takeIf { it.isNotBlank() } ?: ""

        // Enforce non-consecutive repeat rotation dynamically at delivery time
        if (text.isBlank() || (avoidRepeat && text == lastSentText && pool.size > 1)) {
            val candidates = pool.filter { it != lastSentText }
            text = if (candidates.isNotEmpty()) candidates.random() else pool.firstOrNull() ?: "سبحان الله وبحمده"
        }

        // Persist last sent Dhikr & rolling notification history (last 20 entries)
        val stamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val existingHistory = prefs.getString(KEY_HISTORY, "") ?: ""
        val entry = "$stamp • $text"
        val updatedHistory = (listOf(entry) + existingHistory.split("\n").filter { it.isNotBlank() })
            .take(20)
            .joinToString("\n")
        prefs.edit()
            .putString(KEY_LAST_SENT_TEXT, text)
            .putString(KEY_HISTORY, updatedHistory)
            .apply()

        val categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, (System.currentTimeMillis() % 10000).toInt())
        val style = runCatching {
            DhikrAlertStyle.valueOf(intent.getStringExtra(EXTRA_STYLE) ?: DhikrAlertStyle.VIBRATE.name)
        }.getOrDefault(DhikrAlertStyle.VIBRATE)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!categoryId.isNullOrBlank()) {
                putExtra(MainActivity.EXTRA_OPEN_ADHKAR_CATEGORY, categoryId)
            }
        }

        val openIntent = PendingIntent.getActivity(
            context,
            8299 + (categoryId?.hashCode()?.and(0xFF) ?: 0),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setSilent(style == DhikrAlertStyle.SILENT)

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TEXT = "extra_text"
        const val EXTRA_STYLE = "extra_style"
        const val EXTRA_CATEGORY_ID = "extra_category_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_AVOID_REPEAT = "extra_avoid_repeat"
        const val EXTRA_ROTATION_POOL = "extra_rotation_pool"
        const val EXTRA_QUIET_START = "extra_quiet_start"
        const val EXTRA_QUIET_END = "extra_quiet_end"

        const val PREFS_NAME = "salati_dhikr_notif_state"
        const val KEY_LAST_SENT_TEXT = "last_sent_text"
        const val KEY_HISTORY = "notif_history"

        fun readHistory(context: Context): List<String> {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_HISTORY, "") ?: ""
            return raw.split("\n").filter { it.isNotBlank() }
        }
    }
}
