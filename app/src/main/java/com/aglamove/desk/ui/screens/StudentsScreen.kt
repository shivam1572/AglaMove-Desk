package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.ExportUtils

@Composable
fun StudentsScreen(
    institute: InstituteState,
    students: List<Student>,
    receipts: List<FeeReceipt>,
    onAddStudent: (Student, FeeReceipt?) -> Unit,
    onApprove: (String, Int) -> Unit,
    onUpdateStudent: (Student) -> Unit,
    onSubmitFee: (Student, FeeReceipt) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var feeStudent by remember { mutableStateOf<Student?>(null) }

    val filtered = students.filter {
        val matchesText = it.name.contains(query, true) || it.id.contains(query, true) || it.phone.contains(query, true)
        val matchesFilter = when (filter) {
            "Pending" -> it.status == "pending"
            "Approved" -> it.status == "approved"
            "Due" -> it.status == "due"
            "Receipts" -> false
            else -> true
        }
        matchesText && matchesFilter
    }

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
                "Students & Fees",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp), tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text("Add Student", fontSize = 12.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(8.dp))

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
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            listOf("All", "Pending", "Approved", "Due", "Receipts (${receipts.size})").forEach { tab ->
                val isReceipts = tab.startsWith("Receipts")
                val activeKey = if (isReceipts) "Receipts" else tab
                FilterChip(
                    selected = filter == activeKey,
                    onClick = { filter = activeKey },
                    label = { Text(tab, fontSize = 12.sp) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        if (filter == "Receipts") {
            if (receipts.isEmpty()) {
                Text("No fee receipts generated yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(receipts, key = { it.receiptId }) { rec ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                ExportUtils.downloadReceiptPdf(context, institute, rec, shareAfter = false)
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("${rec.studentName} • ₹${rec.amountPaid}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${rec.receiptId} • ${rec.feeMonth}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Paid: ${rec.paidDate} • Valid till: ${rec.validTill}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { ExportUtils.downloadReceiptPdf(context, institute, rec, shareAfter = false) }) {
                                    Icon(Icons.Default.Download, contentDescription = "Download Receipt", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { ExportUtils.downloadReceiptPdf(context, institute, rec, shareAfter = true) }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share Receipt", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { s ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${s.name} (${s.id})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${s.phone.ifBlank { "No Phone (Offline)" }} • ${s.shift}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "Seat: ${s.seatNumber ?: "Unassigned"} • ${s.status.uppercase()} • Joined: ${s.joinedDate}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "Advance Fee: ₹${s.feePaid}/₹${s.monthlyFee} • Valid till: ${s.dueDate}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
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
                                    ) { Text("Approve", fontSize = 12.sp, color = Color.White) }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { editingStudent = s }) {
                                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit", fontSize = 12.sp)
                                }
                                TextButton(onClick = { feeStudent = s }) {
                                    Icon(Icons.Default.Payments, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Submit Fee", fontSize = 12.sp)
                                }
                                TextButton(onClick = {
                                    val rec = receipts.firstOrNull { it.studentId == s.id }
                                    if (rec != null) {
                                        ExportUtils.downloadReceiptPdf(context, institute, rec, shareAfter = false)
                                    } else {
                                        ExportUtils.generateFeeInvoicePdf(context, institute, s)
                                    }
                                }) {
                                    Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Receipt", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val nextSeq = 101 + students.size
        val autoId = generateStudentId(institute.name, nextSeq)
        ManualAdmissionDialog(
            autoId = autoId,
            institute = institute,
            onDismiss = { showAddDialog = false },
            onSave = { student, receipt ->
                onAddStudent(student, receipt)
                showAddDialog = false
            }
        )
    }

    feeStudent?.let { s ->
        SubmitFeeDialog(
            student = s,
            onDismiss = { feeStudent = null },
            onConfirm = { updated, receipt ->
                onSubmitFee(updated, receipt)
                feeStudent = null
            }
        )
    }

    editingStudent?.let { s ->
        EditStudentDialog(
            student = s,
            institute = institute,
            onDismiss = { editingStudent = null },
            onSave = { updated ->
                onUpdateStudent(updated)
                editingStudent = null
            }
        )
    }
}

@Composable
private fun ManualAdmissionDialog(
    autoId: String,
    institute: InstituteState,
    onDismiss: () -> Unit,
    onSave: (Student, FeeReceipt?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf(institute.shifts.firstOrNull()?.name ?: "Morning Shift") }
    var seat by remember { mutableStateOf("") }
    var targetExam by remember { mutableStateOf("") }
    var joinedDate by remember { mutableStateOf(ExportUtils.todayStr()) }
    var monthlyFee by remember { mutableStateOf(institute.shifts.firstOrNull()?.fee?.toString() ?: "700") }
    var advancePaid by remember { mutableStateOf(institute.shifts.firstOrNull()?.fee?.toString() ?: "700") }
    var dueDate by remember { mutableStateOf("2027-01-26") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Manual Student Admission", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Auto ID: $autoId • For students without a phone", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (Leave blank if no phone)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shift, onValueChange = { shift = it }, label = { Text("Shift / Batch") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = seat, onValueChange = { seat = it.filter(Char::isDigit) }, label = { Text("Seat No") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = joinedDate, onValueChange = { joinedDate = it }, label = { Text("Joining Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = targetExam, onValueChange = { targetExam = it }, label = { Text("Target Exam") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = monthlyFee, onValueChange = { monthlyFee = it.filter(Char::isDigit) }, label = { Text("Monthly ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = advancePaid, onValueChange = { advancePaid = it.filter(Char::isDigit) }, label = { Text("Advance Paid ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Valid Till / Next Due (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Address") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val paid = advancePaid.toIntOrNull() ?: 0
                        val mFee = monthlyFee.toIntOrNull() ?: 700
                        val st = Student(
                            id = autoId,
                            name = name.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            shift = shift.ifBlank { "Morning Shift" },
                            seatNumber = seat.toIntOrNull(),
                            status = if (paid >= mFee) "approved" else "due",
                            feePaid = paid,
                            monthlyFee = mFee,
                            joinedDate = joinedDate.ifBlank { ExportUtils.todayStr() },
                            dueDate = dueDate.ifBlank { "2027-01-26" },
                            daysRemaining = 30,
                            targetExam = targetExam.ifBlank { "General Study" },
                            notes = notes.trim()
                        )
                        val rec = if (paid > 0) {
                            FeeReceipt(
                                receiptId = "REC-${System.currentTimeMillis().toString().takeLast(5)}",
                                studentId = st.id,
                                studentName = st.name,
                                feeMonth = st.feeMonth,
                                amountPaid = paid,
                                paidDate = st.joinedDate,
                                validTill = st.dueDate,
                                shift = st.shift,
                                seatNumber = st.seatNumber
                            )
                        } else null
                        onSave(st, rec)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text("Save Admission", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SubmitFeeDialog(
    student: Student,
    onDismiss: () -> Unit,
    onConfirm: (Student, FeeReceipt) -> Unit
) {
    var month by remember { mutableStateOf(student.feeMonth) }
    var amount by remember { mutableStateOf(student.monthlyFee.toString()) }
    var validTill by remember { mutableStateOf("2027-02-15") }
    var mode by remember { mutableStateOf("UPI") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Advance Fee • ${student.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Submitting fee automatically adds a downloadable receipt to both Admin & Student apps.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Fee Month (e.g. January 2027)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("Amount Received (₹)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = validTill, onValueChange = { validTill = it }, label = { Text("Valid Till / Next Due (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "Cash", "Bank").forEach { m ->
                        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paidNow = amount.toIntOrNull() ?: student.monthlyFee
                    val updated = student.copy(
                        feePaid = paidNow,
                        feeMonth = month.ifBlank { student.feeMonth },
                        dueDate = validTill.ifBlank { student.dueDate },
                        status = "approved",
                        daysRemaining = 30
                    )
                    val receipt = FeeReceipt(
                        receiptId = "REC-${System.currentTimeMillis().toString().takeLast(5)}",
                        studentId = student.id,
                        studentName = student.name,
                        feeMonth = updated.feeMonth,
                        amountPaid = paidNow,
                        paidDate = ExportUtils.todayStr(),
                        validTill = updated.dueDate,
                        shift = student.shift,
                        seatNumber = student.seatNumber,
                        paymentMode = mode
                    )
                    onConfirm(updated, receipt)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text("Submit & Generate Receipt", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditStudentDialog(
    student: Student,
    institute: InstituteState,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var name by remember { mutableStateOf(student.name) }
    var phone by remember { mutableStateOf(student.phone) }
    var email by remember { mutableStateOf(student.email) }
    var shift by remember { mutableStateOf(student.shift) }
    var seat by remember { mutableStateOf(student.seatNumber?.toString() ?: "") }
    var status by remember { mutableStateOf(student.status) }
    var joinedDate by remember { mutableStateOf(student.joinedDate) }
    var targetExam by remember { mutableStateOf(student.targetExam) }
    var monthlyFee by remember { mutableStateOf(student.monthlyFee.toString()) }
    var feePaid by remember { mutableStateOf(student.feePaid.toString()) }
    var advanceMonths by remember { mutableStateOf(student.advanceMonths.toString()) }
    var feeMonth by remember { mutableStateOf(student.feeMonth) }
    var dueDate by remember { mutableStateOf(student.dueDate) }
    var daysRemaining by remember { mutableStateOf(student.daysRemaining.toString()) }
    var notes by remember { mutableStateOf(student.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Edit Student Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("ID: ${student.id} • Advance Fee Billing", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Personal Details", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetExam, onValueChange = { targetExam = it }, label = { Text("Target Exam / Course") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider()
                Text("Seat, Shift & Status", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = seat, onValueChange = { seat = it.filter(Char::isDigit) }, label = { Text("Seat No") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = joinedDate, onValueChange = { joinedDate = it }, label = { Text("Joined Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    institute.shifts.forEach { sh ->
                        FilterChip(selected = shift == sh.name, onClick = { shift = sh.name }, label = { Text(sh.name, fontSize = 11.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("approved", "due", "pending").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.uppercase(), fontSize = 11.sp) })
                    }
                }

                HorizontalDivider()
                Text("Advance Fee Billing", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = monthlyFee, onValueChange = { monthlyFee = it.filter(Char::isDigit) }, label = { Text("Monthly ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = feePaid, onValueChange = { feePaid = it.filter(Char::isDigit) }, label = { Text("Advance Paid ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = advanceMonths, onValueChange = { advanceMonths = it.filter(Char::isDigit) }, label = { Text("Months Paid") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = daysRemaining, onValueChange = { daysRemaining = it.filter(Char::isDigit) }, label = { Text("Days Left") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = feeMonth, onValueChange = { feeMonth = it }, label = { Text("Current Fee Month") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Valid Till / Next Due (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        student.copy(
                            name = name.ifBlank { student.name },
                            phone = phone.trim(),
                            email = email.trim(),
                            shift = shift.ifBlank { student.shift },
                            seatNumber = seat.toIntOrNull(),
                            status = status.ifBlank { student.status },
                            joinedDate = joinedDate.ifBlank { student.joinedDate },
                            targetExam = targetExam.ifBlank { student.targetExam },
                            monthlyFee = monthlyFee.toIntOrNull() ?: student.monthlyFee,
                            feePaid = feePaid.toIntOrNull() ?: student.feePaid,
                            advanceMonths = advanceMonths.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            feeMonth = feeMonth.ifBlank { student.feeMonth },
                            dueDate = dueDate.ifBlank { student.dueDate },
                            daysRemaining = daysRemaining.toIntOrNull() ?: student.daysRemaining,
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text("Save Changes", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
