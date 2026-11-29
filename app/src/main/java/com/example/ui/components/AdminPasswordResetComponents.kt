package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PasswordResetRequestEntity
import com.example.data.local.StudentAccountEntity
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun AdminPasswordResetCenter(
    requests: List<PasswordResetRequestEntity>,
    studentAccounts: List<StudentAccountEntity>,
    onResetStudentPassword: suspend (Long?, String, String, Boolean) -> Result<String>,
    onDismissRequest: (PasswordResetRequestEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dateFormat = remember { SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()) }

    var studentSearch by remember { mutableStateOf("") }
    var selectedDirectAccount by remember { mutableStateOf<StudentAccountEntity?>(null) }
    var directIdentityConfirmed by remember { mutableStateOf(false) }
    var directCustomTempPassword by remember { mutableStateOf("") }

    var lastIssuedEmail by remember { mutableStateOf("") }
    var lastIssuedWhatsapp by remember { mutableStateOf("") }
    var lastIssuedPassword by remember { mutableStateOf("") }
    var statusFeedback by remember { mutableStateOf("") }
    var feedbackIsError by remember { mutableStateOf(false) }

    val pendingRequests = remember(requests) { requests.filter { it.status == "pending" } }
    val resolvedRequests = remember(requests) { requests.filter { it.status != "pending" }.take(12) }

    val filteredAccounts = remember(studentAccounts, studentSearch) {
        val q = studentSearch.trim().lowercase()
        if (q.isBlank()) studentAccounts.take(15)
        else studentAccounts.filter {
            it.email.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.whatsapp.lowercase().contains(q) ||
                it.campus.lowercase().contains(q)
        }.take(20)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("admin_password_reset_center"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary strip
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ResetMetricCard("PENDING", "${pendingRequests.size}", BellisGold, Modifier.weight(1f))
            ResetMetricCard("USERS", "${studentAccounts.size}", BellisSuccess, Modifier.weight(1f))
            ResetMetricCard("HISTORY", "${resolvedRequests.size}", BellisTextPrimary, Modifier.weight(1f))
        }

        // Prominent card whenever a temporary password was just issued
        if (lastIssuedPassword.isNotBlank()) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_issued_temp_password_card"),
                borderColor = BellisSuccess.copy(alpha = 0.55f),
                containerColor = BellisCardElevated
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = BellisSuccess)
                        Text(
                            text = "TEMPORARY RESET PASSWORD READY",
                            style = MaterialTheme.typography.labelMedium,
                            color = BellisSuccess,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Account: $lastIssuedEmail",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BellisDarkText,
                        border = BorderStroke(1.dp, BellisSuccess.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lastIssuedPassword,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = BellisSuccess,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Text(
                        text = "Valid for 24 hours. Share securely only with the verified student.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BellisTextMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Temp Password", lastIssuedPassword))
                                feedbackIsError = false
                                statusFeedback = "Temporary password copied!"
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGold),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("admin_copy_temp_pw_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = BellisGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Code", color = BellisGold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (lastIssuedWhatsapp.isNotBlank()) {
                            Button(
                                onClick = {
                                    sendDirectWhatsAppToStudent(
                                        context = context,
                                        phone = lastIssuedWhatsapp,
                                        text = "Hi from Bellis Trips Admin! Your identity is confirmed. Use this temporary password to sign in to $lastIssuedEmail: $lastIssuedPassword (valid for 24h)."
                                    )
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_whatsapp_temp_pw_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        if (statusFeedback.isNotBlank()) {
            Text(
                text = statusFeedback,
                style = MaterialTheme.typography.bodyMedium,
                color = if (feedbackIsError) BellisError else BellisSuccess
            )
        }

        // Section 1: Pending Student Password Reset Requests
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PENDING STUDENT RESET REQUESTS (${pendingRequests.size})", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                if (pendingRequests.isEmpty()) {
                    Text(
                        text = "No pending password reset requests right now. Students who cannot answer their 2 security questions can submit a request here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextMuted
                    )
                } else {
                    pendingRequests.forEachIndexed { index, req ->
                        var confirmed by remember(req.id) { mutableStateOf(false) }
                        var customPw by remember(req.id) { mutableStateOf("") }
                        val matchingAcct = remember(studentAccounts, req.studentEmail) {
                            studentAccounts.firstOrNull { it.email.equals(req.studentEmail, ignoreCase = true) }
                        }
                        val contactPhone = req.studentWhatsapp.ifBlank { matchingAcct?.whatsapp.orEmpty() }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = req.studentName.ifBlank { req.studentEmail.substringBefore('@') },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BellisTextPrimary
                                    )
                                    Text(
                                        text = "${req.studentEmail} · ${dateFormat.format(Date(req.createdAtMillis))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BellisTextMuted
                                    )
                                }
                                Surface(shape = CircleShape, color = BellisGold.copy(alpha = 0.16f)) {
                                    Text(
                                        text = "PENDING",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BellisGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BellisCardElevated,
                                border = BorderStroke(1.dp, BellisGlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("STUDENT VERIFICATION NOTE", style = MaterialTheme.typography.labelSmall, color = BellisGold)
                                    Text(req.verificationNote, style = MaterialTheme.typography.bodyMedium, color = BellisTextSecondary)
                                    if (contactPhone.isNotBlank()) {
                                        Text("Registered WhatsApp: $contactPhone", style = MaterialTheme.typography.labelMedium, color = BellisSuccess)
                                    }
                                }
                            }

                            // Step 1: Call / WhatsApp student to confirm identity
                            if (contactPhone.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactPhone"))
                                            runCatching { context.startActivity(dialIntent) }.onFailure {
                                                feedbackIsError = true
                                                statusFeedback = "No phone app installed. Student number: $contactPhone"
                                            }
                                        },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, BellisGlassBorder),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Call, contentDescription = null, tint = BellisGold, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Call", color = BellisGold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            sendDirectWhatsAppToStudent(
                                                context = context,
                                                phone = contactPhone,
                                                text = "Hi ${req.studentName.ifBlank { "there" }}, this is Bellis Trips Admin verifying your password reset request for ${req.studentEmail}. Reply YES with your campus hostel to confirm it's you."
                                            )
                                        },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, BellisSuccess.copy(alpha = 0.45f)),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = BellisSuccess, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("WhatsApp", color = BellisSuccess, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }

                            // Step 2: Explicit Identity Confirmed checkbox
                            Surface(
                                onClick = { confirmed = !confirmed },
                                shape = RoundedCornerShape(14.dp),
                                color = if (confirmed) BellisSuccess.copy(alpha = 0.14f) else BellisCardElevated,
                                border = BorderStroke(1.dp, if (confirmed) BellisSuccess else BellisGlassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_confirm_identity_req_${req.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = confirmed,
                                        onCheckedChange = { confirmed = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = BellisSuccess,
                                            checkmarkColor = BellisDarkText
                                        )
                                    )
                                    Text(
                                        text = "I confirmed it's really this student",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (confirmed) BellisSuccess else BellisTextSecondary
                                    )
                                }
                            }

                            BellisTextField(
                                label = "Custom Temp Password (leave blank to auto-generate)",
                                value = customPw,
                                onValueChange = { customPw = it },
                                placeholder = "Auto-generated 10-char password",
                                leadingIcon = Icons.Filled.Key,
                                testTag = "admin_req_custom_pw_${req.id}"
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            feedbackIsError = false
                                            statusFeedback = ""
                                            onResetStudentPassword(req.id, req.studentEmail, customPw, confirmed)
                                                .onSuccess { issuedPw ->
                                                    lastIssuedEmail = req.studentEmail
                                                    lastIssuedWhatsapp = contactPhone
                                                    lastIssuedPassword = issuedPw
                                                    statusFeedback = "Temporary password generated for ${req.studentEmail}."
                                                }
                                                .onFailure { err ->
                                                    feedbackIsError = true
                                                    statusFeedback = err.message ?: "Reset failed."
                                                }
                                        }
                                    },
                                    enabled = confirmed,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_issue_reset_req_${req.id}")
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Issue Reset Password",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onDismissRequest(req) },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, BellisError.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_dismiss_req_${req.id}")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Dismiss request", tint = BellisError, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        if (index < pendingRequests.lastIndex) {
                            HorizontalDivider(color = BellisGlassBorder)
                        }
                    }
                }
            }
        }

        // Section 2: Direct Student Account Lookup & Password Reset
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("DIRECT ACCOUNT RESET (ANY STUDENT)", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text(
                    text = "Confirm a student's identity directly and issue a 1-time reset password for any registered account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BellisTextSecondary
                )
                BellisTextField(
                    label = "Search registered students",
                    value = studentSearch,
                    onValueChange = { studentSearch = it },
                    placeholder = "Search name, email, or WhatsApp...",
                    leadingIcon = Icons.Filled.Search,
                    testTag = "admin_student_search_input"
                )

                selectedDirectAccount?.let { target ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BellisGold.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text("Resetting: ${target.name.ifBlank { target.email }}", style = MaterialTheme.typography.titleMedium, color = BellisGold)
                                    Text("${target.email} · ${target.whatsapp.ifBlank { "No phone saved" }}", style = MaterialTheme.typography.bodySmall, color = BellisTextSecondary)
                                }
                                OutlinedButton(
                                    onClick = {
                                        selectedDirectAccount = null
                                        directIdentityConfirmed = false
                                        directCustomTempPassword = ""
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Cancel", color = BellisTextMuted, maxLines = 1, softWrap = false)
                                }
                            }

                            Surface(
                                onClick = { directIdentityConfirmed = !directIdentityConfirmed },
                                shape = RoundedCornerShape(12.dp),
                                color = if (directIdentityConfirmed) BellisSuccess.copy(alpha = 0.16f) else BellisCardElevated,
                                border = BorderStroke(1.dp, if (directIdentityConfirmed) BellisSuccess else BellisGlassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_direct_confirm_identity")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                    Checkbox(
                                        checked = directIdentityConfirmed,
                                        onCheckedChange = { directIdentityConfirmed = it },
                                        colors = CheckboxDefaults.colors(checkedColor = BellisSuccess, checkmarkColor = BellisDarkText)
                                    )
                                    Text(
                                        text = "I verified this student's identity",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (directIdentityConfirmed) BellisSuccess else BellisTextSecondary
                                    )
                                }
                            }

                            BellisTextField(
                                label = "Custom Temp Password (optional)",
                                value = directCustomTempPassword,
                                onValueChange = { directCustomTempPassword = it },
                                placeholder = "Leave blank to auto-generate",
                                leadingIcon = Icons.Filled.Key,
                                testTag = "admin_direct_custom_pw_input"
                            )

                            Button(
                                onClick = {
                                    scope.launch {
                                        feedbackIsError = false
                                        statusFeedback = ""
                                        onResetStudentPassword(null, target.email, directCustomTempPassword, directIdentityConfirmed)
                                            .onSuccess { issuedPw ->
                                                lastIssuedEmail = target.email
                                                lastIssuedWhatsapp = target.whatsapp
                                                lastIssuedPassword = issuedPw
                                                selectedDirectAccount = null
                                                directIdentityConfirmed = false
                                                directCustomTempPassword = ""
                                                statusFeedback = "Temporary password issued for ${target.email}."
                                            }
                                            .onFailure { err ->
                                                feedbackIsError = true
                                                statusFeedback = err.message ?: "Unable to reset password."
                                            }
                                    }
                                },
                                enabled = directIdentityConfirmed,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_direct_reset_submit_button")
                            ) {
                                Text(
                                    text = "Confirm & Issue Temp Password",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (filteredAccounts.isEmpty()) {
                    Text("No matching student accounts.", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                } else {
                    filteredAccounts.forEachIndexed { idx, acct ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(
                                        text = acct.name.ifBlank { acct.email.substringBefore('@') },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BellisTextPrimary
                                    )
                                    Text(
                                        text = "${acct.email} · ${acct.campus.ifBlank { "Campus" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BellisTextMuted
                                    )
                                    val secInfo = if (acct.securityQuestion1.isNotBlank()) "2 Q&A set" else "No Q&A set"
                                    val resetInfo = if (acct.mustChangePassword) " · Temp reset active" else ""
                                    Text(
                                        text = "$secInfo$resetInfo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (acct.mustChangePassword) BellisGold else BellisSuccess
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    selectedDirectAccount = acct
                                    directIdentityConfirmed = false
                                    directCustomTempPassword = ""
                                },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_select_student_${acct.email}")
                            ) {
                                Text("Reset", color = BellisGold, maxLines = 1, softWrap = false)
                            }
                        }
                        if (idx < filteredAccounts.lastIndex) {
                            HorizontalDivider(color = BellisGlassBorder)
                        }
                    }
                }
            }
        }

        // Section 3: Recent Audit History
        if (resolvedRequests.isNotEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("RECENT RECOVERY AUDIT", style = MaterialTheme.typography.labelMedium, color = BellisTextMuted)
                    resolvedRequests.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(item.studentEmail, style = MaterialTheme.typography.titleSmall, color = BellisTextPrimary)
                                Text(
                                    text = item.resolutionNote.ifBlank { item.status },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BellisTextMuted
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (item.status == "dismissed") BellisError.copy(alpha = 0.16f) else BellisSuccess.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = item.status.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.status == "dismissed") BellisError else BellisSuccess,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (idx < resolvedRequests.lastIndex) {
                            HorizontalDivider(color = BellisGlassBorder)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResetMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BellisTextMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun sendDirectWhatsAppToStudent(context: Context, phone: String, text: String) {
    val cleanDigits = phone.filter { it.isDigit() }.let { raw ->
        when {
            raw.startsWith("0") && raw.length == 10 -> "254${raw.drop(1)}"
            else -> raw
        }
    }
    val encoded = Uri.encode(text)
    val url = if (cleanDigits.length >= 9) {
        "https://wa.me/$cleanDigits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }.onFailure {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(share, "Send Temporary Reset Password"))
        }
    }
}
