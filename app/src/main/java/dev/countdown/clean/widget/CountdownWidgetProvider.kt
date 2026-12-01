package dev.countdown.clean.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import dev.countdown.clean.MainActivity
import dev.countdown.clean.R
import dev.countdown.clean.data.CountdownRepository
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.util.TimeCalculator

object WidgetUpdater {

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)

        val cardIds = manager.getAppWidgetIds(ComponentName(context, CountdownWidgetProvider::class.java))
        for (id in cardIds) {
            updateSingleWidget(context, manager, id, forceCircle = false)
        }

        val circleIds = manager.getAppWidgetIds(ComponentName(context, CircleCountdownWidgetProvider::class.java))
        for (id in circleIds) {
            updateSingleWidget(context, manager, id, forceCircle = true)
        }
    }

    fun updateSingleWidget(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        forceCircle: Boolean
    ) {
        val repo = CountdownRepository.get(context)
        val event = repo.getEventForWidget(appWidgetId)

        val options = manager.getAppWidgetOptions(appWidgetId)
        val isPortrait = context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        val widthDp = if (isPortrait) {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 160).coerceAtLeast(72)
        } else {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 200).coerceAtLeast(72)
        }
        val heightDp = if (isPortrait) {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 160).coerceAtLeast(56)
        } else {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120).coerceAtLeast(56)
        }

        val isCircular = forceCircle || event?.widgetShape == WidgetShape.CIRCLE || event?.widgetShape == WidgetShape.HALO
        val layoutRes = if (isCircular) R.layout.widget_circle_layout else R.layout.widget_countdown_layout

        val bitmap = WidgetRenderer.renderBackgroundBitmap(context, event, widthDp, heightDp, forceCircle)
        val views = RemoteViews(context.packageName, layoutRes)
        views.setImageViewBitmap(R.id.widget_image, bitmap)

        if (event != null) {
            val breakdown = TimeCalculator.calculateBreakdown(event)
            val textColor = event.textColor
            val mutedColor = (textColor and 0x00FFFFFF) or (0xAA shl 24)
            val accentColor = event.accentColor

            views.setTextViewText(R.id.widget_title, event.title)
            views.setTextColor(R.id.widget_title, if (isCircular) 0xFFF1F5F9.toInt() else textColor)

            views.setTextViewText(R.id.widget_number, breakdown.primaryNumber)
            views.setTextColor(R.id.widget_number, accentColor)

            val ringDp = kotlin.math.min(widthDp, (heightDp - 20).coerceAtLeast(52))
            val isTiny = ringDp < 88
            if (isCircular) {
                val numberSp = (ringDp * 0.27f).coerceIn(17f, 40f)
                val unitSp = (ringDp * 0.068f).coerceIn(7.5f, 9.5f)
                val titleSp = if (isTiny) 10.5f else 12f
                views.setTextViewTextSize(R.id.widget_number, android.util.TypedValue.COMPLEX_UNIT_SP, numberSp)
                views.setTextViewTextSize(R.id.widget_unit, android.util.TypedValue.COMPLEX_UNIT_SP, unitSp)
                views.setTextViewTextSize(R.id.widget_title, android.util.TypedValue.COMPLEX_UNIT_SP, titleSp)
            }

            val unitLabel = if (isCircular && isTiny) breakdown.primaryUnit else "${breakdown.primaryUnit} ${breakdown.statusPrefix}"
            views.setTextViewText(R.id.widget_unit, unitLabel)
            views.setTextColor(R.id.widget_unit, mutedColor)

            if (!isCircular) {
                val showDate = heightDp >= 105 && event.widgetShape != WidgetShape.CAPSULE
                views.setViewVisibility(R.id.widget_date, if (showDate) View.VISIBLE else View.GONE)
                if (showDate) {
                    views.setTextViewText(
                        R.id.widget_date,
                        TimeCalculator.formatShortDate(breakdown.effectiveTargetMillis)
                    )
                    views.setTextColor(R.id.widget_date, mutedColor)
                }
            }
        } else {
            views.setTextViewText(R.id.widget_title, "Countdown")
            views.setTextColor(R.id.widget_title, 0xFFF8FAFC.toInt())
            views.setTextViewText(R.id.widget_number, "—")
            views.setTextColor(R.id.widget_number, 0xFF38BDF8.toInt())
            views.setTextViewText(R.id.widget_unit, "TAP TO ADD")
            views.setTextColor(R.id.widget_unit, 0xAAF8FAFC.toInt())
            if (!isCircular) {
                views.setViewVisibility(R.id.widget_date, View.GONE)
            }
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

        manager.updateAppWidget(appWidgetId, views)
    }
}

open class CountdownWidgetProvider : AppWidgetProvider() {
    open val forceCircle: Boolean = false

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            WidgetUpdater.updateSingleWidget(context, appWidgetManager, id, forceCircle)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        WidgetUpdater.updateSingleWidget(context, appWidgetManager, appWidgetId, forceCircle)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        CountdownRepository.get(context).unbindWidgets(appWidgetIds)
    }
}

class CircleCountdownWidgetProvider : CountdownWidgetProvider() {
    override val forceCircle: Boolean = true
}

class PinnedWidgetReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val eventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L)
        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && eventId > 0L) {
            CountdownRepository.get(context).bindWidget(widgetId, eventId)
            WidgetUpdater.updateAll(context)
        }
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_pin_event_id"
    }
}
