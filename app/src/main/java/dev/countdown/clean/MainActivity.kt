package dev.countdown.clean

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.countdown.clean.data.CountdownRepository
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.receiver.AlarmScheduler
import dev.countdown.clean.ui.screens.CalendarImportSheet
import dev.countdown.clean.ui.screens.EditorScreen
import dev.countdown.clean.ui.screens.HomeScreen
import dev.countdown.clean.ui.screens.SettingsScreen
import dev.countdown.clean.ui.theme.CountdownTheme
import dev.countdown.clean.widget.CircleCountdownWidgetProvider
import dev.countdown.clean.widget.CountdownWidgetProvider
import dev.countdown.clean.widget.WidgetUpdater
import kotlinx.coroutines.delay

private sealed interface Screen {
    data object Home : Screen
    data class Editor(val event: CountdownEvent?) : Screen
    data object Settings : Screen
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = CountdownRepository.get(this)

        setContent {
            val themeMode by repo.themeMode.collectAsState()
            val events by repo.events.collectAsState()
            val sortOrder by repo.sortOrder.collectAsState()
            val isGridView by repo.isGridView.collectAsState()

            var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
            var showCalendarSheet by remember { mutableStateOf(false) }
            var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

            // Smooth 1-second live ticker for UI countdowns
            LaunchedEffect(Unit) {
                while (true) {
                    nowMillis = System.currentTimeMillis()
                    delay(1000L)
                }
            }

            CountdownTheme(themeMode = themeMode) {
                when (val screen = currentScreen) {
                    is Screen.Home -> {
                        HomeScreen(
                            events = events,
                            nowMillis = nowMillis,
                            sortOrder = sortOrder,
                            isGridView = isGridView,
                            onSortChange = repo::setSortOrder,
                            onToggleGridView = repo::toggleGridView,
                            onAddNew = { currentScreen = Screen.Editor(null) },
                            onEditEvent = { currentScreen = Screen.Editor(it) },
                            onTogglePin = {
                                repo.togglePin(it)
                                WidgetUpdater.updateAll(this)
                            },
                            onDeleteEvent = {
                                repo.deleteEvent(it.id)
                                WidgetUpdater.updateAll(this)
                            },
                            onUndoDelete = {
                                repo.saveEvent(it.copy(id = 0L))
                                WidgetUpdater.updateAll(this)
                            },
                            onOpenCalendarImport = { showCalendarSheet = true },
                            onOpenSettings = { currentScreen = Screen.Settings },
                            onAddWidget = {
                                val target = events.firstOrNull()
                                if (target != null) {
                                    pinWidgetToHome(target.widgetShape, target.id)
                                } else {
                                    Toast.makeText(this, "Create a countdown first, then add it as a widget.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }

                    is Screen.Editor -> {
                        EditorScreen(
                            initialEvent = screen.event,
                            nowMillis = nowMillis,
                            onBack = { currentScreen = Screen.Home },
                            onSave = { event ->
                                val id = repo.saveEvent(event)
                                val saved = repo.getEvent(id)
                                if (saved != null) {
                                    AlarmScheduler.scheduleEventReminder(this, saved)
                                }
                                WidgetUpdater.updateAll(this)
                                id
                            },
                            onDelete = {
                                repo.deleteEvent(it.id)
                                WidgetUpdater.updateAll(this)
                            },
                            onPinWidget = { eventId, shape ->
                                pinWidgetToHome(shape, eventId)
                            }
                        )
                    }

                    is Screen.Settings -> {
                        SettingsScreen(
                            themeMode = themeMode,
                            events = events,
                            onThemeChange = repo::setThemeMode,
                            onImportEvents = { imported ->
                                repo.importEvents(imported)
                                AlarmScheduler.scheduleAll(this)
                                WidgetUpdater.updateAll(this)
                            },
                            onClearAll = {
                                events.forEach { repo.deleteEvent(it.id) }
                                AlarmScheduler.scheduleAll(this)
                                WidgetUpdater.updateAll(this)
                            },
                            onBack = { currentScreen = Screen.Home }
                        )
                    }
                }

                if (showCalendarSheet) {
                    CalendarImportSheet(
                        onDismiss = { showCalendarSheet = false },
                        onImportEvent = { item ->
                            val newEvent = CountdownEvent(
                                title = item.title,
                                targetEpochMillis = item.startMillis
                            )
                            repo.saveEvent(newEvent)
                            WidgetUpdater.updateAll(this)
                        }
                    )
                }
            }
        }
    }

    private fun pinWidgetToHome(shape: WidgetShape, eventId: Long) {
        val manager = AppWidgetManager.getInstance(this)
        if (!manager.isRequestPinAppWidgetSupported) {
            Toast.makeText(this, "Add the widget from your launcher's widget picker.", Toast.LENGTH_LONG).show()
            return
        }
        val providerClass = if (shape == WidgetShape.CIRCLE || shape == WidgetShape.HALO) {
            CircleCountdownWidgetProvider::class.java
        } else {
            CountdownWidgetProvider::class.java
        }
        val provider = ComponentName(this, providerClass)
        val callbackIntent = android.content.Intent(this, dev.countdown.clean.widget.PinnedWidgetReceiver::class.java).apply {
            putExtra(dev.countdown.clean.widget.PinnedWidgetReceiver.EXTRA_EVENT_ID, eventId)
        }
        val successCallback = android.app.PendingIntent.getBroadcast(
            this,
            eventId.toInt(),
            callbackIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE
        )
        val success = manager.requestPinAppWidget(provider, null, successCallback)
        if (!success) {
            Toast.makeText(this, "Could not request widget pin; add it manually from launcher.", Toast.LENGTH_LONG).show()
        }
    }
}
