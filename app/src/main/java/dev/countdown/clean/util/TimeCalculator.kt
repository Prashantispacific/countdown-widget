package dev.countdown.clean.util

import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.Recurrence
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

data class TimeBreakdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isPast: Boolean,
    val effectiveTargetMillis: Long,
    val progressFraction: Float
) {
    val primaryNumber: String
        get() = when {
            days > 0 -> days.toString()
            hours > 0 -> hours.toString()
            minutes > 0 -> minutes.toString()
            else -> seconds.toString()
        }

    val primaryUnit: String
        get() = when {
            days == 1L -> "DAY"
            days > 1L -> "DAYS"
            hours == 1L -> "HOUR"
            hours > 1L -> "HOURS"
            minutes == 1L -> "MIN"
            minutes > 1L -> "MINS"
            seconds == 1L -> "SEC"
            else -> "SECS"
        }

    val statusPrefix: String
        get() = if (isPast) "SINCE" else "LEFT"
}

object TimeCalculator {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy • h:mm a")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    /**
     * Advances a recurring target timestamp to the next upcoming occurrence relative to [nowMillis],
     * preserving wall-clock time across DST boundaries via [zoneId].
     */
    fun nextEffectiveTarget(
        targetEpochMillis: Long,
        recurrence: Recurrence,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        if (recurrence == Recurrence.NONE || targetEpochMillis > nowMillis) {
            return targetEpochMillis
        }

        var zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(targetEpochMillis), zoneId)
        val nowZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zoneId)

        // Advance cleanly until zdt is in the future (safety cap prevents infinite loops on bad inputs)
        var guard = 0
        while (!zdt.isAfter(nowZdt) && guard < 10_000) {
            zdt = when (recurrence) {
                Recurrence.DAILY -> zdt.plusDays(1)
                Recurrence.WEEKLY -> zdt.plusWeeks(1)
                Recurrence.MONTHLY -> zdt.plusMonths(1)
                Recurrence.YEARLY -> zdt.plusYears(1)
                Recurrence.NONE -> break
            }
            guard++
        }
        return zdt.toInstant().toEpochMilli()
    }

    fun calculateBreakdown(
        event: CountdownEvent,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): TimeBreakdown {
        val effectiveTarget = if (event.isCountUp) {
            event.targetEpochMillis
        } else {
            nextEffectiveTarget(event.targetEpochMillis, event.recurrence, nowMillis, zoneId)
        }

        val diffMillis = effectiveTarget - nowMillis
        val isPast = diffMillis < 0L
        val absSeconds = abs(diffMillis) / 1000L

        val days = absSeconds / 86_400L
        val hours = (absSeconds % 86_400L) / 3_600L
        val minutes = (absSeconds % 3_600L) / 60L
        val seconds = absSeconds % 60L

        val progress = computeProgress(event.createdEpochMillis, effectiveTarget, nowMillis, isPast)

        return TimeBreakdown(
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            isPast = isPast,
            effectiveTargetMillis = effectiveTarget,
            progressFraction = progress
        )
    }

    private fun computeProgress(
        createdMillis: Long,
        targetMillis: Long,
        nowMillis: Long,
        isPast: Boolean
    ): Float {
        if (isPast) return 1f
        val span = (targetMillis - createdMillis).coerceAtLeast(1L)
        if (nowMillis <= createdMillis) return 0f
        val elapsed = nowMillis - createdMillis
        return (elapsed.toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    fun formatTargetDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zoneId)
        return zdt.format(dateFormatter)
    }

    fun formatShortDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zoneId)
        return zdt.format(shortDateFormatter)
    }

    fun daysBetween(startMillis: Long, endMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val startDate = Instant.ofEpochMilli(startMillis).atZone(zoneId).toLocalDate()
        val endDate = Instant.ofEpochMilli(endMillis).atZone(zoneId).toLocalDate()
        return ChronoUnit.DAYS.between(startDate, endDate)
    }
}
