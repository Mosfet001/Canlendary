package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Event
import com.example.data.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarViewModel(private val repository: EventRepository) : ViewModel() {

    // Current year-month displayed in the calendar grid
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    // Selected date for viewing events below the calendar
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    // Dialog state for creating a new event
    private val _showAddEventDialog = MutableStateFlow(false)
    val showAddEventDialog: StateFlow<Boolean> = _showAddEventDialog.asStateFlow()

    // Pre-filled date for the new event dialog (set when double-tapping a day)
    private val _dialogDate = MutableStateFlow<LocalDate?>(null)
    val dialogDate: StateFlow<LocalDate?> = _dialogDate.asStateFlow()

    // Form inputs for adding a new event
    val eventTitle = MutableStateFlow("")
    val eventDescription = MutableStateFlow("")
    val eventStartTime = MutableStateFlow("09:00")
    val eventEndTime = MutableStateFlow("10:00")
    val eventColorHex = MutableStateFlow("#EF5350") // Default to Red/Coral

    // List of predefined vibrant colors for event categorization
    val availableColors = listOf(
        "#EF5350", // Red/Coral
        "#EC407A", // Pink
        "#AB47BC", // Purple
        "#5C6BC0", // Indigo
        "#42A5F5", // Blue
        "#26A69A", // Teal
        "#66BB6A", // Green
        "#FFCA28", // Yellow/Amber
        "#FFA726", // Orange
        "#FF7043"  // Deep Orange
    )

    // Load all events from the repository
    val allEvents: StateFlow<List<Event>> = repository.allEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Events for the selected date
    val selectedDateEvents: StateFlow<List<Event>> = combine(allEvents, _selectedDate) { events, selected ->
        val selectedStr = selected.format(DateTimeFormatter.ISO_LOCAL_DATE)
        events.filter { it.date == selectedStr }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Events grouped by date string to render indicators (colored dots) in the monthly grid
    val eventsByDate: StateFlow<Map<String, List<Event>>> = combine(allEvents) { (events) ->
        events.groupBy { it.date }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun showAddDialog(date: LocalDate) {
        _dialogDate.value = date
        // Default values
        eventTitle.value = ""
        eventDescription.value = ""
        eventStartTime.value = "09:00"
        eventEndTime.value = "10:00"
        eventColorHex.value = availableColors.random() // pick a fun default color
        _showAddEventDialog.value = true
    }

    fun hideAddDialog() {
        _showAddEventDialog.value = false
        _dialogDate.value = null
    }

    fun saveEvent() {
        val dateObj = _dialogDate.value ?: return
        val title = eventTitle.value.trim()
        if (title.isEmpty()) return // Title is mandatory

        val event = Event(
            title = title,
            description = eventDescription.value.trim(),
            date = dateObj.format(DateTimeFormatter.ISO_LOCAL_DATE),
            startTime = eventStartTime.value,
            endTime = eventEndTime.value,
            colorHex = eventColorHex.value
        )

        viewModelScope.launch {
            repository.insert(event)
            hideAddDialog()
            // Automatically select the day we added the event to so they see it instantly!
            selectDate(dateObj)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            repository.delete(event)
        }
    }

    // Factory to instantiate ViewModel with EventRepository constructor parameter
    class Factory(private val repository: EventRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return CalendarViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
