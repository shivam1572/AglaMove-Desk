package com.aglamove.desk.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.theme.*

@Composable
fun LibraryProfileScreen(
    institute: InstituteState,
    onUpdateInstitute: (InstituteState) -> Unit
) {
    var name by remember(institute) { mutableStateOf(institute.name) }
    var address by remember(institute) { mutableStateOf(institute.address) }
    var totalSeats by remember(institute) { mutableStateOf(institute.totalSeats.toString()) }
    var upiId by remember(institute) { mutableStateOf(institute.upiId) }
    var admissionLink by remember(institute) { mutableStateOf(institute.admissionFormLink) }
    var waGroup by remember(institute) { mutableStateOf(institute.whatsappGroup) }
    var waChannel by remember(institute) { mutableStateOf(institute.whatsappChannel) }
    var tgGroup by remember(institute) { mutableStateOf(institute.telegramGroup) }
    var signatory by remember(institute) { mutableStateOf(institute.signatoryName) }
    var feeQrUri by remember(institute) { mutableStateOf(institute.feeQrUri) }
    var sigUri by remember(institute) { mutableStateOf(institute.signatureUri) }
    var newShiftName by remember { mutableStateOf("") }
    var newShiftTiming by remember { mutableStateOf("") }
    var newShiftFee by remember { mutableStateOf("") }
    var newFieldLabel by remember { mutableStateOf("") }
    var savedBanner by remember { mutableStateOf(false) }

    val feeQrPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) feeQrUri = uri.toString()
    }
    val sigPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) sigUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("My Library Profile & Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)

        // Basics & Invoice Signature
        SectionCard("Institute Details & Digital Signature") {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Library / Coaching Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address / City") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = totalSeats, onValueChange = { totalSeats = it.filter(Char::isDigit) }, label = { Text("Total Seats") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = signatory, onValueChange = { signatory = it }, label = { Text("Invoice Signatory Name (Digital Sign)") }, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = { sigPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Draw, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (sigUri != null) "Signature Image Uploaded (Tap to Change)" else "Upload Digital Signature Image")
            }
        }

        // Fee QR & Links
        SectionCard("Fee QR & QR Hub Links (Attendance QR is System-Only)") {
            OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID") }, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = { feeQrPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (feeQrUri != null) "Fee QR Image Uploaded (Tap to Change)" else "Upload Fee QR Image")
            }
            OutlinedTextField(value = admissionLink, onValueChange = { admissionLink = it }, label = { Text("Admission Form Link") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = waGroup, onValueChange = { waGroup = it }, label = { Text("WhatsApp Group Link") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = waChannel, onValueChange = { waChannel = it }, label = { Text("WhatsApp Channel Link") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = tgGroup, onValueChange = { tgGroup = it }, label = { Text("Telegram Group Link") }, modifier = Modifier.fillMaxWidth())
        }

        // Shifts & Timings
        SectionCard("Shifts & Timings") {
            institute.shifts.forEach { sh ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${sh.name} — ₹${sh.fee}", fontWeight = FontWeight.Bold, color = ForestGreenDark, fontSize = 13.sp)
                        Text(sh.timing, fontSize = 11.sp, color = MutedText)
                    }
                    IconButton(onClick = {
                        onUpdateInstitute(institute.copy(shifts = institute.shifts.filterNot { it.id == sh.id }))
                    }) { Icon(Icons.Default.Delete, null, tint = DangerRed) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = newShiftName, onValueChange = { newShiftName = it }, label = { Text("Name") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = newShiftFee, onValueChange = { newShiftFee = it.filter(Char::isDigit) }, label = { Text("₹") }, modifier = Modifier.width(80.dp))
            }
            OutlinedTextField(value = newShiftTiming, onValueChange = { newShiftTiming = it }, label = { Text("Timing (e.g. 6 AM - 12 PM)") }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = {
                if (newShiftName.isNotBlank()) {
                    val added = ShiftPlan("s${System.currentTimeMillis()}", newShiftName.trim(), newShiftFee.toIntOrNull() ?: 500, newShiftTiming.ifBlank { "Flexible" })
                    onUpdateInstitute(institute.copy(shifts = institute.shifts + added))
                    newShiftName = ""; newShiftFee = ""; newShiftTiming = ""
                }
            }) { Text("+ Add Shift") }
        }

        // Admission Form Custom Fields
        SectionCard("Admission Form Custom Fields") {
            institute.customFields.forEach { f ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${f.label}${if (f.required) " *" else ""}${if (f.isDocument) " (Doc)" else ""}", fontSize = 13.sp, color = ForestGreenDark)
                    IconButton(onClick = {
                        onUpdateInstitute(institute.copy(customFields = institute.customFields.filterNot { it.id == f.id }))
                    }) { Icon(Icons.Default.Delete, null, tint = DangerRed) }
                }
            }
            OutlinedTextField(value = newFieldLabel, onValueChange = { newFieldLabel = it }, label = { Text("New Question / Document") }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = {
                if (newFieldLabel.isNotBlank()) {
                    val added = CustomField("f${System.currentTimeMillis()}", newFieldLabel.trim(), false, false)
                    onUpdateInstitute(institute.copy(customFields = institute.customFields + added))
                    newFieldLabel = ""
                }
            }) { Text("+ Add Form Field") }
        }

        Button(
            onClick = {
                onUpdateInstitute(
                    institute.copy(
                        name = name.ifBlank { institute.name },
                        address = address.ifBlank { institute.address },
                        totalSeats = totalSeats.toIntOrNull()?.coerceAtLeast(1) ?: institute.totalSeats,
                        upiId = upiId.ifBlank { institute.upiId },
                        admissionFormLink = admissionLink,
                        whatsappGroup = waGroup,
                        whatsappChannel = waChannel,
                        telegramGroup = tgGroup,
                        signatoryName = signatory.ifBlank { institute.signatoryName },
                        feeQrUri = feeQrUri,
                        signatureUri = sigUri
                    )
                )
                savedBanner = true
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
        ) {
            Text("Save Profile & Settings", fontWeight = FontWeight.Bold)
        }
        if (savedBanner) {
            Text("Settings saved successfully.", color = ForestGreen, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 14.sp)
            content()
        }
    }
}
