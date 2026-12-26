package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    offers: List<FeeOffer>,
    onAddOrEditOffer: (FeeOffer) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onOpenQrHub: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSeats: () -> Unit,
    onOpenTests: () -> Unit = {}
) {
    val activeCount = students.count { it.status == "approved" }
    val pendingCount = students.count { it.status == "pending" }
    val dueCount = students.count { it.status == "due" }
    val bookedSeats = students.count { it.seatNumber != null }
    val vacantSeats = (institute.totalSeats - bookedSeats).coerceAtLeast(0)
    val revenue = students.sumOf { it.feePaid }

    var showOfferDialog by remember { mutableStateOf(false) }
    var editingOffer by remember { mutableStateOf<FeeOffer?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Revenue Hero Card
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
                            Text("Total Revenue Collected", color = FreshLime, fontSize = 12.sp)
                            Text("₹$revenue", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = SoftPeach, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                "${institute.planStatus} • ${institute.planExpiry}",
                                color = ForestGreenDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Attendance: ${institute.attendanceMode.label} • UPI: ${institute.upiId}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Quick Action Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickTile("QR Hub", Icons.Default.QrCode2, Modifier.weight(1f), onOpenQrHub)
                QuickTile("Tests", Icons.Default.Event, Modifier.weight(1f), onOpenTests)
                QuickTile("Students", Icons.Default.People, Modifier.weight(1f), onOpenStudents)
                QuickTile("Profile", Icons.Default.Store, Modifier.weight(1f), onOpenProfile)
            }
        }

        // 2x2 KPI Grid
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Library Overview", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Total Students", "${students.size}", appBlueContainer(), Modifier.weight(1f))
                        StatCard("Active", "$activeCount", appGreenContainer(), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Booked Seats", "$bookedSeats", appAmberContainer(), Modifier.weight(1f))
                        StatCard("Vacant Seats", "$vacantSeats", appMintContainer(), Modifier.weight(1f))
                    }
                }
            }
        }

        // Action Banners
        item {
            ActionBanner(
                "New Admission Requests ($pendingCount)",
                "Review & approve to assign a seat",
                appAmberContainer(),
                Icons.Default.PersonAdd,
                onOpenStudents
            )
        }
        item {
            ActionBanner(
                "Payment Proofs (${proofs.count { it.status == "pending" }}) & Dues ($dueCount)",
                "Verify screenshots & send PDF invoices",
                appRoseContainer(),
                Icons.Default.ReceiptLong,
                onOpenStudents
            )
        }

        // Fee Offers & Coupons Section (Customizable + Editable!)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Fee Offers & Coupons", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
                FilledTonalButton(
                    onClick = { editingOffer = null; showOfferDialog = true },
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = FreshLime)
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp), tint = ForestGreenDark)
                    Spacer(Modifier.width(4.dp))
                    Text("New Offer", fontSize = 12.sp, color = ForestGreenDark)
                }
            }
        }

        items(offers, key = { it.id }) { offer ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = appMintContainer(), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    offer.code,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                if (offer.active) "ACTIVE" else "PAUSED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (offer.active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("₹${offer.discountAmount} OFF • ${offer.description}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { editingOffer = offer; showOfferDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Offer", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onDeleteOffer(offer.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Offer", tint = appDangerColor())
                    }
                }
            }
        }
    }

    if (showOfferDialog) {
        OfferDialog(
            initial = editingOffer,
            onDismiss = { showOfferDialog = false },
            onSave = { offer ->
                onAddOrEditOffer(offer)
                showOfferDialog = false
            }
        )
    }
}

@Composable
private fun QuickTile(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, bg: Color, modifier: Modifier) {
    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ActionBanner(title: String, subtitle: String, color: Color, icon: ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, color = color, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun OfferDialog(initial: FeeOffer?, onDismiss: () -> Unit, onSave: (FeeOffer) -> Unit) {
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var amount by remember { mutableStateOf(initial?.discountAmount?.toString() ?: "100") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var active by remember { mutableStateOf(initial?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Fee Offer" else "Edit Fee Offer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Coupon Code (e.g. FIRST100)") }, singleLine = true)
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("Discount Amount (₹)") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text("Offer Active")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank()) {
                        onSave(
                            FeeOffer(
                                id = initial?.id ?: "OFF-${System.currentTimeMillis()}",
                                code = code.trim(),
                                discountAmount = amount.toIntOrNull() ?: 0,
                                description = desc.ifBlank { "Discount on new admission" },
                                active = active
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text("Save", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
