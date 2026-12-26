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
    onLoginSuccess: (String, Boolean) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var userIdOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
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
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            if (fixedRole == UserRole.ADMIN) "Manage Library, Fees, Seats, Invoices & QR Attendance"
            else "Sign in with your Email or Library-issued Student ID",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    when {
                        fixedRole == UserRole.STUDENT -> "Student Sign In"
                        isSignUp -> "Create Institute Account"
                        else -> "Admin Sign In"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = userIdOrEmail,
                    onValueChange = { userIdOrEmail = it },
                    label = {
                        Text(
                            if (fixedRole == UserRole.STUDENT) "Email or Student ID (e.g. MSH-101)"
                            else "Email address"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password / PIN") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (fixedRole == UserRole.STUDENT) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "You can log in with either your registered email or your admin-issued Student ID.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { onLoginSuccess(userIdOrEmail.trim(), isSignUp && fixedRole == UserRole.ADMIN) },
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
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
