package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.AttendanceMode
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initial: InstituteState,
    onFinish: (InstituteState) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf(initial.name) }
    var type by remember { mutableStateOf(initial.type) }
    var totalSeats by remember { mutableStateOf(initial.totalSeats.toString()) }
    var bufferDays by remember { mutableStateOf(initial.bufferDays.toString()) }
    var upiId by remember { mutableStateOf(initial.upiId) }
    var selectedMode by remember { mutableStateOf(initial.attendanceMode) }
    val allFacilities = listOf("Wi-Fi", "AC", "CCTV", "Lockers", "Drinking Water", "Washroom", "Parking", "Power Backup")
    val picked = remember { mutableStateListOf<String>().apply { addAll(initial.facilities) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(18.dp)
    ) {
        Text("Institute Setup (Step $step / 4)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { step / 4f },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = ForestGreen,
            trackColor = SoftMint
        )
        Spacer(Modifier.height(16.dp))

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (step) {
                        1 -> {
                            Text("1. Institute Basics", fontWeight = FontWeight.Bold, color = ForestGreen)
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Institute Name *") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Library / Coaching / Both) *") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = totalSeats, onValueChange = { totalSeats = it.filter(Char::isDigit) }, label = { Text("Total Seats / Capacity *") }, modifier = Modifier.fillMaxWidth())
                        }
                        2 -> {
                            Text("2. Facilities & Access", fontWeight = FontWeight.Bold, color = ForestGreen)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                allFacilities.forEach { f ->
                                    val isOn = picked.contains(f)
                                    FilterChip(
                                        selected = isOn,
                                        onClick = { if (isOn) picked.remove(f) else picked.add(f) },
                                        label = { Text(f) }
                                    )
                                }
                            }
                            OutlinedTextField(value = bufferDays, onValueChange = { bufferDays = it.filter(Char::isDigit) }, label = { Text("Grace / Buffer Days after expiry") }, modifier = Modifier.fillMaxWidth())
                        }
                        3 -> {
                            Text("3. Fee QR & Custom Form Fields", fontWeight = FontWeight.Bold, color = ForestGreen)
                            OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID for Fee QR") }, modifier = Modifier.fillMaxWidth())
                            Text(
                                "Default student admission questions enabled: Full Name, Phone, Shift/Batch, ID Proof Upload, Photo. You can customize more questions in Settings.",
                                fontSize = 13.sp,
                                color = MutedText
                            )
                        }
                        4 -> {
                            Text("4. QR Attendance Security Mode", fontWeight = FontWeight.Bold, color = ForestGreen)
                            AttendanceMode.entries.forEach { mode ->
                                Card(
                                    onClick = { selectedMode = mode },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedMode == mode) SoftMint else Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(mode.label, fontWeight = FontWeight.Bold, color = ForestGreenDark)
                                        Text(mode.desc, fontSize = 12.sp, color = MutedText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            if (step > 1) {
                OutlinedButton(
                    onClick = { step-- },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Back") }
            }
            Button(
                onClick = {
                    if (step < 4) step++
                    else onFinish(
                        initial.copy(
                            name = name.ifBlank { initial.name },
                            type = type.ifBlank { initial.type },
                            totalSeats = totalSeats.toIntOrNull()?.coerceAtLeast(1) ?: initial.totalSeats,
                            bufferDays = bufferDays.toIntOrNull() ?: initial.bufferDays,
                            facilities = picked.toList(),
                            upiId = upiId.ifBlank { initial.upiId },
                            attendanceMode = selectedMode
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text(if (step < 4) "Next" else "Finish Setup")
            }
        }
    }
}
