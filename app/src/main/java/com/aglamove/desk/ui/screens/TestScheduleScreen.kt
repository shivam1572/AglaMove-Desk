package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.ScheduledTest
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.ExportUtils

@Composable
fun TestScheduleScreen(
    tests: List<ScheduledTest>,
    isAdmin: Boolean,
    onAddOrEditTest: (ScheduledTest) -> Unit,
    onDeleteTest: (String) -> Unit
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var editingTest by remember { mutableStateOf<ScheduledTest?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Scheduled Tests",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (isAdmin) {
                Button(
                    onClick = { editingTest = null; showDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(Icons.Default.Event, null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Schedule Test", fontSize = 12.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (tests.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Text(
                    "No tests scheduled yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth().padding(18.dp)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tests, key = { it.id }) { t ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(t.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                                    Text("${t.subject} • ${t.targetShift}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(color = appMintContainer(), shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        "${t.maxMarks} Marks",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                "Date: ${t.date}  •  Time: ${t.time}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (t.instructions.isNotBlank()) {
                                Text(t.instructions, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isAdmin) {
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = { editingTest = t; showDialog = true }) {
                                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit", fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { onDeleteTest(t.id) }) {
                                        Icon(Icons.Default.Delete, null, tint = appDangerColor(), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delete", color = appDangerColor(), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf(editingTest?.title ?: "") }
        var subject by remember { mutableStateOf(editingTest?.subject ?: "") }
        var date by remember { mutableStateOf(editingTest?.date ?: ExportUtils.todayStr()) }
        var time by remember { mutableStateOf(editingTest?.time ?: "09:00 AM") }
        var maxMarks by remember { mutableStateOf(editingTest?.maxMarks?.toString() ?: "100") }
        var shift by remember { mutableStateOf(editingTest?.targetShift ?: "All Shifts") }
        var instructions by remember { mutableStateOf(editingTest?.instructions ?: "") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingTest == null) "Schedule New Test" else "Edit Scheduled Test", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Test Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject / Syllabus") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it.filter(Char::isDigit) }, label = { Text("Max Marks") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("All Shifts", "Morning Shift", "Evening Shift", "Full Day").forEach { s ->
                            FilterChip(selected = shift == s, onClick = { shift = s }, label = { Text(s, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions (Optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            val t = ScheduledTest(
                                id = editingTest?.id ?: "TST-${System.currentTimeMillis()}",
                                title = title.trim(),
                                subject = subject.ifBlank { "General" },
                                date = date.ifBlank { ExportUtils.todayStr() },
                                time = time.ifBlank { "09:00 AM" },
                                maxMarks = maxMarks.toIntOrNull() ?: 100,
                                targetShift = shift,
                                instructions = instructions.trim()
                            )
                            onAddOrEditTest(t)
                            ExportUtils.sendLocalNoticeNotification(
                                context,
                                "Test Scheduled: ${t.title}",
                                "${t.subject} on ${t.date} at ${t.time} (${t.maxMarks} marks)"
                            )
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text("Save & Notify", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}
