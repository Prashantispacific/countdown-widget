package dev.countdown.clean.ui.screens

import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle as ComposeFontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.countdown.clean.model.CountdownEvent
import dev.countdown.clean.model.EventCategory
import dev.countdown.clean.model.SortOrder
import dev.countdown.clean.ui.components.CountdownCard
import dev.countdown.clean.util.TimeCalculator
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    events: List<CountdownEvent>,
    nowMillis: Long,
    sortOrder: SortOrder,
    isGridView: Boolean,
    onSortChange: (SortOrder) -> Unit,
    onToggleGridView: () -> Unit,
    onAddNew: () -> Unit,
    onEditEvent: (CountdownEvent) -> Unit,
    onTogglePin: (CountdownEvent) -> Unit,
    onDeleteEvent: (CountdownEvent) -> Unit,
    onUndoDelete: (CountdownEvent) -> Unit,
    onOpenCalendarImport: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddWidget: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<EventCategory?>(null) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val todayLabel = remember {
        val today = LocalDate.now()
        val dow = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase()
        val mon = today.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase()
        "$dow • $mon ${today.dayOfMonth}"
    }

    val filteredEvents = remember(events, searchQuery, selectedCategory, sortOrder, nowMillis) {
        events
            .filter { event ->
                val matchesCategory = selectedCategory == null || event.category == selectedCategory
                val matchesQuery = searchQuery.isBlank() ||
                    event.title.contains(searchQuery, ignoreCase = true) ||
                    event.notes.contains(searchQuery, ignoreCase = true)
                matchesCategory && matchesQuery
            }
            .sortedWith(
                compareByDescending<CountdownEvent> { it.isPinned }
                    .thenComparator { a, b ->
                        when (sortOrder) {
                            SortOrder.SOONEST -> {
                                val ta = TimeCalculator.nextEffectiveTarget(a.targetEpochMillis, a.recurrence, nowMillis)
                                val tb = TimeCalculator.nextEffectiveTarget(b.targetEpochMillis, b.recurrence, nowMillis)
                                ta.compareTo(tb)
                            }
                            SortOrder.LATEST -> {
                                val ta = TimeCalculator.nextEffectiveTarget(a.targetEpochMillis, a.recurrence, nowMillis)
                                val tb = TimeCalculator.nextEffectiveTarget(b.targetEpochMillis, b.recurrence, nowMillis)
                                tb.compareTo(ta)
                            }
                            SortOrder.ALPHABETICAL -> a.title.compareTo(b.title, ignoreCase = true)
                            SortOrder.CREATED -> b.createdEpochMillis.compareTo(a.createdEpochMillis)
                        }
                    }
            )
    }

    val handleDelete: (CountdownEvent) -> Unit = { target ->
        onDeleteEvent(target)
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "Deleted \"${target.title}\"",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndoDelete(target)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Ambient radial aura at top for atmospheric depth
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.14f),
                            secondaryColor.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(220f, 140f),
                        radius = 650f
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onAddNew,
                    shape = RoundedCornerShape(20.dp),
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("New", fontWeight = FontWeight.Medium) }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                // Artistic Editorial Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Minimal orbital emblem
                            Canvas(modifier = Modifier.size(14.dp)) {
                                drawArc(
                                    color = primaryColor,
                                    startAngle = -60f,
                                    sweepAngle = 250f,
                                    useCenter = false,
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawCircle(
                                    color = primaryColor,
                                    radius = 2.2.dp.toPx(),
                                    center = center
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$todayLabel  •  ${events.size} ${if (events.size == 1) "EVENT" else "EVENTS"}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.8.sp,
                                color = primaryColor.copy(alpha = 0.85f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Two-tone editorial title pairing
                        val lightFamily = remember { FontFamily(Typeface.create("sans-serif-light", Typeface.NORMAL)) }
                        val serifFamily = remember { FontFamily.Serif }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontFamily = lightFamily,
                                        fontSize = 31.sp,
                                        letterSpacing = (-0.6).sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                ) {
                                    append("Count")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontFamily = serifFamily,
                                        fontStyle = ComposeFontStyle.Italic,
                                        fontSize = 31.sp,
                                        color = primaryColor
                                    )
                                ) {
                                    append("downs")
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Subtle gradient accent line
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(primaryColor, Color.Transparent)
                                    ),
                                    RoundedCornerShape(1.dp)
                                )
                        )
                    }

                    // Frosted pill action buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            IconButton(
                                onClick = { showSearch = !showSearch; if (!showSearch) searchQuery = "" },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (showSearch) Icons.Outlined.Close else Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Box {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            ) {
                                IconButton(
                                    onClick = { showOverflowMenu = true },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.MoreVert,
                                        contentDescription = "More options",
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Add Widget to Home") },
                                    onClick = {
                                        showOverflowMenu = false
                                        onAddWidget()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Import from Calendar") },
                                    onClick = {
                                        showOverflowMenu = false
                                        onOpenCalendarImport()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isGridView) "List View" else "Grid View") },
                                    onClick = {
                                        showOverflowMenu = false
                                        onToggleGridView()
                                    }
                                )
                                HorizontalDivider()
                                SortOrder.entries.forEach { order ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Sort: ${order.label}",
                                                fontWeight = if (order == sortOrder) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            onSortChange(order)
                                            showOverflowMenu = false
                                        }
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Settings & Backup") },
                                    leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onOpenSettings()
                                    }
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search countdowns...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                if (events.size > 3) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("All") }
                            )
                        }
                        items(EventCategory.entries) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = if (selectedCategory == category) null else category
                                },
                                label = { Text(category.label) }
                            )
                        }
                    }
                }

                if (filteredEvents.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.HourglassEmpty,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (events.isEmpty()) "No countdowns yet" else "No matching countdowns",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (events.isEmpty()) {
                                    "Tap + New to create a countdown or import from your calendar."
                                } else {
                                    "Try clearing your search or category filter."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredEvents, key = { it.id }) { event ->
                            CountdownCard(
                                event = event,
                                nowMillis = nowMillis,
                                isCompact = true,
                                onClick = { onEditEvent(event) },
                                onTogglePin = { onTogglePin(event) },
                                onDelete = { handleDelete(event) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredEvents, key = { it.id }) { event ->
                            CountdownCard(
                                event = event,
                                nowMillis = nowMillis,
                                isCompact = false,
                                onClick = { onEditEvent(event) },
                                onTogglePin = { onTogglePin(event) },
                                onDelete = { handleDelete(event) }
                            )
                        }
                    }
                }
            }
        }
    }
}
