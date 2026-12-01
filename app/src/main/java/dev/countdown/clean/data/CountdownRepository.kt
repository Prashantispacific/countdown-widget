package dev.countdown.clean.data

import android.content.Context
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.SortOrder
import dev.countdown.clean.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CountdownRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val db = CountdownDatabaseHelper(appContext)
    private val prefs = appContext.getSharedPreferences("countdown_prefs", Context.MODE_PRIVATE)

    private val _events = MutableStateFlow(db.getAllEvents())
    val events: StateFlow<List<CountdownEvent>> = _events.asStateFlow()

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _sortOrder = MutableStateFlow(loadSortOrder())
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _isGridView = MutableStateFlow(prefs.getBoolean("is_grid_view", false))
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    fun refresh() {
        _events.value = db.getAllEvents()
    }

    fun getEvent(id: Long): CountdownEvent? = db.getEventById(id)

    fun saveEvent(event: CountdownEvent): Long {
        val savedId = db.insertOrUpdate(event)
        refresh()
        return savedId
    }

    fun deleteEvent(id: Long) {
        db.deleteEvent(id)
        refresh()
    }

    fun togglePin(event: CountdownEvent) {
        saveEvent(event.copy(isPinned = !event.isPinned))
    }

    fun importEvents(imported: List<CountdownEvent>) {
        for (item in imported) {
            db.insertOrUpdate(item.copy(id = 0L))
        }
        refresh()
    }

    fun bindWidget(widgetId: Int, eventId: Long) {
        db.bindWidget(widgetId, eventId)
    }

    fun getEventForWidget(widgetId: Int): CountdownEvent? {
        val id = db.getEventIdForWidget(widgetId) ?: return _events.value.firstOrNull()
        return db.getEventById(id) ?: _events.value.firstOrNull()
    }

    fun unbindWidgets(widgetIds: IntArray) {
        db.unbindWidgets(widgetIds)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _themeMode.value = mode
    }

    fun setSortOrder(order: SortOrder) {
        prefs.edit().putString("sort_order", order.name).apply()
        _sortOrder.value = order
    }

    fun toggleGridView() {
        val next = !_isGridView.value
        prefs.edit().putBoolean("is_grid_view", next).apply()
        _isGridView.value = next
    }

    private fun loadThemeMode(): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM)

    private fun loadSortOrder(): SortOrder =
        runCatching { SortOrder.valueOf(prefs.getString("sort_order", SortOrder.SOONEST.name)!!) }
            .getOrDefault(SortOrder.SOONEST)

    companion object {
        @Volatile
        private var instance: CountdownRepository? = null

        fun get(context: Context): CountdownRepository =
            instance ?: synchronized(this) {
                instance ?: CountdownRepository(context).also { instance = it }
            }
    }
}
