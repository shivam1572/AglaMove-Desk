package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aglamove.desk.data.UserRole
import com.aglamove.desk.ui.theme.*

@Composable
fun AuthScreen(
    fixedRole: UserRole,
    onLoginSuccess: (Boolean) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = ForestGreen,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.size(70.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (fixedRole == UserRole.ADMIN) Icons.Default.AdminPanelSettings else Icons.Default.School,
                    contentDescription = null,
                    tint = FreshLime,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            if (fixedRole == UserRole.ADMIN) "AglaMove Desk • Admin" else "AglaMove Desk • Student",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenDark
        )
        Text(
            if (fixedRole == UserRole.ADMIN) "Manage Library, Fees, Seats, Invoices & QR Attendance"
            else "Attendance, Fee QR, Notices, Invoices & Study Groups",
            fontSize = 12.sp,
            color = MutedText
        )
        Spacer(Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (isSignUp) "Create Institute Account" else "Sign In",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenDark
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { onLoginSuccess(isSignUp && fixedRole == UserRole.ADMIN) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text(if (isSignUp) "Continue to Setup" else "Login", fontWeight = FontWeight.SemiBold)
                }
                if (fixedRole == UserRole.ADMIN) {
                    TextButton(
                        onClick = { isSignUp = !isSignUp },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            if (isSignUp) "Already have an account? Login" else "New Library / Coaching? Sign up",
                            color = ForestGreen,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
