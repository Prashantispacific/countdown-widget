package dev.countdown.clean.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.util.TimeBreakdown
import dev.countdown.clean.util.TimeCalculator
import kotlin.math.min

object WidgetRenderer {

    fun renderBitmap(
        context: Context,
        event: CountdownEvent?,
        widthDp: Int,
        heightDp: Int,
        forceCircle: Boolean = false
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceAtLeast(2f)
        val shape = if (forceCircle) WidgetShape.CIRCLE else (event?.widgetShape ?: WidgetShape.ROUNDED)

        // For Circle Ring, always render a 1:1 square bitmap so fitCenter keeps it a perfect circle
        val effectiveWDp = if (shape == WidgetShape.CIRCLE) min(widthDp, heightDp).coerceIn(72, 360) else widthDp.coerceIn(72, 460)
        val effectiveHDp = if (shape == WidgetShape.CIRCLE) effectiveWDp else heightDp.coerceIn(56, 460)

        val scale = density.coerceAtMost(720f / maxOf(effectiveWDp, effectiveHDp).toFloat())
        val widthPx = (effectiveWDp * scale).toInt().coerceAtLeast(120)
        val heightPx = (effectiveHDp * scale).toInt().coerceAtLeast(100)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (event == null) {
            drawEmptyState(canvas, widthPx, heightPx, scale)
            return bitmap
        }

        val breakdown = TimeCalculator.calculateBreakdown(event)
        val typeface = Typeface.create(event.fontStyle.systemFamily, Typeface.NORMAL)

        if (shape == WidgetShape.CIRCLE) {
            drawCircleWidget(canvas, widthPx, heightPx, scale, event, breakdown, typeface)
        } else {
            drawCardWidget(
                canvas,
                widthPx,
                heightPx,
                scale,
                effectiveWDp,
                effectiveHDp,
                event,
                breakdown,
                typeface,
                isTransparent = shape == WidgetShape.TRANSPARENT
            )
        }

        return bitmap
    }

    private fun drawEmptyState(canvas: Canvas, w: Int, h: Int, scale: Float) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1E293B.toInt() }
        val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())
        canvas.drawRoundRect(rect, 18f * scale, 18f * scale, bgPaint)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF8FAFC.toInt()
            textSize = 13f * scale
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Tap to add countdown", w / 2f, h / 2f + 4f * scale, textPaint)
    }

    private fun drawCircleWidget(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        event: CountdownEvent,
        breakdown: TimeBreakdown,
        typeface: Typeface
    ) {
        val size = min(w, h).toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val radius = size / 2f - 3f * scale

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = event.cardColor }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        val strokeW = (size * 0.06f).coerceIn(3.5f * scale, 9f * scale)
        val ringRect = RectF(
            cx - radius + strokeW,
            cy - radius + strokeW,
            cx + radius - strokeW,
            cy + radius - strokeW
        )

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            color = withAlpha(event.textColor, 0.16f)
        }
        canvas.drawOval(ringRect, trackPaint)

        val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            color = event.accentColor
        }
        canvas.drawArc(ringRect, -90f, 360f * breakdown.progressFraction, false, progressPaint)

        // Proportional typography inside circle
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(event.textColor, 0.85f)
            this.typeface = typeface
            textSize = (size * 0.095f).coerceIn(8f * scale, 14f * scale)
            textAlign = Paint.Align.CENTER
        }
        val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = event.accentColor
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = (size * 0.27f).coerceIn(16f * scale, 46f * scale)
            textAlign = Paint.Align.CENTER
        }
        val unitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(event.textColor, 0.78f)
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = (size * 0.085f).coerceIn(7f * scale, 12f * scale)
            textAlign = Paint.Align.CENTER
        }

        val ellipsized = TextUtils.ellipsize(event.title, titlePaint, size * 0.62f, TextUtils.TruncateAt.END)
        canvas.drawText(ellipsized.toString(), cx, cy - numPaint.textSize * 0.62f, titlePaint)
        canvas.drawText(breakdown.primaryNumber, cx, cy + numPaint.textSize * 0.28f, numPaint)
        canvas.drawText(
            "${breakdown.primaryUnit} ${breakdown.statusPrefix}",
            cx,
            cy + numPaint.textSize * 0.28f + unitPaint.textSize * 1.45f,
            unitPaint
        )
    }

    private fun drawCardWidget(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        widthDp: Int,
        heightDp: Int,
        event: CountdownEvent,
        breakdown: TimeBreakdown,
        typeface: Typeface,
        isTransparent: Boolean
    ) {
        val radius = 18f * scale
        val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isTransparent) withAlpha(event.cardColor, 0.28f) else event.cardColor
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        if (isTransparent) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.2f * scale
                color = withAlpha(event.textColor, 0.28f)
            }
            canvas.drawRoundRect(rect, radius, radius, borderPaint)
        }

        val isCompact = heightDp < 105 || widthDp < 125
        val isWide = widthDp >= 230 && heightDp < 145
        val pad = (if (isCompact) 10f else 14f) * scale

        if (isWide) {
            // Horizontal layout: Title + Date on left, Big Number + Unit on right
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = event.textColor
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = 15f * scale
            }
            val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(event.textColor, 0.7f)
                this.typeface = typeface
                textSize = 11f * scale
            }
            val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = event.accentColor
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = 28f * scale
                textAlign = Paint.Align.RIGHT
            }
            val unitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(event.textColor, 0.8f)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = 10f * scale
                textAlign = Paint.Align.RIGHT
            }

            val leftMaxW = (w * 0.56f - pad).coerceAtLeast(40f)
            val titleText = TextUtils.ellipsize(event.title, titlePaint, leftMaxW, TextUtils.TruncateAt.END).toString()
            canvas.drawText(titleText, pad, h * 0.40f, titlePaint)
            canvas.drawText(TimeCalculator.formatShortDate(breakdown.effectiveTargetMillis), pad, h * 0.64f, datePaint)

            canvas.drawText(breakdown.primaryNumber, w - pad, h * 0.50f, numPaint)
            canvas.drawText("${breakdown.primaryUnit} ${breakdown.statusPrefix}", w - pad, h * 0.72f, unitPaint)

            drawProgressBar(canvas, pad, h - pad - 3f * scale, w - pad * 2, 3.5f * scale, scale, event, breakdown)
            return
        }

        if (isCompact) {
            // Compact 1x1 / 2x1: Title + Big Number + Unit
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(event.textColor, 0.85f)
                this.typeface = typeface
                textSize = 11f * scale
                textAlign = Paint.Align.CENTER
            }
            val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = event.accentColor
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = (h * 0.34f).coerceIn(18f * scale, 32f * scale)
                textAlign = Paint.Align.CENTER
            }
            val unitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(event.textColor, 0.78f)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = 9.5f * scale
                textAlign = Paint.Align.CENTER
            }
            val titleText = TextUtils.ellipsize(event.title, titlePaint, w - pad * 2, TextUtils.TruncateAt.END).toString()
            canvas.drawText(titleText, w / 2f, pad + titlePaint.textSize, titlePaint)
            canvas.drawText(breakdown.primaryNumber, w / 2f, h * 0.62f, numPaint)
            canvas.drawText("${breakdown.primaryUnit} ${breakdown.statusPrefix}", w / 2f, h - pad, unitPaint)
            return
        }

        // Standard 2x2 / 3x3 / 4x4 card
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = event.textColor
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = (w * 0.085f).coerceIn(13f * scale, 18f * scale)
        }
        val maxTextWidth = (w - pad * 2).coerceAtLeast(40f)
        val titleText = TextUtils.ellipsize(event.title, titlePaint, maxTextWidth, TextUtils.TruncateAt.END).toString()
        canvas.drawText(titleText, pad, pad + titlePaint.textSize, titlePaint)

        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(event.textColor, 0.7f)
            this.typeface = typeface
            textSize = 11f * scale
        }
        canvas.drawText(
            TimeCalculator.formatShortDate(breakdown.effectiveTargetMillis),
            pad,
            pad + titlePaint.textSize + 15f * scale,
            datePaint
        )

        val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = event.accentColor
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = (h * 0.28f).coerceIn(22f * scale, 42f * scale)
        }
        val numY = h - pad - 12f * scale
        canvas.drawText(breakdown.primaryNumber, pad, numY, numPaint)

        val numWidth = numPaint.measureText(breakdown.primaryNumber)
        val unitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(event.textColor, 0.85f)
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 11f * scale
        }
        canvas.drawText(
            "${breakdown.primaryUnit} ${breakdown.statusPrefix}",
            pad + numWidth + 6f * scale,
            numY - 2f * scale,
            unitPaint
        )

        drawProgressBar(canvas, pad, h - pad - 4f * scale, w - pad * 2, 4f * scale, scale, event, breakdown)
    }

    private fun drawProgressBar(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        scale: Float,
        event: CountdownEvent,
        breakdown: TimeBreakdown
    ) {
        val barRect = RectF(x, y, x + width, y + height)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(event.textColor, 0.16f) }
        canvas.drawRoundRect(barRect, 2f * scale, 2f * scale, trackPaint)

        val fillWidth = (width * breakdown.progressFraction).coerceAtLeast(4f * scale)
        val fillRect = RectF(x, y, x + fillWidth, y + height)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = event.accentColor }
        canvas.drawRoundRect(fillRect, 2f * scale, 2f * scale, fillPaint)
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255).toInt()
        return (color and 0x00FFFFFF) or (a shl 24)
    }
}
