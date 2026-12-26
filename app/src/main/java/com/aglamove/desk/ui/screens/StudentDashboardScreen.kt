package com.aglamove.desk.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Rect
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.input.pointer.pointerInput
import java.io.File
import java.io.FileOutputStream
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.ExportUtils
import com.aglamove.desk.util.QrUtils
import com.aglamove.desk.util.RealQrCameraScannerDialog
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
    scheduledTests: List<ScheduledTest> = emptyList(),
    onOpenScanner: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenTests: () -> Unit = {}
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

        // Upcoming Scheduled Tests Preview
        if (scheduledTests.isNotEmpty()) {
            item {
                val next = scheduledTests.first()
                Surface(
                    onClick = onOpenTests,
                    color = appBlueContainer(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Event, null, tint = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Upcoming Test: ${next.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("${next.subject} • ${next.date} at ${next.time} (${next.maxMarks} marks)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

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
    student: Student,
    onUpdatePhoto: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) pendingCropUri = uri
    }
    val studentBitmap = remember(student.photoUri) {
        student.photoUri?.let { uriStr ->
            try {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            } catch (_: Exception) { null }
        }
    }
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
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(FreshLime)
                            .clickable { photoPicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (studentBitmap != null) {
                            Image(
                                bitmap = studentBitmap,
                                contentDescription = "Student Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                student.name.take(1).uppercase(),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreenDark
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(student.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Admin-Issued ID: ${student.id}", color = FreshLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(institute.name, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    FilledTonalButton(
                        onClick = { photoPicker.launch("image/*") },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = SoftPeach)
                    ) {
                        Icon(Icons.Default.AddAPhoto, null, tint = ForestGreenDark, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (studentBitmap == null) "Add Photo" else "Change", fontSize = 11.sp, color = ForestGreenDark)
                    }
                }
            }
        }

        // 3D Flippable Virtual ID Card (with real scannable QR popup!)
        item {
            FlippableVirtualIdCard(institute = institute, student = student)
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Complete Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                    ProfileRow("Phone", student.phone.ifBlank { "Not added" })
                    ProfileRow("Shift / Batch", student.shift)
                    ProfileRow("Seat Number", student.seatNumber?.let { "#$it" } ?: "Unassigned")
                    ProfileRow("Target Exam", student.targetExam)
                    ProfileRow("Joined Date", student.joinedDate)
                    ProfileRow("Account Status", student.status.uppercase())
                }
            }
        }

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
    pendingCropUri?.let { uri ->
        CircularPhotoCropperDialog(
            imageUri = uri,
            studentId = student.id,
            onDismiss = { pendingCropUri = null },
            onCroppedSaved = { savedUriStr ->
                pendingCropUri = null
                onUpdatePhoto(savedUriStr)
            }
        )
    }
}

@Composable
fun QrAttendanceScannerDialog(
    student: Student,
    isCurrentlyCheckedIn: Boolean,
    onDismiss: () -> Unit,
    onScanSuccess: (String) -> Unit
) {
    RealQrCameraScannerDialog(
        title = "Attendance QR Scanner",
        subtitle = "Student ID: ${student.id} • Scan the library Gate QR for Entry/Exit",
        confirmLabel = if (isCurrentlyCheckedIn) "Manual Exit Scan" else "Manual Entry Scan",
        onDismiss = onDismiss,
        onQrDecoded = {
            val nowTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            onScanSuccess(nowTime)
        }
    )
}

@Composable
fun FullScreenStudyTimerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity

    // Modes: 0 = Stopwatch, 1 = Countdown, 2 = Pomodoro
    var timerMode by remember { mutableIntStateOf(0) }
    var isAnalog by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    var hideControls by remember { mutableStateOf(false) }
    var selectedTheme by remember { mutableIntStateOf(0) } // 0: Forest, 1: Cream, 2: AMOLED

    var customMinutes by remember { mutableStateOf("45") }
    var pomodoroPreset by remember { mutableIntStateOf(25) } // 25 or 50
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var remainingSeconds by remember { mutableLongStateOf(45L * 60L) }

    val bg = when (selectedTheme) {
        1 -> WarmCream
        2 -> Color(0xFF060908)
        else -> ForestGreenDark
    }
    val fg = if (selectedTheme == 1) ForestGreenDark else Color.White
    val accent = if (selectedTheme == 1) ForestGreen else FreshLime

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(isRunning, timerMode) {
        while (isRunning) {
            delay(1000)
            if (timerMode == 0) {
                elapsedSeconds++
            } else if (remainingSeconds > 0) {
                remainingSeconds--
            } else {
                isRunning = false
                ExportUtils.sendLocalNoticeNotification(
                    context,
                    if (timerMode == 2) "Pomodoro Complete!" else "Study Timer Finished!",
                    "Great focus session! Take a short break."
                )
            }
        }
    }

    val shownSeconds = if (timerMode == 0) elapsedSeconds else remainingSeconds
    val hrs = shownSeconds / 3600
    val mins = (shownSeconds % 3600) / 60
    val secs = shownSeconds % 60
    val formatted = String.format(Locale.ROOT, "%02d:%02d:%02d", hrs, mins, secs)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable { if (hideControls) hideControls = false }
        ) {
            val clockSize = (minOf(maxWidth, maxHeight) * 0.45f).coerceIn(140.dp, 260.dp)
            val digitSize = if (maxWidth < 360.dp) 40.sp else 54.sp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (!hideControls) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Focus Study Timer", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Row {
                            IconButton(onClick = {
                                isLandscape = !isLandscape
                                activity?.requestedOrientation = if (isLandscape)
                                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                else
                                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            }) {
                                Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate Screen", tint = fg)
                            }
                            IconButton(onClick = { hideControls = true }) {
                                Icon(Icons.Default.Fullscreen, contentDescription = "Full Screen", tint = fg)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = fg)
                            }
                        }
                    }

                    // Mode & Style Chips
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            FilterChip(selected = timerMode == 0, onClick = { isRunning = false; timerMode = 0 }, label = { Text("Stopwatch", fontSize = 11.sp) })
                            FilterChip(selected = timerMode == 1, onClick = {
                                isRunning = false; timerMode = 1
                                remainingSeconds = (customMinutes.toLongOrNull() ?: 45L) * 60L
                            }, label = { Text("Set Timer", fontSize = 11.sp) })
                            FilterChip(selected = timerMode == 2, onClick = {
                                isRunning = false; timerMode = 2
                                remainingSeconds = pomodoroPreset * 60L
                            }, label = { Text("Pomodoro", fontSize = 11.sp) })
                        }

                        if (timerMode == 1) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = customMinutes,
                                    onValueChange = {
                                        val clean = it.filter(Char::isDigit).take(3)
                                        customMinutes = clean
                                        if (!isRunning) remainingSeconds = (clean.toLongOrNull() ?: 1L) * 60L
                                    },
                                    label = { Text("Minutes", color = fg.copy(alpha = 0.7f)) },
                                    singleLine = true,
                                    modifier = Modifier.width(120.dp)
                                )
                            }
                        } else if (timerMode == 2) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = pomodoroPreset == 25, onClick = {
                                    pomodoroPreset = 25; isRunning = false; remainingSeconds = 25 * 60L
                                }, label = { Text("25 / 5") })
                                FilterChip(selected = pomodoroPreset == 50, onClick = {
                                    pomodoroPreset = 50; isRunning = false; remainingSeconds = 50 * 60L
                                }, label = { Text("50 / 10") })
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            FilterChip(selected = !isAnalog, onClick = { isAnalog = false }, label = { Text("Digital", fontSize = 11.sp) })
                            FilterChip(selected = isAnalog, onClick = { isAnalog = true }, label = { Text("Analog", fontSize = 11.sp) })
                            FilterChip(selected = selectedTheme == 0, onClick = { selectedTheme = 0 }, label = { Text("Forest", fontSize = 11.sp) })
                            FilterChip(selected = selectedTheme == 1, onClick = { selectedTheme = 1 }, label = { Text("Cream", fontSize = 11.sp) })
                            FilterChip(selected = selectedTheme == 2, onClick = { selectedTheme = 2 }, label = { Text("AMOLED", fontSize = 11.sp) })
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Timer Clock Display (scales responsively, never clips)
                if (!isAnalog) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formatted,
                            color = accent,
                            fontSize = digitSize,
                            fontWeight = FontWeight.Bold
                        )
                        if (hideControls) {
                            Spacer(Modifier.height(8.dp))
                            Text("Tap anywhere to show controls", color = fg.copy(alpha = 0.5f), fontSize = 12.sp)
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(modifier = Modifier.size(clockSize)) {
                            val radius = size.minDimension / 2f - 8f
                            val center = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(color = accent.copy(alpha = 0.25f), radius = radius, center = center, style = Stroke(width = 6f))
                            for (i in 0 until 12) {
                                val angle = Math.toRadians((i * 30 - 90).toDouble())
                                drawLine(
                                    color = fg.copy(alpha = 0.7f),
                                    start = Offset(center.x + (radius - 14f) * cos(angle).toFloat(), center.y + (radius - 14f) * sin(angle).toFloat()),
                                    end = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat()),
                                    strokeWidth = 4f,
                                    cap = StrokeCap.Round
                                )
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

                Spacer(Modifier.height(16.dp))

                if (!hideControls) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                if (timerMode == 0) elapsedSeconds = 0L
                                else if (timerMode == 1) remainingSeconds = (customMinutes.toLongOrNull() ?: 45L) * 60L
                                else remainingSeconds = pomodoroPreset * 60L
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Reset", color = fg) }
                        Button(
                            onClick = { isRunning = !isRunning },
                            modifier = Modifier.weight(1f).height(50.dp),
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
    val context = LocalContext.current
    var isFlipped by remember { mutableStateOf(false) }
    var showQrPopup by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "idCardFlip"
    )

    val studentBitmap = remember(student.photoUri) {
        student.photoUri?.let { uriStr ->
            try {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            } catch (_: Exception) { null }
        }
    }
    val qrPayload = "AGLAMOVE:STUDENT:${student.id}"
    val qrBitmap = remember(qrPayload) {
        QrUtils.generateQrBitmap(qrPayload, 512)?.asImageBitmap()
    }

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
                .height(225.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { isFlipped = !isFlipped }
        ) {
            if (rotation <= 90f) {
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
                            Box(
                                modifier = Modifier.size(58.dp).clip(CircleShape).background(FreshLime),
                                contentAlignment = Alignment.Center
                            ) {
                                if (studentBitmap != null) {
                                    Image(
                                        bitmap = studentBitmap,
                                        contentDescription = "Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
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
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f }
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
                            Column(Modifier.weight(1f)) {
                                Text("STUDENT VERIFICATION QR", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("Tap QR to enlarge for Admin scan", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(56.dp).clickable { showQrPopup = true }
                            ) {
                                if (qrBitmap != null) {
                                    Image(bitmap = qrBitmap, contentDescription = "Student ID QR", modifier = Modifier.fillMaxSize().padding(3.dp))
                                } else {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.padding(6.dp))
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            ProfileRow("Phone", student.phone.ifBlank { "—" })
                            if (student.email.isNotBlank()) ProfileRow("Email", student.email)
                            ProfileRow("Target Exam", student.targetExam)
                            ProfileRow("Joined Date", student.joinedDate)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sign: ${institute.signatoryName}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Tap card to flip front ↻", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (showQrPopup) {
        Dialog(onDismissRequest = { showQrPopup = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(24.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${student.name} • ID QR", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        IconButton(onClick = { showQrPopup = false }) { Icon(Icons.Default.Close, null) }
                    }
                    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                        if (qrBitmap != null) {
                            Image(bitmap = qrBitmap, contentDescription = "Full QR", modifier = Modifier.size(250.dp).padding(12.dp))
                        } else {
                            Icon(Icons.Default.QrCode2, null, tint = ForestGreenDark, modifier = Modifier.size(240.dp).padding(16.dp))
                        }
                    }
                    Text("ID: ${student.id}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Admin can scan this QR to instantly open your student details.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun CircularPhotoCropperDialog(
    imageUri: Uri,
    studentId: String,
    onDismiss: () -> Unit,
    onCroppedSaved: (String) -> Unit
) {
    val context = LocalContext.current
    val sourceBitmap = remember(imageUri) {
        try {
            context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (_: Exception) {
            null
        }
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var boxSizePx by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(0.94f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Adjust Profile Photo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Drag & pinch to fit face inside circle",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                if (sourceBitmap == null) {
                    Text("Unable to load selected image.", color = appDangerColor(), fontSize = 13.sp)
                } else {
                    val imgW = sourceBitmap.width.toFloat()
                    val imgH = sourceBitmap.height.toFloat()

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0A0F0D))
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 4f)
                                    scale = newScale
                                    val maxShift = (boxSizePx * (newScale - 1f)) / 2f + boxSizePx * 0.25f
                                    offsetX = (offsetX + pan.x).coerceIn(-maxShift, maxShift)
                                    offsetY = (offsetY + pan.y).coerceIn(-maxShift, maxShift)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val sidePx = with(density) { maxWidth.toPx() }
                        LaunchedEffect(sidePx) { boxSizePx = sidePx }

                        val baseScale = maxOf(sidePx / imgW, sidePx / imgH)
                        val drawScale = baseScale * scale

                        Image(
                            bitmap = sourceBitmap.asImageBitmap(),
                            contentDescription = "Crop preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offsetX
                                    translationY = offsetY
                                }
                        )

                        // Circular cutout mask overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension * 0.44f
                            val cx = size.width / 2f
                            val cy = size.height / 2f

                            val fullRect = Path().apply {
                                addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                            }
                            val circle = Path().apply {
                                addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
                            }
                            val mask = Path.combine(PathOperation.Difference, fullRect, circle)
                            drawPath(mask, color = Color.Black.copy(alpha = 0.62f))
                            drawCircle(
                                color = FreshLime,
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4f)
                            )
                            // Subtle face alignment crosshairs inside circle
                            drawLine(
                                color = Color.White.copy(alpha = 0.28f),
                                start = Offset(cx - r * 0.6f, cy),
                                end = Offset(cx + r * 0.6f, cy),
                                strokeWidth = 1.5f
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.28f),
                                start = Offset(cx, cy - r * 0.6f),
                                end = Offset(cx, cy + r * 0.6f),
                                strokeWidth = 1.5f
                            )
                        }
                    }

                    // Zoom slider for easy single-hand control
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ZoomOut, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Slider(
                            value = scale,
                            onValueChange = { scale = it },
                            valueRange = 1f..4f,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ZoomIn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                scale = 1f
                                offsetX = 0f
                                offsetY = 0f
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset")
                        }
                        Button(
                            onClick = {
                                val cropped = cropCircularAreaToSquare(
                                    source = sourceBitmap,
                                    viewSizePx = boxSizePx.coerceAtLeast(1f),
                                    scale = scale,
                                    offsetX = offsetX,
                                    offsetY = offsetY
                                )
                                val outFile = File(context.filesDir, "photo_${studentId}_${System.currentTimeMillis()}.jpg")
                                FileOutputStream(outFile).use { out ->
                                    cropped.compress(Bitmap.CompressFormat.JPEG, 92, out)
                                }
                                onCroppedSaved(Uri.fromFile(outFile).toString())
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Text("Save Photo", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun cropCircularAreaToSquare(
    source: Bitmap,
    viewSizePx: Float,
    scale: Float,
    offsetX: Float,
    offsetY: Float
): Bitmap {
    val imgW = source.width.toFloat()
    val imgH = source.height.toFloat()
    val baseScale = maxOf(viewSizePx / imgW, viewSizePx / imgH)
    val totalScale = baseScale * scale

    // Circle diameter is 0.88 * viewSizePx
    val circleDiameterView = viewSizePx * 0.88f
    val viewLeft = (viewSizePx - circleDiameterView) / 2f
    val viewTop = (viewSizePx - circleDiameterView) / 2f

    // Image top-left inside view after ContentScale.Crop + scale + translation
    val drawnW = imgW * totalScale
    val drawnH = imgH * totalScale
    val imgLeftInView = (viewSizePx - drawnW) / 2f + offsetX
    val imgTopInView = (viewSizePx - drawnH) / 2f + offsetY

    val srcLeft = ((viewLeft - imgLeftInView) / totalScale).toInt().coerceIn(0, source.width - 1)
    val srcTop = ((viewTop - imgTopInView) / totalScale).toInt().coerceIn(0, source.height - 1)
    val srcSize = (circleDiameterView / totalScale).toInt().coerceAtLeast(1)
    val safeW = srcSize.coerceAtMost(source.width - srcLeft)
    val safeH = srcSize.coerceAtMost(source.height - srcTop)

    val cropped = Bitmap.createBitmap(source, srcLeft, srcTop, safeW, safeH)
    return Bitmap.createScaledBitmap(cropped, 512, 512, true)
}
