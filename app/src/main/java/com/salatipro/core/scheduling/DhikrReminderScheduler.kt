package com.salatipro.core.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.salatipro.domain.model.AuthenticDhikrCatalog
import com.salatipro.domain.model.DhikrReminderSettings
import java.time.ZonedDateTime

class DhikrReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(config: DhikrReminderSettings) {
        cancelAll()

        val now = ZonedDateTime.now()

        // 1. Varied Rotating Dhikr Reminders (Title strictly "اذكر الله", ZERO app name)
        if (config.enabled) {
            val baseList = AuthenticDhikrCatalog.ALL
                .filter { config.selectedDhikrIds.contains(it.id) }
                .map { it.text }
                .ifEmpty { AuthenticDhikrCatalog.ALL.map { it.text } }

            // Controlled shuffled rotation so consecutive alarms never repeat the same Dhikr
            val orderedPhrases = if (config.randomizeRotation && baseList.size > 1) {
                baseList.shuffled()
            } else {
                baseList
            }
            val poolArrayList = ArrayList(orderedPhrases)

            var scheduled = 0
            var candidate = now.plusHours(config.intervalHours.coerceIn(1, 12).toLong())
            var guard = 0
            var lastChosen = ""

            while (scheduled < config.dailyCount.coerceIn(1, 16) && guard < 48) {
                guard++
                val h = candidate.hour
                if (!isQuietHour(h, config.quietStartHour, config.quietEndHour)) {
                    var phrase = orderedPhrases[scheduled % orderedPhrases.size]
                    if (config.avoidConsecutiveRepeat && phrase == lastChosen && orderedPhrases.size > 1) {
                        phrase = orderedPhrases[(scheduled + 1) % orderedPhrases.size]
                    }
                    lastChosen = phrase

                    val intent = Intent(context, DhikrReminderReceiver::class.java).apply {
                        putExtra(DhikrReminderReceiver.EXTRA_TITLE, "اذكر الله")
                        putExtra(DhikrReminderReceiver.EXTRA_TEXT, phrase)
                        putExtra(DhikrReminderReceiver.EXTRA_STYLE, config.alertStyle.name)
                        putExtra(DhikrReminderReceiver.EXTRA_NOTIFICATION_ID, BASE_REQ_CODE + scheduled)
                        putExtra(DhikrReminderReceiver.EXTRA_AVOID_REPEAT, config.avoidConsecutiveRepeat)
                        putStringArrayListExtra(DhikrReminderReceiver.EXTRA_ROTATION_POOL, poolArrayList)
                        putExtra(DhikrReminderReceiver.EXTRA_QUIET_START, config.quietStartHour)
                        putExtra(DhikrReminderReceiver.EXTRA_QUIET_END, config.quietEndHour)
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        BASE_REQ_CODE + scheduled,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        candidate.toInstant().toEpochMilli(),
                        pi
                    )
                    scheduled++
                }
                candidate = candidate.plusHours(config.intervalHours.coerceIn(1, 12).toLong())
            }
        }

        // 2. Scheduled Adhkar Reading Sessions (Wakeup, Morning, After-Prayer, Evening, Sleep, Personal)
        config.schedules.forEachIndexed { idx, plan ->
            if (!plan.enabled || idx >= MAX_SCHEDULES) return@forEachIndexed
            var target = now
                .withHour(plan.hour.coerceIn(0, 23))
                .withMinute(plan.minute.coerceIn(0, 59))
                .withSecond(0)
                .withNano(0)
            if (!target.isAfter(now)) {
                target = target.plusDays(1)
            }

            val reqCode = SCHEDULE_BASE_REQ_CODE + idx
            val intent = Intent(context, DhikrReminderReceiver::class.java).apply {
                putExtra(DhikrReminderReceiver.EXTRA_TITLE, "اذكر الله")
                putExtra(DhikrReminderReceiver.EXTRA_TEXT, "حان موعد ${plan.titleArabic} — اضغط لفتح الورد")
                putExtra(DhikrReminderReceiver.EXTRA_STYLE, config.alertStyle.name)
                putExtra(DhikrReminderReceiver.EXTRA_CATEGORY_ID, plan.categoryId)
                putExtra(DhikrReminderReceiver.EXTRA_NOTIFICATION_ID, reqCode)
                putExtra(DhikrReminderReceiver.EXTRA_AVOID_REPEAT, false)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                target.toInstant().toEpochMilli(),
                pi
            )
        }
    }

    fun cancelAll() {
        for (i in 0 until 16) {
            cancelRequest(BASE_REQ_CODE + i)
        }
        for (i in 0 until MAX_SCHEDULES) {
            cancelRequest(SCHEDULE_BASE_REQ_CODE + i)
        }
    }

    private fun cancelRequest(reqCode: Int) {
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            Intent(context, DhikrReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    companion object {
        private const val BASE_REQ_CODE = 8200
        private const val SCHEDULE_BASE_REQ_CODE = 8300
        private const val MAX_SCHEDULES = 24

        fun isQuietHour(hour: Int, start: Int, end: Int): Boolean {
            if (start == end) return false
            return if (start < end) hour in start until end
            else hour >= start || hour < end
        }

        fun selectNonRepeatingDhikr(pool: List<String>, lastSent: String): String {
            val clean = pool.filter { it.isNotBlank() }
            if (clean.isEmpty()) return "سبحان الله وبحمده"
            if (clean.size == 1) return clean.first()
            return clean.firstOrNull { it != lastSent } ?: clean.first()
        }
    }
}
