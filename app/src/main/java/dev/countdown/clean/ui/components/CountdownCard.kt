package dev.countdown.clean.ui.components

import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(0.8.dp, textCol.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 16.dp else 20.dp)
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
                        tint = accentCol.copy(alpha = 0.8f),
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

            Spacer(modifier = Modifier.height(16.dp))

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

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { breakdown.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp)),
                color = accentCol.copy(alpha = 0.85f),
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
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Text(
            text = label,
            color = textColor.copy(alpha = 0.50f),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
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
        if (event.widgetShape == WidgetShape.CIRCLE) {
            Surface(
                modifier = Modifier.size(144.dp),
                shape = CircleShape,
                color = cardBg,
                border = BorderStroke(0.8.dp, textCol.copy(alpha = 0.10f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { breakdown.progressFraction },
                        modifier = Modifier.size(130.dp),
                        color = accentCol,
                        trackColor = textCol.copy(alpha = 0.12f),
                        strokeWidth = 4.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = event.title.ifBlank { "Event Title" },
                            color = textCol.copy(alpha = 0.78f),
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 22.dp)
                        )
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
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                border = BorderStroke(
                    0.8.dp,
                    textCol.copy(alpha = if (event.widgetShape == WidgetShape.TRANSPARENT) 0.25f else 0.08f)
                )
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
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp)),
                        color = accentCol,
                        trackColor = textCol.copy(alpha = 0.12f)
                    )
                }
            }
        }
    }
}
