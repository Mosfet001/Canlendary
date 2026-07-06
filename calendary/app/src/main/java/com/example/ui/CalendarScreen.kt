package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Event
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    modifier: Modifier = Modifier
) {
    val currentMonth by viewModel.currentMonth.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val eventsByDate by viewModel.eventsByDate.collectAsState()
    val selectedDateEvents by viewModel.selectedDateEvents.collectAsState()
    val showAddDialog by viewModel.showAddEventDialog.collectAsState()
    val dialogDate by viewModel.dialogDate.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Color Calendar",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                actions = {
                    // Quick navigation back to Today
                    IconButton(
                        onClick = {
                            val today = LocalDate.now()
                            viewModel.selectDate(today)
                            // Update currentMonth view to today's month
                            val targetMonth = YearMonth.of(today.year, today.month)
                            if (currentMonth != targetMonth) {
                                // Simple reflection of state: we can adjust currentMonth via selecting today's month
                                // To make this clean, we can just reset YearMonth to now in viewModel
                                viewModel.selectDate(today)
                                // We can also navigate current view back
                                while (viewModel.currentMonth.value.isAfter(targetMonth)) {
                                    viewModel.previousMonth()
                                }
                                while (viewModel.currentMonth.value.isBefore(targetMonth)) {
                                    viewModel.nextMonth()
                                }
                            }
                        },
                        modifier = Modifier.testTag("today_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = "Navigate to Today",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            // Easy standard way to add an event to the currently selected day
            Button(
                onClick = { viewModel.showAddDialog(selectedDate) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("add_event_fab")
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Event"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Event")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Month Header Selector Card
            MonthSelectorHeader(
                currentMonth = currentMonth,
                onPreviousMonth = { viewModel.previousMonth() },
                onNextMonth = { viewModel.nextMonth() }
            )

            // Calendar Grid Container Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    // Week Days Row (Sun - Sat)
                    WeekDayLabelsRow()

                    Spacer(modifier = Modifier.height(8.dp))

                    // Calendar Month Days Grid
                    CalendarDaysGrid(
                        currentMonth = currentMonth,
                        selectedDate = selectedDate,
                        eventsByDate = eventsByDate,
                        onDaySelected = { viewModel.selectDate(it) },
                        onDayDoubleTapped = { viewModel.showAddDialog(it) }
                    )
                }
            }

            // Tip Banner / Interaction Guide
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Tip",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Tip: Double tap any day to quickly add an event.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Events List Section Header
            Text(
                text = "Events for ${selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"))}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            // Events Scrollable List
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                if (selectedDateEvents.isEmpty()) {
                    EmptyEventsState()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("events_list")
                    ) {
                        items(selectedDateEvents, key = { it.id }) { event ->
                            EventListItemCard(
                                event = event,
                                onDelete = { viewModel.deleteEvent(event) }
                            )
                        }
                        // Spacer to make sure FAB doesn't overlay bottom content too much
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }

        // Add Event Dialog
        if (showAddDialog && dialogDate != null) {
            AddEventDialog(
                date = dialogDate!!,
                viewModel = viewModel,
                onDismiss = { viewModel.hideAddDialog() },
                onSave = { viewModel.saveEvent() }
            )
        }
    }
}

@Composable
fun MonthSelectorHeader(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPreviousMonth,
            modifier = Modifier.testTag("prev_month_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous Month",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("month_title")
        )

        IconButton(
            onClick = onNextMonth,
            modifier = Modifier.testTag("next_month_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next Month",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun WeekDayLabelsRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val daysOfWeek = listOf(
            DayOfWeek.SUNDAY,
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY
        )
        daysOfWeek.forEach { dayOfWeek ->
            Text(
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (dayOfWeek == DayOfWeek.SUNDAY || dayOfWeek == DayOfWeek.SATURDAY) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                }
            )
        }
    }
}

@Composable
fun CalendarDaysGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    eventsByDate: Map<String, List<Event>>,
    onDaySelected: (LocalDate) -> Unit,
    onDayDoubleTapped: (LocalDate) -> Unit
) {
    // Math to construct the 42 days grid starting on Sunday
    val firstOfMonth = currentMonth.atDay(1)
    val prefixDays = firstOfMonth.dayOfWeek.value % 7 // Monday is 1, Sunday is 7. Mod 7 gives Sun=0, Mon=1...
    val firstDayOfGrid = firstOfMonth.minusDays(prefixDays.toLong())

    val totalGridCells = 42
    val rows = 6
    val cols = 7

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (c in 0 until cols) {
                    val index = r * cols + c
                    val cellDate = firstDayOfGrid.plusDays(index.toLong())
                    val isCurrentMonth = cellDate.month == currentMonth.month && cellDate.year == currentMonth.year
                    val isSelected = cellDate == selectedDate
                    val isToday = cellDate == LocalDate.now()

                    val dateStr = cellDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val dayEvents = eventsByDate[dateStr] ?: emptyList()

                    CalendarDayCell(
                        date = cellDate,
                        isCurrentMonth = isCurrentMonth,
                        isSelected = isSelected,
                        isToday = isToday,
                        events = dayEvents,
                        onSelected = onDaySelected,
                        onDoubleTapped = onDayDoubleTapped,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    events: List<Event>,
    onSelected: (LocalDate) -> Unit,
    onDoubleTapped: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    // Custom tap gesture detection for Double Tap (add event) and Tap (select day)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.secondaryContainer
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .pointerInput(date) {
                detectTapGestures(
                    onTap = { onSelected(date) },
                    onDoubleTap = { onDoubleTapped(date) }
                )
            }
            .testTag("day_cell_${date.format(DateTimeFormatter.ISO_LOCAL_DATE)}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Date number Text
            Text(
                text = date.dayOfMonth.toString(),
                fontWeight = if (isToday || isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 15.sp,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.onSecondaryContainer
                    isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                },
                modifier = Modifier.padding(top = 4.dp)
            )

            // Event indicators row (colored dots) at the bottom
            if (events.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    // Show up to 3 tiny colorful circles, if more, add a smaller circle or simply cap it
                    val maxIndicatorsToShow = 3
                    val displayEvents = events.take(maxIndicatorsToShow)
                    displayEvents.forEachIndexed { idx, event ->
                        val color = try {
                            Color(android.graphics.Color.parseColor(event.colorHex))
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        }

                        // Adjust dot color to contrast if cell is selected
                        val finalColor = if (isSelected) Color.White else color

                        Box(
                            modifier = Modifier
                                .padding(horizontal = 1.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(finalColor)
                        )
                    }

                    if (events.size > maxIndicatorsToShow) {
                        // indicator of overflow
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 1.dp)
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        )
                    }
                }
            } else {
                // Empty spacer to keep cell height balanced
                Spacer(modifier = Modifier.height(11.dp))
            }
        }
    }
}

@Composable
fun EventListItemCard(
    event: Event,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val eventColor = remember(event.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(event.colorHex))
        } catch (e: Exception) {
            Color(0xFFEF5350)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("event_item_${event.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Color Left Bar Strip
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(eventColor)
            )

            // Content Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Display Time Frame with an icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Time",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${event.startTime} - ${event.endTime}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }

                if (event.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Delete action button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("delete_event_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Event",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun EmptyEventsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp)
            .testTag("empty_events_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.EventNote,
            contentDescription = "No Events",
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No events scheduled",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Double tap a calendar day to add a colorful event, or tap the button below.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEventDialog(
    date: LocalDate,
    viewModel: CalendarViewModel,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val title by viewModel.eventTitle.collectAsState()
    val description by viewModel.eventDescription.collectAsState()
    val startTime by viewModel.eventStartTime.collectAsState()
    val endTime by viewModel.eventEndTime.collectAsState()
    val selectedColor by viewModel.eventColorHex.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("add_event_dialog"),
        title = {
            Column {
                Text(
                    text = "New Event",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Event Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { viewModel.eventTitle.value = it },
                    label = { Text("Event Title *") },
                    placeholder = { Text("e.g. Birthday Party") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(android.graphics.Color.parseColor(selectedColor)),
                        focusedLabelColor = Color(android.graphics.Color.parseColor(selectedColor))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_title_input")
                )

                // Event Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { viewModel.eventDescription.value = it },
                    label = { Text("Description") },
                    placeholder = { Text("e.g. Bring gifts and wear fun colors!") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_desc_input")
                )

                // Start / End Time Row Picker (fun, simple, colorful custom time-picker)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Starts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TimeIncrementPicker(
                            timeString = startTime,
                            onTimeChanged = { viewModel.eventStartTime.value = it },
                            selectedColor = selectedColor
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ends",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TimeIncrementPicker(
                            timeString = endTime,
                            onTimeChanged = { viewModel.eventEndTime.value = it },
                            selectedColor = selectedColor
                        )
                    }
                }

                // Event Color Selector Palette (CRITICAL visual color choice!)
                Column {
                    Text(
                        text = "Event Accent Color",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.availableColors.forEach { colorHex ->
                            val color = remember(colorHex) { Color(android.graphics.Color.parseColor(colorHex)) }
                            val isSelected = colorHex == selectedColor

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.eventColorHex.value = colorHex }
                                    .testTag("color_picker_$colorHex"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = title.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(android.graphics.Color.parseColor(selectedColor)),
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ),
                modifier = Modifier.testTag("save_event_button")
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_dialog_button")
            ) {
                Text("Cancel")
            }
        }
    )
}

/**
 * A beautiful visual, fully self-contained tactile Time Picker.
 * Consists of an hour increment-decrement and minute increment-decrement row.
 */
@Composable
fun TimeIncrementPicker(
    timeString: String,
    onTimeChanged: (String) -> Unit,
    selectedColor: String,
    modifier: Modifier = Modifier
) {
    val parts = timeString.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    val tintColor = remember(selectedColor) { Color(android.graphics.Color.parseColor(selectedColor)) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hour Col
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = {
                    val newHour = if (hour == 23) 0 else hour + 1
                    onTimeChanged(String.format(Locale.getDefault(), "%02d:%02d", newHour, minute))
                },
                modifier = Modifier.size(24.dp)
            ) {
                Text("+", fontWeight = FontWeight.Bold, color = tintColor)
            }
            Text(
                text = String.format(Locale.getDefault(), "%02d", hour),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
            IconButton(
                onClick = {
                    val newHour = if (hour == 0) 23 else hour - 1
                    onTimeChanged(String.format(Locale.getDefault(), "%02d:%02d", newHour, minute))
                },
                modifier = Modifier.size(24.dp)
            ) {
                Text("-", fontWeight = FontWeight.Bold, color = tintColor)
            }
        }

        Text(
            text = ":",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        // Minute Col
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = {
                    val newMin = if (minute >= 55) 0 else minute + 5
                    onTimeChanged(String.format(Locale.getDefault(), "%02d:%02d", hour, newMin))
                },
                modifier = Modifier.size(24.dp)
            ) {
                Text("+", fontWeight = FontWeight.Bold, color = tintColor)
            }
            Text(
                text = String.format(Locale.getDefault(), "%02d", minute),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
            IconButton(
                onClick = {
                    val newMin = if (minute <= 0) 55 else minute - 5
                    onTimeChanged(String.format(Locale.getDefault(), "%02d:%02d", hour, newMin))
                },
                modifier = Modifier.size(24.dp)
            ) {
                Text("-", fontWeight = FontWeight.Bold, color = tintColor)
            }
        }
    }
}
