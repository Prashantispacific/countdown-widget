package dev.countdown.clean.data

import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.EventCategory
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.Recurrence
import dev.countdown.clean.model.WidgetShape
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    private const val BACKUP_VERSION = 1

    fun exportToJson(events: List<CountdownEvent>): String {
        val root = JSONObject()
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val array = JSONArray()
        for (event in events) {
            val obj = JSONObject().apply {
                put("title", event.title)
                put("notes", event.notes)
                put("targetEpochMillis", event.targetEpochMillis)
                put("createdEpochMillis", event.createdEpochMillis)
                put("isCountUp", event.isCountUp)
                put("recurrence", event.recurrence.name)
                put("category", event.category.name)
                put("cardColor", event.cardColor)
                put("textColor", event.textColor)
                put("accentColor", event.accentColor)
                put("fontStyle", event.fontStyle.name)
                put("widgetShape", event.widgetShape.name)
                put("bgDimAlpha", event.bgDimAlpha.toDouble())
                put("reminderMinutesBefore", event.reminderMinutesBefore)
                put("isPinned", event.isPinned)
                put("showSeconds", event.showSeconds)
            }
            array.put(obj)
        }
        root.put("events", array)
        return root.toString(2)
    }

    fun importFromJson(jsonString: String): List<CountdownEvent> {
        val root = JSONObject(jsonString)
        val array = root.optJSONArray("events") ?: return emptyList()
        val result = mutableListOf<CountdownEvent>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                CountdownEvent(
                    id = 0L,
                    title = obj.optString("title", "Untitled"),
                    notes = obj.optString("notes", ""),
                    targetEpochMillis = obj.getLong("targetEpochMillis"),
                    createdEpochMillis = obj.optLong("createdEpochMillis", System.currentTimeMillis()),
                    isCountUp = obj.optBoolean("isCountUp", false),
                    recurrence = runCatching {
                        Recurrence.valueOf(obj.optString("recurrence", "NONE"))
                    }.getOrDefault(Recurrence.NONE),
                    category = runCatching {
                        EventCategory.valueOf(obj.optString("category", "PERSONAL"))
                    }.getOrDefault(EventCategory.PERSONAL),
                    cardColor = obj.optInt("cardColor", 0xFF1E293B.toInt()),
                    textColor = obj.optInt("textColor", 0xFFF8FAFC.toInt()),
                    accentColor = obj.optInt("accentColor", 0xFF38BDF8.toInt()),
                    fontStyle = FontStyle.fromStored(obj.optString("fontStyle", "LIGHT")),
                    widgetShape = runCatching {
                        WidgetShape.valueOf(obj.optString("widgetShape", "ROUNDED"))
                    }.getOrDefault(WidgetShape.ROUNDED),
                    backgroundImageUri = null,
                    bgDimAlpha = obj.optDouble("bgDimAlpha", 0.45).toFloat(),
                    reminderMinutesBefore = obj.optInt("reminderMinutesBefore", -1),
                    isPinned = obj.optBoolean("isPinned", false),
                    showSeconds = obj.optBoolean("showSeconds", true)
                )
            )
        }
        return result
    }
}
