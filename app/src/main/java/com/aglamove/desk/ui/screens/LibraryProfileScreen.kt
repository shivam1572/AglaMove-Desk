package com.aglamove.desk.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
    themeMode: ThemeMode = ThemeMode.AUTO,
    onThemeModeChange: (ThemeMode) -> Unit = {},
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

    // Google Forms-style new field builder state
    var newFieldLabel by remember { mutableStateOf("") }
    var newFieldType by remember { mutableStateOf(FieldType.SHORT_TEXT) }
    var newFieldRequired by remember { mutableStateOf(false) }
    var newFieldOptions by remember { mutableStateOf("") }
    var showFormPreview by remember { mutableStateOf(false) }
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
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "My Library Profile & Settings",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // App Appearance (Auto / Light / Dark)
        SectionCard("App Appearance") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }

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
                        Text("${sh.name} — ₹${sh.fee}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                        Text(sh.timing, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        onUpdateInstitute(institute.copy(shifts = institute.shifts.filterNot { it.id == sh.id }))
                    }) { Icon(Icons.Default.Delete, null, tint = appDangerColor()) }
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

        // Google Forms-Style Admission Form Builder
        SectionCard("Admission Form Builder • Google Forms Style") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Students see answer boxes, dropdowns & upload buttons.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                TextButton(onClick = { showFormPreview = true }) {
                    Icon(Icons.Default.Visibility, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Preview", fontSize = 12.sp)
                }
            }

            institute.customFields.forEachIndexed { idx, f ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Top accent strip like Google Forms
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(if (f.required) ForestGreen else SoftPeach)
                        )
                        Column(Modifier.padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${f.label}${if (f.required) " *" else ""}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Type: ${f.fieldType.label}" + if (f.options.isNotEmpty()) " (${f.options.joinToString(", ")})" else "",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                onUpdateInstitute(institute.copy(customFields = institute.customFields.filterNot { it.id == f.id }))
                            }) { Icon(Icons.Default.Delete, null, tint = appDangerColor(), modifier = Modifier.size(18.dp)) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = f.required,
                                onCheckedChange = { checked ->
                                    val updated = institute.customFields.map {
                                        if (it.id == f.id) it.copy(required = checked) else it
                                    }
                                    onUpdateInstitute(institute.copy(customFields = updated))
                                }
                            )
                            Text("Required / Mandatory", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "Q${idx + 1}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        }
                    }
                }
            }

            HorizontalDivider()
            Text("Add New Question", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(value = newFieldLabel, onValueChange = { newFieldLabel = it }, label = { Text("Question / Document Title") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                FieldType.entries.forEach { ft ->
                    FilterChip(
                        selected = newFieldType == ft,
                        onClick = { newFieldType = ft },
                        label = { Text(ft.label, fontSize = 11.sp) }
                    )
                }
            }
            if (newFieldType == FieldType.DROPDOWN) {
                OutlinedTextField(
                    value = newFieldOptions,
                    onValueChange = { newFieldOptions = it },
                    label = { Text("Dropdown Options (comma separated)") },
                    placeholder = { Text("Option 1, Option 2, Option 3") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = newFieldRequired, onCheckedChange = { newFieldRequired = it })
                Text("Mandatory question (*)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Button(
                onClick = {
                    if (newFieldLabel.isNotBlank()) {
                        val opts = if (newFieldType == FieldType.DROPDOWN) {
                            newFieldOptions.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        } else emptyList()
                        val added = CustomField(
                            id = "f${System.currentTimeMillis()}",
                            label = newFieldLabel.trim(),
                            required = newFieldRequired,
                            fieldType = newFieldType,
                            options = opts,
                            isDocument = newFieldType == FieldType.MEDIA_UPLOAD
                        )
                        onUpdateInstitute(institute.copy(customFields = institute.customFields + added))
                        newFieldLabel = ""
                        newFieldOptions = ""
                        newFieldRequired = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(10.dp)
            ) { Text("+ Add Question", color = Color.White, fontSize = 12.sp) }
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
            Text("Save Profile & Settings", fontWeight = FontWeight.Bold, color = Color.White)
        }
        if (savedBanner) {
            Text("Settings saved successfully.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
    }

    if (showFormPreview) {
        AdmissionFormPreviewDialog(
            instituteName = institute.name,
            fields = institute.customFields,
            onDismiss = { showFormPreview = false }
        )
    }
}

@Composable
private fun AdmissionFormPreviewDialog(
    instituteName: String,
    fields: List<CustomField>,
    onDismiss: () -> Unit
) {
    val answers = remember { mutableStateMapOf<String, String>() }
    val pickedFiles = remember { mutableStateMapOf<String, String>() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val pendingId = pickedFiles["_pending_id"]
            if (pendingId != null) pickedFiles[pendingId] = uri.lastPathSegment ?: "File attached"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("$instituteName • Form Preview", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("This is how students answer & upload files", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                fields.forEach { f ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${f.label}${if (f.required) " *" else ""}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (f.required) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        when (f.fieldType) {
                            FieldType.SHORT_TEXT, FieldType.NUMBER -> {
                                OutlinedTextField(
                                    value = answers[f.id] ?: "",
                                    onValueChange = { answers[f.id] = if (f.fieldType == FieldType.NUMBER) it.filter(Char::isDigit) else it },
                                    placeholder = { Text(if (f.fieldType == FieldType.NUMBER) "Enter number" else "Your answer") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            FieldType.LONG_TEXT -> {
                                OutlinedTextField(
                                    value = answers[f.id] ?: "",
                                    onValueChange = { answers[f.id] = it },
                                    placeholder = { Text("Enter details...") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            FieldType.DROPDOWN -> {
                                val opts = if (f.options.isNotEmpty()) f.options else listOf("Option 1", "Option 2")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    opts.forEach { opt ->
                                        FilterChip(
                                            selected = answers[f.id] == opt,
                                            onClick = { answers[f.id] = opt },
                                            label = { Text(opt, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                            FieldType.MEDIA_UPLOAD -> {
                                OutlinedButton(
                                    onClick = {
                                        pickedFiles["_pending_id"] = f.id
                                        picker.launch("*/*")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(pickedFiles[f.id] ?: "Upload Photo / Document", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)) {
                Text("Done", color = Color.White)
            }
        }
    )
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
            content()
        }
    }
}
