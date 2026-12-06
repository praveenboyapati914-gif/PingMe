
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pingme.ui.theme.PingMeTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// App colours
private val PingBlue = Color(0xFF2448BE)
private val PingPurple = Color(0xFF7937D5)
private val PageBackground = Color(0xFFF5F7FF)

// Firestore event model
private data class PingMeEvent(
    val id: String,
    val title: String,
    val notes: String,
    val eventTime: Long
)

@Composable
fun HomeScreen(
    onLogout: () -> Unit = {}
) {

    // Prevent Firebase access during Compose Preview
    val isPreview = LocalInspectionMode.current

    val userId = if (isPreview) {
        null
    } else {
        FirebaseAuth.getInstance().currentUser?.uid
    }

    // Each user has their own events collection
    val eventsCollection = remember(userId) {
        if (userId != null) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .collection("events")
        } else {
            null
        }
    }

    // Event list, including sample data for Preview
    val events = remember(userId, isPreview) {
        mutableStateListOf<PingMeEvent>().apply {
            if (isPreview) {
                val tomorrow = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 14)
                    set(Calendar.MINUTE, 0)
                }.timeInMillis

                add(
                    PingMeEvent(
                        id = "preview-1",
                        title = "Assignment Submission",
                        notes = "Submit the mobile app assignment.",
                        eventTime = tomorrow
                    )
                )

                add(
                    PingMeEvent(
                        id = "preview-2",
                        title = "Project Meeting",
                        notes = "Discuss project progress.",
                        eventTime = tomorrow + 86400000L
                    )
                )
            }
        }
    }

    var isLoading by remember(userId, isPreview) {
        mutableStateOf(!isPreview && userId != null)
    }

    var loadError by remember(userId) {
        mutableStateOf<String?>(null)
    }

    var actionError by remember {
        mutableStateOf<String?>(null)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var formError by remember {
        mutableStateOf("")
    }

    var selectedEventId by remember {
        mutableStateOf<String?>(null)
    }

    var editingEventId by remember {
        mutableStateOf<String?>(null)
    }

    var pendingDeleteId by remember {
        mutableStateOf<String?>(null)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    // Listen for Firestore changes in real time
    DisposableEffect(eventsCollection) {

        val registration = eventsCollection
            ?.addSnapshotListener { snapshot, error ->

                if (error != null) {
                    loadError = error.localizedMessage
                        ?: "Unable to load events."
                    isLoading = false

                } else if (snapshot != null) {

                    val loadedEvents = snapshot.documents.mapNotNull { doc ->

                        val eventTime = doc.getLong("eventTime")
                            ?: return@mapNotNull null

                        PingMeEvent(
                            id = doc.id,
                            title = doc.getString("title").orEmpty(),
                            notes = doc.getString("notes").orEmpty(),
                            eventTime = eventTime
                        )
                    }

                    events.clear()
                    events.addAll(loadedEvents)

                    loadError = null
                    isLoading = false
                }
            }

        onDispose {
            registration?.remove()
        }
    }

    fun closeEventForm() {
        showAddDialog = false
        editingEventId = null
        formError = ""
    }

    // Delete an event from Firestore
    fun deleteEvent(
        eventId: String,
        onDeleted: () -> Unit
    ) {
        if (isPreview) {
            events.removeAll { it.id == eventId }
            onDeleted()
        } else {
            val collection = eventsCollection

            if (collection == null) {
                actionError = "You must be logged in."
            } else {
                collection.document(eventId)
                    .delete()
                    .addOnSuccessListener {
                        onDeleted()
                    }
                    .addOnFailureListener { error ->
                        actionError = error.localizedMessage
                            ?: "Failed to delete event."
                    }
            }
        }
    }

    // Protect the Home screen from unsigned users
    if (!isPreview && userId == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Please log in to view your events.")

                Spacer(Modifier.height(12.dp))

                Button(onClick = onLogout) {
                    Text("Go to Login")
                }
            }
        }
        return
    }

    val selectedEvent = events.find {
        it.id == selectedEventId
    }

    // Event Details Screen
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
                formError = ""
            },

            onDelete = {
                deleteEvent(selectedEvent.id) {
                    selectedEventId = null
                }
            }
        )

    } else {

        // Main Home Screen
        Scaffold(
            containerColor = PageBackground,

            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        showAddDialog = true
                        formError = ""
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

                // Header and Logout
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

                        TextButton(onClick = onLogout) {
                            Text(
                                text = "Logout",
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Gradient welcome banner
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

                            Spacer(Modifier.height(8.dp))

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
                            color = PingPurple
                        )
                    }
                }

                // Loading state
                if (isLoading) {

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = PingBlue
                            )
                        }
                    }

                } else if (loadError != null) {

                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = "Unable to load events",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(loadError.orEmpty())
                            }
                        }
                    }

                } else if (events.isEmpty()) {

                    // No events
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

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = "Tap Add Event to create your first reminder.",
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                } else {

                    // Firestore events
                    items(
                        items = events.sortedBy { it.eventTime },
                        key = { it.id }
                    ) { event ->

                        EventCard(
                            event = event,

                            onOpen = {
                                selectedEventId = event.id
                            },

                            onDelete = {
                                pendingDeleteId = event.id
                            }
                        )
                    }
                }
            }
        }
    }

    // Add or Edit Event dialog
    val editingEvent = events.find {
        it.id == editingEventId
    }

    if (showAddDialog || editingEvent != null) {

        EventFormDialog(
            initialEvent = editingEvent,
            isSaving = isSaving,
            saveError = formError,

            onDismiss = {
                if (!isSaving) {
                    closeEventForm()
                }
            },

            onSave = { title, notes, eventTime ->

                if (!isSaving) {

                    isSaving = true
                    formError = ""

                    if (isPreview) {

                        if (editingEvent == null) {
                            events.add(
                                PingMeEvent(
                                    id = "preview-${System.nanoTime()}",
                                    title = title,
                                    notes = notes,
                                    eventTime = eventTime
                                )
                            )
                        } else {
                            val index = events.indexOfFirst {
                                it.id == editingEvent.id
                            }

                            if (index >= 0) {
                                events[index] = editingEvent.copy(
                                    title = title,
                                    notes = notes,
                                    eventTime = eventTime
                                )
                            }
                        }

                        isSaving = false
                        closeEventForm()

                    } else {

                        val collection = eventsCollection

                        if (collection == null) {
                            isSaving = false
                            formError = "Please log in again."

                        } else {

                            val data = mapOf<String, Any>(
                                "title" to title,
                                "notes" to notes,
                                "eventTime" to eventTime,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )

                            if (editingEvent == null) {

                                // CREATE EVENT
                                val newData = data + mapOf(
                                    "createdAt" to FieldValue.serverTimestamp()
                                )

                                collection.add(newData)
                                    .addOnSuccessListener {
                                        isSaving = false
                                        closeEventForm()
                                    }
                                    .addOnFailureListener { error ->
                                        isSaving = false
                                        formError = error.localizedMessage
                                            ?: "Failed to save event."
                                    }

                            } else {

                                // UPDATE EVENT
                                collection.document(editingEvent.id)
                                    .update(data)
                                    .addOnSuccessListener {
                                        isSaving = false
                                        closeEventForm()
                                    }
                                    .addOnFailureListener { error ->
                                        isSaving = false
                                        formError = error.localizedMessage
                                            ?: "Failed to update event."
                                    }
                            }
                        }
                    }
                }
            }
        )
    }

    // Confirm deletion from Home screen
    if (pendingDeleteId != null) {

        val eventId = pendingDeleteId!!

        AlertDialog(
            onDismissRequest = {
                pendingDeleteId = null
            },
            title = {
                Text("Delete Event?")
            },
            text = {
                Text("Are you sure you want to delete this event?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteId = null

                        deleteEvent(eventId) {
                            if (selectedEventId == eventId) {
                                selectedEventId = null
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Show Firestore operation errors
    if (actionError != null) {

        AlertDialog(
            onDismissRequest = {
                actionError = null
            },
            title = {
                Text("Something went wrong")
            },
            text = {
                Text(actionError.orEmpty())
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        actionError = null
                    }
                ) {
                    Text("OK")
                }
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
            .clickable { onOpen() },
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

            Spacer(Modifier.height(8.dp))

            Text(
                text = formatEventTime(event.eventTime),
                fontSize = 14.sp,
                color = PingPurple
            )

            if (event.notes.isNotBlank()) {

                Spacer(Modifier.height(8.dp))

                Text(
                    text = event.notes,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    maxLines = 2
                )
            }

            Spacer(Modifier.height(10.dp))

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

                TextButton(onClick = onDelete) {
                    Text(
                        text = "Delete",
                        color = Color(0xFFD32F2F)
                    )
                }
            }
        }
    }
}

// Shared Add/Edit Event Form
@Composable
private fun EventFormDialog(
    initialEvent: PingMeEvent?,
    isSaving: Boolean,
    saveError: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {

    val context = LocalContext.current

    var title by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.title.orEmpty())
    }

    var notes by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.notes.orEmpty())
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
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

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
                    enabled = !isSaving,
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

                    // Choose Date
                    OutlinedButton(
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        onClick = {

                            val calendar = Calendar.getInstance().apply {
                                timeInMillis = selectedTime
                            }

                            DatePickerDialog(
                                context,
                                { _, year, month, day ->

                                    val updated = Calendar.getInstance().apply {
                                        timeInMillis = selectedTime
                                        set(year, month, day)
                                    }

                                    selectedTime = updated.timeInMillis
                                    errorMessage = ""
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    ) {
                        Text("Date")
                    }

                    // Choose Time
                    OutlinedButton(
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        onClick = {

                            val calendar = Calendar.getInstance().apply {
                                timeInMillis = selectedTime
                            }

                            TimePickerDialog(
                                context,
                                { _, hour, minute ->

                                    val updated = Calendar.getInstance().apply {
                                        timeInMillis = selectedTime

                                        set(Calendar.HOUR_OF_DAY, hour)
                                        set(Calendar.MINUTE, minute)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }

                                    selectedTime = updated.timeInMillis
                                    errorMessage = ""
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                DateFormat.is24HourFormat(context)
                            ).show()
                        }
                    ) {
                        Text("Time")
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                if (saveError.isNotEmpty()) {
                    Text(
                        text = saveError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = {
                    when {
                        title.isBlank() -> {
                            errorMessage = "Please enter an event title."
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

                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isEditing) "Update" else "Save",
                        color = PingBlue
                    )
                }
            }
        },

        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

// Format Event Date & Time
private fun formatEventTime(
    timeMillis: Long
): String {
    return SimpleDateFormat(
        "EEE, dd MMM yyyy • hh:mm a",
        Locale.getDefault()
    ).format(Date(timeMillis))
}

// Jetpack Compose Preview (does not access Firebase)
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
