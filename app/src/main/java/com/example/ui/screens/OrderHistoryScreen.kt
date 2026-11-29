package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflineCacheMetadataEntity
import com.example.data.local.OrderEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.GlassCard
import com.example.ui.components.OfflineCacheStatusBanner
import com.example.ui.components.OrderHistorySkeletonList
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisCard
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

@Composable
fun OrderHistoryScreen(
    profile: UserProfileEntity,
    orders: List<OrderEntity>,
    isOrdersLoading: Boolean = false,
    isOnline: Boolean = true,
    cacheMetadata: OfflineCacheMetadataEntity = OfflineCacheMetadataEntity(),
    onRefreshCache: () -> Unit = {},
    onBack: () -> Unit,
    onOpenAuth: () -> Unit,
    onConfirmDelivered: (Long) -> Unit,
    onReorderOrder: (OrderEntity) -> Unit
) {
    var statusFilter by remember { mutableStateOf("All") }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault()) }

    val accountOrders = remember(orders, profile.isSignedIn, profile.email) {
        if (!profile.isSignedIn || profile.email.isBlank()) emptyList()
        else orders.filter { it.accountEmail.equals(profile.email, ignoreCase = true) }
    }

    val filteredOrders = remember(accountOrders, statusFilter) {
        when (statusFilter) {
            "Delivered" -> accountOrders.filter { it.status == "delivered" }
            "Active" -> accountOrders.filter { it.status !in listOf("delivered", "cancelled") }
            "Cancelled" -> accountOrders.filter { it.status == "cancelled" }
            else -> accountOrders
        }
    }

    val deliveredCount = remember(accountOrders) { accountOrders.count { it.status == "delivered" } }
    val pointsEarnedTotal = remember(accountOrders) { accountOrders.count { it.rewardAwarded } * 5 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("order_history_screen"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeader(
                eyebrow = if (profile.isSignedIn) profile.email else "Account required",
                title = "Order History",
                onBack = onBack
            )
        }

        item {
            OfflineCacheStatusBanner(
                isOnline = isOnline,
                cacheMetadata = cacheMetadata,
                mode = "orders",
                onRefreshCache = onRefreshCache,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (!profile.isSignedIn) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    borderColor = BellisGold.copy(alpha = 0.3f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Account required",
                            tint = BellisGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Sign in to view your Order History",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BellisTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Track past hotel deliveries, dates, statuses, and +5 Bellis Points earned per completed trip.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onOpenAuth,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("order_history_sign_in_button")
                        ) {
                            Text("Sign in or Create Account", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
            return@LazyColumn
        }

        // Account Delivery Summary Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HistoryStatCard("TRIPS", "${accountOrders.size}", BellisTextPrimary, Modifier.weight(1f))
                HistoryStatCard("DELIVERED", "$deliveredCount", BellisSuccess, Modifier.weight(1f))
                HistoryStatCard("PTS EARNED", "+$pointsEarnedTotal", BellisGold, Modifier.weight(1f))
            }
        }

        // Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("All", "Delivered", "Active", "Cancelled")) { filter ->
                    val active = statusFilter == filter
                    Surface(
                        onClick = { statusFilter = filter },
                        shape = CircleShape,
                        color = if (active) BellisGold else BellisCard,
                        border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("history_filter_$filter")
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) BellisDarkText else BellisTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (isOrdersLoading && orders.isEmpty()) {
            item {
                OrderHistorySkeletonList()
            }
        } else if (filteredOrders.isEmpty()) {
            item {
                EmptyPlaceholderState(
                    icon = Icons.Filled.History,
                    title = if (accountOrders.isEmpty()) "No past deliveries yet" else "No $statusFilter deliveries",
                    subtitle = if (accountOrders.isEmpty()) {
                        "Place a food or campus errand order while signed in to build your delivery log."
                    } else {
                        "Switch filters above to see other deliveries."
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                OrderHistoryItemCard(
                    order = order,
                    formattedDate = dateFormat.format(Date(order.createdAtMillis)),
                    onConfirmDelivered = onConfirmDelivered,
                    onReorderOrder = onReorderOrder,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun OrderHistoryItemCard(
    order: OrderEntity,
    formattedDate: String,
    onConfirmDelivered: (Long) -> Unit,
    onReorderOrder: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val hotelTitle = order.hotelName.ifBlank {
        if (order.orderType == "request") "Campus Errand / Scout" else "Njoro Partner Kitchen"
    }
    val statusColor = when (order.status) {
        "delivered" -> BellisSuccess
        "cancelled" -> BellisError
        else -> BellisGold
    }
    val isInProgress = order.status !in listOf("delivered", "cancelled")

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_history_card_${order.id}"),
        cornerRadius = 22.dp
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Store,
                        contentDescription = "Hotel name",
                        tint = BellisGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = hotelTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = BellisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = order.status.replace('_', ' ').uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarToday,
                    contentDescription = "Delivery date",
                    tint = BellisTextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "$formattedDate · BT-${order.id.toString().padStart(4, '0')}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BellisTextMuted
                )
            }

            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodyLarge,
                color = BellisTextSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Drop-off location",
                    tint = BellisTextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${order.deliveryLocation} · ${order.paymentMethod}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BellisTextMuted
                )
            }

            HorizontalDivider(color = BellisGlassBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "KES ${order.totalKsh}",
                        style = MaterialTheme.typography.titleLarge,
                        color = BellisGold,
                        maxLines = 1,
                        softWrap = false
                    )
                    val rewardStatus = when {
                        order.rewardAwarded -> "+5 Bellis Points credited"
                        order.status == "cancelled" -> "Cancelled · No points awarded"
                        else -> "+5 pts pending delivery"
                    }
                    Text(
                        text = rewardStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (order.rewardAwarded) BellisSuccess else BellisTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isInProgress) {
                        Button(
                            onClick = { onConfirmDelivered(order.id) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("history_confirm_delivered_${order.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delivered", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                        }
                    } else if (order.orderType == "food") {
                        OutlinedButton(
                            onClick = { onReorderOrder(order) },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("history_reorder_${order.id}")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null, tint = BellisGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reorder", color = BellisGold, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStatCard(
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
