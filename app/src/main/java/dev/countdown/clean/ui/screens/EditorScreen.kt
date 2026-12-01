package dev.countdown.clean.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.EventCategory
import dev.countdown.clean.model.FontStyle
import dev.countdown.clean.model.Recurrence
import dev.countdown.clean.model.ReminderLead
import dev.countdown.clean.model.WidgetShape
import dev.countdown.clean.ui.components.ColorPresetPicker
import dev.countdown.clean.ui.components.WidgetLivePreview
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
        cardColor = cardColor,
        textColor = textColor,
        accentColor = accentColor,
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initialEvent == null) "New Countdown" else "Edit Countdown") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (initialEvent != null && onDelete != null) {
                        IconButton(onClick = { onDelete(initialEvent); onBack() }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val savedId = onSave(previewEvent.copy(title = title.ifBlank { "My Countdown" }))
                            onPinWidget(savedId, widgetShape)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Widgets, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text("Pin Widget")
                    }
                    Button(
                        onClick = {
                            onSave(previewEvent.copy(title = title.ifBlank { "My Countdown" }))
                            onBack()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Sticky Live Preview
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                WidgetLivePreview(event = previewEvent, nowMillis = nowMillis)
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Details") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Style & Widget") }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    androidx.compose.material3.TextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Title") },
                        placeholder = { Text("e.g., Summer Trip, Birthday") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Date & Time Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(TimeCalculator.formatShortDate(targetMillis), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Surface(
                            onClick = { showTimePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(targetMillis), ZoneId.systemDefault())
                                    Text("Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(String.format("%02d:%02d", zdt.hour, zdt.minute), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Clean Selector Rows (no wall of chips!)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        Column {
                            DropdownOptionRow(
                                icon = Icons.Outlined.Category,
                                label = "Category",
                                value = category.label,
                                options = EventCategory.entries.map { it to it.label },
                                onSelect = { category = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            DropdownOptionRow(
                                icon = Icons.Outlined.Repeat,
                                label = "Repeat",
                                value = recurrence.label,
                                options = Recurrence.entries.map { it to it.label },
                                onSelect = { recurrence = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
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

                    androidx.compose.material3.TextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        maxLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                } else {
                    Text("Widget Shape", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val shapes = WidgetShape.entries
                        shapes.forEachIndexed { index, shape ->
                            val shortLabel = when (shape) {
                                WidgetShape.ROUNDED -> "Card"
                                WidgetShape.CIRCLE -> "Circle Ring"
                                WidgetShape.TRANSPARENT -> "Minimal"
                            }
                            SegmentedButton(
                                selected = widgetShape == shape,
                                onClick = { widgetShape = shape },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = shapes.size)
                            ) {
                                Text(shortLabel, maxLines = 1)
                            }
                        }
                    }

                    Text("Font", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(FontStyle.entries.size) { index ->
                            val font = FontStyle.entries[index]
                            val selected = fontStyle == font
                            Surface(
                                onClick = { fontStyle = font },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = font.label,
                                    fontFamily = dev.countdown.clean.ui.components.rememberComposeFontFamily(font),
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pin to Top", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Seconds in App", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Switch(checked = showSeconds, onCheckedChange = { showSeconds = it })
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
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
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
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
