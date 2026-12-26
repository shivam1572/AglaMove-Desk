package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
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
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSeat by remember { mutableStateOf<Int?>(null) }

    val allSeats = (1..totalSeats).toList()
    val filteredSeats = allSeats.filter { seatNo ->
        val occupant = students.firstOrNull { it.seatNumber == seatNo }
        when (selectedFilter) {
            "Vacant" -> occupant == null
            "Occupied" -> occupant != null
            "Due" -> occupant?.status == "due"
            "All" -> true
            else -> occupant?.shift == selectedFilter
        }
    }
    val vacantCount = allSeats.count { seatNo -> students.none { it.seatNumber == seatNo } }

    Column(modifier = Modifier.fillMaxSize().background(WarmCream).padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Seat Management", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
            Surface(color = SoftMint, shape = RoundedCornerShape(10.dp)) {
                Text(
                    "$vacantCount Vacant",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            listOf("All", "Vacant", "Occupied", "Due", "Morning Shift", "Evening Shift", "Full Day").forEach { f ->
                FilterChip(
                    selected = selectedFilter == f,
                    onClick = { selectedFilter = f },
                    label = { Text(f.replace(" Shift", ""), fontSize = 12.sp) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendDot("Vacant", Color.White)
            LegendDot("Occupied", FreshLime)
            LegendDot("Fee Due", SoftAmber)
        }
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredSeats) { seatNo ->
                val occupant = students.firstOrNull { it.seatNumber == seatNo }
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
                        .border(
                            if (selectedSeat == seatNo) 2.dp else 1.dp,
                            if (selectedSeat == seatNo) ForestGreen else BorderColor,
                            RoundedCornerShape(12.dp)
                        )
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
                    Text("Seat #$seatNo", fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 15.sp)
                    Text(
                        if (occupant != null) "${occupant.name} • ${occupant.shift} • Status: ${occupant.status.uppercase()} • Due: ${occupant.dueDate}"
                        else "Vacant — approve a pending student or edit a student to assign this seat.",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(color, RoundedCornerShape(3.dp)).border(1.dp, BorderColor, RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = MutedText)
    }
}
