package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.BellisLogo
import com.example.ui.components.BellisTextField
import com.example.ui.components.GlassCard
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisLime
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    orders: List<OrderEntity>,
    onBack: () -> Unit,
    onSaveDetails: (String, String, String) -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onUnlockAdmin: (String) -> Boolean,
    onOpenAdmin: () -> Unit
) {
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var location by remember(profile.defaultLocation) { mutableStateOf(profile.defaultLocation) }
    var adminDialogOpen by remember { mutableStateOf(false) }
    var adminCode by remember { mutableStateOf("") }
    var adminError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(eyebrow = "Your details", title = "Profile", onBack = onBack)
        }

        // Student Account & Rewards Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile.isSignedIn) "STUDENT ACCOUNT" else "BELLIS REWARDS",
                                style = MaterialTheme.typography.labelMedium,
                                color = BellisGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = profile.name.ifBlank { "Bellis Student" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = BellisTextPrimary
                            )
                            if (profile.email.isNotBlank()) {
                                Text(profile.email, style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(BellisGold.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = BellisGold, modifier = Modifier.size(26.dp))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = BellisGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.25f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("${profile.bellisPoints}", style = MaterialTheme.typography.headlineMedium, color = BellisGold)
                                Text("Bellis Points", style = MaterialTheme.typography.bodyMedium, color = BellisTextSecondary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (profile.hasOrderedBefore) "Active" else "40% OFF",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BellisTextPrimary
                                )
                                Text(
                                    text = if (profile.hasOrderedBefore) "Rewards status" else "First-order bonus",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextSecondary
                                )
                            }
                        }
                    }

                    if (profile.isSignedIn) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "WhatsApp: ${profile.whatsapp.ifBlank { "Not set" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary
                            )
                            Text(
                                "Campus: ${profile.campus.ifBlank { "Egerton" }}${if (profile.yearOfStudy.isNotBlank()) " · ${profile.yearOfStudy}" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("sign_out_button")
                        ) {
                            Text("Sign out", color = BellisTextSecondary)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenAuth,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_auth_button")
                        ) {
                            Text("Sign in or create account", color = BellisGold)
                        }
                    }
                }
            }
        }

        // Delivery Details Form
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(BellisGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = BellisPureBlack, modifier = Modifier.size(32.dp))
                    }
                    Text("Make every order quicker.", style = MaterialTheme.typography.headlineMedium)
                    Text("Add your delivery details for faster checkout.", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)

                    BellisTextField(
                        label = "Name",
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Your name",
                        leadingIcon = Icons.Filled.Person,
                        testTag = "profile_name_input"
                    )
                    BellisTextField(
                        label = "Phone Number",
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = "07XX XXX XXX",
                        leadingIcon = Icons.Filled.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        testTag = "profile_phone_input"
                    )
                    BellisTextField(
                        label = "Default Location",
                        value = location,
                        onValueChange = { location = it },
                        placeholder = "Hostel / room / gate",
                        leadingIcon = Icons.Filled.Home,
                        testTag = "profile_location_input"
                    )

                    Button(
                        onClick = { onSaveDetails(name, phone, location) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("save_profile_button")
                    ) {
                        Text("Save delivery details", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 6.dp))
                    }
                }
            }
        }

        // Recent Orders History
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("RECENT ORDERS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                    if (orders.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Welcome to Bellis Trips", style = MaterialTheme.typography.titleMedium)
                                Text("Your future orders will appear here.", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                            }
                            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.08f)) {
                                Text("Ready", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    } else {
                        orders.take(5).forEachIndexed { idx, order ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(
                                        text = "BT-${order.id.toString().padStart(4, '0')} · KES ${order.totalKsh}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BellisTextPrimary
                                    )
                                    Text(
                                        text = order.itemsSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BellisTextMuted,
                                        maxLines = 1
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (order.status == "delivered") BellisLime.copy(alpha = 0.16f) else BellisGold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = order.status.replace('_', ' ').uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (order.status == "delivered") BellisLime else BellisGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (idx < orders.take(5).lastIndex) {
                                HorizontalDivider(color = BellisGlassBorder)
                            }
                        }
                    }
                }
            }
        }

        // Admin Console Access Card
        item {
            GlassCard(
                onClick = {
                    adminError = false
                    adminCode = ""
                    adminDialogOpen = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("open_admin_access_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BellisLime.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = BellisLime)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Admin & Operations Console", style = MaterialTheme.typography.titleMedium)
                        Text("Manage hotel menus and live runner queue", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BellisTextMuted)
                }
            }
        }
    }

    if (adminDialogOpen) {
        AlertDialog(
            onDismissRequest = { adminDialogOpen = false },
            containerColor = Color(0xFF151715),
            titleContentColor = BellisTextPrimary,
            textContentColor = BellisTextSecondary,
            title = {
                Column {
                    Text("PRIVATE ACCESS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Enter Access Code", style = MaterialTheme.typography.headlineMedium)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BellisTextField(
                        label = "4-digit passcode",
                        value = adminCode,
                        onValueChange = {
                            adminCode = it.filter(Char::isDigit).take(4)
                            adminError = false
                        },
                        placeholder = "••••",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        testTag = "admin_passcode_input"
                    )
                    if (adminError) {
                        Text("Incorrect access code.", style = MaterialTheme.typography.bodyMedium, color = BellisError)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUnlockAdmin(adminCode)) {
                            adminDialogOpen = false
                            onOpenAdmin()
                        } else {
                            adminError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                    modifier = Modifier.testTag("confirm_admin_passcode")
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { adminDialogOpen = false }) {
                    Text("Cancel", color = BellisTextSecondary)
                }
            }
        )
    }
}

private enum class AuthMode { SIGN_IN, SIGN_UP, FORGOT }

@Composable
fun AuthScreen(
    onBack: () -> Unit,
    onSignIn: (String) -> Unit,
    onCreateAccount: (String, String, String, String, String) -> Unit
) {
    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var name by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var campus by remember { mutableStateOf("") }
    var yearOfStudy by remember { mutableStateOf("Year 1") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val (eyebrow, title, description) = when (mode) {
        AuthMode.SIGN_IN -> Triple("WELCOME BACK", "Your next trip starts here.", "Sign in to keep your orders, rewards, and campus favorites in one place.")
        AuthMode.SIGN_UP -> Triple("JOIN BELLIS TRIPS", "Make every campus trip count.", "Create your account with your WhatsApp and campus details to unlock rewards.")
        AuthMode.FORGOT -> Triple("RESET ACCESS", "We will get you back in.", "Enter your email to receive recovery instructions.")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(eyebrow = eyebrow, title = "Bellis Account", onBack = onBack)
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BellisLogo()
                    Text(title, style = MaterialTheme.typography.headlineLarge, color = BellisTextPrimary)
                    Text(description, style = MaterialTheme.typography.bodyMedium, color = BellisTextSecondary)

                    if (mode == AuthMode.SIGN_UP) {
                        BellisTextField(
                            label = "Your name",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Alex Kim",
                            leadingIcon = Icons.Filled.Person,
                            testTag = "auth_name_input"
                        )
                        BellisTextField(
                            label = "WhatsApp number",
                            value = whatsapp,
                            onValueChange = { whatsapp = it },
                            placeholder = "+254 712 345 678",
                            leadingIcon = Icons.Filled.Phone,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            testTag = "auth_whatsapp_input"
                        )
                        BellisTextField(
                            label = "Campus",
                            value = campus,
                            onValueChange = { campus = it },
                            placeholder = "Main campus / Njoro",
                            testTag = "auth_campus_input"
                        )
                        Text("Year of study", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Year 1", "Year 2", "Year 3", "Year 4+").forEach { year ->
                                val selected = yearOfStudy == year
                                Surface(
                                    onClick = { yearOfStudy = year },
                                    shape = CircleShape,
                                    color = if (selected) BellisGold else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                        Text(
                                            text = year,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) BellisPureBlack else BellisTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    BellisTextField(
                        label = "Email address",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "you@campus.edu",
                        leadingIcon = Icons.Filled.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        testTag = "auth_email_input"
                    )

                    if (mode != AuthMode.FORGOT) {
                        BellisTextField(
                            label = "Password",
                            value = password,
                            onValueChange = { password = it },
                            placeholder = "At least 8 characters",
                            leadingIcon = Icons.Filled.Lock,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingContent = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                        tint = BellisTextMuted
                                    )
                                }
                            },
                            testTag = "auth_password_input"
                        )
                    }

                    if (mode == AuthMode.SIGN_UP) {
                        BellisTextField(
                            label = "Confirm password",
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            placeholder = "Repeat your password",
                            leadingIcon = Icons.Filled.Lock,
                            visualTransformation = PasswordVisualTransformation(),
                            testTag = "auth_confirm_password_input"
                        )
                    }

                    if (statusMessage.isNotBlank()) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isError) BellisError else BellisLime
                        )
                    }

                    Button(
                        onClick = {
                            isError = false
                            statusMessage = ""
                            when (mode) {
                                AuthMode.FORGOT -> {
                                    if (!email.contains("@")) {
                                        isError = true
                                        statusMessage = "Enter a valid email address."
                                    } else {
                                        statusMessage = "Reset instructions prepared for $email."
                                    }
                                }
                                AuthMode.SIGN_IN -> {
                                    if (!email.contains("@") || password.length < 8) {
                                        isError = true
                                        statusMessage = "Enter a valid email and an 8+ character password."
                                    } else {
                                        onSignIn(email)
                                        onBack()
                                    }
                                }
                                AuthMode.SIGN_UP -> {
                                    val digits = whatsapp.replace(Regex("[\\s()-]"), "")
                                    when {
                                        name.isBlank() -> {
                                            isError = true; statusMessage = "Enter your name."
                                        }
                                        !Regex("^\\+?[1-9]\\d{9,14}$").matches(digits) -> {
                                            isError = true; statusMessage = "Enter a valid WhatsApp number with country code."
                                        }
                                        campus.isBlank() -> {
                                            isError = true; statusMessage = "Add your campus."
                                        }
                                        !email.contains("@") || password.length < 8 -> {
                                            isError = true; statusMessage = "Use a valid email and 8+ character password."
                                        }
                                        password != confirmPassword -> {
                                            isError = true; statusMessage = "Passwords do not match."
                                        }
                                        else -> {
                                            onCreateAccount(name, whatsapp, campus, yearOfStudy, email)
                                            onBack()
                                        }
                                    }
                                }
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("auth_submit_button")
                    ) {
                        Text(
                            text = when (mode) {
                                AuthMode.SIGN_IN -> "Sign in"
                                AuthMode.SIGN_UP -> "Create account"
                                AuthMode.FORGOT -> "Send reset link"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (mode == AuthMode.SIGN_IN) {
                            TextButton(onClick = { mode = AuthMode.FORGOT; statusMessage = "" }) {
                                Text("Forgot password?", color = BellisTextSecondary)
                            }
                        } else {
                            TextButton(onClick = { mode = AuthMode.SIGN_IN; statusMessage = "" }) {
                                Text("Back to login", color = BellisTextSecondary)
                            }
                        }
                        if (mode != AuthMode.SIGN_UP) {
                            TextButton(onClick = { mode = AuthMode.SIGN_UP; statusMessage = "" }) {
                                Text("Create account", color = BellisGold)
                            }
                        }
                    }
                }
            }
        }
    }
}
