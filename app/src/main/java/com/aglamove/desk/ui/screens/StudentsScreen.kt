package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.Student
import com.aglamove.desk.ui.theme.*

@Composable
fun StudentsScreen(
    students: List<Student>,
    onApprove: (String, Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }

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
        Text("Students & Approvals", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search name, ID, phone") },
            singleLine = true,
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
            items(filtered) { s ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${s.name} (${s.id})", fontWeight = FontWeight.Bold, color = ForestGreenDark)
                            Text("${s.shift} • Seat: ${s.seatNumber ?: "Unassigned"}", fontSize = 12.sp, color = MutedText)
                            Text("Status: ${s.status.uppercase()} • Due: ${s.dueDate}", fontSize = 11.sp, color = ForestGreen)
                        }
                        if (s.status == "pending") {
                            Button(
                                onClick = {
                                    val nextSeat = (students.mapNotNull { it.seatNumber }.maxOrNull() ?: 0) + 1
                                    onApprove(s.id, nextSeat)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Approve", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
