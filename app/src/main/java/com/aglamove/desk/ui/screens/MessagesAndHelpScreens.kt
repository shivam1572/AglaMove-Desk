package com.aglamove.desk.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.data.Notice
import com.aglamove.desk.ui.theme.*
import com.aglamove.desk.util.ExportUtils

@Composable
fun MessagesScreen(
    notices: List<Notice>,
    isAdmin: Boolean = true,
    onPostNotice: (Notice) -> Unit = {},
    onDeleteNotice: (String) -> Unit = {},
    onNoticeOpened: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedNotice by remember { mutableStateOf<Notice?>(null) }
    var showCompose by remember { mutableStateOf(false) }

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
                "Notices & Announcements",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (isAdmin) {
                Button(
                    onClick = { showCompose = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(Icons.Default.Campaign, null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Send Notice", fontSize = 12.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notices, key = { it.id }) { n ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedNotice = n
                        onNoticeOpened(n.id)
                    }
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(n.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            if (n.isUnread) {
                                Surface(color = SoftPeach, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        "NEW",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreenDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(n.message, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 2)
                        Spacer(Modifier.height(4.dp))
                        Text("${n.audience} • ${n.date} • Tap to open", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    selectedNotice?.let { n ->
        AlertDialog(
            onDismissRequest = { selectedNotice = null },
            title = { Text(n.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(n.message, fontSize = 14.sp)
                    HorizontalDivider()
                    Text("Audience: ${n.audience}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Published: ${n.date}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedNotice = null }) { Text("Close") }
            },
            dismissButton = {
                if (isAdmin) {
                    TextButton(onClick = {
                        onDeleteNotice(n.id)
                        selectedNotice = null
                    }) { Text("Delete", color = appDangerColor()) }
                }
            }
        )
    }

    if (showCompose) {
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var audience by remember { mutableStateOf("All Students") }

        AlertDialog(
            onDismissRequest = { showCompose = false },
            title = { Text("Post & Notify Students", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notice Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Text("Target Audience:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("All Students", "Morning Shift", "Evening Shift", "Full Day", "Fee Due").forEach { a ->
                            FilterChip(selected = audience == a, onClick = { audience = a }, label = { Text(a, fontSize = 11.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && message.isNotBlank()) {
                            val newNotice = Notice(
                                id = "N-${System.currentTimeMillis()}",
                                title = title.trim(),
                                message = message.trim(),
                                audience = audience,
                                date = ExportUtils.todayStr(),
                                isUnread = true
                            )
                            onPostNotice(newNotice)
                            ExportUtils.sendLocalNoticeNotification(context, newNotice.title, newNotice.message)
                            showCompose = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text("Send Notice", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showCompose = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun HelpScreen(institute: InstituteState) {
    val context = LocalContext.current
    val faqs = listOf(
        "How does Attendance QR Scan work?" to "Students tap the QR Camera icon on the top bar to scan the gate QR. It automatically logs Entry on first scan and updates Exit on second scan.",
        "How is Student ID generated?" to "Student IDs are generated automatically from the library's name prefix (e.g., My Study Hub -> MSH-101) by the admin.",
        "How do Fee Receipts work?" to "Whenever Admin submits a student's fee, a receipt is added to both Admin and Student apps. Tap any receipt to download its PDF.",
        "How do I add students without a phone?" to "Inside the Students tab, tap '+ Add Student' to fill all details manually."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Help, FAQs & Developer Contact", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        items(faqs) { (q, a) ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(q, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(a, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = ForestGreen), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Developer Support (AglaMove)", fontWeight = FontWeight.Bold, color = FreshLime, fontSize = 16.sp)
                    Text("Mail: ${institute.supportEmail}", color = Color.White, fontSize = 13.sp)
                    Text("WhatsApp: +91 ${institute.supportWhatsapp}", color = Color.White, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${institute.supportEmail}")).apply {
                                    putExtra(Intent.EXTRA_SUBJECT, "AglaMove Desk Support - ${institute.name}")
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftPeach)
                        ) { Text("Email Us", color = ForestGreenDark, fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${institute.supportWhatsapp}"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = FreshLime)
                        ) { Text("WhatsApp", color = ForestGreenDark, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Official Social Media (@${institute.socialHandle})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SocialIconButton("Instagram", Icons.Default.PhotoCamera, Modifier.weight(1f)) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/${institute.socialHandle}")))
                        }
                        SocialIconButton("Facebook", Icons.Default.Public, Modifier.weight(1f)) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://facebook.com/${institute.socialHandle}")))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SocialIconButton("LinkedIn", Icons.Default.Work, Modifier.weight(1f)) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://linkedin.com/company/${institute.socialHandle}")))
                        }
                        SocialIconButton("Twitter / X", Icons.Default.AlternateEmail, Modifier.weight(1f)) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/${institute.socialHandle}")))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialIconButton(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}
