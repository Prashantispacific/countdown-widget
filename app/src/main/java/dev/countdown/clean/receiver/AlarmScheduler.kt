package dev.countdown.clean.receiver

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import dev.countdown.clean.MainActivity
import dev.countdown.clean.R
import dev.countdown.clean.data.CountdownRepository
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.util.TimeCalculator
import dev.countdown.clean.widget.WidgetUpdater
import java.time.LocalDate
import java.time.ZoneId

object AlarmScheduler {

    const val ACTION_EVENT_REMINDER = "dev.countdown.clean.ACTION_EVENT_REMINDER"
    const val ACTION_MIDNIGHT_TICK = "dev.countdown.clean.ACTION_MIDNIGHT_TICK"
    const val EXTRA_EVENT_ID = "extra_event_id"
    const val CHANNEL_ID = "countdown_reminders"

    fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Countdown Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for upcoming countdown milestones"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleAll(context: Context) {
        scheduleMidnightWidgetRefresh(context)
        val events = CountdownRepository.get(context).events.value
        for (event in events) {
            scheduleEventReminder(context, event)
        }
    }

    fun scheduleEventReminder(context: Context, event: CountdownEvent) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_EVENT_REMINDER
            putExtra(EXTRA_EVENT_ID, event.id)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            event.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (event.reminderMinutesBefore < 0) {
            alarmManager.cancel(pi)
            return
        }

        val effectiveTarget = TimeCalculator.nextEffectiveTarget(event.targetEpochMillis, event.recurrence)
        val triggerAt = effectiveTarget - event.reminderMinutesBefore * 60_000L
        if (triggerAt <= System.currentTimeMillis()) {
            alarmManager.cancel(pi)
            return
        }

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun scheduleMidnightWidgetRefresh(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_MIDNIGHT_TICK
        }
        val pi = PendingIntent.getBroadcast(
            context,
            99_001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextMidnight = LocalDate.now()
            .plusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli() + 2_000L

        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, nextMidnight, pi)
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            AlarmScheduler.ACTION_MIDNIGHT_TICK -> {
                WidgetUpdater.updateAll(context)
                AlarmScheduler.scheduleMidnightWidgetRefresh(context)
            }
            AlarmScheduler.ACTION_EVENT_REMINDER -> {
                val eventId = intent.getLongExtra(AlarmScheduler.EXTRA_EVENT_ID, -1L)
                val event = CountdownRepository.get(context).getEvent(eventId) ?: return
                showReminderNotification(context, event)
                // Reschedule if recurring
                AlarmScheduler.scheduleEventReminder(context, event)
            }
        }
    }

    private fun showReminderNotification(context: Context, event: CountdownEvent) {
        AlarmScheduler.ensureNotificationChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            event.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(event.title)
            .setContentText("Countdown reminder • ${TimeCalculator.formatTargetDate(event.targetEpochMillis)}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(event.id.toInt(), notification)
    }
}

class SystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WidgetUpdater.updateAll(context)
        AlarmScheduler.scheduleAll(context)
    }
}
