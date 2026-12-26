package com.aglamove.desk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
    onLoginSuccess: (UserRole, Boolean) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.ADMIN) }
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = ForestGreen,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.School, contentDescription = null, tint = FreshLime, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("AglaMove Desk", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
        Text("Admissions, Fees, Seats & QR Attendance", fontSize = 13.sp, color = MutedText)
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftMint, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            RoleTab("Admin / Owner", selectedRole == UserRole.ADMIN, Modifier.weight(1f)) {
                selectedRole = UserRole.ADMIN
            }
            RoleTab("Student", selectedRole == UserRole.STUDENT, Modifier.weight(1f)) {
                selectedRole = UserRole.STUDENT
            }
        }

        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (isSignUp) "Create Institute Account" else "Welcome Back",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenDark
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onLoginSuccess(selectedRole, isSignUp && selectedRole == UserRole.ADMIN) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text(if (isSignUp) "Continue to Setup" else "Login", fontWeight = FontWeight.SemiBold)
                }
                if (selectedRole == UserRole.ADMIN) {
                    TextButton(
                        onClick = { isSignUp = !isSignUp },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            if (isSignUp) "Already have an account? Login" else "New library/coaching? Sign up free",
                            color = ForestGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) ForestGreen else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
                label,
                color = if (selected) Color.White else ForestGreenDark,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 13.sp
            )
        }
    }
}
