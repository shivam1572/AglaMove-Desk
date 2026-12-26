package com.aglamove.desk.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.data.Notice
import com.aglamove.desk.ui.theme.*

@Composable
fun MessagesScreen(notices: List<Notice>) {
    Column(modifier = Modifier.fillMaxSize().background(WarmCream).padding(16.dp)) {
        Text("Notices & Announcements", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notices) { n ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(n.title, fontWeight = FontWeight.Bold, color = ForestGreen)
                        Text(n.message, fontSize = 13.sp, color = ForestGreenDark)
                        Text("${n.audience} • ${n.date}", fontSize = 11.sp, color = MutedText)
                    }
                }
            }
        }
    }
}

@Composable
fun HelpScreen(institute: InstituteState) {
    val context = LocalContext.current
    val faqs = listOf(
        "How does Admission QR work?" to "Students scan the Admission QR, fill your custom form and upload docs. They remain Pending until Admin approves and assigns a seat.",
        "How does Entry/Exit stay accurate?" to "Attendance matches unique Student ID + today's date + blank Exit Time row, so exit time always updates the same student's row.",
        "How do I stop fake QR photos?" to "Use Standard Mode (GPS Geofence + 1-Device Lock) or Strict Dynamic QR (rotates every 30 seconds).",
        "How do I generate a signed Fee Invoice?" to "Go to Students → tap Invoice PDF. Your digital signature from My Library Profile is embedded automatically."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Help, FAQs & Developer Contact", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        }
        items(faqs) { (q, a) ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(q, fontWeight = FontWeight.Bold, color = ForestGreen)
                    Spacer(Modifier.height(4.dp))
                    Text(a, fontSize = 13.sp, color = MutedText)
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
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Official Social Media", fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 15.sp)
                    Text("Instagram: ${institute.socialHandle}", fontSize = 13.sp, color = ForestGreenDark)
                    Text("Facebook: ${institute.socialHandle}", fontSize = 13.sp, color = ForestGreenDark)
                    Text("LinkedIn: ${institute.socialHandle}", fontSize = 13.sp, color = ForestGreenDark)
                    Text("Twitter / X: ${institute.socialHandle}", fontSize = 13.sp, color = ForestGreenDark)
                }
            }
        }
    }
}
