package com.aglamove.desk.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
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
    var address by remember { mutableStateOf(initial.address) }
    var totalSeats by remember { mutableStateOf(initial.totalSeats.toString()) }
    var bufferDays by remember { mutableStateOf(initial.bufferDays.toString()) }
    var upiId by remember { mutableStateOf(initial.upiId) }
    var feeQrUri by remember { mutableStateOf(initial.feeQrUri) }
    var selectedMode by remember { mutableStateOf(initial.attendanceMode) }
    val allFacilities = listOf("Wi-Fi", "AC", "CCTV", "Lockers", "Drinking Water", "Washroom", "Parking", "Power Backup")
    val picked = remember { mutableStateListOf<String>().apply { addAll(initial.facilities) } }

    val qrPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) feeQrUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(18.dp)
    ) {
        Text("Institute Setup (Step $step / 4)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { step / 4f },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (step) {
                        1 -> {
                            Text("1. Institute Basics", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Institute Name *") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Library / Coaching / Both) *") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("City / Address") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = totalSeats, onValueChange = { totalSeats = it.filter(Char::isDigit) }, label = { Text("Total Seats / Capacity *") }, modifier = Modifier.fillMaxWidth())
                        }
                        2 -> {
                            Text("2. Facilities & Grace Period", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                            Text("3. Fee QR & UPI Upload", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID for Fee Payments") }, modifier = Modifier.fillMaxWidth())
                            OutlinedButton(
                                onClick = { qrPicker.launch("image/*") },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (feeQrUri != null) "Fee QR Selected (Tap to Change)" else "Upload Fee QR Image")
                            }
                            Text(
                                "You can customize shifts, admission form questions, social links, and digital signature later inside My Library Profile.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        4 -> {
                            Text("4. QR Attendance Security Mode", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            AttendanceMode.entries.forEach { mode ->
                                Card(
                                    onClick = { selectedMode = mode },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedMode == mode) appMintContainer() else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(mode.label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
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
                            address = address.ifBlank { initial.address },
                            totalSeats = totalSeats.toIntOrNull()?.coerceAtLeast(1) ?: initial.totalSeats,
                            bufferDays = bufferDays.toIntOrNull() ?: initial.bufferDays,
                            facilities = picked.toList(),
                            upiId = upiId.ifBlank { initial.upiId },
                            feeQrUri = feeQrUri,
                            attendanceMode = selectedMode
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text(if (step < 4) "Next" else "Finish Setup", color = Color.White)
            }
        }
    }
}
