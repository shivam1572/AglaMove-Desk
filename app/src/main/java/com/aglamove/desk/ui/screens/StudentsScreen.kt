package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.data.Student
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.ExportUtils

@Composable
fun StudentsScreen(
    institute: InstituteState,
    students: List<Student>,
    onApprove: (String, Int) -> Unit,
    onUpdateStudent: (Student) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var editingStudent by remember { mutableStateOf<Student?>(null) }

    val filtered = students.filter {
        val matchesText = it.name.contains(query, true) || it.id.contains(query, true) || it.phone.contains(query, true)
        val matchesFilter = when (filter) {
            "Pending" -> it.status == "pending"
            "Approved" -> it.status == "approved"
            "Due" -> it.status == "due"
            else -> true
        }
        matchesText && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize().background(WarmCream).padding(16.dp)) {
        Text("Students & Admissions", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Spacer(Modifier.height(8.dp))

        // Export Excel/CSV & PDF row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { ExportUtils.exportStudentsCsv(context, students) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.TableChart, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Excel (CSV)", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { ExportUtils.exportStudentsPdf(context, institute, students) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Export PDF", fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search name, ID, phone") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Pending", "Approved", "Due").forEach { tab ->
                FilterChip(selected = filter == tab, onClick = { filter = tab }, label = { Text(tab) })
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { s ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${s.name} (${s.id})", fontWeight = FontWeight.Bold, color = ForestGreenDark)
                                Text("${s.phone} • ${s.shift}", fontSize = 12.sp, color = MutedText)
                                Text(
                                    "Seat: ${s.seatNumber ?: "Unassigned"} • Status: ${s.status.uppercase()} • Paid: ₹${s.feePaid} • Due: ${s.dueDate}",
                                    fontSize = 11.sp,
                                    color = ForestGreen
                                )
                            }
                            if (s.status == "pending") {
                                Button(
                                    onClick = {
                                        val nextSeat = (1..institute.totalSeats).firstOrNull { seat ->
                                            students.none { it.seatNumber == seat }
                                        } ?: 1
                                        onApprove(s.id, nextSeat)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Approve", fontSize = 12.sp) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editingStudent = s }) {
                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit Details", fontSize = 12.sp)
                            }
                            TextButton(onClick = { ExportUtils.generateFeeInvoicePdf(context, institute, s) }) {
                                Icon(Icons.Default.Receipt, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Invoice PDF", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    editingStudent?.let { s ->
        EditStudentDialog(
            student = s,
            onDismiss = { editingStudent = null },
            onSave = { updated ->
                onUpdateStudent(updated)
                editingStudent = null
            }
        )
    }
}

@Composable
private fun EditStudentDialog(
    student: Student,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var name by remember { mutableStateOf(student.name) }
    var phone by remember { mutableStateOf(student.phone) }
    var shift by remember { mutableStateOf(student.shift) }
    var seat by remember { mutableStateOf(student.seatNumber?.toString() ?: "") }
    var status by remember { mutableStateOf(student.status) }
    var feePaid by remember { mutableStateOf(student.feePaid.toString()) }
    var dueDate by remember { mutableStateOf(student.dueDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${student.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(value = shift, onValueChange = { shift = it }, label = { Text("Shift") }, singleLine = true)
                OutlinedTextField(value = seat, onValueChange = { seat = it.filter(Char::isDigit) }, label = { Text("Seat Number") }, singleLine = true)
                OutlinedTextField(value = status, onValueChange = { status = it.lowercase() }, label = { Text("Status (pending/approved/due)") }, singleLine = true)
                OutlinedTextField(value = feePaid, onValueChange = { feePaid = it.filter(Char::isDigit) }, label = { Text("Fee Paid (₹)") }, singleLine = true)
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        student.copy(
                            name = name.ifBlank { student.name },
                            phone = phone.ifBlank { student.phone },
                            shift = shift.ifBlank { student.shift },
                            seatNumber = seat.toIntOrNull(),
                            status = status.ifBlank { student.status },
                            feePaid = feePaid.toIntOrNull() ?: student.feePaid,
                            dueDate = dueDate.ifBlank { student.dueDate }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text("Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
