package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.AttendanceMode
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun QrHubScreen(institute: InstituteState) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Admission", "Attendance", "Fee QR", "Groups")
    var secondsLeft by remember { mutableIntStateOf(30) }
    var token by remember { mutableIntStateOf(4821) }

    LaunchedEffect(institute.attendanceMode) {
        while (true) {
            delay(1000)
            if (secondsLeft > 1) secondsLeft--
            else {
                secondsLeft = 30
                token = (1000..9999).random()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("4-in-1 QR Hub", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Spacer(Modifier.height(10.dp))

        ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(160.dp))
                Spacer(Modifier.height(12.dp))
                when (selectedTab) {
                    0 -> {
                        Text("Admission QR", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ForestGreen)
                        Text("New students scan to submit form & docs. Seat stays locked until Admin approves.", fontSize = 12.sp, color = MutedText)
                    }
                    1 -> {
                        Text("Attendance QR (${institute.attendanceMode.label})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ForestGreen)
                        if (institute.attendanceMode == AttendanceMode.STRICT_DYNAMIC) {
                            Text("Token: $token • Refreshes in ${secondsLeft}s", fontWeight = FontWeight.Bold, color = SoftPeach)
                        } else {
                            Text("Matches Student ID + Date + Blank Exit Time into Google Sheet Attendance_Log.", fontSize = 12.sp, color = MutedText)
                        }
                    }
                    2 -> {
                        Text("Fee Payment QR", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ForestGreen)
                        Text("UPI ID: ${institute.upiId}", fontWeight = FontWeight.Medium, color = ForestGreenDark)
                        Text("Students upload screenshot after payment to receive auto PDF invoice.", fontSize = 12.sp, color = MutedText)
                    }
                    3 -> {
                        Text("WhatsApp & Telegram QRs", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ForestGreen)
                        Spacer(Modifier.height(8.dp))
                        Text("WhatsApp Group: ${institute.whatsappGroup}", fontSize = 12.sp, color = MutedText)
                        Text("WhatsApp Channel: ${institute.whatsappChannel}", fontSize = 12.sp, color = MutedText)
                        Text("Telegram Group: ${institute.telegramGroup}", fontSize = 12.sp, color = MutedText)
                    }
                }
            }
        }
    }
}
