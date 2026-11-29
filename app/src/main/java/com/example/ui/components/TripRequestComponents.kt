package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TripRequestEntity
import com.example.domain.PricingEngine
import com.example.ui.TripRequestScreenState
import com.example.ui.TripRequestsLoadState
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

val tripRequestStatuses = listOf("pending", "assigned", "in_transit", "completed", "cancelled")

fun launchWhatsAppMessage(
    context: Context,
    messageText: String,
    businessPhone: String = PricingEngine.WHATSAPP_NUMBER,
    onMissingWhatsApp: ((String) -> Unit)? = null
) {
    val cleanPhone = businessPhone.filter { it.isDigit() }
    val encodedText = Uri.encode(messageText)
    val waUri = Uri.parse("https://wa.me/$cleanPhone?text=$encodedText")
    val intent = Intent(Intent.ACTION_VIEW, waUri)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        val errorMessage = "WhatsApp is not installed on this device"
        if (onMissingWhatsApp != null) {
            onMissingWhatsApp(errorMessage)
        } else {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun SavedTripRequestsSection(
    state: TripRequestScreenState,
    onSetStatusFilter: (String) -> Unit,
    onSetServiceTypeFilter: (String) -> Unit,
    onUpdateStatus: (Long, String) -> Unit,
    onDeleteTripRequest: (Long) -> Unit,
    onSendWhatsApp: ((TripRequestEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TripMetricPill(
                label = "PENDING",
                value = "${state.pendingCount}",
                accent = BellisGold,
                modifier = Modifier.weight(1f)
            )
            TripMetricPill(
                label = "IN TRANSIT",
                value = "${state.inTransitCount}",
                accent = BellisSuccess,
                modifier = Modifier.weight(1f)
            )
            TripMetricPill(
                label = "COMPLETED",
                value = "${state.completedCount}",
                accent = BellisTextPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        // Status filter chips
        LazyRow(
            contentPadding = PaddingValues(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val statusOptions = listOf("all", "scheduled") + tripRequestStatuses
            items(statusOptions) { status ->
                val selected = state.statusFilter == status
                val label = when (status) {
                    "all" -> "All statuses"
                    "scheduled" -> "Scheduled (${state.scheduledCount})"
                    else -> status.replace('_', ' ').replaceFirstChar { it.uppercase() }
                }
                Surface(
                    onClick = { onSetStatusFilter(status) },
                    shape = CircleShape,
                    color = if (selected) BellisGold else BellisCardElevated,
                    border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("trip_filter_status_$status")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) BellisDarkText else BellisTextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Service type filter chips
        LazyRow(
            contentPadding = PaddingValues(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val serviceOptions = listOf("All") + PricingEngine.serviceTypes
            items(serviceOptions) { service ->
                val selected = state.serviceTypeFilter == service
                Surface(
                    onClick = { onSetServiceTypeFilter(service) },
                    shape = CircleShape,
                    color = if (selected) BellisGold else BellisCardElevated,
                    border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("trip_filter_service_$service")
                ) {
                    Text(
                        text = service,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) BellisDarkText else BellisTextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        when (val loadState = state.loadState) {
            is TripRequestsLoadState.Loading -> {
                TripRequestsSkeletonList()
            }

            is TripRequestsLoadState.Error -> {
                EmptyPlaceholderState(
                    icon = Icons.Filled.LocalShipping,
                    title = "Couldn't load saved trips",
                    subtitle = loadState.message
                )
            }

            is TripRequestsLoadState.Success -> {
                if (state.filteredTrips.isEmpty()) {
                    EmptyPlaceholderState(
                        icon = Icons.Filled.LocalShipping,
                        title = if (state.allTrips.isEmpty()) "No trip requests yet" else "No matching trip requests",
                        subtitle = if (state.allTrips.isEmpty()) {
                            "Create a campus errand or delivery trip in the New Trip tab to store it locally."
                        } else {
                            "Try clearing the status or service type filter to view your saved requests."
                        }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.filteredTrips.forEach { trip ->
                            TripRequestCard(
                                trip = trip,
                                onUpdateStatus = onUpdateStatus,
                                onDelete = onDeleteTripRequest,
                                onSendWhatsApp = onSendWhatsApp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TripRequestCard(
    trip: TripRequestEntity,
    onUpdateStatus: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onSendWhatsApp: ((TripRequestEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val formatter = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }
    val formattedDate = remember(trip.createdAtMillis) { formatter.format(Date(trip.createdAtMillis)) }
    val statusColor = when (trip.status) {
        "completed" -> BellisSuccess
        "cancelled" -> BellisError
        "in_transit", "assigned" -> BellisGold
        else -> BellisTextSecondary
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("trip_request_card_${trip.id}"),
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                    Surface(
                        shape = CircleShape,
                        color = BellisGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = trip.serviceType,
                            style = MaterialTheme.typography.labelSmall,
                            color = BellisGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (trip.priority.equals("Express", ignoreCase = true)) {
                        Surface(
                            shape = CircleShape,
                            color = BellisGold.copy(alpha = 0.16f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Express priority",
                                    tint = BellisGold,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("EXPRESS", style = MaterialTheme.typography.labelSmall, color = BellisGold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = trip.status.replace('_', ' ').uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Route header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = BellisGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = trip.pickupLocation,
                    style = MaterialTheme.typography.titleMedium,
                    color = BellisTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "to",
                    tint = BellisTextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = trip.destination,
                    style = MaterialTheme.typography.titleMedium,
                    color = BellisTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Scheduled timing pill
            if (trip.isScheduled) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BellisGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "🗓️ Scheduled: ${trip.scheduledDateLabel} · ${trip.scheduledTimeWindow}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BellisGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Metadata line
            Text(
                text = buildString {
                    append("TR-${trip.id.toString().padStart(4, '0')}")
                    append(" · ${trip.itemCategory}")
                    if (trip.isBulky) append(" · Bulky")
                    if (trip.estimatedItemBudgetKsh > 0) append(" · Budget KES ${trip.estimatedItemBudgetKsh}")
                    append(" · $formattedDate")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = BellisTextMuted
            )

            val resolvedNotes = trip.notes.ifBlank { trip.itemDescription }
            if (resolvedNotes.isNotBlank()) {
                Text(
                    text = "Notes: $resolvedNotes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BellisTextSecondary
                )
            }

            if (trip.contactPhone.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = BellisTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = trip.contactPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextMuted
                    )
                }
            }

            HorizontalDivider(color = BellisGlassBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DELIVERY FEE", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted)
                    Text("KES ${trip.deliveryFeeKsh}", style = MaterialTheme.typography.titleLarge, color = BellisGold)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onSendWhatsApp != null) {
                        OutlinedButton(
                            onClick = { onSendWhatsApp(trip) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BellisGold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("trip_whatsapp_${trip.id}")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                        }
                    }
                    IconButton(
                        onClick = { onDelete(trip.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_trip_${trip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete trip request TR-${trip.id}",
                            tint = BellisError
                        )
                    }
                }
            }

            // Quick status transitions
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tripRequestStatuses.forEach { status ->
                    val active = trip.status == status
                    Surface(
                        onClick = { onUpdateStatus(trip.id, status) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) BellisGold else Color.Transparent,
                        border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("trip_${trip.id}_status_$status")
                    ) {
                        Text(
                            text = status.replace('_', ' '),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) BellisDarkText else BellisTextMuted,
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

@Composable
private fun TripMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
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
                color = accent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
