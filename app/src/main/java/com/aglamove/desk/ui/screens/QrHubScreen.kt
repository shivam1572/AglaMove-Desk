package com.aglamove.desk.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.aglamove.desk.data.AttendanceMode
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun QrHubScreen(institute: InstituteState) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Admission", "Attendance", "Fee QR", "Groups")
    var secondsLeft by remember { mutableIntStateOf(30) }
    var token by remember { mutableIntStateOf(4821) }
    var fullScreenTitle by remember { mutableStateOf<String?>(null) }
    var fullScreenSubtitle by remember { mutableStateOf("") }
    var fullScreenIsFeeQr by remember { mutableStateOf(false) }

    val feeQrBitmap = remember(institute.feeQrUri) {
        institute.feeQrUri?.let { uriStr ->
            try {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            } catch (_: Exception) { null }
        }
    }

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
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("4-in-1 QR Hub", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Tap any QR code to open full-screen popup", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))

        ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        Spacer(Modifier.height(16.dp))

        when (selectedTab) {
            0 -> QrCard(
                title = "Admission QR",
                subtitle = "Link: ${institute.admissionFormLink} (Editable in My Library Profile)",
                badge = "APPROVAL GATE",
                onClick = {
                    fullScreenTitle = "Admission QR"
                    fullScreenSubtitle = "Scan to submit form • ${institute.admissionFormLink}"
                    fullScreenIsFeeQr = false
                }
            )
            1 -> QrCard(
                title = "System Attendance QR",
                subtitle = if (institute.attendanceMode == AttendanceMode.STRICT_DYNAMIC)
                    "Token: $token • Refreshes in ${secondsLeft}s (System-locked)"
                else "Mode: ${institute.attendanceMode.label} • System-generated Entry/Exit matching",
                badge = "SYSTEM ONLY",
                onClick = {
                    fullScreenTitle = "Attendance QR (${institute.attendanceMode.label})"
                    fullScreenSubtitle = if (institute.attendanceMode == AttendanceMode.STRICT_DYNAMIC)
                        "Live Token: $token • Refreshes in ${secondsLeft}s"
                    else "Matches Student ID + Date + Blank Exit Time"
                    fullScreenIsFeeQr = false
                }
            )
            2 -> Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().clickable {
                    fullScreenTitle = "Fee Payment QR"
                    fullScreenSubtitle = "UPI: ${institute.upiId}"
                    fullScreenIsFeeQr = true
                }
            ) {
                Column(Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (feeQrBitmap != null) {
                        Image(feeQrBitmap, contentDescription = "Fee QR", modifier = Modifier.size(180.dp))
                    } else {
                        Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.QrCode2, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(160.dp).padding(12.dp)) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Fee Payment QR", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text("UPI ID: ${institute.upiId}", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
                    Text("Upload your custom QR image in My Library Profile.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            3 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QrCard("WhatsApp Group QR", institute.whatsappGroup, "WHATSAPP") {
                    fullScreenTitle = "WhatsApp Group QR"
                    fullScreenSubtitle = institute.whatsappGroup
                    fullScreenIsFeeQr = false
                }
                QrCard("WhatsApp Channel QR", institute.whatsappChannel, "CHANNEL") {
                    fullScreenTitle = "WhatsApp Channel QR"
                    fullScreenSubtitle = institute.whatsappChannel
                    fullScreenIsFeeQr = false
                }
                QrCard("Telegram Group QR", institute.telegramGroup, "TELEGRAM") {
                    fullScreenTitle = "Telegram Group QR"
                    fullScreenSubtitle = institute.telegramGroup
                    fullScreenIsFeeQr = false
                }
            }
        }
    }

    if (fullScreenTitle != null) {
        Dialog(onDismissRequest = { fullScreenTitle = null }) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(fullScreenTitle ?: "", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
                        IconButton(onClick = { fullScreenTitle = null }) { Icon(Icons.Default.Close, null) }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (fullScreenIsFeeQr && feeQrBitmap != null) {
                        Image(feeQrBitmap, contentDescription = null, modifier = Modifier.size(250.dp))
                    } else {
                        Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.QrCode2, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(240.dp).padding(16.dp)) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(fullScreenSubtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun QrCard(title: String, subtitle: String, badge: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(color = appMintContainer(), shape = RoundedCornerShape(8.dp)) {
                Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
            }
            Spacer(Modifier.height(10.dp))
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.QrCode2, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(140.dp).padding(10.dp)) }
            Spacer(Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Fullscreen, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tap for full screen", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
