package com.aglamove.desk.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.ExportUtils
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StudentHomeScreen(
    institute: InstituteState,
    student: Student,
    receipts: List<FeeReceipt> = emptyList(),
    onOpenScanner: () -> Unit,
    onOpenTimer: () -> Unit
) {
    val ctx = LocalContext.current
    val totalMinutes = student.attendanceHistory.sumOf { it.durationMinutes }
    val totalHrs = totalMinutes / 60
    val totalMinsRem = totalMinutes % 60
    val feeStatusLabel = when (student.status.lowercase()) {
        "approved" -> if (student.feePaid >= student.monthlyFee) "PAID" else "PARTIAL"
        "due" -> "FEE DUE"
        else -> "PENDING"
    }
    val todayRecord = student.attendanceHistory.firstOrNull()
    val isCheckedIn = todayRecord != null && todayRecord.exitTime == null

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Student Greeting Hero
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Welcome, ${student.name}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "ID: ${student.id} • Seat: ${student.seatNumber?.let { "#$it" } ?: "Unassigned"}",
                                color = FreshLime,
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            color = if (isCheckedIn) FreshLime else SoftPeach,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (isCheckedIn) "INSIDE" else "OUTSIDE",
                                color = ForestGreenDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onOpenScanner,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FreshLime)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, null, tint = ForestGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isCheckedIn) "Scan Exit" else "Scan Entry",
                                color = ForestGreenDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = onOpenTimer,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftPeach)
                        ) {
                            Icon(Icons.Default.Timer, null, tint = ForestGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Study Timer", color = ForestGreenDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Current Month Fee Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Fee Status • ${student.feeMonth}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                        Surface(
                            color = if (feeStatusLabel == "PAID") appGreenContainer() else appRoseContainer(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                feeStatusLabel,
                                color = if (feeStatusLabel == "PAID") MaterialTheme.colorScheme.primary else appDangerColor(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MiniStat("Paid / Fee", "₹${student.feePaid} / ₹${student.monthlyFee}", appMintContainer(), Modifier.weight(1f))
                        MiniStat("Days Left", "${student.daysRemaining} days", appAmberContainer(), Modifier.weight(1f))
                    }
                    Text("Next Due Date: ${student.dueDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Attendance & Total Study Hours Summary
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Attendance & Study Hours", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MiniStat("Days Present", "${student.attendanceHistory.size}", appBlueContainer(), Modifier.weight(1f))
                        MiniStat("Total Study", "${totalHrs}h ${totalMinsRem}m", appGreenContainer(), Modifier.weight(1f))
                    }
                    if (todayRecord != null) {
                        Text(
                            "Latest: ${todayRecord.date} • Entry: ${todayRecord.entryTime} • Exit: ${todayRecord.exitTime ?: "Still inside"}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Downloadable Fee Receipts (Synced automatically when Admin submits fee)
        item {
            Text("My Fee Receipts", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp)
        }
        if (receipts.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "No receipts yet. Receipts appear here automatically when your fee is submitted.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    )
                }
            }
        } else {
            items(receipts, key = { it.receiptId }) { rec ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable {
                        ExportUtils.downloadReceiptPdf(ctx, institute, rec, shareAfter = false)
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${rec.feeMonth} • ₹${rec.amountPaid}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                            Text("${rec.receiptId} • Valid till ${rec.validTill}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { ExportUtils.downloadReceiptPdf(ctx, institute, rec, shareAfter = false) }) {
                            Icon(Icons.Default.Download, contentDescription = "Download Receipt PDF", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Attendance Entry / Exit Log
        item {
            Text("Recent Entry / Exit Log", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
        }
        items(student.attendanceHistory) { rec ->
            val h = rec.durationMinutes / 60
            val m = rec.durationMinutes % 60
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(rec.date, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                        Text("In: ${rec.entryTime}  •  Out: ${rec.exitTime ?: "—"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(color = appMintContainer(), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            if (rec.exitTime == null) "Active" else "${h}h ${m}m",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentProfileScreen(
    institute: InstituteState,
    student: Student
) {
    val avgPct = if (student.weeklyResults.isNotEmpty()) {
        student.weeklyResults.map { (it.score * 100f) / it.maxScore.coerceAtLeast(1) }.average().toInt()
    } else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = ForestGreen), shape = RoundedCornerShape(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = FreshLime, shape = CircleShape, modifier = Modifier.size(56.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                student.name.take(1).uppercase(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(student.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Admin-Issued ID: ${student.id}", color = FreshLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(institute.name, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }
        }

        // 3D Flippable Virtual ID Card (Tap to Flip Front <-> Back)
        item {
            FlippableVirtualIdCard(institute = institute, student = student)
        }

        // Complete Profile Details
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Complete Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                    ProfileRow("Phone", student.phone)
                    ProfileRow("Shift / Batch", student.shift)
                    ProfileRow("Seat Number", student.seatNumber?.let { "#$it" } ?: "Unassigned")
                    ProfileRow("Target Exam", student.targetExam)
                    ProfileRow("Joined Date", student.joinedDate)
                    ProfileRow("Account Status", student.status.uppercase())
                }
            }
        }

        // Weekly Test Results & Score
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Weekly Test Results", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
                Surface(color = appMintContainer(), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "Avg: $avgPct%",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        if (student.weeklyResults.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "No weekly test scores published yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    )
                }
            }
        } else {
            items(student.weeklyResults, key = { it.id }) { res ->
                val pct = (res.score * 100) / res.maxScore.coerceAtLeast(1)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(res.testName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                Text(res.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${res.score} / ${res.maxScore}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                                res.rank?.let { Text("Rank #$it", fontSize = 11.sp, color = SoftPeach, fontWeight = FontWeight.Bold) }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = appMintContainer()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QrAttendanceScannerDialog(
    student: Student,
    isCurrentlyCheckedIn: Boolean,
    onDismiss: () -> Unit,
    onScanSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    var statusText by remember { mutableStateOf("Align the library's Gate QR inside the frame") }

    Dialog(onDismissRequest = onDismiss) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Attendance QR Scanner", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) }
                }

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .background(ForestGreenDark, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = FreshLime,
                        modifier = Modifier.size(92.dp)
                    )
                }

                Text(statusText, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Student ID: ${student.id} • Matches today's Entry/Exit row automatically",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                if (!hasCameraPermission) {
                    OutlinedButton(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Allow Camera Permission")
                    }
                }

                Button(
                    onClick = {
                        val nowTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                        statusText = if (isCurrentlyCheckedIn) "Checked out at $nowTime" else "Checked in at $nowTime"
                        onScanSuccess(nowTime)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text(if (isCurrentlyCheckedIn) "Mark Exit Scan Now" else "Mark Entry Scan Now", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FullScreenStudyTimerDialog(onDismiss: () -> Unit) {
    var isAnalog by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var selectedTheme by remember { mutableIntStateOf(0) } // 0: Dark Green, 1: Cream, 2: Pitch Black

    val bg = when (selectedTheme) {
        1 -> WarmCream
        2 -> Color(0xFF0A0F0D)
        else -> ForestGreenDark
    }
    val fg = if (selectedTheme == 1) ForestGreenDark else Color.White
    val accent = if (selectedTheme == 1) ForestGreen else FreshLime

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val hrs = elapsedSeconds / 3600
    val mins = (elapsedSeconds % 3600) / 60
    val secs = elapsedSeconds % 60
    val formatted = String.format(Locale.ROOT, "%02d:%02d:%02d", hrs, mins, secs)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header controls
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Focus Study Timer", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null, tint = fg) }
            }

            // Customizer chips
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isAnalog,
                        onClick = { isAnalog = false },
                        label = { Text("Digital") }
                    )
                    FilterChip(
                        selected = isAnalog,
                        onClick = { isAnalog = true },
                        label = { Text("Analog") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = selectedTheme == 0, onClick = { selectedTheme = 0 }, label = { Text("Forest") })
                    FilterChip(selected = selectedTheme == 1, onClick = { selectedTheme = 1 }, label = { Text("Cream") })
                    FilterChip(selected = selectedTheme == 2, onClick = { selectedTheme = 2 }, label = { Text("AMOLED") })
                }
            }

            // Clock Display
            if (!isAnalog) {
                Text(
                    formatted,
                    color = accent,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(modifier = Modifier.size(240.dp)) {
                        val radius = size.minDimension / 2f - 8f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(color = accent.copy(alpha = 0.25f), radius = radius, center = center, style = Stroke(width = 6f))
                        for (i in 0 until 12) {
                            val angle = Math.toRadians((i * 30 - 90).toDouble())
                            val start = Offset(
                                center.x + (radius - 16f) * cos(angle).toFloat(),
                                center.y + (radius - 16f) * sin(angle).toFloat()
                            )
                            val end = Offset(
                                center.x + radius * cos(angle).toFloat(),
                                center.y + radius * sin(angle).toFloat()
                            )
                            drawLine(color = fg.copy(alpha = 0.7f), start = start, end = end, strokeWidth = 4f, cap = StrokeCap.Round)
                        }
                        val minAngle = Math.toRadians(((mins + secs / 60f) * 6f - 90f).toDouble())
                        drawLine(
                            color = fg,
                            start = center,
                            end = Offset(center.x + radius * 0.65f * cos(minAngle).toFloat(), center.y + radius * 0.65f * sin(minAngle).toFloat()),
                            strokeWidth = 7f,
                            cap = StrokeCap.Round
                        )
                        val secAngle = Math.toRadians((secs * 6f - 90f).toDouble())
                        drawLine(
                            color = SoftPeach,
                            start = center,
                            end = Offset(center.x + radius * 0.8f * cos(secAngle).toFloat(), center.y + radius * 0.8f * sin(secAngle).toFloat()),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = accent, radius = 8f, center = center)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(formatted, color = fg, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Bottom Controls
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { isRunning = false; elapsedSeconds = 0L },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Reset", color = fg) }
                Button(
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Text(
                        if (isRunning) "Pause" else "Start",
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, bg: Color, modifier: Modifier) {
    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun FlippableVirtualIdCard(
    institute: InstituteState,
    student: Student
) {
    var isFlipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "idCardFlip"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Virtual ID Card", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            TextButton(onClick = { isFlipped = !isFlipped }) {
                Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(4.dp))
                Text(if (isFlipped) "Show Front" else "Flip to Back", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { isFlipped = !isFlipped }
        ) {
            if (rotation <= 90f) {
                // FRONT SIDE
                Card(
                    colors = CardDefaults.cardColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(institute.name.uppercase(), color = FreshLime, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(institute.type, color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
                            }
                            Surface(color = SoftPeach, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    student.status.uppercase(),
                                    color = ForestGreenDark,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = FreshLime, shape = CircleShape, modifier = Modifier.size(56.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        student.name.take(1).uppercase(),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreenDark
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(student.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("ID: ${student.id}", color = FreshLime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("${student.shift} • Seat: ${student.seatNumber?.let { "#$it" } ?: "Pending"}", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Valid Till: ${student.dueDate}", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                            Text("Tap card to flip ↻", color = SoftPeach, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            } else {
                // BACK SIDE (counter-rotated so text is readable)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("STUDENT DETAILS & VERIFICATION", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) { Icon(Icons.Default.QrCode2, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(28.dp).padding(2.dp)) }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ProfileRow("Phone", student.phone)
                            if (student.email.isNotBlank()) ProfileRow("Email", student.email)
                            ProfileRow("Target Exam", student.targetExam)
                            ProfileRow("Joined Date", student.joinedDate)
                            ProfileRow("Campus", institute.address)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Sign: ${institute.signatoryName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text("Tap to flip front ↻", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
