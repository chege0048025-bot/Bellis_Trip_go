package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.security.AccountSecurityHelper
import com.example.ui.components.BellisLogo
import com.example.ui.components.BellisTextField
import com.example.ui.components.GlassCard
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGlassSurface
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import kotlinx.coroutines.launch

private enum class AuthMode { SIGN_IN, SIGN_UP, FORGOT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onBack: () -> Unit,
    onSignIn: suspend (String, String) -> Result<Boolean>,
    onCreateAccount: suspend (String, String, String, String, String, String, String, String, String, String, String) -> Result<String>,
    onLookupQuestions: suspend (String) -> Result<Pair<String, String>>,
    onResetWithQuestions: suspend (String, String, String, String) -> Result<String>,
    onRequestAdminReset: suspend (String, String) -> Result<String>
) {
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var name by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var campus by remember { mutableStateOf("") }
    var yearOfStudy by remember { mutableStateOf("Year 1") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Security questions (Sign Up)
    var question1 by remember { mutableStateOf(AccountSecurityHelper.SECURITY_QUESTIONS[0]) }
    var answer1 by remember { mutableStateOf("") }
    var question2 by remember { mutableStateOf(AccountSecurityHelper.SECURITY_QUESTIONS[1]) }
    var answer2 by remember { mutableStateOf("") }
    var pickerSlot by remember { mutableIntStateOf(0) } // 0 = closed, 1 = Q1, 2 = Q2

    // Recovery state (Forgot Password)
    var loadedQuestions by remember { mutableStateOf<Pair<String, String>?>(null) }
    var recoveryAnswer1 by remember { mutableStateOf("") }
    var recoveryAnswer2 by remember { mutableStateOf("") }
    var recoveryNewPassword by remember { mutableStateOf("") }
    var recoveryConfirmPassword by remember { mutableStateOf("") }
    var showAdminResetFallback by remember { mutableStateOf(false) }
    var adminResetNote by remember { mutableStateOf("") }

    var statusMessage by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val (eyebrow, title, description) = when (mode) {
        AuthMode.SIGN_IN -> Triple("WELCOME BACK", "Your next trip starts here.", "Sign in to earn +5 Bellis Points per completed delivery, redeem rewards, and rate hotels.")
        AuthMode.SIGN_UP -> Triple("JOIN BELLIS TRIPS", "Make every campus trip count.", "Create your student account and pick 2 security questions so you never lose access.")
        AuthMode.FORGOT -> Triple("ACCOUNT RECOVERY", "Recover your password.", "Answer your 2 security questions or ask Admin to verify your identity and reset it.")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PageHeader(eyebrow = eyebrow, title = "Bellis Account", onBack = onBack) }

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
                        BellisTextField(label = "Your name", value = name, onValueChange = { name = it }, placeholder = "Alex Kim", leadingIcon = Icons.Filled.Person, testTag = "auth_name_input")
                        BellisTextField(label = "WhatsApp number", value = whatsapp, onValueChange = { whatsapp = it }, placeholder = "+254 712 345 678", leadingIcon = Icons.Filled.Phone, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), testTag = "auth_whatsapp_input")
                        BellisTextField(label = "Campus", value = campus, onValueChange = { campus = it }, placeholder = "Main campus / Njoro", testTag = "auth_campus_input")
                        Text("Year of study", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Year 1", "Year 2", "Year 3", "Year 4+").forEach { year ->
                                val selected = yearOfStudy == year
                                Surface(
                                    onClick = { yearOfStudy = year },
                                    shape = CircleShape,
                                    color = if (selected) BellisGold else BellisCardElevated,
                                    border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                        Text(
                                            text = year,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) BellisDarkText else BellisTextSecondary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    BellisTextField(
                        label = "Email address",
                        value = email,
                        onValueChange = {
                            email = it
                            if (mode == AuthMode.FORGOT) {
                                loadedQuestions = null
                            }
                        },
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

                        HorizontalDivider(color = BellisGlassBorder)
                        Text("TWO SECURITY QUESTIONS (PASSWORD RECOVERY)", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                        Text("Required so you can reset a forgotten password even offline.", style = MaterialTheme.typography.bodySmall, color = BellisTextMuted)

                        SecurityQuestionSelector(label = "Security Question 1", question = question1, onClick = { pickerSlot = 1 }, testTag = "auth_pick_q1")
                        BellisTextField(label = "Answer 1", value = answer1, onValueChange = { answer1 = it }, placeholder = "Your memorable answer", leadingIcon = Icons.Filled.HelpOutline, testTag = "auth_sec_answer1_input")

                        SecurityQuestionSelector(label = "Security Question 2", question = question2, onClick = { pickerSlot = 2 }, testTag = "auth_pick_q2")
                        BellisTextField(label = "Answer 2", value = answer2, onValueChange = { answer2 = it }, placeholder = "Second memorable answer", leadingIcon = Icons.Filled.HelpOutline, testTag = "auth_sec_answer2_input")

                        BellisTextField(
                            label = "Friend referral code (optional)",
                            value = referralCode,
                            onValueChange = { referralCode = it.uppercase() },
                            placeholder = "e.g. BELLIS-ALEX42",
                            leadingIcon = Icons.Filled.CardGiftcard,
                            testTag = "auth_referral_input"
                        )
                    }

                    if (mode == AuthMode.FORGOT) {
                        if (loadedQuestions == null && !showAdminResetFallback) {
                            Button(
                                onClick = {
                                    isError = false
                                    statusMessage = ""
                                    if (!email.contains("@")) {
                                        isError = true
                                        statusMessage = "Enter your account email address first."
                                    } else {
                                        scope.launch {
                                            onLookupQuestions(email)
                                                .onSuccess { pair ->
                                                    loadedQuestions = pair
                                                    showAdminResetFallback = false
                                                    statusMessage = "Security questions loaded. Answer both to reset your password."
                                                }
                                                .onFailure { err ->
                                                    isError = true
                                                    statusMessage = err.message ?: "Unable to load security questions."
                                                    showAdminResetFallback = true
                                                }
                                        }
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("auth_lookup_questions_button")
                            ) {
                                Text(
                                    text = "Find My Security Questions",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }

                        loadedQuestions?.let { (q1, q2) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = BellisCardElevated,
                                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("VERIFY BOTH SECURITY QUESTIONS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                    Text("Q1: $q1", style = MaterialTheme.typography.labelLarge, color = BellisGold)
                                    BellisTextField(label = "Answer 1", value = recoveryAnswer1, onValueChange = { recoveryAnswer1 = it }, placeholder = "Enter answer 1", testTag = "auth_recovery_a1_input")
                                    Text("Q2: $q2", style = MaterialTheme.typography.labelLarge, color = BellisGold)
                                    BellisTextField(label = "Answer 2", value = recoveryAnswer2, onValueChange = { recoveryAnswer2 = it }, placeholder = "Enter answer 2", testTag = "auth_recovery_a2_input")
                                    BellisTextField(label = "New password", value = recoveryNewPassword, onValueChange = { recoveryNewPassword = it }, placeholder = "At least 8 characters", leadingIcon = Icons.Filled.Lock, visualTransformation = PasswordVisualTransformation(), testTag = "auth_recovery_new_pw_input")
                                    BellisTextField(label = "Confirm new password", value = recoveryConfirmPassword, onValueChange = { recoveryConfirmPassword = it }, placeholder = "Repeat new password", leadingIcon = Icons.Filled.Lock, visualTransformation = PasswordVisualTransformation(), testTag = "auth_recovery_confirm_pw_input")
                                    Button(
                                        onClick = {
                                            isError = false
                                            statusMessage = ""
                                            when {
                                                recoveryNewPassword.length < 8 -> {
                                                    isError = true; statusMessage = "New password must be at least 8 characters."
                                                }
                                                recoveryNewPassword != recoveryConfirmPassword -> {
                                                    isError = true; statusMessage = "New passwords do not match."
                                                }
                                                else -> {
                                                    scope.launch {
                                                        onResetWithQuestions(email, recoveryAnswer1, recoveryAnswer2, recoveryNewPassword)
                                                            .onSuccess { msg ->
                                                                statusMessage = msg
                                                                loadedQuestions = null
                                                                recoveryAnswer1 = ""
                                                                recoveryAnswer2 = ""
                                                                recoveryNewPassword = ""
                                                                recoveryConfirmPassword = ""
                                                                password = ""
                                                                mode = AuthMode.SIGN_IN
                                                            }
                                                            .onFailure { err ->
                                                                isError = true
                                                                statusMessage = err.message ?: "Verification failed."
                                                            }
                                                    }
                                                }
                                            }
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("auth_verify_questions_button")
                                    ) {
                                        Text("Verify & Reset Password", style = MaterialTheme.typography.titleMedium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { showAdminResetFallback = !showAdminResetFallback },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("auth_toggle_admin_reset_button")
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (showAdminResetFallback) "Hide Admin Reset Request" else "Can't remember? Request Admin Reset",
                                color = BellisGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (showAdminResetFallback) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = BellisCardElevated,
                                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("ADMIN IDENTITY VERIFICATION RESET", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                    Text(
                                        text = "Admin will check your details (or WhatsApp/call you) to confirm it's really you, then issue a 1-time reset password.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BellisTextSecondary
                                    )
                                    BellisTextField(
                                        label = "Verification details (WhatsApp, Hostel, Name)",
                                        value = adminResetNote,
                                        onValueChange = { adminResetNote = it },
                                        placeholder = "e.g. Alex Kim, +254712..., Mama Ngina Hall",
                                        singleLine = false,
                                        testTag = "auth_admin_reset_note_input"
                                    )
                                    Button(
                                        onClick = {
                                            isError = false
                                            statusMessage = ""
                                            scope.launch {
                                                onRequestAdminReset(email, adminResetNote)
                                                    .onSuccess { msg ->
                                                        statusMessage = msg
                                                        adminResetNote = ""
                                                    }
                                                    .onFailure { err ->
                                                        isError = true
                                                        statusMessage = err.message ?: "Could not submit reset request."
                                                    }
                                            }
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("auth_request_admin_reset_button")
                                    ) {
                                        Text("Send Reset Request to Admin", style = MaterialTheme.typography.titleMedium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    if (statusMessage.isNotBlank()) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isError) BellisError else BellisSuccess
                        )
                    }

                    if (mode != AuthMode.FORGOT) {
                        Button(
                            onClick = {
                                isError = false
                                statusMessage = ""
                                when (mode) {
                                    AuthMode.SIGN_IN -> {
                                        if (!email.contains("@") || password.length < 8) {
                                            isError = true
                                            statusMessage = "Enter a valid email and an 8+ character password."
                                        } else {
                                            scope.launch {
                                                onSignIn(email, password)
                                                    .onSuccess { onBack() }
                                                    .onFailure { err ->
                                                        isError = true
                                                        statusMessage = err.message ?: "Incorrect email or password."
                                                    }
                                            }
                                        }
                                    }
                                    AuthMode.SIGN_UP -> {
                                        val digits = whatsapp.replace(Regex("[\\s()-]"), "")
                                        when {
                                            name.isBlank() -> { isError = true; statusMessage = "Enter your name." }
                                            !Regex("^\\+?[1-9]\\d{9,14}$").matches(digits) -> { isError = true; statusMessage = "Enter a valid WhatsApp number with country code." }
                                            campus.isBlank() -> { isError = true; statusMessage = "Add your campus." }
                                            !email.contains("@") || password.length < 8 -> { isError = true; statusMessage = "Use a valid email and 8+ character password." }
                                            password != confirmPassword -> { isError = true; statusMessage = "Passwords do not match." }
                                            question1 == question2 -> { isError = true; statusMessage = "Select two different security questions." }
                                            answer1.trim().length < 2 || answer2.trim().length < 2 -> { isError = true; statusMessage = "Answer both security questions (at least 2 characters)." }
                                            else -> {
                                                scope.launch {
                                                    onCreateAccount(name, whatsapp, campus, yearOfStudy, email, password, question1, answer1, question2, answer2, referralCode)
                                                        .onSuccess { onBack() }
                                                        .onFailure { err ->
                                                            isError = true
                                                            statusMessage = err.message ?: "Unable to create account."
                                                        }
                                                }
                                            }
                                        }
                                    }
                                    AuthMode.FORGOT -> Unit
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("auth_submit_button")
                        ) {
                            Text(
                                text = if (mode == AuthMode.SIGN_IN) "Sign in" else "Create account",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (mode == AuthMode.SIGN_IN) {
                            TextButton(onClick = {
                                mode = AuthMode.FORGOT
                                statusMessage = ""
                                loadedQuestions = null
                                showAdminResetFallback = false
                            }) { Text("Forgot password?", color = BellisTextSecondary) }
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

    if (pickerSlot != 0) {
        val otherQuestion = if (pickerSlot == 1) question2 else question1
        val currentSelected = if (pickerSlot == 1) question1 else question2
        ModalBottomSheet(
            onDismissRequest = { pickerSlot = 0 },
            containerColor = BellisCard,
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SECURITY QUESTION $pickerSlot", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text("Choose a question you won't forget", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                AccountSecurityHelper.SECURITY_QUESTIONS.forEach { option ->
                    val isOther = option == otherQuestion
                    val isSelected = option == currentSelected
                    Surface(
                        onClick = {
                            if (!isOther) {
                                if (pickerSlot == 1) question1 = option else question2 = option
                                pickerSlot = 0
                            }
                        },
                        enabled = !isOther,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) BellisGold.copy(alpha = 0.16f) else BellisCardElevated,
                        border = BorderStroke(1.dp, if (isSelected) BellisGold else BellisGlassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option + if (isOther) " (used by other slot)" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    isOther -> BellisTextMuted
                                    isSelected -> BellisGold
                                    else -> BellisTextPrimary
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityQuestionSelector(
    label: String,
    question: String,
    onClick: () -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = BellisGlassSurface,
            border = BorderStroke(1.dp, BellisGlassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BellisTextPrimary,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Icon(Icons.Filled.ExpandMore, contentDescription = "Choose question", tint = BellisGold)
            }
        }
    }
}
