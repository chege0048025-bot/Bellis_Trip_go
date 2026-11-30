package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminAuthOutcome
import com.example.data.local.AdminSecurityEntity
import com.example.data.local.OrderEntity
import com.example.data.local.TripRequestEntity
import com.example.security.AdminSecurityHelper
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisTheme
import kotlinx.coroutines.launch

@Composable
fun AdminSecurityDashboardCard(
    adminSecurity: AdminSecurityEntity,
    onUpdatePasswordInDashboard: suspend (String, String) -> AdminAuthOutcome,
    onLockAdmin: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val colors = BellisTheme.colors
    val needsCustomPasswordSetup = adminSecurity.loggedInWithOneTimePassword ||
        adminSecurity.passwordHash.isBlank() ||
        AdminSecurityHelper.isPasswordExpired(adminSecurity.passwordSetAtMillis)

    var showPasswordEditor by remember(needsCustomPasswordSetup) { mutableStateOf(needsCustomPasswordSetup) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val borderTint = if (needsCustomPasswordSetup) colors.goldInk else colors.successInk

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = borderTint.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = borderTint, modifier = Modifier.size(18.dp))
                    Text(
                        text = "ADMIN SECURITY",
                        style = MaterialTheme.typography.labelMedium,
                        color = borderTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(shape = CircleShape, color = borderTint.copy(alpha = 0.16f)) {
                    Text(
                        text = if (adminSecurity.loggedInWithOneTimePassword) {
                            "One-Time Session"
                        } else {
                            AdminSecurityHelper.remainingExpiryLabel(adminSecurity.passwordSetAtMillis)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = borderTint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = if (needsCustomPasswordSetup) {
                    "Signed in with Quick One-Time Access. Input and save your own custom 7-day admin password below."
                } else {
                    "Verified owner: ${AdminSecurityHelper.ADMIN_EMAIL}. Password expires every 7 days."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (needsCustomPasswordSetup) colors.goldInk else colors.textSecondary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showPasswordEditor = !showPasswordEditor },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.goldInk.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("admin_open_rotate_password")
                ) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = colors.goldInk, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showPasswordEditor) "Hide Form" else "Password",
                        color = colors.goldInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        onLockAdmin()
                        onExit()
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.errorInk.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("admin_lock_session")
                ) {
                    Text(
                        text = "Lock Admin",
                        color = colors.errorInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (showPasswordEditor) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (needsCustomPasswordSetup) "SET YOUR CUSTOM PASSWORD" else "INPUT NEW ADMIN PASSWORD",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.goldInk
                        )

                        if (!needsCustomPasswordSetup) {
                            BellisTextField(
                                label = "Current password",
                                value = currentPassword,
                                onValueChange = {
                                    currentPassword = it
                                    errorMessage = null
                                    successMessage = null
                                },
                                placeholder = "Enter current password",
                                leadingIcon = Icons.Filled.Lock,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                                testTag = "dashboard_current_admin_password"
                            )
                        }

                        BellisTextField(
                            label = "New custom password",
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                errorMessage = null
                                successMessage = null
                            },
                            placeholder = "8+ chars, upper, lower & number",
                            leadingIcon = Icons.Filled.Key,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingContent = {
                                IconButton(onClick = { showPasswords = !showPasswords }) {
                                    Icon(
                                        imageVector = if (showPasswords) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPasswords) "Hide password" else "Show password",
                                        tint = colors.textMuted
                                    )
                                }
                            },
                            testTag = "dashboard_new_admin_password"
                        )

                        BellisTextField(
                            label = "Confirm custom password",
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorMessage = null
                                successMessage = null
                            },
                            placeholder = "Repeat new password",
                            leadingIcon = Icons.Filled.Lock,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                            testTag = "dashboard_confirm_admin_password"
                        )

                        if (!errorMessage.isNullOrBlank()) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.errorInk,
                                modifier = Modifier.testTag("dashboard_password_error")
                            )
                        }
                        if (!successMessage.isNullOrBlank()) {
                            Text(
                                text = successMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.successInk,
                                modifier = Modifier.testTag("dashboard_password_success")
                            )
                        }

                        Button(
                            enabled = !busy && newPassword.isNotBlank() && confirmPassword.isNotBlank(),
                            onClick = {
                                if (newPassword != confirmPassword) {
                                    errorMessage = "Passwords do not match."
                                    return@Button
                                }
                                scope.launch {
                                    busy = true
                                    errorMessage = null
                                    successMessage = null
                                    val outcome = onUpdatePasswordInDashboard(currentPassword, newPassword)
                                    busy = false
                                    when (outcome) {
                                        is AdminAuthOutcome.Authorized -> {
                                            currentPassword = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                            successMessage = "Your custom admin password is active for 7 days."
                                            showPasswordEditor = false
                                        }
                                        is AdminAuthOutcome.InvalidCredentials -> errorMessage = outcome.message
                                        is AdminAuthOutcome.LockedOut -> errorMessage = "Locked out for ${outcome.remainingSeconds}s."
                                        is AdminAuthOutcome.UnauthorizedUser -> errorMessage = "Restricted strictly to ${AdminSecurityHelper.ADMIN_EMAIL}."
                                        else -> errorMessage = "Unable to update admin password."
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_save_admin_password")
                        ) {
                            Text(
                                text = "Save Custom Admin Password",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private val adminOrderStatuses = listOf("todo", "accepted", "preparing", "picked_up", "delivered", "cancelled")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOrdersAndTripsColumn(
    orders: List<OrderEntity>,
    tripRequests: List<TripRequestEntity>,
    onUpdateOrderStatus: (Long, String) -> Unit,
    onUpdateTripStatus: (Long, String) -> Unit,
    onDeleteTripRequest: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BellisTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "TRIP REQUESTS (${tripRequests.size})",
            style = MaterialTheme.typography.labelMedium,
            color = colors.goldInk
        )
        if (tripRequests.isEmpty()) {
            EmptyPlaceholderState(
                icon = Icons.Filled.LocalShipping,
                title = "No trip requests yet",
                subtitle = "Trip requests created in Errands or Scout a Shop will appear here.",
                lightSurface = !colors.isDark
            )
        } else {
            tripRequests.forEach { trip ->
                TripRequestCard(
                    trip = trip,
                    onUpdateStatus = onUpdateTripStatus,
                    onDelete = onDeleteTripRequest
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "CART & WHATSAPP ORDERS (${orders.size})",
            style = MaterialTheme.typography.labelMedium,
            color = colors.goldInk
        )
        if (orders.isEmpty()) {
            EmptyPlaceholderState(
                icon = Icons.Filled.LocalShipping,
                title = "No orders yet",
                subtitle = "New WhatsApp orders placed in Checkout will appear here.",
                lightSurface = !colors.isDark
            )
        } else {
            orders.forEach { order ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "Order BT-${order.id.toString().padStart(4, '0')}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${order.customerName} · ${order.deliveryLocation} · KES ${order.totalKsh}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted
                                )
                            }
                            Surface(shape = CircleShape, color = colors.goldSoft) {
                                Text(
                                    text = order.status.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.goldInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        val rewardMeta = when {
                            order.rewardAwarded -> "Reward status: +5 Bellis Points credited"
                            order.accountEmail.isNotBlank() -> "Account: ${order.accountEmail} (+5 pts upon delivered)"
                            else -> "Guest order (no Bellis Points)"
                        }
                        Text(
                            text = rewardMeta,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (order.rewardAwarded) colors.successInk else colors.textMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            adminOrderStatuses.forEach { status ->
                                val active = order.status == status
                                Surface(
                                    onClick = { onUpdateOrderStatus(order.id, status) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) BellisGold else Color.Transparent,
                                    border = BorderStroke(1.dp, if (active) BellisGold else colors.border),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("order_${order.id}_status_$status")
                                ) {
                                    Text(
                                        text = status.replace('_', ' '),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) BellisDarkText else colors.textMuted,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
