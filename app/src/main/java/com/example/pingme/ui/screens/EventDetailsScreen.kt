
package com.example.pingme.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DetailBlue = Color(0xFF2448BE)
private val DetailPurple = Color(0xFF7937D5)
private val DetailBackground = Color(0xFFF5F7FF)

@Composable
fun EventDetailsScreen(
    title: String,
    eventTime: Long,
    notes: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    BackHandler(onBack = onBack)

    val eventDate = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale.getDefault()
    ).format(Date(eventTime))

    val eventTimeText = SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    ).format(Date(eventTime))

    Scaffold(
        containerColor = DetailBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Back button
            TextButton(
                onClick = onBack
            ) {
                Text(
                    text = "← Back to Events",
                    color = DetailBlue,
                    fontSize = 16.sp
                )
            }

            // Gradient event header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                DetailBlue,
                                DetailPurple
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(26.dp)
            ) {

                Column {

                    Text(
                        text = "EVENT DETAILS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = title,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Your PingMe reminder",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // Date and time
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Event Schedule",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DetailBlue
                    )

                    HorizontalDivider()

                    Text(
                        text = "Date",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        text = eventDate,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    HorizontalDivider()

                    Text(
                        text = "Time",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        text = eventTimeText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Notes section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Notes",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DetailBlue
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = notes.ifBlank {
                            "No additional notes for this event."
                        },
                        fontSize = 15.sp,
                        color = Color.DarkGray,
                        lineHeight = 23.sp
                    )
                }
            }

            // Edit and Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DetailBlue
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Edit Event")
                }

                OutlinedButton(
                    onClick = {
                        showDeleteDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFD32F2F)
                    )
                ) {
                    Text("Delete Event")
                }
            }
        }
    }

    // Delete confirmation
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text("Delete Event?")
            },

            text = {
                Text(
                    "Are you sure you want to delete this event?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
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
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EventDetailsPreview() {

    EventDetailsScreen(
        title = "Assignment Submission",
        eventTime = System.currentTimeMillis(),
        notes = "Submit the Mobile App Development assignment.",
        onBack = {},
        onEdit = {},
        onDelete = {}
    )
}
