package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TripRequestEntity
import com.example.domain.PricingEngine
import com.example.domain.PricingMode
import com.example.ui.TripRequestScreenState
import com.example.ui.components.BellisTextField
import com.example.ui.components.GlassCard
import com.example.ui.components.PageHeader
import com.example.ui.components.SavedTripRequestsSection
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisLime
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import kotlin.math.roundToInt

private val quickSpotChips = listOf("Main gate", "Njoro hostels", "Njokerio", "CBD", "Tatton")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoveScreen(
    tripState: TripRequestScreenState,
    onBack: () -> Unit,
    onUpdatePickup: (String) -> Unit,
    onUpdateDestination: (String) -> Unit,
    onUpdateServiceType: (String) -> Unit,
    onUpdateCategory: (String) -> Unit,
    onUpdateDescription: (String) -> Unit,
    onUpdatePricingMode: (PricingMode) -> Unit,
    onUpdateZoneIndex: (Int) -> Unit,
    onUpdateDistanceKm: (Float) -> Unit,
    onToggleBulky: () -> Unit,
    onUpdatePriority: (String) -> Unit,
    onUpdateContactPhone: (String) -> Unit,
    onSubmitViaWhatsApp: () -> Unit,
    onSubmitTripRequest: (Boolean) -> Unit,
    onSetStatusFilter: (String) -> Unit,
    onSetServiceTypeFilter: (String) -> Unit,
    onUpdateTripStatus: (Long, String) -> Unit,
    onDeleteTripRequest: (Long) -> Unit,
    onSendSavedTripWhatsApp: (TripRequestEntity) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = New Trip, 1 = Saved Trips
    val draft = tripState.draft
    val animatedFee by animateIntAsState(targetValue = draft.calculatedFeeKsh, label = "animatedFee")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "Campus errands",
                title = "Trip Requests",
                onBack = onBack
            )
        }

        // Top View Switcher: New Trip vs Saved Trips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(CircleShape)
                    .border(1.dp, BellisGlassBorder, CircleShape)
                    .background(Color.White.copy(alpha = 0.04f))
                    .padding(4.dp)
            ) {
                listOf(
                    0 to "New Trip",
                    1 to "Saved Trips (${tripState.totalCount})"
                ).forEach { (tabIndex, label) ->
                    val selected = activeTab == tabIndex
                    Surface(
                        onClick = { activeTab = tabIndex },
                        shape = CircleShape,
                        color = if (selected) BellisGold else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("move_tab_$tabIndex")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) BellisPureBlack else BellisTextSecondary)
                        }
                    }
                }
            }
        }

        if (activeTab == 1) {
            item {
                SavedTripRequestsSection(
                    state = tripState,
                    onSetStatusFilter = onSetStatusFilter,
                    onSetServiceTypeFilter = onSetServiceTypeFilter,
                    onUpdateStatus = onUpdateTripStatus,
                    onDeleteTripRequest = onDeleteTripRequest,
                    onSendWhatsApp = onSendSavedTripWhatsApp
                )
            }
        } else {
            // Trip Request Details Form (Primary input first for immediate WhatsApp submission)
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    cornerRadius = 28.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BOOK A TRIP", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                Text("Tell us where to go & send via WhatsApp.", style = MaterialTheme.typography.titleMedium, color = BellisTextSecondary)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BellisGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "KES $animatedFee",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BellisGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Text("Service Type", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PricingEngine.serviceTypes.forEach { service ->
                                val selected = draft.serviceType == service
                                Surface(
                                    onClick = { onUpdateServiceType(service) },
                                    shape = CircleShape,
                                    color = if (selected) BellisLime else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, if (selected) BellisLime else BellisGlassBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("service_type_$service")
                                ) {
                                    Text(
                                        text = service,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) BellisPureBlack else BellisTextSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        BellisTextField(
                            label = "Pickup Location",
                            value = draft.pickupLocation,
                            onValueChange = onUpdatePickup,
                            placeholder = "e.g. Hostel J / Main Gate",
                            leadingIcon = Icons.Filled.LocationOn,
                            testTag = "errand_pickup_input"
                        )
                        QuickLocationRow(
                            prefixTag = "pickup_chip",
                            selectedValue = draft.pickupLocation,
                            onSelect = onUpdatePickup
                        )
                        draft.pickupError?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = BellisError)
                        }

                        BellisTextField(
                            label = "Destination",
                            value = draft.destination,
                            onValueChange = onUpdateDestination,
                            placeholder = "e.g. Njokerio / Tatton",
                            leadingIcon = Icons.Filled.LocationOn,
                            testTag = "errand_dropoff_input"
                        )
                        QuickLocationRow(
                            prefixTag = "destination_chip",
                            selectedValue = draft.destination,
                            onSelect = onUpdateDestination
                        )
                        draft.destinationError?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = BellisError)
                        }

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
                                    color = if (selected) BellisGold else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("errand_category_$cat")
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) BellisPureBlack else BellisTextSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        Text("Priority", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PricingEngine.tripPriorities.forEach { priorityOption ->
                                val selected = draft.priority == priorityOption
                                val label = if (priorityOption == "Express") "Express (+30 KSh)" else "Standard"
                                Surface(
                                    onClick = { onUpdatePriority(priorityOption) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) BellisGold.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
                                    border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("trip_priority_$priorityOption")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) BellisGold else BellisTextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        BellisTextField(
                            label = "Trip Notes / Item Details (optional)",
                            value = draft.itemDescription,
                            onValueChange = onUpdateDescription,
                            placeholder = "e.g. Fragile parcel, call on arrival",
                            singleLine = false,
                            testTag = "trip_description_input"
                        )

                        BellisTextField(
                            label = "Contact Phone (optional)",
                            value = draft.contactPhone,
                            onValueChange = onUpdateContactPhone,
                            placeholder = "07XX XXX XXX",
                            leadingIcon = Icons.Filled.Phone,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            testTag = "trip_phone_input"
                        )

                        Button(
                            onClick = onSubmitViaWhatsApp,
                            enabled = !tripState.isSaving,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BellisLime, contentColor = BellisPureBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("submit_trip_whatsapp_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Submit via WhatsApp · KES $animatedFee",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSubmitTripRequest(true) },
                                enabled = !tripState.isSaving,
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
                                Text("Add to Bag", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = {
                                    onSubmitTripRequest(false)
                                    if (draft.pickupLocation.isNotBlank() && draft.destination.isNotBlank()) {
                                        activeTab = 1
                                    }
                                },
                                enabled = !tripState.isSaving,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BellisGlassBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BellisTextPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_trip_only_button")
                            ) {
                                Text("Save to Log", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Smart Pricing Engine Card
            item {
                SmartPricingCard(
                    pricingMode = draft.pricingMode,
                    selectedZoneIndex = draft.selectedZoneIndex,
                    distanceKm = draft.distanceKm,
                    isBulky = draft.isBulky,
                    animatedFee = animatedFee,
                    onUpdatePricingMode = onUpdatePricingMode,
                    onUpdateZoneIndex = onUpdateZoneIndex,
                    onUpdateDistanceKm = onUpdateDistanceKm,
                    onToggleBulky = onToggleBulky
                )
            }

            // Info Accordions
            item {
                MoveInfoAccordions()
            }
        }
    }
}

@Composable
private fun QuickLocationRow(
    prefixTag: String,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(quickSpotChips) { spot ->
            val selected = selectedValue.equals(spot, ignoreCase = true)
            Surface(
                onClick = { onSelect(spot) },
                shape = CircleShape,
                color = if (selected) BellisGold.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f),
                border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${prefixTag}_$spot")
            ) {
                Text(
                    text = spot,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) BellisGold else BellisTextMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SmartPricingCard(
    pricingMode: PricingMode,
    selectedZoneIndex: Int,
    distanceKm: Float,
    isBulky: Boolean,
    animatedFee: Int,
    onUpdatePricingMode: (PricingMode) -> Unit,
    onUpdateZoneIndex: (Int) -> Unit,
    onUpdateDistanceKm: (Float) -> Unit,
    onToggleBulky: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        containerColor = Color(0xFF0A0A0A),
        cornerRadius = 28.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = BellisGold, modifier = Modifier.size(14.dp))
                        Text("SMART PRICING ENGINE", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Know your fee before you move.", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BellisGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .background(BellisGold.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AltRoute, contentDescription = null, tint = BellisGold)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .border(1.dp, BellisGlassBorder, CircleShape)
                    .background(Color.White.copy(alpha = 0.04f))
                    .padding(4.dp)
            ) {
                listOf(
                    PricingMode.CAMPUS_HOTSPOTS to "Campus & Hotspots",
                    PricingMode.NJORO_BEYOND to "Njoro & Beyond"
                ).forEach { (mode, label) ->
                    val active = pricingMode == mode
                    Surface(
                        onClick = { onUpdatePricingMode(mode) },
                        shape = CircleShape,
                        color = if (active) BellisGold else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pricing_mode_${mode.name}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) BellisPureBlack else BellisTextSecondary)
                        }
                    }
                }
            }

            if (pricingMode == PricingMode.CAMPUS_HOTSPOTS) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PricingEngine.campusZones.forEachIndexed { index, zone ->
                        val selected = selectedZoneIndex == index
                        Surface(
                            onClick = { onUpdateZoneIndex(index) },
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) BellisGold.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.03f),
                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("campus_zone_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                    Text(zone.title, style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${zone.places} · KSh", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                                }
                                Text("${zone.priceKsh}", style = MaterialTheme.typography.titleLarge, color = BellisGold)
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.03f),
                    border = BorderStroke(1.dp, BellisGlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Njoro Town to Main Gate", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                                Text("Base route: 150 KSh (+25 KSh/KM)", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                            }
                            Text("${((distanceKm * 2f).roundToInt() / 2f)} KM", style = MaterialTheme.typography.titleLarge, color = BellisGold)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Slider(
                            value = distanceKm,
                            onValueChange = { raw -> onUpdateDistanceKm(((raw * 2f).roundToInt() / 2f).coerceIn(0f, 10f)) },
                            valueRange = 0f..10f,
                            steps = 19,
                            colors = SliderDefaults.colors(
                                thumbColor = BellisGold,
                                activeTrackColor = BellisGold,
                                inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.testTag("beyond_distance_slider")
                        )
                    }
                }
            }

            Surface(
                onClick = onToggleBulky,
                shape = RoundedCornerShape(18.dp),
                color = if (isBulky) BellisGold.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.03f),
                border = BorderStroke(1.dp, if (isBulky) BellisGold.copy(alpha = 0.6f) else BellisGlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("bulky_luggage_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("Heavy Luggage / Extra Bulky", style = MaterialTheme.typography.titleMedium)
                            Text("Add 50 KSh for oversized items", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (isBulky) BellisGold else Color.Transparent)
                            .border(1.5.dp, if (isBulky) BellisGold else BellisGlassBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBulky) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = BellisPureBlack, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            HorizontalDivider(color = BellisGlassBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("TOTAL DELIVERY FEE", style = MaterialTheme.typography.labelMedium, color = BellisTextMuted)
                    Text("Calculated from route & priority", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("$animatedFee", style = MaterialTheme.typography.displayLarge, color = BellisGold)
                    Text("KSh", style = MaterialTheme.typography.labelLarge, color = BellisTextMuted)
                }
            }
        }
    }
}

@Composable
private fun MoveInfoAccordions() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val infoItems = listOf(
            "Delivery Areas" to "Inside Egerton: Main Gate, Wright, 420, Njokerio. Off-campus: Ahero, Njoro Town, Ngo'ndu and nearby.",
            "Delivery Hours" to "Wed afternoon / all day delivery. Mon & Tue deliveries only past 4pm.",
            "Group Orders" to "Multiple orders to the same destination are charged as one delivery trip.",
            "Prohibited Items" to "We do not deliver Weapons, Poisons, or Narcotic drugs."
        )
        infoItems.forEach { (title, body) ->
            var expanded by remember { mutableStateOf(false) }
            GlassCard(
                onClick = { expanded = !expanded },
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = BellisGold,
                            modifier = Modifier.rotate(if (expanded) 180f else 0f)
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextSecondary,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
