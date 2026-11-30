package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.OrderEntity
import com.example.notifications.BellisNotificationManager
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisCreamSurface
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisGoldInk
import com.example.ui.theme.BellisGoldSoft
import com.example.ui.theme.BellisInkMuted
import com.example.ui.theme.BellisInkPrimary
import com.example.ui.theme.BellisInkSecondary
import com.example.ui.theme.BellisProductCard
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme

@Composable
fun ActiveOrderTrackerCard(
    order: OrderEntity,
    isSignedIn: Boolean,
    onConfirmDelivered: (Long) -> Unit,
    modifier: Modifier = Modifier,
    lightSurface: Boolean = !BellisTheme.colors.isDark
) {
    val steps = listOf("todo", "accepted", "preparing", "picked_up", "delivered")
    val activeIdx = steps.indexOf(order.status).coerceAtLeast(0)
    val orderRef = "BT-${order.id.toString().padStart(4, '0')}"
    val colors = BellisTheme.colors

    val cardContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        val labelAccent = colors.goldInk
        val primaryInk = colors.textPrimary
        val secondaryInk = colors.textSecondary
        val mutedInk = colors.textMuted
        val inactiveTrack = colors.surfaceElevated

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = labelAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "ACTIVE DELIVERY · $orderRef",
                        style = MaterialTheme.typography.labelMedium,
                        color = labelAccent,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colors.goldSoft
                ) {
                    Text(
                        text = order.status.replace('_', ' ').uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelAccent,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.titleMedium,
                color = primaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Drop-off: ${order.deliveryLocation} · KES ${order.totalKsh}",
                style = MaterialTheme.typography.bodyMedium,
                color = mutedInk
            )

            // Progress bar indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                steps.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(if (idx <= activeIdx) BellisGold else inactiveTrack)
                    )
                }
            }

            if (order.status != "delivered" && order.status != "cancelled") {
                val pointsNote = if (isSignedIn && order.accountEmail.isNotBlank()) {
                    "Confirm when your meal arrives to earn +5 Bellis Points."
                } else {
                    "Runner dispatched — tap below once your order arrives."
                }
                Text(
                    text = pointsNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryInk
                )
                Button(
                    onClick = { onConfirmDelivered(order.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("confirm_delivered_${order.id}")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSignedIn && order.accountEmail.isNotBlank()) {
                            "Confirm Delivered (+5 pts)"
                        } else {
                            "Confirm Order Delivered"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_order_tracker_${order.id}"),
        borderColor = BellisGold.copy(alpha = 0.45f),
        containerColor = colors.surface,
        content = cardContent
    )
}

@Composable
fun NotificationPreferencesCard(
    mealRemindersEnabled: Boolean,
    dealAlertsEnabled: Boolean,
    onUpdatePreferences: (Boolean, Boolean) -> Unit,
    onSendTestDealAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(BellisNotificationManager.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted || BellisNotificationManager.hasNotificationPermission(context)
        if (permissionGranted) {
            BellisNotificationManager.schedulePeriodicReminders(context)
        }
    }

    val colors = BellisTheme.colors
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("notification_preferences_card"),
        borderColor = BellisGold.copy(alpha = 0.32f)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.goldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.goldInk)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("NOTIFICATIONS & ALERTS", style = MaterialTheme.typography.labelMedium, color = colors.goldInk)
                    Text("Meal reminders & hot deals", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                }
            }

            if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.goldSoft,
                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Enable notifications so Bellis Trips can alert you on lunch deals and order delivery.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Button(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                    != PackageManager.PERMISSION_GRANTED
                                ) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    permissionGranted = true
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("enable_notifications_button")
                        ) {
                            Text("Allow Notifications", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Mealtime order reminders", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Breakfast, lunch & dinner nudges across campus", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                }
                Switch(
                    checked = mealRemindersEnabled,
                    onCheckedChange = { checked ->
                        if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onUpdatePreferences(checked, dealAlertsEnabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BellisDarkText,
                        checkedTrackColor = BellisGold,
                        uncheckedBorderColor = colors.border
                    ),
                    modifier = Modifier.testTag("switch_meal_reminders")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Campus deal alerts", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Budget meal drops under KES 100 & promos", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                }
                Switch(
                    checked = dealAlertsEnabled,
                    onCheckedChange = { checked ->
                        if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onUpdatePreferences(mealRemindersEnabled, checked)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BellisDarkText,
                        checkedTrackColor = BellisSuccess,
                        uncheckedBorderColor = colors.border
                    ),
                    modifier = Modifier.testTag("switch_deal_alerts")
                )
            }

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSendTestDealAlert()
                    }
                },
                shape = CircleShape,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("preview_deal_alert_button")
            ) {
                Text("Preview Deal Notification", color = colors.goldInk, maxLines = 1, softWrap = false)
            }
        }
    }
}
