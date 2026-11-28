package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.dp
import com.example.domain.CartItem
import com.example.domain.PricingEngine
import com.example.domain.PricingMode
import com.example.ui.components.BellisTextField
import com.example.ui.components.GlassCard
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoveScreen(
    onBack: () -> Unit,
    onAddToCart: (CartItem) -> Unit
) {
    var pricingMode by remember { mutableStateOf(PricingMode.CAMPUS_HOTSPOTS) }
    var selectedZoneIndex by remember { mutableIntStateOf(0) }
    var additionalKm by remember { mutableFloatStateOf(0f) }
    var isBulky by remember { mutableStateOf(false) }

    var pickup by remember { mutableStateOf("") }
    var dropoff by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Parcels") }

    val calculatedFee = PricingEngine.calculateSmartFee(
        mode = pricingMode,
        zoneIndex = selectedZoneIndex,
        additionalKm = additionalKm,
        isBulky = isBulky
    )
    val animatedFee by animateIntAsState(targetValue = calculatedFee, label = "animatedFee")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "Campus errands",
                title = "Move Something",
                onBack = onBack
            )
        }

        // Smart Pricing Engine Card
        item {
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = BellisGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "SMART PRICING ENGINE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BellisGold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Know your fee before you move.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = BellisTextPrimary
                            )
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

                    // Mode Toggle Pill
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
                                onClick = { pricingMode = mode },
                                shape = CircleShape,
                                color = if (active) BellisGold else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("pricing_mode_${mode.name}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) BellisPureBlack else BellisTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (pricingMode == PricingMode.CAMPUS_HOTSPOTS) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PricingEngine.campusZones.forEachIndexed { index, zone ->
                                val selected = selectedZoneIndex == index
                                Surface(
                                    onClick = { selectedZoneIndex = index },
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
                                        Text(
                                            text = "${zone.priceKsh}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = BellisGold
                                        )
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
                                    Text(
                                        text = "${((additionalKm * 2f).roundToInt() / 2f)} KM",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = BellisGold
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Slider(
                                    value = additionalKm,
                                    onValueChange = { raw ->
                                        additionalKm = ((raw * 2f).roundToInt() / 2f).coerceIn(0f, 10f)
                                    },
                                    valueRange = 0f..10f,
                                    steps = 19,
                                    colors = SliderDefaults.colors(
                                        thumbColor = BellisGold,
                                        activeTrackColor = BellisGold,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier.testTag("beyond_distance_slider")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("0 KM", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted)
                                    Text("ADDITIONAL DISTANCE", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted)
                                    Text("10+ KM", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted)
                                }
                            }
                        }
                    }

                    // Extra Bulky Toggle
                    Surface(
                        onClick = { isBulky = !isBulky },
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
                            Text("Calculated from your route", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                        }
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "$animatedFee",
                                style = MaterialTheme.typography.displayLarge,
                                color = BellisGold
                            )
                            Text("KSh", style = MaterialTheme.typography.labelLarge, color = BellisTextMuted)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = BellisTextMuted, modifier = Modifier.size(14.dp))
                        Text(
                            text = "TRANSPARENT ROUTE PRICING · NO SURPRISES",
                            style = MaterialTheme.typography.labelSmall,
                            color = BellisTextMuted
                        )
                    }
                }
            }
        }

        // Errand Details Form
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
                    Text(
                        text = "Tell us where to go. We'll handle the rest.",
                        style = MaterialTheme.typography.titleMedium,
                        color = BellisTextSecondary
                    )

                    BellisTextField(
                        label = "Pickup Location",
                        value = pickup,
                        onValueChange = { pickup = it },
                        placeholder = "e.g. Hostel J",
                        leadingIcon = Icons.Filled.LocationOn,
                        testTag = "errand_pickup_input"
                    )

                    BellisTextField(
                        label = "Drop-off Location",
                        value = dropoff,
                        onValueChange = { dropoff = it },
                        placeholder = "e.g. Main Gate",
                        leadingIcon = Icons.Filled.LocationOn,
                        testTag = "errand_dropoff_input"
                    )

                    Text("Category", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PricingEngine.errandCategories.forEach { cat ->
                            val selected = category == cat
                            Surface(
                                onClick = { category = cat },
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

                    Button(
                        onClick = {
                            onAddToCart(
                                CartItem(
                                    id = "errand-${System.currentTimeMillis()}",
                                    name = "$category errand",
                                    priceKsh = calculatedFee,
                                    qty = 1,
                                    type = "errand",
                                    details = "${pickup.trim()} → ${dropoff.trim()}"
                                )
                            )
                            pickup = ""
                            dropoff = ""
                        },
                        enabled = pickup.isNotBlank() && dropoff.isNotBlank(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("add_errand_to_cart_button")
                    ) {
                        Text(
                            text = "Add Errand to Cart · KES $calculatedFee",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Info Accordions
        item {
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
    }
}
