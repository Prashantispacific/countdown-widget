package dev.countdown.clean.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.util.TimeBreakdown
import dev.countdown.clean.util.TimeCalculator
import kotlin.math.min

/**
 * Renders only the crisp vector-like background, glass rim, orbital ticks,
 * and progress arc/bar so native TextViews can render razor-sharp typography on top.
 */
object WidgetRenderer {

    fun renderBackgroundBitmap(
        context: Context,
        event: CountdownEvent?,
        widthDp: Int,
        heightDp: Int,
        forceCircle: Boolean = false
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceAtLeast(2f)
        val shape = if (forceCircle) {
            if (event?.widgetShape == WidgetShape.HALO) WidgetShape.HALO else WidgetShape.CIRCLE
        } else {
            event?.widgetShape ?: WidgetShape.ROUNDED
        }

        val isCircular = shape == WidgetShape.CIRCLE || shape == WidgetShape.HALO
        val effectiveWDp = if (isCircular) min(widthDp, (heightDp - 20).coerceAtLeast(52)).coerceIn(52, 360) else widthDp.coerceIn(72, 460)
        val effectiveHDp = if (isCircular) effectiveWDp else heightDp.coerceIn(56, 460)

        val scale = density.coerceAtMost(640f / maxOf(effectiveWDp, effectiveHDp).toFloat())
        val widthPx = (effectiveWDp * scale).toInt().coerceAtLeast(120)
        val heightPx = (effectiveHDp * scale).toInt().coerceAtLeast(100)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cardColor = event?.cardColor ?: 0xFF0F172A.toInt()
        val textColor = event?.textColor ?: 0xFFF8FAFC.toInt()
        val accentColor = event?.accentColor ?: 0xFF38BDF8.toInt()
        val progress = if (event != null) TimeCalculator.calculateBreakdown(event).progressFraction else 0f

        if (isCircular) {
            drawCircleBackground(
                canvas,
                widthPx,
                heightPx,
                scale,
                cardColor,
                textColor,
                accentColor,
                progress,
                isHalo = shape == WidgetShape.HALO
            )
        } else {
            drawCardBackground(
                canvas,
                widthPx,
                heightPx,
                scale,
                cardColor,
                textColor,
                accentColor,
                progress,
                isTransparent = shape == WidgetShape.TRANSPARENT,
                isCapsule = shape == WidgetShape.CAPSULE
            )
        }

        return bitmap
    }

    private fun drawCircleBackground(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        cardColor: Int,
        textColor: Int,
        accentColor: Int,
        progress: Float,
        isHalo: Boolean
    ) {
        val size = min(w, h).toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val radius = size / 2f - 2f * scale

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx * 0.78f,
                cy * 0.68f,
                radius * 1.4f,
                blendColor(cardColor, accentColor, 0.10f),
                blendColor(cardColor, 0xFF000000.toInt(), 0.22f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.1f * scale
            shader = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                withAlpha(textColor, 0.22f),
                withAlpha(textColor, 0.03f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius - 0.6f * scale, rimPaint)

        val strokeW = (size * 0.052f).coerceIn(3f * scale, 8f * scale)
        val inset = if (isHalo) strokeW * 2.2f else strokeW * 1.1f
        val ringRect = RectF(
            cx - radius + inset,
            cy - radius + inset,
            cx + radius - inset,
            cy + radius - inset
        )

        if (isHalo) {
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(textColor, 0.25f)
                strokeWidth = 1.4f * scale
                strokeCap = Paint.Cap.ROUND
            }
            val rOuter = radius - 3f * scale
            val rInner = radius - 7f * scale
            for (i in 0 until 24) {
                val rad = Math.toRadians(i * 15.0 - 90.0)
                canvas.drawLine(
                    cx + (rInner * kotlin.math.cos(rad)).toFloat(),
                    cy + (rInner * kotlin.math.sin(rad)).toFloat(),
                    cx + (rOuter * kotlin.math.cos(rad)).toFloat(),
                    cy + (rOuter * kotlin.math.sin(rad)).toFloat(),
                    tickPaint
                )
            }
        }

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            color = withAlpha(textColor, 0.14f)
        }
        canvas.drawOval(ringRect, trackPaint)

        val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            color = accentColor
        }
        canvas.drawArc(ringRect, -90f, 360f * progress, false, progressPaint)
    }

    private fun drawCardBackground(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        cardColor: Int,
        textColor: Int,
        accentColor: Int,
        progress: Float,
        isTransparent: Boolean,
        isCapsule: Boolean
    ) {
        val radius = if (isCapsule) min(w, h) / 2f else 22f * scale
        val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            if (isTransparent) {
                color = withAlpha(cardColor, 0.24f)
            } else {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    blendColor(cardColor, accentColor, 0.09f),
                    blendColor(cardColor, 0xFF000000.toInt(), 0.18f),
                    Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        if (!isTransparent) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.25f, h * 0.35f, maxOf(w, h) * 0.65f,
                    withAlpha(accentColor, 0.12f),
                    0x00000000,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(rect, radius, radius, glowPaint)
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.1f * scale
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                withAlpha(textColor, if (isTransparent) 0.28f else 0.20f),
                withAlpha(textColor, 0.03f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(
            RectF(0.6f * scale, 0.6f * scale, w - 0.6f * scale, h - 0.6f * scale),
            radius,
            radius,
            borderPaint
        )

        if (!isCapsule) {
            val pad = 16f * scale
            val barH = 2.5f * scale
            val barY = h - 10f * scale
            val barW = (w - pad * 2).coerceAtLeast(20f)
            val trackRect = RectF(pad, barY, pad + barW, barY + barH)
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(textColor, 0.14f) }
            canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, trackPaint)

            val fillW = (barW * progress).coerceAtLeast(4f * scale)
            val fillRect = RectF(pad, barY, pad + fillW, barY + barH)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
            canvas.drawRoundRect(fillRect, barH / 2f, barH / 2f, fillPaint)
        }
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255).toInt()
        return (color and 0x00FFFFFF) or (a shl 24)
    }

    private fun blendColor(base: Int, tint: Int, ratio: Float): Int {
        val inv = 1f - ratio
        val a = ((base ushr 24) and 0xFF)
        val r = (((base ushr 16) and 0xFF) * inv + ((tint ushr 16) and 0xFF) * ratio).toInt().coerceIn(0, 255)
        val g = (((base ushr 8) and 0xFF) * inv + ((tint ushr 8) and 0xFF) * ratio).toInt().coerceIn(0, 255)
        val b = ((base and 0xFF) * inv + (tint and 0xFF) * ratio).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
