package com.aglamove.desk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.screens.*
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.RealQrCameraScannerDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("aglamove_prefs", MODE_PRIVATE)
        val savedMode = runCatching {
            ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.AUTO.name) ?: ThemeMode.AUTO.name)
        }.getOrDefault(ThemeMode.AUTO)
        val fixedRole = if (BuildConfig.APP_ROLE == "STUDENT") UserRole.STUDENT else UserRole.ADMIN
        setContent {
            var themeMode by remember { mutableStateOf(savedMode) }
            AglaMoveDeskTheme(themeMode = themeMode) {
                AglaMoveDeskApp(
                    fixedRole = fixedRole,
                    themeMode = themeMode,
                    onThemeModeChange = { next ->
                        themeMode = next
                        prefs.edit().putString("theme_mode", next.name).apply()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AglaMoveDeskApp(
    fixedRole: UserRole,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    var loggedIn by remember { mutableStateOf(false) }
    var needsOnboarding by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf("home") }
    var institute by remember { mutableStateOf(InstituteState()) }
    var activeStudentId by remember { mutableStateOf("") }
    var showScannerDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAdminStudentScanner by remember { mutableStateOf(false) }
    var scannedStudentDetail by remember { mutableStateOf<Student?>(null) }

    val students = remember {
        mutableStateListOf(
            Student(
                id = generateStudentId("My Study Hub", 101),
                name = "Student A",
                phone = "9000000001",
                shift = "Morning Shift",
                seatNumber = 1,
                status = "approved",
                feePaid = 700,
                monthlyFee = 700,
                feeMonth = "December 2026",
                dueDate = "2027-01-15",
                daysRemaining = 20,
                joinedDate = "2026-10-15",
                targetExam = "NEET / JEE",
                weeklyResults = listOf(
                    WeeklyTestResult("T1", "Weekly Mock Test #4", "2026-12-21", 86, 100, rank = 2),
                    WeeklyTestResult("T2", "Weekly Mock Test #3", "2026-12-14", 78, 100, rank = 5)
                ),
                attendanceHistory = listOf(
                    AttendanceRecord("2026-12-25", "07:05 AM", "01:02 PM", 357),
                    AttendanceRecord("2026-12-24", "07:12 AM", "12:58 PM", 346)
                )
            ),
            Student(
                id = generateStudentId("My Study Hub", 102),
                name = "Student B",
                phone = "9000000002",
                shift = "Full Day",
                seatNumber = 2,
                status = "due",
                feePaid = 0,
                monthlyFee = 1200,
                feeMonth = "December 2026",
                dueDate = "2026-12-28",
                daysRemaining = 2
            ),
            Student(
                id = generateStudentId("My Study Hub", 103),
                name = "Student C",
                phone = "9000000003",
                shift = "Evening Shift",
                seatNumber = null,
                status = "pending",
                feePaid = 0,
                monthlyFee = 700,
                feeMonth = "December 2026",
                dueDate = "-",
                daysRemaining = 0
            )
        )
    }

    val proofs = remember {
        mutableStateListOf(PaymentProof("P-1", "Student B", 1200, "2026-12-26", "pending"))
    }
    val receipts = remember {
        mutableStateListOf(
            FeeReceipt(
                receiptId = "REC-10101",
                studentId = generateStudentId("My Study Hub", 101),
                studentName = "Student A",
                feeMonth = "December 2026",
                amountPaid = 700,
                paidDate = "2026-12-15",
                validTill = "2027-01-15",
                shift = "Morning Shift",
                seatNumber = 1,
                paymentMode = "UPI"
            )
        )
    }
    val offers = remember {
        mutableStateListOf(FeeOffer("OFF-1", "FIRST100", 100, "Flat ₹100 off on first month admission", true))
    }
    val scheduledTests = remember {
        mutableStateListOf(
            ScheduledTest("TST-1", "Sunday Full Mock Test", "General Studies & Maths", "2026-12-28", "09:00 AM", 100, "All Shifts", "Bring black ballpoint pen and ID card.")
        )
    }
    val notices = remember {
        mutableStateListOf(
            Notice("N-1", "Holiday Notice", "Institute remains closed this Sunday for maintenance.", "All Students", "2026-12-26"),
            Notice("N-2", "Weekly Test Schedule", "Sunday mock test starts at 09:00 AM sharp.", "All Shifts", "2026-12-25")
        )
    }

    val currentStudent = students.firstOrNull { it.id.equals(activeStudentId, ignoreCase = true) || (it.email.isNotBlank() && it.email.equals(activeStudentId, ignoreCase = true)) } ?: students.first()

    when {
        !loggedIn -> AuthScreen(fixedRole) { enteredId, showOnboarding ->
            if (fixedRole == UserRole.STUDENT && enteredId.isNotBlank()) {
                activeStudentId = enteredId
            }
            loggedIn = true
            needsOnboarding = showOnboarding
        }
        needsOnboarding -> OnboardingScreen(institute) { updated ->
            institute = updated
            // Re-prefix student IDs according to the new library name
            students.indices.forEach { i ->
                val s = students[i]
                students[i] = s.copy(id = generateStudentId(updated.name, 101 + i))
            }
            needsOnboarding = false
        }
        else -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                if (fixedRole == UserRole.ADMIN) institute.name else "${institute.name} • Student",
                                color = Color.White
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen),
                        actions = {
                            if (fixedRole == UserRole.ADMIN) {
                                IconButton(onClick = { showAdminStudentScanner = true }) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Student ID QR", tint = FreshLime)
                                }
                                IconButton(onClick = { currentTab = "qrhub" }) {
                                    Icon(Icons.Default.QrCode2, contentDescription = "QR Hub", tint = Color.White)
                                }
                                IconButton(onClick = { currentTab = "profile" }) {
                                    Icon(Icons.Default.Store, contentDescription = "Library Profile", tint = Color.White)
                                }
                            } else {
                                // Student app: ONLY QR Camera Scanner icon (no QR Hub!)
                                IconButton(onClick = { showScannerDialog = true }) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Attendance QR", tint = FreshLime)
                                }
                            }
                            IconButton(onClick = { showThemeDialog = true }) {
                                val themeIcon = when (themeMode) {
                                    ThemeMode.AUTO -> Icons.Default.BrightnessAuto
                                    ThemeMode.LIGHT -> Icons.Default.LightMode
                                    ThemeMode.DARK -> Icons.Default.DarkMode
                                }
                                Icon(themeIcon, contentDescription = "Theme Mode", tint = Color.White)
                            }
                            IconButton(onClick = { currentTab = "help" }) {
                                Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = Color.White)
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        if (fixedRole == UserRole.ADMIN) {
                            NavigationBarItem(selected = currentTab == "home", onClick = { currentTab = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                            NavigationBarItem(selected = currentTab == "students", onClick = { currentTab = "students" }, icon = { Icon(Icons.Default.People, null) }, label = { Text("Students") })
                            NavigationBarItem(selected = currentTab == "seats", onClick = { currentTab = "seats" }, icon = { Icon(Icons.Default.EventSeat, null) }, label = { Text("Seats") })
                            NavigationBarItem(selected = currentTab == "messages", onClick = { currentTab = "messages" }, icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Notices") })
                        } else {
                            NavigationBarItem(selected = currentTab == "home", onClick = { currentTab = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                            NavigationBarItem(selected = currentTab == "student_profile", onClick = { currentTab = "student_profile" }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
                            NavigationBarItem(selected = currentTab == "messages", onClick = { currentTab = "messages" }, icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Notices") })
                            NavigationBarItem(selected = currentTab == "help", onClick = { currentTab = "help" }, icon = { Icon(Icons.Default.HelpOutline, null) }, label = { Text("Help") })
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (currentTab) {
                        "home" -> if (fixedRole == UserRole.ADMIN) {
                            HomeScreen(
                                institute = institute,
                                students = students,
                                proofs = proofs,
                                offers = offers,
                                onAddOrEditOffer = { offer ->
                                    val idx = offers.indexOfFirst { it.id == offer.id }
                                    if (idx != -1) offers[idx] = offer else offers.add(0, offer)
                                },
                                onDeleteOffer = { id -> offers.removeAll { it.id == id } },
                                onOpenQrHub = { currentTab = "qrhub" },
                                onOpenStudents = { currentTab = "students" },
                                onOpenProfile = { currentTab = "profile" },
                                onOpenSeats = { currentTab = "seats" },
                                onOpenTests = { currentTab = "tests" }
                            )
                        } else {
                            StudentHomeScreen(
                                institute = institute,
                                student = currentStudent,
                                receipts = receipts.filter { it.studentId == currentStudent.id },
                                scheduledTests = scheduledTests,
                                onOpenScanner = { showScannerDialog = true },
                                onOpenTimer = { showTimerDialog = true },
                                onOpenTests = { currentTab = "tests" }
                            )
                        }
                        "student_profile" -> StudentProfileScreen(
                            institute = institute,
                            student = currentStudent,
                            onUpdatePhoto = { uri ->
                                val idx = students.indexOfFirst { it.id == currentStudent.id }
                                if (idx != -1) students[idx] = students[idx].copy(photoUri = uri)
                            }
                        )
                        "messages" -> MessagesScreen(
                            notices = notices,
                            isAdmin = fixedRole == UserRole.ADMIN,
                            onPostNotice = { n -> notices.add(0, n) },
                            onDeleteNotice = { id -> notices.removeAll { it.id == id } },
                            onNoticeOpened = { id ->
                                val idx = notices.indexOfFirst { it.id == id }
                                if (idx != -1) notices[idx] = notices[idx].copy(isUnread = false)
                            }
                        )
                        "students" -> StudentsScreen(
                            institute = institute,
                            students = students,
                            receipts = receipts,
                            onAddStudent = { newStudent, optReceipt ->
                                students.add(0, newStudent)
                                if (optReceipt != null) receipts.add(0, optReceipt)
                            },
                            onApprove = { id, seatNo ->
                                val idx = students.indexOfFirst { it.id == id }
                                if (idx != -1) students[idx] = students[idx].copy(status = "approved", seatNumber = seatNo)
                            },
                            onUpdateStudent = { updated ->
                                val idx = students.indexOfFirst { it.id == updated.id }
                                if (idx != -1) students[idx] = updated
                            },
                            onSubmitFee = { updatedStudent, newReceipt ->
                                val idx = students.indexOfFirst { it.id == updatedStudent.id }
                                if (idx != -1) students[idx] = updatedStudent
                                receipts.add(0, newReceipt)
                            }
                        )
                        "seats" -> SeatMapScreen(institute.totalSeats, students)
                        "tests" -> TestScheduleScreen(
                            tests = scheduledTests,
                            isAdmin = fixedRole == UserRole.ADMIN,
                            onAddOrEditTest = { t ->
                                val idx = scheduledTests.indexOfFirst { it.id == t.id }
                                if (idx != -1) scheduledTests[idx] = t else scheduledTests.add(0, t)
                            },
                            onDeleteTest = { id -> scheduledTests.removeAll { it.id == id } }
                        )
                        "qrhub" -> if (fixedRole == UserRole.ADMIN) QrHubScreen(institute)
                        "profile" -> LibraryProfileScreen(
                            institute = institute,
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange
                        ) { updated ->
                            val oldName = institute.name
                            institute = updated
                            if (updated.name != oldName) {
                                students.indices.forEach { i ->
                                    val s = students[i]
                                    students[i] = s.copy(id = generateStudentId(updated.name, 101 + i))
                                }
                            }
                        }
                        "help" -> HelpScreen(institute)
                    }
                }
            }

            if (showScannerDialog && fixedRole == UserRole.STUDENT) {
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val isCheckedIn = currentStudent.attendanceHistory.firstOrNull()?.let { it.date == todayStr && it.exitTime == null } ?: false
                QrAttendanceScannerDialog(
                    student = currentStudent,
                    isCurrentlyCheckedIn = isCheckedIn,
                    onDismiss = { showScannerDialog = false },
                    onScanSuccess = { nowTime ->
                        val idx = students.indexOfFirst { it.id == currentStudent.id }
                        if (idx != -1) {
                            val hist = students[idx].attendanceHistory.toMutableList()
                            if (isCheckedIn && hist.isNotEmpty()) {
                                val first = hist[0]
                                hist[0] = first.copy(exitTime = nowTime, durationMinutes = first.durationMinutes.coerceAtLeast(60))
                            } else {
                                hist.add(0, AttendanceRecord(todayStr, nowTime, null, 0))
                            }
                            students[idx] = students[idx].copy(attendanceHistory = hist)
                        }
                        showScannerDialog = false
                    }
                )
            }

            if (showTimerDialog && fixedRole == UserRole.STUDENT) {
                FullScreenStudyTimerDialog(onDismiss = { showTimerDialog = false })
            }
            if (showAdminStudentScanner && fixedRole == UserRole.ADMIN) {
                RealQrCameraScannerDialog(
                    title = "Scan Student ID Card QR",
                    subtitle = "Scan the QR on a student's Virtual ID Card to open their full details.",
                    confirmLabel = "Open First Student (Demo)",
                    onDismiss = { showAdminStudentScanner = false },
                    onQrDecoded = { raw ->
                        val parsedId = raw.removePrefix("AGLAMOVE:STUDENT:").trim()
                        val match = students.firstOrNull { it.id.equals(parsedId, ignoreCase = true) } ?: students.firstOrNull()
                        showAdminStudentScanner = false
                        scannedStudentDetail = match
                    }
                )
            }

            scannedStudentDetail?.let { s ->
                AlertDialog(
                    onDismissRequest = { scannedStudentDetail = null },
                    title = { Text("${s.name} (${s.id})", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                    text = {
                        androidx.compose.foundation.layout.Column {
                            Text("Status: ${s.status.uppercase()}")
                            Text("Phone: ${s.phone.ifBlank { "No Phone" }}")
                            Text("Shift: ${s.shift}")
                            Text("Seat: ${s.seatNumber?.let { "#$it" } ?: "Unassigned"}")
                            Text("Fee Paid: ₹${s.feePaid} / ₹${s.monthlyFee}")
                            Text("Valid Till: ${s.dueDate}")
                            Text("Target Exam: ${s.targetExam}")
                            Text("Joined: ${s.joinedDate}")
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { scannedStudentDetail = null }) { Text("Close") }
                    }
                )
            }

            if (showThemeDialog) {
                AlertDialog(
                    onDismissRequest = { showThemeDialog = false },
                    title = { Text("App Theme") },
                    text = {
                        androidx.compose.foundation.layout.Column {
                            ThemeMode.entries.forEach { mode ->
                                androidx.compose.foundation.layout.Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = themeMode == mode,
                                        onClick = {
                                            onThemeModeChange(mode)
                                            showThemeDialog = false
                                        }
                                    )
                                    TextButton(onClick = {
                                        onThemeModeChange(mode)
                                        showThemeDialog = false
                                    }) {
                                        val desc = when (mode) {
                                            ThemeMode.AUTO -> "Auto (System Default)"
                                            ThemeMode.LIGHT -> "Light Mode"
                                            ThemeMode.DARK -> "Dark Mode"
                                        }
                                        Text(desc)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showThemeDialog = false }) { Text("Close") }
                    }
                )
            }

        }
    }
}
