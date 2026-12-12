package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UserRole
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrgentRed

@Composable
fun AuthScreen(
    isLoading: Boolean,
    onDemoLogin: (UserRole) -> Unit,
    onLogin: (String, String) -> String?,
    onSignup: (name: String, email: String, phone: String, org: String, city: String, role: UserRole) -> Unit,
    onForgotPassword: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var email by remember { mutableStateOf("aarav@royalbanquets.in") }
    var password by remember { mutableStateOf("foodbridge123") }
    var passwordVisible by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Bengaluru") }
    var selectedRole by remember { mutableStateOf(UserRole.DONOR) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(14.dp), color = ForestGreen) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon_foodbridge),
                        contentDescription = "FoodBridge Logo",
                        contentScale = ContentScale.Crop
                    )
                }
                Column {
                    Text("Welcome to FoodBridge", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text("Good Food Deserves a Second Chance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("One-Tap Viva Demo Access", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                    Text("Tap any role below to explore live flows without typing credentials.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoRoleButton("Login as Donor", Icons.Default.Restaurant, {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDemoLogin(UserRole.DONOR)
                        }, Modifier.weight(1f).testTag("demo_login_donor"))
                        DemoRoleButton("Login as NGO", Icons.Default.VolunteerActivism, {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDemoLogin(UserRole.NGO)
                        }, Modifier.weight(1f).testTag("demo_login_ngo"))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoRoleButton("Login as Volunteer", Icons.Default.DeliveryDining, {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDemoLogin(UserRole.VOLUNTEER)
                        }, Modifier.weight(1f).testTag("demo_login_volunteer"))
                        DemoRoleButton("Login as Admin", Icons.Default.AdminPanelSettings, {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDemoLogin(UserRole.ADMIN)
                        }, Modifier.weight(1f).testTag("demo_login_admin"))
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = ForestGreen,
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0; errorMessage = null }, text = { Text("Login", fontWeight = FontWeight.SemiBold) })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1; errorMessage = null }, text = { Text("Create Account", fontWeight = FontWeight.SemiBold) })
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (selectedTab == 0) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; errorMessage = null },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMessage = null },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = "Toggle password")
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                        )

                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(onClick = { showForgotDialog = true }, modifier = Modifier.testTag("forgot_password_button")) {
                                Text("Forgot Password?", color = ForestGreen)
                            }
                        }

                        if (errorMessage != null) {
                            Text(errorMessage!!, style = MaterialTheme.typography.bodySmall, color = UrgentRed, modifier = Modifier.padding(bottom = 8.dp))
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                errorMessage = onLogin(email, password)
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Sign In", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else {
                        Text("Choose Your Role", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(UserRole.DONOR, UserRole.NGO, UserRole.VOLUNTEER).forEach { role ->
                                val selected = selectedRole == role
                                val roleIcon = when (role) {
                                    UserRole.DONOR -> Icons.Default.Restaurant
                                    UserRole.NGO -> Icons.Default.VolunteerActivism
                                    UserRole.VOLUNTEER -> Icons.Default.DeliveryDining
                                    UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedRole = role }
                                        .testTag("signup_role_${role.name.lowercase()}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) FreshGreenSoft else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) ForestGreen else MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(10.dp), color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(roleIcon, contentDescription = role.label, tint = if (selected) PureWhite else ForestGreen)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(role.label, style = MaterialTheme.typography.titleSmall, color = if (selected) ForestGreenDark else MaterialTheme.colorScheme.onSurface)
                                            Text(role.subtitle, style = MaterialTheme.typography.bodySmall, color = if (selected) ForestGreenDark.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Profile Setup", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(value = fullName, onValueChange = { fullName = it; errorMessage = null }, label = { Text("Full Name *") }, leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(value = organization, onValueChange = { organization = it }, label = { Text("Restaurant / NGO / Fleet Name") }, leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(value = email, onValueChange = { email = it; errorMessage = null }, label = { Text("Email Address *") }, leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = phone, onValueChange = { phone = it; errorMessage = null }, label = { Text("Phone *") }, leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1.2f))
                            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(errorMessage!!, style = MaterialTheme.typography.bodySmall, color = UrgentRed)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                when {
                                    fullName.isBlank() -> errorMessage = "Please enter your full name"
                                    !email.contains("@") -> errorMessage = "Please enter a valid email"
                                    phone.filter { it.isDigit() }.length < 8 -> errorMessage = "Enter a valid phone number"
                                    else -> {
                                        errorMessage = null
                                        onSignup(fullName, email, phone, organization, city, selectedRole)
                                    }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("signup_submit_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Complete Setup & Join", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        var resetEmail by remember { mutableStateOf(email) }
        var resetError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Reset Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your registered email address and we'll send recovery instructions.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = resetEmail, onValueChange = { resetEmail = it; resetError = null }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (resetError != null) Text(resetError!!, color = UrgentRed, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!resetEmail.contains("@")) resetError = "Enter a valid email"
                        else {
                            onForgotPassword(resetEmail)
                            showForgotDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text("Send Link") }
            },
            dismissButton = { TextButton(onClick = { showForgotDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DemoRoleButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite, contentColor = ForestGreenDark),
        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = ForestGreen, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
