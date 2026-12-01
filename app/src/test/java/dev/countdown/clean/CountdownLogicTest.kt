package dev.countdown.clean

import dev.countdown.clean.data.BackupManager
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.EventCategory
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.Recurrence
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.util.TimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class CountdownLogicTest {

    @Test
    fun breakdown_futureCountdown_computesExactUnits() {
        val now = 1_700_000_000_000L
        val target = now + (2L * 86_400_000L) + (3L * 3_600_000L) + (15L * 60_000L) + 42_000L
        val event = CountdownEvent(
            title = "Trip",
            targetEpochMillis = target,
            createdEpochMillis = now - 86_400_000L
        )
        val b = TimeCalculator.calculateBreakdown(event, now)
        assertFalse(b.isPast)
        assertEquals(2L, b.days)
        assertEquals(3L, b.hours)
        assertEquals(15L, b.minutes)
        assertEquals(42L, b.seconds)
        assertTrue(b.progressFraction in 0.2f..0.4f)
    }

    @Test
    fun breakdown_countUp_marksPastAndCountsElapsed() {
        val now = 1_700_000_000_000L
        val past = now - (5L * 86_400_000L)
        val event = CountdownEvent(
            title = "Habit Streak",
            targetEpochMillis = past,
            createdEpochMillis = past,
            isCountUp = true
        )
        val b = TimeCalculator.calculateBreakdown(event, now)
        assertTrue(b.isPast)
        assertEquals(5L, b.days)
        assertEquals("SINCE", b.statusPrefix)
    }

    @Test
    fun recurrence_yearly_advancesToNextFutureYear() {
        val zone = ZoneId.of("UTC")
        val original = ZonedDateTime.of(2024, 6, 15, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val now = ZonedDateTime.of(2026, 7, 1, 0, 0, 0, 0, zone).toInstant().toEpochMilli()

        val next = TimeCalculator.nextEffectiveTarget(original, Recurrence.YEARLY, now, zone)
        val nextZdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(next), zone)
        assertEquals(2027, nextZdt.year)
        assertEquals(6, nextZdt.monthValue)
        assertEquals(15, nextZdt.dayOfMonth)
    }

    @Test
    fun backup_exportAndImport_roundTripsCleanly() {
        val original = listOf(
            CountdownEvent(
                id = 1L,
                title = "Launch",
                notes = "v1.0",
                targetEpochMillis = 1_800_000_000_000L,
                createdEpochMillis = 1_700_000_000_000L,
                isCountUp = false,
                recurrence = Recurrence.MONTHLY,
                category = EventCategory.WORK,
                fontStyle = FontStyle.MONO,
                widgetShape = WidgetShape.CIRCLE,
                reminderMinutesBefore = 60,
                isPinned = true,
                showSeconds = false
            )
        )

        val json = BackupManager.exportToJson(original)
        val restored = BackupManager.importFromJson(json)
        assertEquals(1, restored.size)
        val item = restored.first()
        assertEquals("Launch", item.title)
        assertEquals("v1.0", item.notes)
        assertEquals(Recurrence.MONTHLY, item.recurrence)
        assertEquals(EventCategory.WORK, item.category)
        assertEquals(FontStyle.MONO, item.fontStyle)
        assertEquals(WidgetShape.CIRCLE, item.widgetShape)
        assertEquals(60, item.reminderMinutesBefore)
        assertTrue(item.isPinned)
        assertFalse(item.showSeconds)
    }
}
