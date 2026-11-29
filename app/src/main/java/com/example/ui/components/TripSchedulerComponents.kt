package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.PricingEngine
import com.example.ui.TripRequestDraft
import com.example.ui.theme.BellisBlack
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
import com.example.ui.theme.BellisWhatsAppGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val schedulerQuickSpots = listOf(
    "Main Gate",
    "Njoro Hostels",
    "Njokerio",
    "CBD",
    "Tatton",
    "Wright",
    "420"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TripSchedulerBoard(
    draft: TripRequestDraft,
    animatedFee: Int,
    isSaving: Boolean,
    onUpdatePickup: (String) -> Unit,
    onUpdateDestination: (String) -> Unit,
    onSwapRoute: () -> Unit,
    onSetScheduledMode: (Boolean) -> Unit,
    onUpdateScheduledDate: (String, Long) -> Unit,
    onUpdateScheduledTimeWindow: (String) -> Unit,
    onUpdateServiceType: (String) -> Unit,
    onUpdateCategory: (String) -> Unit,
    onUpdatePriority: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onAppendQuickNote: (String) -> Unit,
    onUpdateContactPhone: (String) -> Unit,
    onSubmitViaWhatsApp: () -> Unit,
    onAddToBag: () -> Unit,
    onSaveToLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "dispatchPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        cornerRadius = 28.dp,
        borderColor = BellisGold.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            BellisGold.copy(alpha = 0.06f),
                            BellisCard,
                            BellisCard
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dispatch Pass Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    (if (draft.isScheduled) BellisGold else BellisWhatsAppGreen).copy(
                                        alpha = pulseAlpha
                                    )
                                )
                        )
                        Text(
                            text = if (draft.isScheduled) "SCHEDULED DISPATCH PASS" else "LIVE DISPATCH PASS",
                            style = MaterialTheme.typography.labelMedium,
                            color = BellisGold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Schedule a trip or errand",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BellisTextPrimary
                    )
                    Text(
                        text = "Set your route, timing & runner notes — then launch straight to WhatsApp.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BellisGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "EST. FEE",
                            style = MaterialTheme.typography.labelSmall,
                            color = BellisTextMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "KES $animatedFee",
                            style = MaterialTheme.typography.titleMedium,
                            color = BellisGold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Creative Connected Route Builder (Pickup -> Spine + Swap -> Destination)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BellisGlassSurface,
                border = BorderStroke(1.dp, BellisGlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ROUTE COORDINATES",
                            style = MaterialTheme.typography.labelSmall,
                            color = BellisGold
                        )
                        Surface(
                            onClick = onSwapRoute,
                            shape = CircleShape,
                            color = BellisCardElevated,
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("swap_route_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapVert,
                                    contentDescription = "Swap pickup and destination",
                                    tint = BellisGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Swap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BellisTextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Visual vertical route rail
                        Canvas(
                            modifier = Modifier
                                .padding(top = 34.dp)
                                .width(18.dp)
                                .height(150.dp)
                        ) {
                            val centerX = size.width / 2f
                            // Origin dot glow
                            drawCircle(
                                color = BellisGold.copy(alpha = 0.24f),
                                radius = 9.dp.toPx(),
                                center = Offset(centerX, 10.dp.toPx())
                            )
                            drawCircle(
                                color = BellisGold,
                                radius = 5.dp.toPx(),
                                center = Offset(centerX, 10.dp.toPx())
                            )
                            // Dashed vertical spine
                            drawLine(
                                brush = Brush.verticalGradient(
                                    listOf(BellisGold, BellisWhatsAppGreen)
                                ),
                                start = Offset(centerX, 22.dp.toPx()),
                                end = Offset(centerX, size.height - 20.dp.toPx()),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                            // Destination pin glow
                            drawCircle(
                                color = BellisWhatsAppGreen.copy(alpha = 0.24f),
                                radius = 9.dp.toPx(),
                                center = Offset(centerX, size.height - 8.dp.toPx())
                            )
                            drawCircle(
                                color = BellisWhatsAppGreen,
                                radius = 5.dp.toPx(),
                                center = Offset(centerX, size.height - 8.dp.toPx())
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BellisTextField(
                                label = "Pickup Point",
                                value = draft.pickupLocation,
                                onValueChange = onUpdatePickup,
                                placeholder = "e.g. Hostel J / Main Gate / Njoro Town",
                                leadingIcon = Icons.Filled.MyLocation,
                                isError = draft.pickupError != null,
                                errorMessage = draft.pickupError,
                                testTag = "errand_pickup_input"
                            )
                            SchedulerQuickSpotRow(
                                prefixTag = "pickup_chip",
                                selectedValue = draft.pickupLocation,
                                onSelect = onUpdatePickup
                            )

                            BellisTextField(
                                label = "Destination Drop-off",
                                value = draft.destination,
                                onValueChange = onUpdateDestination,
                                placeholder = "e.g. Njokerio / Tatton / Room 14",
                                leadingIcon = Icons.Filled.LocationOn,
                                isError = draft.destinationError != null,
                                errorMessage = draft.destinationError,
                                testTag = "errand_dropoff_input"
                            )
                            SchedulerQuickSpotRow(
                                prefixTag = "destination_chip",
                                selectedValue = draft.destination,
                                onSelect = onUpdateDestination
                            )
                        }
                    }
                }
            }

            // Timing & Schedule Selector (Now vs Scheduled Day & Time)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "When should we roll?",
                    style = MaterialTheme.typography.labelLarge,
                    color = BellisTextSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .border(1.dp, BellisGlassBorder, CircleShape)
                        .background(BellisGlassSurface)
                        .padding(4.dp)
                ) {
                    listOf(
                        false to "⚡ Dispatch Now",
                        true to "🗓️ Schedule Trip"
                    ).forEach { (scheduledOption, label) ->
                        val active = draft.isScheduled == scheduledOption
                        Surface(
                            onClick = { onSetScheduledMode(scheduledOption) },
                            shape = CircleShape,
                            color = if (active) BellisGold else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag(if (scheduledOption) "schedule_mode_later" else "schedule_mode_now")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) BellisDarkText else BellisTextSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = draft.isScheduled,
                    enter = fadeIn(spring()) + expandVertically(spring()),
                    exit = fadeOut(spring()) + shrinkVertically(spring())
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BellisGold.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = BellisGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Pick Day",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BellisTextPrimary
                                    )
                                }
                                Text(
                                    text = draft.scheduledDateLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BellisGold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PricingEngine.scheduleDayOptions) { dayLabel ->
                                    val selected = draft.scheduledDateLabel == dayLabel
                                    Surface(
                                        onClick = {
                                            val offsetDays = when (dayLabel) {
                                                "Tomorrow" -> 1
                                                "Weekend" -> 2
                                                else -> 0
                                            }
                                            val cal = Calendar.getInstance().apply {
                                                add(Calendar.DAY_OF_YEAR, offsetDays)
                                            }
                                            onUpdateScheduledDate(dayLabel, cal.timeInMillis)
                                        },
                                        shape = CircleShape,
                                        color = if (selected) BellisGold else BellisCardElevated,
                                        border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("schedule_day_$dayLabel")
                                    ) {
                                        Text(
                                            text = dayLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) BellisDarkText else BellisTextSecondary,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                                item {
                                    val isCustomDate = draft.scheduledDateLabel !in PricingEngine.scheduleDayOptions
                                    Surface(
                                        onClick = { showDatePicker = true },
                                        shape = CircleShape,
                                        color = if (isCustomDate) BellisGold else BellisCardElevated,
                                        border = BorderStroke(1.dp, if (isCustomDate) BellisGold else BellisGlassBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("schedule_pick_date_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CalendarMonth,
                                                contentDescription = "Choose calendar date",
                                                tint = if (isCustomDate) BellisDarkText else BellisGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isCustomDate) draft.scheduledDateLabel else "Pick Date",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isCustomDate) BellisDarkText else BellisGold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = BellisGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Time Window",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BellisTextPrimary
                                    )
                                }
                                Surface(
                                    onClick = { showTimePicker = true },
                                    shape = CircleShape,
                                    color = BellisCardElevated,
                                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("schedule_exact_time_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AccessTime,
                                            contentDescription = "Pick exact time",
                                            tint = BellisGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Exact Time",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BellisGold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            // 2x2 Time Window Cards
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PricingEngine.scheduleTimeSlots.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { slot ->
                                            val value = "${slot.title} · ${slot.timeRange}"
                                            val selected = draft.scheduledTimeWindow == value
                                            Surface(
                                                onClick = { onUpdateScheduledTimeWindow(value) },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) BellisGold.copy(alpha = 0.16f) else BellisCardElevated,
                                                border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("schedule_slot_${slot.title}")
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                                    Text(
                                                        text = slot.title,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (selected) BellisGold else BellisTextPrimary,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = "${slot.timeRange} · ${slot.tag}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = BellisTextMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val isPresetTime = PricingEngine.scheduleTimeSlots.any {
                                "${it.title} · ${it.timeRange}" == draft.scheduledTimeWindow
                            }
                            if (!isPresetTime) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BellisGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = BellisGold, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Custom Time Set: ${draft.scheduledTimeWindow}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = BellisGold
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Runner tip: Mon & Tue errands run fastest past 4:00 PM; Wed all day.",
                                style = MaterialTheme.typography.labelSmall,
                                color = BellisTextMuted
                            )
                        }
                    }
                }
            }

            // Service Type with expressive icons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Service Type", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PricingEngine.serviceTypes) { service ->
                        val selected = draft.serviceType == service
                        Surface(
                            onClick = { onUpdateServiceType(service) },
                            shape = CircleShape,
                            color = if (selected) BellisGold else BellisCardElevated,
                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("service_type_$service")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = serviceIconFor(service),
                                    contentDescription = null,
                                    tint = if (selected) BellisDarkText else BellisGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = service,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) BellisDarkText else BellisTextSecondary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Category & Priority
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Item Category", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PricingEngine.errandCategories.forEach { cat ->
                        val selected = draft.itemCategory == cat
                        Surface(
                            onClick = { onUpdateCategory(cat) },
                            shape = CircleShape,
                            color = if (selected) BellisGold else BellisCardElevated,
                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("errand_category_$cat")
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) BellisDarkText else BellisTextSecondary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dispatch Speed", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PricingEngine.tripPriorities.forEach { priorityOption ->
                        val selected = draft.priority == priorityOption
                        val label = if (priorityOption == "Express") "Express (+30 KSh)" else "Standard"
                        Surface(
                            onClick = { onUpdatePriority(priorityOption) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) BellisGold.copy(alpha = 0.16f) else BellisCardElevated,
                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("trip_priority_$priorityOption")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                            ) {
                                if (priorityOption == "Express") {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = if (selected) BellisGold else BellisTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) BellisGold else BellisTextSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Delivery / Errand Notes + 1-tap Smart Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BellisTextField(
                    label = "Trip Notes & Runner Instructions",
                    value = draft.itemDescription,
                    onValueChange = onUpdateNotes,
                    placeholder = "Gate code, hostel room, fragile parcel, call on arrival...",
                    leadingIcon = Icons.Filled.EditNote,
                    singleLine = false,
                    testTag = "trip_description_input"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PricingEngine.quickTripNoteChips) { chipText ->
                        val added = draft.itemDescription.contains(chipText, ignoreCase = true)
                        Surface(
                            onClick = { onAppendQuickNote(chipText) },
                            shape = CircleShape,
                            color = if (added) BellisGold.copy(alpha = 0.16f) else BellisCardElevated,
                            border = BorderStroke(1.dp, if (added) BellisGold else BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("note_chip_$chipText")
                        ) {
                            Text(
                                text = if (added) "✓ $chipText" else "+ $chipText",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (added) BellisGold else BellisTextMuted,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            BellisTextField(
                label = "Contact Phone (optional)",
                value = draft.contactPhone,
                onValueChange = onUpdateContactPhone,
                placeholder = "07XX XXX XXX",
                leadingIcon = Icons.Filled.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                testTag = "trip_phone_input"
            )

            // Creative Perforated Dispatch Ticket Preview
            DispatchBoardingPassPreview(
                pickup = draft.pickupLocation,
                destination = draft.destination,
                scheduleSummary = draft.scheduleSummary,
                isScheduled = draft.isScheduled,
                serviceLabel = "${draft.serviceType} · ${draft.itemCategory}",
                notes = draft.itemDescription,
                feeKsh = animatedFee
            )

            // Primary WhatsApp Green CTA directing straight to +254748088655
            Button(
                onClick = onSubmitViaWhatsApp,
                enabled = !isSaving,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BellisWhatsAppGreen,
                    contentColor = BellisDarkText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("submit_trip_whatsapp_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (draft.isScheduled) {
                        "Schedule & Send via WhatsApp · KES $animatedFee"
                    } else {
                        "Dispatch Now via WhatsApp · KES $animatedFee"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onAddToBag,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BellisGold),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("add_errand_to_cart_button")
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add to Bag", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSaveToLog,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BellisGlassBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BellisTextPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("save_trip_only_button")
                ) {
                    Text("Save to Log", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    if (showDatePicker) {
        val todayUtcMidnight = remember {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = draft.scheduledForMillis.takeIf { it >= todayUtcMidnight } ?: todayUtcMidnight,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcMidnight - 86_400_000L
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = BellisCard),
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis ?: todayUtcMidnight
                        val formatter = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
                        onUpdateScheduledDate(formatter.format(Date(selectedMillis)), selectedMillis)
                        showDatePicker = false
                    }
                ) {
                    Text("Set Date", color = BellisGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = BellisTextSecondary)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = BellisCard,
                    selectedDayContainerColor = BellisGold,
                    selectedDayContentColor = BellisDarkText,
                    todayDateBorderColor = BellisGold,
                    todayContentColor = BellisGold
                )
            )
        }
    }

    if (showTimePicker) {
        val now = remember { Calendar.getInstance() }
        val timePickerState = rememberTimePickerState(
            initialHour = now.get(Calendar.HOUR_OF_DAY),
            initialMinute = now.get(Calendar.MINUTE),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = BellisCard,
            titleContentColor = BellisTextPrimary,
            title = { Text("Pick Dispatch Time", style = MaterialTheme.typography.titleLarge) },
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        selectorColor = BellisGold,
                        clockDialColor = BellisCardElevated,
                        clockDialSelectedContentColor = BellisDarkText,
                        clockDialUnselectedContentColor = BellisTextPrimary,
                        periodSelectorSelectedContainerColor = BellisGold,
                        periodSelectorSelectedContentColor = BellisDarkText,
                        timeSelectorSelectedContainerColor = BellisGold.copy(alpha = 0.2f),
                        timeSelectorSelectedContentColor = BellisGold
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                        }
                        val formatted = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
                        onUpdateScheduledTimeWindow("Exact · $formatted")
                        showTimePicker = false
                    }
                ) {
                    Text("Use Time", color = BellisGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel", color = BellisTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DispatchBoardingPassPreview(
    pickup: String,
    destination: String,
    scheduleSummary: String,
    isScheduled: Boolean,
    serviceLabel: String,
    notes: String,
    feeKsh: Int
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = BellisCardElevated,
        border = BorderStroke(1.dp, BellisGlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dispatch_boarding_pass_preview")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DISPATCH TICKET PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = BellisGold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (isScheduled) BellisGold.copy(alpha = 0.16f) else BellisWhatsAppGreen.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = scheduleSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isScheduled) BellisGold else BellisWhatsAppGreen,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pickup.trim().ifBlank { "Pickup spot" },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (pickup.isBlank()) BellisTextMuted else BellisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "to",
                        tint = BellisGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = destination.trim().ifBlank { "Destination spot" },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (destination.isBlank()) BellisTextMuted else BellisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${notes.trim()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Perforated ticket tear line with side notches
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                    val midY = size.height / 2f
                    val notchRadius = 8.dp.toPx()
                    drawCircle(color = BellisCard, radius = notchRadius, center = Offset(0f, midY))
                    drawCircle(color = BellisCard, radius = notchRadius, center = Offset(size.width, midY))
                    drawLine(
                        color = BellisGlassBorder,
                        start = Offset(notchRadius + 6.dp.toPx(), midY),
                        end = Offset(size.width - notchRadius - 6.dp.toPx(), midY),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = serviceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = BellisTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = "WhatsApp +254 748 088 655 · KES $feeKsh",
                    style = MaterialTheme.typography.labelLarge,
                    color = BellisGold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun SchedulerQuickSpotRow(
    prefixTag: String,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(schedulerQuickSpots) { spot ->
            val selected = selectedValue.equals(spot, ignoreCase = true)
            Surface(
                onClick = { onSelect(spot) },
                shape = CircleShape,
                color = if (selected) BellisGold.copy(alpha = 0.2f) else BellisCardElevated,
                border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${prefixTag}_$spot")
            ) {
                Text(
                    text = spot,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) BellisGold else BellisTextMuted,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

private fun serviceIconFor(serviceType: String): ImageVector = when {
    serviceType.contains("Parcel", ignoreCase = true) -> Icons.Filled.Inventory2
    serviceType.contains("Food", ignoreCase = true) -> Icons.Filled.Restaurant
    serviceType.contains("Document", ignoreCase = true) -> Icons.Filled.Description
    serviceType.contains("Scout", ignoreCase = true) -> Icons.Filled.Storefront
    else -> Icons.Filled.LocalShipping
}
