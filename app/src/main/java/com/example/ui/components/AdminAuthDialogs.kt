package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminAuthOutcome
import com.example.data.local.AdminSecurityEntity
import com.example.security.AdminSecurityHelper
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import kotlinx.coroutines.launch

private enum class AdminDialogStep {
    ENTER_PASSWORD,
    INITIAL_SETUP,
    EXPIRED_ROTATION
}

@Composable
fun AdminPasswordGateDialog(
    adminSecurity: AdminSecurityEntity,
    onDismiss: () -> Unit,
    onGenerateOneTimePassword: suspend () -> Result<String>,
    onVerifyPassword: suspend (String) -> AdminAuthOutcome,
    onConfigureInitialPassword: suspend (String) -> AdminAuthOutcome,
    onRotatePassword: suspend (String, String) -> AdminAuthOutcome,
    onAuthorized: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val initialStep = remember(adminSecurity.passwordHash, adminSecurity.passwordSetAtMillis) {
        when {
            adminSecurity.passwordHash.isBlank() -> AdminDialogStep.INITIAL_SETUP
            AdminSecurityHelper.isPasswordExpired(adminSecurity.passwordSetAtMillis) ->
                AdminDialogStep.EXPIRED_ROTATION
            else -> AdminDialogStep.ENTER_PASSWORD
        }
    }
    var step by remember(initialStep) { mutableStateOf(initialStep) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var generatedOneTimeCode by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val (eyebrow, title, helper) = when (step) {
        AdminDialogStep.INITIAL_SETUP -> Triple(
            "FIRST-TIME ADMIN SETUP",
            "Create or Use One-Time Access",
            "Exclusive to ${AdminSecurityHelper.ADMIN_EMAIL}. Create a 7-day password or generate a Quick One-Time Access password."
        )
        AdminDialogStep.EXPIRED_ROTATION -> Triple(
            "7-DAY SECURITY ROTATION",
            "Admin Password Expired",
            "Your 7-day password expired. Rotate it below or generate a Quick One-Time Access password."
        )
        AdminDialogStep.ENTER_PASSWORD -> Triple(
            "RESTRICTED ADMIN ACCESS",
            "Verify Admin Password",
            "Signed in as ${AdminSecurityHelper.ADMIN_EMAIL}. ${AdminSecurityHelper.remainingExpiryLabel(adminSecurity.passwordSetAtMillis)}."
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BellisCard,
        titleContentColor = BellisTextPrimary,
        textContentColor = BellisTextSecondary,
        title = {
            Column {
                Text(eyebrow, style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(helper, style = MaterialTheme.typography.bodyMedium, color = BellisTextSecondary)

                // Quick One-Time Access Section
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BellisGold.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "QUICK ONE-TIME ACCESS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BellisGold
                                )
                                Text(
                                    text = if (generatedOneTimeCode != null) {
                                        "Single-use (10m): ${generatedOneTimeCode}"
                                    } else {
                                        "Unlock once & set your own password inside"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (generatedOneTimeCode != null) BellisSuccess else BellisTextMuted
                                )
                            }
                            if (generatedOneTimeCode == null) {
                                TextButton(
                                    enabled = !busy,
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            errorMessage = null
                                            onGenerateOneTimePassword()
                                                .onSuccess { code ->
                                                    generatedOneTimeCode = code
                                                    step = AdminDialogStep.ENTER_PASSWORD
                                                }
                                                .onFailure { err ->
                                                    errorMessage = err.message ?: "Unable to generate one-time password."
                                                }
                                            busy = false
                                        }
                                    },
                                    modifier = Modifier.testTag("admin_generate_otp_button")
                                ) {
                                    Text("Get Code", color = BellisGold)
                                }
                            } else {
                                TextButton(
                                    onClick = {
                                        currentPassword = generatedOneTimeCode.orEmpty()
                                        step = AdminDialogStep.ENTER_PASSWORD
                                        errorMessage = null
                                    },
                                    modifier = Modifier.testTag("admin_fill_otp_button")
                                ) {
                                    Text("Use Code", color = BellisSuccess)
                                }
                            }
                        }
                    }
                }

                if (step == AdminDialogStep.ENTER_PASSWORD || step == AdminDialogStep.EXPIRED_ROTATION) {
                    BellisTextField(
                        label = when {
                            generatedOneTimeCode != null -> "Admin or One-Time Password"
                            step == AdminDialogStep.EXPIRED_ROTATION -> "Expired password"
                            else -> "Admin password"
                        },
                        value = currentPassword,
                        onValueChange = {
                            currentPassword = it
                            errorMessage = null
                        },
                        placeholder = "Enter password or one-time code",
                        leadingIcon = Icons.Filled.Lock,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingContent = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = BellisTextMuted
                                )
                            }
                        },
                        testTag = "admin_password_input"
                    )
                }

                if (step == AdminDialogStep.INITIAL_SETUP || step == AdminDialogStep.EXPIRED_ROTATION) {
                    BellisTextField(
                        label = "New admin password",
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            errorMessage = null
                        },
                        placeholder = "8+ chars, upper, lower & number",
                        leadingIcon = Icons.Filled.Security,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingContent = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = BellisTextMuted
                                )
                            }
                        },
                        testTag = "admin_new_password_input"
                    )
                    BellisTextField(
                        label = "Confirm new password",
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMessage = null
                        },
                        placeholder = "Repeat new password",
                        leadingIcon = Icons.Filled.Lock,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation(),
                        testTag = "admin_confirm_password_input"
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisError,
                        modifier = Modifier.testTag("admin_auth_error")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    scope.launch {
                        busy = true
                        errorMessage = null
                        val outcome = when (step) {
                            AdminDialogStep.INITIAL_SETUP -> {
                                if (newPassword != confirmPassword) {
                                    AdminAuthOutcome.InvalidCredentials("Passwords do not match.")
                                } else {
                                    onConfigureInitialPassword(newPassword)
                                }
                            }
                            AdminDialogStep.ENTER_PASSWORD -> {
                                onVerifyPassword(currentPassword)
                            }
                            AdminDialogStep.EXPIRED_ROTATION -> {
                                if (newPassword != confirmPassword) {
                                    AdminAuthOutcome.InvalidCredentials("New passwords do not match.")
                                } else {
                                    onRotatePassword(currentPassword, newPassword)
                                }
                            }
                        }
                        busy = false
                        when (outcome) {
                            is AdminAuthOutcome.Authorized -> onAuthorized()
                            is AdminAuthOutcome.NeedsInitialSetup -> {
                                step = AdminDialogStep.INITIAL_SETUP
                            }
                            is AdminAuthOutcome.ExpiredRotationRequired -> {
                                step = AdminDialogStep.EXPIRED_ROTATION
                                errorMessage = outcome.message
                            }
                            is AdminAuthOutcome.LockedOut -> {
                                errorMessage = "Too many attempts. Try again in ${outcome.remainingSeconds}s."
                            }
                            is AdminAuthOutcome.InvalidCredentials -> {
                                errorMessage = outcome.message
                            }
                            is AdminAuthOutcome.UnauthorizedUser -> {
                                errorMessage = "Access restricted strictly to ${AdminSecurityHelper.ADMIN_EMAIL}."
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                modifier = Modifier.testTag("confirm_admin_passcode")
            ) {
                Text(
                    when (step) {
                        AdminDialogStep.INITIAL_SETUP -> "Set Password"
                        AdminDialogStep.EXPIRED_ROTATION -> "Update & Unlock"
                        AdminDialogStep.ENTER_PASSWORD -> "Unlock"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BellisTextSecondary)
            }
        }
    )
}

@Composable
fun AdminRotatePasswordDialog(
    onDismiss: () -> Unit,
    onRotatePassword: suspend (String, String) -> AdminAuthOutcome
) {
    val scope = rememberCoroutineScope()
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BellisCard,
        titleContentColor = BellisTextPrimary,
        textContentColor = BellisTextSecondary,
        title = {
            Column {
                Text("7-DAY ADMIN SECURITY", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Rotate Admin Password", style = MaterialTheme.typography.headlineMedium)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Only ${AdminSecurityHelper.ADMIN_EMAIL} can update the admin password. New passwords remain active for 7 days.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BellisTextSecondary
                )
                BellisTextField(
                    label = "Current password",
                    value = currentPassword,
                    onValueChange = { currentPassword = it; errorMessage = null },
                    placeholder = "Current password",
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "rotate_current_password"
                )
                BellisTextField(
                    label = "New password",
                    value = newPassword,
                    onValueChange = { newPassword = it; errorMessage = null },
                    placeholder = "8+ chars, upper, lower & number",
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "rotate_new_password"
                )
                BellisTextField(
                    label = "Confirm new password",
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMessage = null },
                    placeholder = "Repeat new password",
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "rotate_confirm_password"
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = BellisError)
                }
                if (!successMessage.isNullOrBlank()) {
                    Text(successMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = BellisSuccess)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    if (newPassword != confirmPassword) {
                        errorMessage = "New passwords do not match."
                        return@Button
                    }
                    scope.launch {
                        busy = true
                        val outcome = onRotatePassword(currentPassword, newPassword)
                        busy = false
                        when (outcome) {
                            is AdminAuthOutcome.Authorized -> {
                                successMessage = "Password rotated for another 7 days."
                                onDismiss()
                            }
                            is AdminAuthOutcome.InvalidCredentials -> errorMessage = outcome.message
                            is AdminAuthOutcome.LockedOut -> errorMessage = "Locked out for ${outcome.remainingSeconds}s."
                            else -> errorMessage = "Unable to rotate password."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                modifier = Modifier.testTag("confirm_rotate_password")
            ) {
                Text("Save New Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = BellisTextSecondary)
            }
        }
    )
}
