package dev.countdown.clean.ui.components

import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.util.TimeCalculator

@Composable
fun rememberComposeFontFamily(fontStyle: FontStyle): FontFamily =
    remember(fontStyle) {
        FontFamily(Typeface.create(fontStyle.systemFamily, Typeface.NORMAL))
    }

@Composable
fun CountdownCard(
    event: CountdownEvent,
    nowMillis: Long,
    isCompact: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val breakdown = TimeCalculator.calculateBreakdown(event, nowMillis)
    val cardBg = Color(event.cardColor)
    val textCol = Color(event.textColor)
    val accentCol = Color(event.accentColor)
    val fontFamily = rememberComposeFontFamily(event.fontStyle)

    val cardShape = RoundedCornerShape(26.dp)
    val topHighlight = lerp(cardBg, accentCol, 0.08f)
    val cardGradient = Brush.linearGradient(
        colors = listOf(topHighlight, cardBg, lerp(cardBg, Color.Black, 0.16f)),
        start = Offset(0f, 0f),
        end = Offset(900f, 600f)
    )
    val rimGradient = Brush.linearGradient(
        colors = listOf(textCol.copy(alpha = 0.22f), textCol.copy(alpha = 0.04f), Color.Transparent),
        start = Offset(0f, 0f),
        end = Offset(700f, 500f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = accentCol.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(cardShape)
            .background(cardGradient)
            .border(width = 1.dp, brush = rimGradient, shape = cardShape)
            .clickable(onClick = onClick)
    ) {
        // Subtle ambient glow inside card
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentCol.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(180f, 120f),
                        radius = 420f
                    )
                )
        )

        Column(
            modifier = Modifier.padding(if (isCompact) 16.dp else 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    color = textCol,
                    fontFamily = fontFamily,
                    fontSize = if (isCompact) 15.sp else 18.sp,
                    fontWeight = if (event.fontStyle == FontStyle.BOLD) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (event.isPinned) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = "Pinned",
                        tint = accentCol.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = TimeCalculator.formatShortDate(breakdown.effectiveTargetMillis),
                color = textCol.copy(alpha = 0.55f),
                fontFamily = fontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (isCompact) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = breakdown.primaryNumber,
                        color = accentCol,
                        fontFamily = fontFamily,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "${breakdown.primaryUnit} ${breakdown.statusPrefix}",
                        color = textCol.copy(alpha = 0.65f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TimeUnitChip(breakdown.days, "DAYS", accentCol, textCol, fontFamily)
                    TimeUnitChip(breakdown.hours, "HRS", accentCol, textCol, fontFamily)
                    TimeUnitChip(breakdown.minutes, "MIN", accentCol, textCol, fontFamily)
                    if (event.showSeconds) {
                        TimeUnitChip(breakdown.seconds, "SEC", accentCol, textCol, fontFamily)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { breakdown.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = accentCol.copy(alpha = 0.9f),
                trackColor = textCol.copy(alpha = 0.10f)
            )
        }
    }
}

@Composable
private fun TimeUnitChip(
    value: Long,
    label: String,
    accentColor: Color,
    textColor: Color,
    fontFamily: FontFamily
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString().padStart(2, '0'),
            color = accentColor,
            fontFamily = fontFamily,
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Text(
            text = label,
            color = textColor.copy(alpha = 0.52f),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.1.sp
        )
    }
}

@Composable
fun WidgetLivePreview(
    event: CountdownEvent,
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val breakdown = TimeCalculator.calculateBreakdown(event, nowMillis)
    val cardBg = if (event.widgetShape == WidgetShape.TRANSPARENT) {
        Color(event.cardColor).copy(alpha = 0.22f)
    } else {
        Color(event.cardColor)
    }
    val textCol = Color(event.textColor)
    val accentCol = Color(event.accentColor)
    val fontFamily = rememberComposeFontFamily(event.fontStyle)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (event.widgetShape == WidgetShape.CIRCLE || event.widgetShape == WidgetShape.HALO) {
            val isHalo = event.widgetShape == WidgetShape.HALO
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    modifier = Modifier.size(134.dp),
                    shape = CircleShape,
                    color = cardBg,
                    border = BorderStroke(0.8.dp, textCol.copy(alpha = 0.14f)),
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isHalo) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.size(126.dp)) {
                                val tickCount = 24
                                val rOuter = size.minDimension / 2f
                                for (i in 0 until tickCount) {
                                    val angleRad = Math.toRadians((i * (360.0 / tickCount)) - 90.0)
                                    val startR = rOuter - 4.dp.toPx()
                                    val endR = rOuter - 1.dp.toPx()
                                    drawLine(
                                        color = textCol.copy(alpha = 0.22f),
                                        start = Offset(
                                            center.x + (startR * kotlin.math.cos(angleRad)).toFloat(),
                                            center.y + (startR * kotlin.math.sin(angleRad)).toFloat()
                                        ),
                                        end = Offset(
                                            center.x + (endR * kotlin.math.cos(angleRad)).toFloat(),
                                            center.y + (endR * kotlin.math.sin(angleRad)).toFloat()
                                        ),
                                        strokeWidth = 1.5.dp.toPx()
                                    )
                                }
                            }
                        }
                        CircularProgressIndicator(
                            progress = { breakdown.progressFraction },
                            modifier = Modifier.size(if (isHalo) 110.dp else 120.dp),
                            color = accentCol,
                            trackColor = textCol.copy(alpha = 0.12f),
                            strokeWidth = if (isHalo) 5.dp else 4.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = breakdown.primaryNumber,
                                color = accentCol,
                                fontFamily = fontFamily,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = "${breakdown.primaryUnit} ${breakdown.statusPrefix}",
                                color = textCol.copy(alpha = 0.68f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.title.ifBlank { "Event Title" },
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else if (event.widgetShape == WidgetShape.CAPSULE) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.86f),
                shape = CircleShape,
                color = cardBg,
                border = BorderStroke(1.2.dp, accentCol.copy(alpha = 0.45f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.title.ifBlank { "Event Title" },
                            color = textCol,
                            fontFamily = fontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = TimeCalculator.formatShortDate(breakdown.effectiveTargetMillis),
                            color = textCol.copy(alpha = 0.55f),
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = breakdown.primaryNumber,
                            color = accentCol,
                            fontFamily = fontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = "${breakdown.primaryUnit} ${breakdown.statusPrefix}",
                            color = textCol.copy(alpha = 0.68f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = cardBg,
                border = BorderStroke(
                    0.8.dp,
                    textCol.copy(alpha = if (event.widgetShape == WidgetShape.TRANSPARENT) 0.25f else 0.12f)
                ),
                shadowElevation = if (event.widgetShape == WidgetShape.TRANSPARENT) 0.dp else 6.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = event.title.ifBlank { "Event Title" },
                        color = textCol,
                        fontFamily = fontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = breakdown.primaryNumber,
                            color = accentCol,
                            fontFamily = fontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${breakdown.primaryUnit} ${breakdown.statusPrefix}",
                            color = textCol.copy(alpha = 0.70f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { breakdown.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = accentCol,
                        trackColor = textCol.copy(alpha = 0.12f)
                    )
                }
            }
        }
    }
}
