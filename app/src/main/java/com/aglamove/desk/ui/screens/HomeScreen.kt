package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.*
import com.aglamove.desk.ui.theme.*

@Composable
fun HomeScreen(
    institute: InstituteState,
    students: List<Student>,
    proofs: List<PaymentProof>,
    onOpenQrHub: () -> Unit,
    onOpenPending: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val activeCount = students.count { it.status == "approved" }
    val pendingCount = students.count { it.status == "pending" }
    val dueCount = students.count { it.status == "due" }
    val bookedSeats = students.count { it.seatNumber != null }
    val todayRevenue = students.filter { it.status == "approved" }.sumOf { it.feePaid }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Institute Overview", fontWeight = FontWeight.Bold, color = ForestGreenDark, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        StatCard("Total Students", "${students.size}", SoftMint, Modifier.weight(1f))
                        StatCard("Active", "$activeCount", Color(0xFFEAF7DC), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        StatCard("Booked Seats", "$bookedSeats", SoftAmber, Modifier.weight(1f))
                        StatCard("Total Seats", "${institute.totalSeats}", Color(0xFFEDF2FA), Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = ForestGreen), shape = RoundedCornerShape(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Revenue Collected", color = FreshLime, fontSize = 12.sp)
                        Text("₹$todayRevenue", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Mode: ${institute.attendanceMode.label}", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                    FilledTonalButton(
                        onClick = onOpenQrHub,
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = SoftPeach)
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("QR Hub")
                    }
                }
            }
        }

        item {
            ActionBanner(
                title = "New Admission Requests",
                subtitle = "$pendingCount waiting for approval (seat locked until approved)",
                color = SoftAmber,
                onClick = onOpenPending
            )
        }

        item {
            ActionBanner(
                title = "Payment Proofs & Dues",
                subtitle = "${proofs.count { it.status == "pending" }} proofs to verify • $dueCount fees due",
                color = SoftRose,
                onClick = onOpenPending
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Fee Offers & Coupons", fontWeight = FontWeight.Bold, color = ForestGreenDark)
                        Text("Create discount codes like FIRST100 for new admissions.", fontSize = 12.sp, color = MutedText)
                    }
                    IconButton(onClick = onOpenHelp) {
                        Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = ForestGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, bg: Color, modifier: Modifier) {
    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
            Text(label, fontSize = 12.sp, color = MutedText)
        }
    }
}

@Composable
private fun ActionBanner(title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, color = color, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = ForestGreenDark, fontSize = 14.sp)
                Text(subtitle, fontSize = 12.sp, color = MutedText)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ForestGreenDark)
        }
    }
}
