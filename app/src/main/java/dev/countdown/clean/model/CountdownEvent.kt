package dev.countdown.clean.model

enum class Recurrence(val label: String) {
    NONE("One-time"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

enum class WidgetShape(val label: String) {
    ROUNDED("Card"),
    CIRCLE("Ring"),
    HALO("Halo"),
    CAPSULE("Capsule"),
    TRANSPARENT("Minimal")
}

enum class FontStyle(val label: String, val systemFamily: String) {
    LIGHT("Light", "sans-serif-light"),
    CONDENSED("Tall", "sans-serif-condensed"),
    BOLD("Bold", "sans-serif-black"),
    SERIF("Serif", "serif"),
    MONO("Mono", "monospace"),
    CASUAL("Casual", "casual");

    companion object {
        fun fromStored(name: String): FontStyle = when (name) {
            "SANS" -> LIGHT
            "DISPLAY" -> BOLD
            else -> entries.firstOrNull { it.name == name } ?: LIGHT
        }
    }
}

enum class EventCategory(val label: String) {
    PERSONAL("Personal"),
    WORK("Work"),
    TRAVEL("Travel"),
    BIRTHDAY("Birthday"),
    HOLIDAY("Holiday"),
    OTHER("Other")
}

enum class ReminderLead(val minutesBefore: Int, val label: String) {
    NONE(-1, "No reminder"),
    AT_TIME(0, "At event time"),
    MIN_15(15, "15 minutes before"),
    HOUR_1(60, "1 hour before"),
    DAY_1(1440, "1 day before"),
    WEEK_1(10080, "1 week before");

    companion object {
        fun fromMinutes(minutes: Int): ReminderLead =
            entries.firstOrNull { it.minutesBefore == minutes } ?: NONE
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED Black")
}

enum class SortOrder(val label: String) {
    SOONEST("Soonest first"),
    LATEST("Latest first"),
    ALPHABETICAL("A to Z"),
    CREATED("Recently added")
}

data class CountdownEvent(
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val targetEpochMillis: Long,
    val createdEpochMillis: Long = System.currentTimeMillis(),
    val isCountUp: Boolean = false,
    val recurrence: Recurrence = Recurrence.NONE,
    val category: EventCategory = EventCategory.PERSONAL,
    val cardColor: Int = 0xFF1E293B.toInt(),
    val textColor: Int = 0xFFF8FAFC.toInt(),
    val accentColor: Int = 0xFF38BDF8.toInt(),
    val fontStyle: FontStyle = FontStyle.LIGHT,
    val widgetShape: WidgetShape = WidgetShape.ROUNDED,
    val backgroundImageUri: String? = null,
    val bgDimAlpha: Float = 0.45f,
    val reminderMinutesBefore: Int = -1,
    val isPinned: Boolean = false,
    val showSeconds: Boolean = true
)
