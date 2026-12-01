package dev.countdown.clean.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.EventCategory
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.Recurrence
import dev.countdown.clean.model.WidgetShape

class CountdownDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_EVENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                notes TEXT NOT NULL DEFAULT '',
                target_epoch_millis INTEGER NOT NULL,
                created_epoch_millis INTEGER NOT NULL,
                is_count_up INTEGER NOT NULL DEFAULT 0,
                recurrence TEXT NOT NULL DEFAULT 'NONE',
                category TEXT NOT NULL DEFAULT 'PERSONAL',
                card_color INTEGER NOT NULL,
                text_color INTEGER NOT NULL,
                accent_color INTEGER NOT NULL,
                font_style TEXT NOT NULL DEFAULT 'SANS',
                widget_shape TEXT NOT NULL DEFAULT 'ROUNDED',
                background_image_uri TEXT,
                bg_dim_alpha REAL NOT NULL DEFAULT 0.45,
                reminder_minutes_before INTEGER NOT NULL DEFAULT -1,
                is_pinned INTEGER NOT NULL DEFAULT 0,
                show_seconds INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_WIDGET_BINDINGS (
                widget_id INTEGER PRIMARY KEY,
                event_id INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations go here
    }

    fun getAllEvents(): List<CountdownEvent> {
        val list = mutableListOf<CountdownEvent>()
        readableDatabase.rawQuery("SELECT * FROM $TABLE_EVENTS ORDER BY is_pinned DESC, target_epoch_millis ASC", null)
            .use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        CountdownEvent(
                            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                            title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                            notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
                            targetEpochMillis = cursor.getLong(cursor.getColumnIndexOrThrow("target_epoch_millis")),
                            createdEpochMillis = cursor.getLong(cursor.getColumnIndexOrThrow("created_epoch_millis")),
                            isCountUp = cursor.getInt(cursor.getColumnIndexOrThrow("is_count_up")) == 1,
                            recurrence = runCatching {
                                Recurrence.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("recurrence")))
                            }.getOrDefault(Recurrence.NONE),
                            category = runCatching {
                                EventCategory.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("category")))
                            }.getOrDefault(EventCategory.PERSONAL),
                            cardColor = cursor.getInt(cursor.getColumnIndexOrThrow("card_color")),
                            textColor = cursor.getInt(cursor.getColumnIndexOrThrow("text_color")),
                            accentColor = cursor.getInt(cursor.getColumnIndexOrThrow("accent_color")),
                            fontStyle = FontStyle.fromStored(
                                cursor.getString(cursor.getColumnIndexOrThrow("font_style"))
                            ),
                            widgetShape = runCatching {
                                WidgetShape.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("widget_shape")))
                            }.getOrDefault(WidgetShape.ROUNDED),
                            backgroundImageUri = cursor.getString(cursor.getColumnIndexOrThrow("background_image_uri")),
                            bgDimAlpha = cursor.getFloat(cursor.getColumnIndexOrThrow("bg_dim_alpha")),
                            reminderMinutesBefore = cursor.getInt(cursor.getColumnIndexOrThrow("reminder_minutes_before")),
                            isPinned = cursor.getInt(cursor.getColumnIndexOrThrow("is_pinned")) == 1,
                            showSeconds = cursor.getInt(cursor.getColumnIndexOrThrow("show_seconds")) == 1
                        )
                    )
                }
            }
        return list
    }

    fun getEventById(id: Long): CountdownEvent? =
        getAllEvents().firstOrNull { it.id == id }

    fun insertOrUpdate(event: CountdownEvent): Long {
        val values = ContentValues().apply {
            put("title", event.title)
            put("notes", event.notes)
            put("target_epoch_millis", event.targetEpochMillis)
            put("created_epoch_millis", event.createdEpochMillis)
            put("is_count_up", if (event.isCountUp) 1 else 0)
            put("recurrence", event.recurrence.name)
            put("category", event.category.name)
            put("card_color", event.cardColor)
            put("text_color", event.textColor)
            put("accent_color", event.accentColor)
            put("font_style", event.fontStyle.name)
            put("widget_shape", event.widgetShape.name)
            put("background_image_uri", event.backgroundImageUri)
            put("bg_dim_alpha", event.bgDimAlpha)
            put("reminder_minutes_before", event.reminderMinutesBefore)
            put("is_pinned", if (event.isPinned) 1 else 0)
            put("show_seconds", if (event.showSeconds) 1 else 0)
        }

        return if (event.id == 0L) {
            writableDatabase.insert(TABLE_EVENTS, null, values)
        } else {
            writableDatabase.update(TABLE_EVENTS, values, "id = ?", arrayOf(event.id.toString()))
            event.id
        }
    }

    fun deleteEvent(id: Long) {
        writableDatabase.delete(TABLE_EVENTS, "id = ?", arrayOf(id.toString()))
        writableDatabase.delete(TABLE_WIDGET_BINDINGS, "event_id = ?", arrayOf(id.toString()))
    }

    fun bindWidget(widgetId: Int, eventId: Long) {
        val values = ContentValues().apply {
            put("widget_id", widgetId)
            put("event_id", eventId)
        }
        writableDatabase.insertWithOnConflict(
            TABLE_WIDGET_BINDINGS,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getEventIdForWidget(widgetId: Int): Long? {
        readableDatabase.rawQuery(
            "SELECT event_id FROM $TABLE_WIDGET_BINDINGS WHERE widget_id = ?",
            arrayOf(widgetId.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getLong(0) else null
        }
    }

    fun unbindWidgets(widgetIds: IntArray) {
        if (widgetIds.isEmpty()) return
        val placeholders = widgetIds.joinToString(",") { "?" }
        val args = widgetIds.map { it.toString() }.toTypedArray()
        writableDatabase.delete(TABLE_WIDGET_BINDINGS, "widget_id IN ($placeholders)", args)
    }

    companion object {
        private const val DB_NAME = "countdown_clean.db"
        private const val DB_VERSION = 1
        private const val TABLE_EVENTS = "events"
        private const val TABLE_WIDGET_BINDINGS = "widget_bindings"
    }
}
