
package com.example.pingme.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pingme.ui.theme.PingMeTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// App colours
private val PingBlue = Color(0xFF2448BE)
private val PingPurple = Color(0xFF7937D5)
private val PageBackground = Color(0xFFF5F7FF)

// Event model
private data class PingMeEvent(
    val id: Int,
    val title: String,
    val notes: String,
    val eventTime: Long
)

@Composable
fun HomeScreen(
    onLogout: () -> Unit = {}
) {

    // Temporary event storage
    val events = remember {
        mutableStateListOf<PingMeEvent>()
    }

    var nextEventId by remember {
        mutableIntStateOf(1)
    }

    var selectedEventId by remember {
        mutableStateOf<Int?>(null)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var editingEventId by remember {
        mutableStateOf<Int?>(null)
    }

    val selectedEvent = events.find {
        it.id == selectedEventId
    }

    // Show selected event details
    if (selectedEvent != null) {

        EventDetailsScreen(
            title = selectedEvent.title,
            eventTime = selectedEvent.eventTime,
            notes = selectedEvent.notes,

            onBack = {
                selectedEventId = null
            },

            onEdit = {
                editingEventId = selectedEvent.id
            },

            onDelete = {
                events.removeAll {
                    it.id == selectedEvent.id
                }
                selectedEventId = null
            }
        )

    } else {

        Scaffold(
            containerColor = PageBackground,

            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        showAddDialog = true
                    },
                    containerColor = PingBlue,
                    contentColor = Color.White
                ) {
                    Text(
                        text = "+ Add Event",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

        ) { innerPadding ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),

                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 24.dp,
                    bottom = 100.dp
                ),

                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Header with Logout
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "PingMe",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PingBlue
                        )

                        TextButton(
                            onClick = onLogout
                        ) {
                            Text(
                                text = "Logout",
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Welcome banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        PingBlue,
                                        PingPurple
                                    )
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(24.dp)
                    ) {

                        Column {

                            Text(
                                text = "Never Miss a Moment",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Keep all your important events in one place.",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // My Events heading
                item {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "My Events",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF172554)
                        )

                        Text(
                            text = "${events.size} Events",
                            fontSize = 14.sp,
                            color = PingPurple
                        )
                    }
                }

                // Empty events screen
                if (events.isEmpty()) {

                    item {

                        Card(
                            modifier = Modifier.fillMaxWidth(),

                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),

                            shape = RoundedCornerShape(18.dp)
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),

                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = "No events yet!",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = "Tap Add Event to create your first reminder.",
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                } else {

                    // Display events
                    items(
                        items = events.sortedBy {
                            it.eventTime
                        },
                        key = { it.id }
                    ) { event ->

                        EventCard(
                            event = event,

                            onOpen = {
                                selectedEventId = event.id
                            },

                            onDelete = {
                                events.removeAll {
                                    it.id == event.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Add Event Dialog
    if (showAddDialog) {

        EventFormDialog(
            initialEvent = null,

            onDismiss = {
                showAddDialog = false
            },

            onSave = { title, notes, eventTime ->

                events.add(
                    PingMeEvent(
                        id = nextEventId++,
                        title = title,
                        notes = notes,
                        eventTime = eventTime
                    )
                )

                showAddDialog = false
            }
        )
    }

    // Edit Event Dialog
    val editingEvent = events.find {
        it.id == editingEventId
    }

    if (editingEvent != null) {

        EventFormDialog(
            initialEvent = editingEvent,

            onDismiss = {
                editingEventId = null
            },

            onSave = { title, notes, eventTime ->

                val index = events.indexOfFirst {
                    it.id == editingEvent.id
                }

                if (index != -1) {

                    events[index] = editingEvent.copy(
                        title = title,
                        notes = notes,
                        eventTime = eventTime
                    )
                }

                editingEventId = null
            }
        )
    }
}

// Event Card
@Composable
private fun EventCard(
    event: PingMeEvent,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onOpen()
            },

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = event.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = PingBlue
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = formatEventTime(event.eventTime),
                fontSize = 14.sp,
                color = PingPurple
            )

            if (event.notes.isNotBlank()) {

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = event.notes,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    maxLines = 2
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Tap to view details",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        text = "Delete",
                        color = Color(0xFFD32F2F)
                    )
                }
            }
        }
    }
}

// Add/Edit Event Form
@Composable
private fun EventFormDialog(
    initialEvent: PingMeEvent?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {

    val context = LocalContext.current

    var title by remember(initialEvent?.id) {
        mutableStateOf(
            initialEvent?.title.orEmpty()
        )
    }

    var notes by remember(initialEvent?.id) {
        mutableStateOf(
            initialEvent?.notes.orEmpty()
        )
    }

    var errorMessage by remember(initialEvent?.id) {
        mutableStateOf("")
    }

    var selectedTime by remember(initialEvent?.id) {
        mutableLongStateOf(
            initialEvent?.eventTime
                ?: Calendar.getInstance().apply {
                    add(Calendar.HOUR_OF_DAY, 1)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
        )
    }

    val isEditing = initialEvent != null

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = if (isEditing) {
                    "Edit Event"
                } else {
                    "Add New Event"
                },
                color = PingBlue,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Event title
                OutlinedTextField(
                    value = title,

                    onValueChange = {
                        title = it
                        errorMessage = ""
                    },

                    label = {
                        Text("Event Title")
                    },

                    placeholder = {
                        Text("Example: Assignment deadline")
                    },

                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Notes
                OutlinedTextField(
                    value = notes,

                    onValueChange = {
                        notes = it
                    },

                    label = {
                        Text("Notes (Optional)")
                    },

                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Event Date & Time",
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = formatEventTime(selectedTime),
                    color = PingPurple
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // Date Picker
                    OutlinedButton(
                        onClick = {

                            val calendar = Calendar.getInstance().apply {
                                timeInMillis = selectedTime
                            }

                            DatePickerDialog(
                                context,

                                { _, year, month, day ->

                                    val updated =
                                        Calendar.getInstance().apply {
                                            timeInMillis = selectedTime
                                            set(year, month, day)
                                        }

                                    selectedTime =
                                        updated.timeInMillis

                                    errorMessage = ""
                                },

                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    ) {
                        Text("Choose Date")
                    }

                    // Time Picker
                    OutlinedButton(
                        onClick = {

                            val calendar =
                                Calendar.getInstance().apply {
                                    timeInMillis = selectedTime
                                }

                            TimePickerDialog(
                                context,

                                { _, hour, minute ->

                                    val updated =
                                        Calendar.getInstance().apply {
                                            timeInMillis = selectedTime

                                            set(
                                                Calendar.HOUR_OF_DAY,
                                                hour
                                            )

                                            set(
                                                Calendar.MINUTE,
                                                minute
                                            )

                                            set(Calendar.SECOND, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }

                                    selectedTime =
                                        updated.timeInMillis

                                    errorMessage = ""
                                },

                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                DateFormat.is24HourFormat(context)
                            ).show()
                        }
                    ) {
                        Text("Choose Time")
                    }
                }

                if (errorMessage.isNotEmpty()) {

                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = {

                    when {

                        title.isBlank() -> {
                            errorMessage =
                                "Please enter an event title."
                        }

                        selectedTime <= System.currentTimeMillis() -> {
                            errorMessage =
                                "Please select a future date and time."
                        }

                        else -> {
                            onSave(
                                title.trim(),
                                notes.trim(),
                                selectedTime
                            )
                        }
                    }
                }
            ) {

                Text(
                    text = if (isEditing) {
                        "Update"
                    } else {
                        "Save"
                    },
                    color = PingBlue
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

// Format date and time
private fun formatEventTime(
    timeMillis: Long
): String {

    return SimpleDateFormat(
        "EEE, dd MMM yyyy • hh:mm a",
        Locale.getDefault()
    ).format(Date(timeMillis))
}

// Jetpack Compose Preview
@Preview(
    name = "PingMe Home Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenPreview() {

    PingMeTheme {
        HomeScreen()
    }
}
