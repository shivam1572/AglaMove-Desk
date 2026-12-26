package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
fun SeatMapScreen(
    totalSeats: Int,
    students: List<Student>
) {
    var selectedShift by remember { mutableStateOf("All") }
    var selectedSeat by remember { mutableStateOf<Int?>(null) }
    val seats = (1..totalSeats).toList()

    Column(modifier = Modifier.fillMaxSize().background(WarmCream).padding(16.dp)) {
        Text("Seat Management", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Morning Shift", "Evening Shift", "Full Day").forEach { shift ->
                FilterChip(
                    selected = selectedShift == shift,
                    onClick = { selectedShift = shift },
                    label = { Text(shift.replace(" Shift", ""), fontSize = 11.sp) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(seats) { seatNo ->
                val occupant = students.firstOrNull {
                    it.seatNumber == seatNo && (selectedShift == "All" || it.shift == selectedShift)
                }
                val bg = when {
                    occupant == null -> Color.White
                    occupant.status == "due" -> SoftAmber
                    else -> FreshLime
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .background(bg, RoundedCornerShape(12.dp))
                        .border(1.dp, if (selectedSeat == seatNo) ForestGreen else BorderColor, RoundedCornerShape(12.dp))
                        .clickable { selectedSeat = seatNo }
                ) {
                    Text("$seatNo", fontWeight = FontWeight.Bold, color = ForestGreenDark)
                }
            }
        }

        selectedSeat?.let { seatNo ->
            val occupant = students.firstOrNull { it.seatNumber == seatNo }
            Spacer(Modifier.height(10.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Seat #$seatNo", fontWeight = FontWeight.Bold, color = ForestGreen)
                    Text(
                        if (occupant != null) "${occupant.name} • ${occupant.shift} • Due: ${occupant.dueDate}"
                        else "Vacant — approve a pending student to assign this seat.",
                        fontSize = 13.sp,
                        color = MutedText
                    )
                }
            }
        }
    }
}
