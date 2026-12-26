package com.aglamove.desk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.screens.*
import com.aglamove.desk.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val fixedRole = if (BuildConfig.APP_ROLE == "STUDENT") UserRole.STUDENT else UserRole.ADMIN
        setContent {
            AglaMoveDeskTheme {
                AglaMoveDeskApp(fixedRole)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AglaMoveDeskApp(fixedRole: UserRole) {
    var loggedIn by remember { mutableStateOf(false) }
    var needsOnboarding by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(if (fixedRole == UserRole.ADMIN) "home" else "qrhub") }
    var institute by remember { mutableStateOf(InstituteState()) }

    val students = remember {
        mutableStateListOf(
            Student("ALM-101", "Student A", "9000000001", "Morning Shift", 1, "approved", 700, "2027-01-15"),
            Student("ALM-102", "Student B", "9000000002", "Full Day", 2, "due", 0, "2026-12-28"),
            Student("ALM-103", "Student C", "9000000003", "Evening Shift", null, "pending", 0, "-")
        )
    }
    val proofs = remember {
        mutableStateListOf(
            PaymentProof("P-1", "Student B", 1200, "2026-12-26", "pending")
        )
    }
    val offers = remember {
        mutableStateListOf(
            FeeOffer("OFF-1", "FIRST100", 100, "Flat ₹100 off on first month admission", true)
        )
    }
    val notices = remember {
        mutableStateListOf(
            Notice("N-1", "Holiday Notice", "Institute remains closed this Sunday for maintenance.", "All Students", "2026-12-26"),
            Notice("N-2", "Join Official Groups", "Scan WhatsApp & Telegram QR codes inside the QR Hub tab.", "All Shifts", "2026-12-25")
        )
    }

    when {
        !loggedIn -> AuthScreen(fixedRole) { showOnboarding ->
            loggedIn = true
            needsOnboarding = showOnboarding
        }
        needsOnboarding -> OnboardingScreen(institute) { updated ->
            institute = updated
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
                            IconButton(onClick = { currentTab = "qrhub" }) {
                                Icon(Icons.Default.QrCode2, contentDescription = "QR Hub", tint = Color.White)
                            }
                            if (fixedRole == UserRole.ADMIN) {
                                IconButton(onClick = { currentTab = "profile" }) {
                                    Icon(Icons.Default.Store, contentDescription = "Library Profile", tint = Color.White)
                                }
                            }
                            IconButton(onClick = { currentTab = "help" }) {
                                Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = Color.White)
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        if (fixedRole == UserRole.ADMIN) {
                            NavigationBarItem(selected = currentTab == "home", onClick = { currentTab = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                            NavigationBarItem(selected = currentTab == "students", onClick = { currentTab = "students" }, icon = { Icon(Icons.Default.People, null) }, label = { Text("Students") })
                            NavigationBarItem(selected = currentTab == "seats", onClick = { currentTab = "seats" }, icon = { Icon(Icons.Default.EventSeat, null) }, label = { Text("Seats") })
                            NavigationBarItem(selected = currentTab == "messages", onClick = { currentTab = "messages" }, icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Notices") })
                        } else {
                            NavigationBarItem(selected = currentTab == "qrhub", onClick = { currentTab = "qrhub" }, icon = { Icon(Icons.Default.QrCode2, null) }, label = { Text("QR Hub") })
                            NavigationBarItem(selected = currentTab == "messages", onClick = { currentTab = "messages" }, icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Notices") })
                            NavigationBarItem(selected = currentTab == "help", onClick = { currentTab = "help" }, icon = { Icon(Icons.Default.HelpOutline, null) }, label = { Text("Help") })
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (currentTab) {
                        "home" -> HomeScreen(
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
                            onOpenSeats = { currentTab = "seats" }
                        )
                        "messages" -> MessagesScreen(notices)
                        "students" -> StudentsScreen(
                            institute = institute,
                            students = students,
                            onApprove = { id, seatNo ->
                                val idx = students.indexOfFirst { it.id == id }
                                if (idx != -1) students[idx] = students[idx].copy(status = "approved", seatNumber = seatNo)
                            },
                            onUpdateStudent = { updated ->
                                val idx = students.indexOfFirst { it.id == updated.id }
                                if (idx != -1) students[idx] = updated
                            }
                        )
                        "seats" -> SeatMapScreen(institute.totalSeats, students)
                        "qrhub" -> QrHubScreen(institute)
                        "profile" -> LibraryProfileScreen(institute) { institute = it }
                        "help" -> HelpScreen(institute)
                    }
                }
            }
        }
    }
}
