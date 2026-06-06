package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.TextNavyDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    onNavigateToAdmin: () -> Unit,
    onNavigateToWorker: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 440.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                .padding(32.dp)
                .testTag("login_container"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Info
            Icon(
                imageVector = Icons.Default.Agriculture,
                contentDescription = "Chaudhary Agros Portal",
                tint = BrandBlue,
                modifier = Modifier.size(54.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "SYSTEM ACCESS",
                fontSize = 20.sp,
                color = BrandBlue,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Enter secure credentials to establish connection.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Error Area
            errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Interactive state card
            AnimatedContent(
                targetState = isOtpSent,
                label = "login_state"
            ) { otpSent ->
                if (!otpSent) {
                    // STEP 1: Phone submission
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Phone Number (+91)") },
                            prefix = { Text("+91 ", color = MaterialTheme.colorScheme.onSurface) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            leadingIcon = { Icon(Icons.Outlined.Phone, "Phone") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                focusedLabelColor = BrandBlue
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (phoneNumber.trim().length < 10) {
                                    errorMessage = "Please enter a valid 10-digit phone number"
                                } else {
                                    errorMessage = null
                                    isOtpSent = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("SEND SECURITY OTP", fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, "Next", modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    // STEP 2: Verification PIN
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "OTP sent to +91 $phoneNumber",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = { if (it.length <= 6) pinCode = it },
                            label = { Text("Verification OTP Code (6 Digits)") },
                            placeholder = { Text("6-Digit Code") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Outlined.Lock, "Lock") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                focusedLabelColor = BrandBlue
                            )
                        )

                        Text(
                            text = "Log in code is 123456",
                            fontSize = 11.sp,
                            color = BrandGold,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isOtpSent = false
                                    pinCode = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("BACK", color = BrandBlue, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (pinCode.length != 6) {
                                        errorMessage = "OTP must be exactly 6 digits"
                                        return@Button
                                    }
                                    errorMessage = null
                                    isSubmitting = true
                                    focusManager.clearFocus()
                                    viewModel.login(
                                        phoneNumber = phoneNumber,
                                        pin = pinCode,
                                        onSuccess = {
                                            isSubmitting = false
                                            val active = viewModel.currentUser.value
                                            if (active?.role == "admin") {
                                                onNavigateToAdmin()
                                            } else {
                                                onNavigateToWorker()
                                            }
                                        },
                                        onError = { err ->
                                            isSubmitting = false
                                            errorMessage = err
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(48.dp)
                                    .testTag("submit_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                enabled = !isSubmitting
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Text("VERIFY & LOG IN", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider(color = Color(0xFFE2E8F0))

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Testing Access Labels (HOSPITALITY CARD)
            Text(
                text = "QUICK DEMO ACCESSIBILITY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextNavyDark,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Admin shortcut
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            phoneNumber = "9876543210"
                            isOtpSent = true
                            pinCode = "123456"
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Security, "Admin", tint = BrandBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Owner Admin", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlue)
                        Text("+91 9876543210", fontSize = 9.sp, color = Color.Gray)
                    }
                }

                // Worker shortcut (Ramesh)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            phoneNumber = "9999999999"
                            isOtpSent = true
                            pinCode = "123456"
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Person, "Worker", tint = BrandGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Kumar (Ramesh)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlue)
                        Text("+91 9999999999", fontSize = 9.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
