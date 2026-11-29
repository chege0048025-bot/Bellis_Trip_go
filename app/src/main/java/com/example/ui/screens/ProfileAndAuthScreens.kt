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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminAuthOutcome
import com.example.data.local.AdminSecurityEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ReferralEntity
import com.example.data.local.UserProfileEntity
import com.example.security.AdminSecurityHelper
import com.example.ui.components.ActiveOrderTrackerCard
import com.example.ui.components.AdminPasswordGateDialog
import com.example.ui.components.BellisTextField
import com.example.ui.components.GlassCard
import com.example.ui.components.NotificationPreferencesCard
import com.example.ui.components.PageHeader
import com.example.ui.components.ReferralInviteCard
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    orders: List<OrderEntity>,
    referrals: List<ReferralEntity>,
    isAdminEmailAuthorized: Boolean,
    adminSecurity: AdminSecurityEntity,
    onBack: () -> Unit,
    onSaveDetails: (String, String, String) -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onConfirmDelivered: (Long) -> Unit,
    onReorderOrder: (OrderEntity) -> Unit,
    onOpenOrderHistory: () -> Unit,
    onUpdateNotificationPreferences: (Boolean, Boolean) -> Unit,
    onSendTestDealAlert: () -> Unit,
    onGenerateOneTimeAdminPassword: suspend () -> Result<String>,
    onVerifyAdminPassword: suspend (String) -> AdminAuthOutcome,
    onConfigureInitialAdminPassword: suspend (String) -> AdminAuthOutcome,
    onRotateAdminPassword: suspend (String, String) -> AdminAuthOutcome,
    onOpenAdmin: () -> Unit,
    onReplayOnboarding: () -> Unit = {}
) {
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var location by remember(profile.defaultLocation) { mutableStateOf(profile.defaultLocation) }
    var adminDialogOpen by remember { mutableStateOf(false) }

    val activeOrder = remember(orders) {
        orders.firstOrNull { it.status !in listOf("delivered", "cancelled") }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(eyebrow = "Your details", title = "Profile", onBack = onBack)
        }

        // Student Account & Account-Gated Rewards Card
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
                                text = if (profile.isSignedIn) "STUDENT ACCOUNT" else "ACCOUNT REQUIRED",
                                style = MaterialTheme.typography.labelMedium,
                                color = BellisGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (profile.isSignedIn) profile.name.ifBlank { "Bellis Student" } else "Guest Mode",
                                style = MaterialTheme.typography.headlineMedium,
                                color = BellisTextPrimary
                            )
                            if (profile.isSignedIn && profile.email.isNotBlank()) {
                                Text(profile.email, style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                            } else {
                                Text(
                                    text = "Sign in to earn +5 pts per completed delivery, redeem points, view Order History & rate kitchens.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextMuted
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(BellisGold.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (profile.isSignedIn) Icons.Filled.Star else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = BellisGold,
                                modifier = Modifier.size(26.dp)
                            )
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
                                Text(
                                    text = if (profile.isSignedIn) "${profile.bellisPoints}" else "--",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BellisGold
                                )
                                Text(
                                    text = if (profile.isSignedIn) "Bellis Points" else "Sign in to earn",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextSecondary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = BellisCardElevated,
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = when {
                                        !profile.isSignedIn -> "Locked"
                                        profile.hasOrderedBefore -> "+5 / trip"
                                        else -> "40% OFF"
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BellisTextPrimary
                                )
                                Text(
                                    text = when {
                                        !profile.isSignedIn -> "Rewards & ratings"
                                        profile.hasOrderedBefore -> "On delivery"
                                        else -> "First-order bonus"
                                    },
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
                            Text("Sign out", color = BellisTextSecondary, maxLines = 1, softWrap = false)
                        }
                    } else {
                        Button(
                            onClick = onOpenAuth,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_auth_button")
                        ) {
                            Text("Sign in or create account", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // Campus Referral Rewards Card
        item {
            ReferralInviteCard(
                profile = profile,
                referrals = referrals,
                onOpenAuth = onOpenAuth,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Order History Entry Card
        item {
            GlassCard(
                onClick = onOpenOrderHistory,
                borderColor = BellisGold.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("profile_order_history_card")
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
                            .background(BellisGold.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = BellisGold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Order History", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                        Text(
                            text = if (profile.isSignedIn) {
                                "Past deliveries with dates, statuses & hotels"
                            } else {
                                "Sign in to access your past deliveries"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextMuted
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BellisGold)
                }
            }
        }

        // Notifications & Alerts Controls
        item {
            NotificationPreferencesCard(
                mealRemindersEnabled = profile.mealRemindersEnabled,
                dealAlertsEnabled = profile.dealAlertsEnabled,
                onUpdatePreferences = onUpdateNotificationPreferences,
                onSendTestDealAlert = onSendTestDealAlert,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (activeOrder != null) {
            item {
                ActiveOrderTrackerCard(
                    order = activeOrder,
                    isSignedIn = profile.isSignedIn,
                    onConfirmDelivered = onConfirmDelivered,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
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
                        Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = BellisDarkText, modifier = Modifier.size(32.dp))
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
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("save_profile_button")
                    ) {
                        Text(
                            text = "Save delivery details",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Recent Orders Preview
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("RECENT ORDERS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                        TextButton(onClick = onOpenOrderHistory) {
                            Text("See all →", color = BellisGold, maxLines = 1, softWrap = false)
                        }
                    }
                    if (orders.isEmpty()) {
                        Text("Your future orders will appear here.", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                    } else {
                        orders.take(3).forEachIndexed { idx, order ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                        color = if (order.status == "delivered") BellisSuccess.copy(alpha = 0.16f) else BellisGold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = order.status.replace('_', ' ').uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (order.status == "delivered") BellisSuccess else BellisGold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val rewardLabel = when {
                                        order.rewardAwarded -> "+5 Bellis Points earned"
                                        order.accountEmail.isNotBlank() && order.status != "cancelled" -> "+5 pts upon delivery"
                                        else -> "Guest order (no points)"
                                    }
                                    Text(
                                        text = rewardLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (order.rewardAwarded) BellisSuccess else BellisTextMuted
                                    )
                                    if (order.orderType == "food") {
                                        TextButton(
                                            onClick = { onReorderOrder(order) },
                                            modifier = Modifier.testTag("reorder_order_${order.id}")
                                        ) {
                                            Icon(Icons.Filled.Replay, contentDescription = null, tint = BellisGold, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.size(4.dp))
                                            Text("Reorder", color = BellisGold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                            if (idx < orders.take(3).lastIndex) {
                                HorizontalDivider(color = BellisGlassBorder)
                            }
                        }
                    }
                }
            }
        }

        // Replay Feature Tour Card
        item {
            GlassCard(
                onClick = onReplayOnboarding,
                borderColor = BellisGold.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("profile_replay_onboarding_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = BellisGold)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Replay App Tour", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                        Text("Review Order History, Referrals & Offline mode tips", style = MaterialTheme.typography.bodySmall, color = BellisTextMuted)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BellisTextMuted)
                }
            }
        }

        // Admin Console Access Card — STRICTLY VISIBLE ONLY TO simonkaranjac@gmail.com
        if (isAdminEmailAuthorized) {
            item {
                GlassCard(
                    onClick = { adminDialogOpen = true },
                    borderColor = BellisGold.copy(alpha = 0.35f),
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
                                .background(BellisGold.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = BellisGold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin & Operations Console", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${AdminSecurityHelper.ADMIN_EMAIL} · ${AdminSecurityHelper.remainingExpiryLabel(adminSecurity.passwordSetAtMillis)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextMuted
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BellisTextMuted)
                    }
                }
            }
        }
    }

    if (adminDialogOpen && isAdminEmailAuthorized) {
        AdminPasswordGateDialog(
            adminSecurity = adminSecurity,
            onDismiss = { adminDialogOpen = false },
            onGenerateOneTimePassword = onGenerateOneTimeAdminPassword,
            onVerifyPassword = onVerifyAdminPassword,
            onConfigureInitialPassword = onConfigureInitialAdminPassword,
            onRotatePassword = onRotateAdminPassword,
            onAuthorized = {
                adminDialogOpen = false
                onOpenAdmin()
            }
        )
    }
}
