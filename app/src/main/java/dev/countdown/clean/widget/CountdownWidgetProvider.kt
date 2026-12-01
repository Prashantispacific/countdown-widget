package dev.countdown.clean.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import dev.countdown.clean.MainActivity
import dev.countdown.clean.R
import dev.countdown.clean.data.CountdownRepository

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
        val isPortrait = context.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_PORTRAIT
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

        val bitmap = WidgetRenderer.renderBitmap(context, event, widthDp, heightDp, forceCircle)
        val views = RemoteViews(context.packageName, R.layout.widget_countdown_layout)
        views.setImageViewBitmap(R.id.widget_image, bitmap)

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
