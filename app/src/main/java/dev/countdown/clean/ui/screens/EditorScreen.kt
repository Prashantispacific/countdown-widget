package dev.countdown.clean.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle as ComposeFontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.EventCategory
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.Recurrence
import dev.countdown.clean.model.ReminderLead
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.ui.components.ColorPresetPicker
import dev.countdown.clean.ui.components.WidgetLivePreview
import dev.countdown.clean.ui.components.rememberComposeFontFamily
import dev.countdown.clean.util.TimeCalculator
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initialEvent: CountdownEvent?,
    nowMillis: Long,
    onBack: () -> Unit,
    onSave: (CountdownEvent) -> Long,
    onDelete: ((CountdownEvent) -> Unit)? = null,
    onPinWidget: (Long, WidgetShape) -> Unit
) {
    val context = LocalContext.current
    val defaultTarget = remember(initialEvent) {
        initialEvent?.targetEpochMillis ?: (System.currentTimeMillis() + 7L * 86_400_000L)
    }

    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var notes by remember { mutableStateOf(initialEvent?.notes ?: "") }
    var targetMillis by remember { mutableLongStateOf(defaultTarget) }
    var isCountUp by remember { mutableStateOf(initialEvent?.isCountUp ?: false) }
    var recurrence by remember { mutableStateOf(initialEvent?.recurrence ?: Recurrence.NONE) }
    var category by remember { mutableStateOf(initialEvent?.category ?: EventCategory.PERSONAL) }
    var cardColor by remember { mutableIntStateOf(initialEvent?.cardColor ?: 0xFF0F172A.toInt()) }
    var textColor by remember { mutableIntStateOf(initialEvent?.textColor ?: 0xFFF8FAFC.toInt()) }
    var accentColor by remember { mutableIntStateOf(initialEvent?.accentColor ?: 0xFF38BDF8.toInt()) }
    var fontStyle by remember { mutableStateOf(initialEvent?.fontStyle ?: FontStyle.LIGHT) }
    var widgetShape by remember { mutableStateOf(initialEvent?.widgetShape ?: WidgetShape.ROUNDED) }
    var reminderMinutes by remember { mutableIntStateOf(initialEvent?.reminderMinutesBefore ?: -1) }
    var showSeconds by remember { mutableStateOf(initialEvent?.showSeconds ?: true) }
    var isPinned by remember { mutableStateOf(initialEvent?.isPinned ?: false) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val animCardColor by animateColorAsState(Color(cardColor), tween(320), label = "cardColor")
    val animTextColor by animateColorAsState(Color(textColor), tween(320), label = "textColor")
    val animAccentColor by animateColorAsState(Color(accentColor), tween(320), label = "accentColor")

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied */ }

    val previewEvent = CountdownEvent(
        id = initialEvent?.id ?: 0L,
        title = title.ifBlank { "My Countdown" },
        notes = notes,
        targetEpochMillis = targetMillis,
        createdEpochMillis = initialEvent?.createdEpochMillis ?: System.currentTimeMillis(),
        isCountUp = isCountUp,
        recurrence = recurrence,
        category = category,
        cardColor = animCardColor.toArgb(),
        textColor = animTextColor.toArgb(),
        accentColor = animAccentColor.toArgb(),
        fontStyle = fontStyle,
        widgetShape = widgetShape,
        reminderMinutesBefore = reminderMinutes,
        isPinned = isPinned,
        showSeconds = showSeconds
    )

    if (showDatePicker) {
        val zone = ZoneId.systemDefault()
        val currentZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(targetMillis), zone)
        val utcMillisForDatePicker = currentZdt.toLocalDate()
            .atStartOfDay(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()

        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = utcMillisForDatePicker)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedUtc = datePickerState.selectedDateMillis
                        if (selectedUtc != null) {
                            val pickedDate = Instant.ofEpochMilli(selectedUtc).atZone(ZoneId.of("UTC")).toLocalDate()
                            val newZdt = ZonedDateTime.of(pickedDate, currentZdt.toLocalTime(), zone)
                            targetMillis = newZdt.toInstant().toEpochMilli()
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val zone = ZoneId.systemDefault()
        val currentZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(targetMillis), zone)
        val timeState = rememberTimePickerState(
            initialHour = currentZdt.hour,
            initialMinute = currentZdt.minute
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newZdt = ZonedDateTime.of(
                            currentZdt.toLocalDate(),
                            LocalTime.of(timeState.hour, timeState.minute),
                            zone
                        )
                        targetMillis = newZdt.toInstant().toEpochMilli()
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Dynamic ambient aura matching selected event accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            animAccentColor.copy(alpha = 0.16f),
                            animCardColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(540f, 220f),
                        radius = 650f
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val savedId = onSave(
                                    previewEvent.copy(
                                        title = title.ifBlank { "My Countdown" },
                                        cardColor = cardColor,
                                        textColor = textColor,
                                        accentColor = accentColor
                                    )
                                )
                                onPinWidget(savedId, widgetShape)
                            },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Widgets, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(18.dp))
                            Text("Pin Widget", fontWeight = FontWeight.Medium)
                        }
                        Button(
                            onClick = {
                                onSave(
                                    previewEvent.copy(
                                        title = title.ifBlank { "My Countdown" },
                                        cardColor = cardColor,
                                        textColor = textColor,
                                        accentColor = accentColor
                                    )
                                )
                                onBack()
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Save", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                // Artistic Top Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    val lightFamily = remember { FontFamily(Typeface.create("sans-serif-light", Typeface.NORMAL)) }
                    val serifFamily = remember { FontFamily.Serif }
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontFamily = lightFamily,
                                    fontSize = 21.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            ) {
                                append(if (initialEvent == null) "New " else "Edit ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontFamily = serifFamily,
                                    fontStyle = ComposeFontStyle.Italic,
                                    fontSize = 21.sp,
                                    color = animAccentColor
                                )
                            ) {
                                append("Countdown")
                            }
                        }
                    )

                    if (initialEvent != null && onDelete != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            IconButton(
                                onClick = { onDelete(initialEvent); onBack() },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(40.dp))
                    }
                }

                // Sticky Live Preview
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    WidgetLivePreview(event = previewEvent, nowMillis = nowMillis)
                }

                // Floating Pill Tab Switcher
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Details", "Style & Widget").forEachIndexed { index, label ->
                            val selected = selectedTab == index
                            Surface(
                                onClick = { selectedTab = index },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Smooth Animated Tab Content
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                    },
                    label = "editorTab",
                    modifier = Modifier.fillMaxSize()
                ) { tab ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (tab == 0) {
                            TextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Event Title") },
                                placeholder = { Text("e.g., Summer Trip, Birthday") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    onClick = { showDatePicker = true },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(TimeCalculator.formatShortDate(targetMillis), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                Surface(
                                    onClick = { showTimePicker = true },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(targetMillis), ZoneId.systemDefault())
                                            Text("Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(String.format("%02d:%02d", zdt.hour, zdt.minute), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                            ) {
                                Column {
                                    DropdownOptionRow(
                                        icon = Icons.Outlined.Category,
                                        label = "Category",
                                        value = category.label,
                                        options = EventCategory.entries.map { it to it.label },
                                        onSelect = { category = it }
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                    DropdownOptionRow(
                                        icon = Icons.Outlined.Repeat,
                                        label = "Repeat",
                                        value = recurrence.label,
                                        options = Recurrence.entries.map { it to it.label },
                                        onSelect = { recurrence = it }
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                    DropdownOptionRow(
                                        icon = Icons.Outlined.Notifications,
                                        label = "Reminder",
                                        value = ReminderLead.fromMinutes(reminderMinutes).label,
                                        options = ReminderLead.entries.map { it to it.label },
                                        onSelect = { lead ->
                                            reminderMinutes = lead.minutesBefore
                                            if (lead != ReminderLead.NONE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.POST_NOTIFICATIONS
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (!granted) {
                                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            TextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Notes (optional)") },
                                maxLines = 2,
                                shape = RoundedCornerShape(18.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Count Up Mode", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Text(
                                            "Track time elapsed since a past date",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(checked = isCountUp, onCheckedChange = { isCountUp = it })
                                }
                            }
                        } else {
                            Text("Widget Shape", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(WidgetShape.entries.size) { index ->
                                    val shape = WidgetShape.entries[index]
                                    val selected = widgetShape == shape
                                    Surface(
                                        onClick = { widgetShape = shape },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                        )
                                    ) {
                                        Text(
                                            text = shape.label,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            Text("Font", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(FontStyle.entries.size) { index ->
                                    val font = FontStyle.entries[index]
                                    val selected = fontStyle == font
                                    Surface(
                                        onClick = { fontStyle = font },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                        )
                                    ) {
                                        Text(
                                            text = font.label,
                                            fontFamily = rememberComposeFontFamily(font),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            ColorPresetPicker(
                                selectedCardColor = cardColor,
                                onSelectPreset = { preset ->
                                    cardColor = preset.cardColor
                                    textColor = preset.textColor
                                    accentColor = preset.accentColor
                                }
                            )

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Pin to Top", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Show Seconds in App", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Switch(checked = showSeconds, onCheckedChange = { showSeconds = it })
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> DropdownOptionRow(
    icon: ImageVector,
    label: String,
    value: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (item, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
