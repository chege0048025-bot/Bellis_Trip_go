package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.OrderEntity
import com.example.ui.components.BellisTextField
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.GlassCard
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisLime
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

private val orderStatuses = listOf("todo", "accepted", "preparing", "picked_up", "delivered", "cancelled")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    hotels: List<HotelWithMenuItems>,
    orders: List<OrderEntity>,
    onExit: () -> Unit,
    onSaveMenuItem: (Long?, String, String, String, Int, String, String?) -> Unit,
    onDeleteMenuItem: (Long) -> Unit,
    onUpdateOrderStatus: (Long, String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Overview") }
    val tabs = listOf("Overview", "Manage Hotels", "Active Orders")

    var editingItemId by remember { mutableStateOf<Long?>(null) }
    var hotelName by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("") }
    var itemDesc by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("Mains") }
    var hotelPhotoUri by remember { mutableStateOf<String?>(null) }
    var selectedHotelFilter by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            hotelPhotoUri = uri.toString()
        }
    }

    val totalRevenue = orders.sumOf { it.totalKsh }
    val activeOrdersCount = orders.count { it.status !in listOf("delivered", "cancelled") }
    val deliveredCount = orders.count { it.status == "delivered" }
    val allMenuItems = remember(hotels) { hotels.flatMap { it.items } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "Bellis Trips Admin · Operations",
                title = activeTab,
                onBack = onExit
            )
        }

        // Admin Tab Switcher
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = CircleShape,
                        color = if (selected) BellisLime else Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, if (selected) BellisLime else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_tab_$tab")
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) BellisPureBlack else BellisTextSecondary,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        when (activeTab) {
            "Overview" -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AdminStatCard(
                                label = "TOTAL EARNINGS",
                                value = "KES $totalRevenue",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                label = "ACTIVE DELIVERIES",
                                value = "$activeOrdersCount",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AdminStatCard(
                                label = "TOTAL ORDERS",
                                value = "${orders.size}",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                label = "DELIVERED",
                                value = "$deliveredCount",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("QUICK ACTIONS", style = MaterialTheme.typography.labelMedium, color = BellisLime)
                                Button(
                                    onClick = { activeTab = "Manage Hotels" },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisLime, contentColor = BellisPureBlack),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Store, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Manage hotel menus (${allMenuItems.size} items)", style = MaterialTheme.typography.labelLarge)
                                }
                                Button(
                                    onClick = { activeTab = "Active Orders" },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open runner queue ($activeOrdersCount active)", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            "Manage Hotels" -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("HOTELS", style = MaterialTheme.typography.labelMedium, color = BellisLime)
                                Text("Choose a hotel to edit", style = MaterialTheme.typography.titleLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    hotels.forEach { entry ->
                                        val selected = selectedHotelFilter == entry.hotel.name
                                        Surface(
                                            onClick = {
                                                selectedHotelFilter = if (selected) "" else entry.hotel.name
                                                hotelName = entry.hotel.name
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (selected) BellisLime.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(1.dp, if (selected) BellisLime else BellisGlassBorder)
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                                Text(entry.hotel.name, style = MaterialTheme.typography.labelLarge)
                                                Text("${entry.items.size} items", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("HOTEL MENU STUDIO", style = MaterialTheme.typography.labelMedium, color = BellisLime)
                                Text(
                                    text = if (editingItemId != null) "Edit food item" else "Add food to a hotel",
                                    style = MaterialTheme.typography.headlineMedium
                                )

                                BellisTextField(
                                    label = "Hotel Name",
                                    value = hotelName,
                                    onValueChange = { hotelName = it },
                                    placeholder = "e.g. Njoro Fresh Bites",
                                    testTag = "admin_hotel_name_input"
                                )
                                BellisTextField(
                                    label = "Menu Item Name",
                                    value = itemName,
                                    onValueChange = { itemName = it },
                                    placeholder = "e.g. Chicken Pilau",
                                    testTag = "admin_item_name_input"
                                )
                                BellisTextField(
                                    label = "Description (optional)",
                                    value = itemDesc,
                                    onValueChange = { itemDesc = it },
                                    placeholder = "e.g. Fragrant rice with tender chicken",
                                    testTag = "admin_item_desc_input"
                                )
                                BellisTextField(
                                    label = "Price (KSh)",
                                    value = itemPrice,
                                    onValueChange = { itemPrice = it.filter(Char::isDigit) },
                                    placeholder = "280",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    testTag = "admin_item_price_input"
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Mains", "Sides", "Drinks").forEach { cat ->
                                        val selected = itemCategory == cat
                                        Surface(
                                            onClick = { itemCategory = cat },
                                            shape = CircleShape,
                                            color = if (selected) BellisGold else Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                                Text(
                                                    text = cat,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) BellisPureBlack else BellisTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.04f),
                                    border = BorderStroke(1.dp, BellisGlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_pick_photo_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = BellisGold)
                                        Text(
                                            text = if (hotelPhotoUri != null) "Hotel photo selected (tap to change)" else "Choose hotel photo from Gallery",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BellisTextSecondary
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        val parsedPrice = itemPrice.toIntOrNull()
                                        if (hotelName.isNotBlank() && itemName.isNotBlank() && parsedPrice != null && parsedPrice >= 0) {
                                            onSaveMenuItem(
                                                editingItemId,
                                                hotelName,
                                                itemName,
                                                itemDesc,
                                                parsedPrice,
                                                itemCategory,
                                                hotelPhotoUri
                                            )
                                            editingItemId = null
                                            itemName = ""
                                            itemDesc = ""
                                            itemPrice = ""
                                            hotelPhotoUri = null
                                        }
                                    },
                                    enabled = hotelName.isNotBlank() && itemName.isNotBlank() && (itemPrice.toIntOrNull() ?: -1) >= 0,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisLime, contentColor = BellisPureBlack),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_save_item_button")
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (editingItemId != null) "Update Item" else "Save Item", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }

                        // Existing Catalog Items
                        val visibleItems = if (selectedHotelFilter.isBlank()) allMenuItems
                        else allMenuItems.filter { it.hotelName == selectedHotelFilter }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("CATALOG (${visibleItems.size} ITEMS)", style = MaterialTheme.typography.labelMedium, color = BellisLime)
                                visibleItems.forEachIndexed { idx, row ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HotelCoverImage(
                                            coverKey = "food_hero",
                                            customImageUri = hotels.firstOrNull { it.hotel.id == row.hotelId }?.hotel?.customImageUri,
                                            contentDescription = row.name,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(row.name, style = MaterialTheme.typography.titleMedium)
                                            Text("${row.hotelName} · KES ${row.priceKsh}", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                                        }
                                        IconButton(
                                            onClick = {
                                                editingItemId = row.id
                                                hotelName = row.hotelName
                                                itemName = row.name
                                                itemDesc = row.description
                                                itemPrice = row.priceKsh.toString()
                                                itemCategory = row.category
                                            },
                                            modifier = Modifier.testTag("admin_edit_item_${row.id}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit ${row.name}", tint = BellisGold)
                                        }
                                        IconButton(
                                            onClick = { onDeleteMenuItem(row.id) },
                                            modifier = Modifier.testTag("admin_delete_item_${row.id}")
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete ${row.name}", tint = BellisError)
                                        }
                                    }
                                    if (idx < visibleItems.lastIndex) {
                                        HorizontalDivider(color = BellisGlassBorder)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Active Orders" -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (orders.isEmpty()) {
                            EmptyPlaceholderState(
                                icon = Icons.Filled.LocalShipping,
                                title = "No orders yet",
                                subtitle = "New WhatsApp orders placed in Checkout will appear here."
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
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Order BT-${order.id.toString().padStart(4, '0')}",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = "${order.customerName} · ${order.deliveryLocation} · KES ${order.totalKsh}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = BellisTextMuted
                                                )
                                            }
                                            Surface(shape = CircleShape, color = BellisGold.copy(alpha = 0.16f)) {
                                                Text(
                                                    text = order.status.replace('_', ' ').uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BellisGold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, color = BellisTextSecondary)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            orderStatuses.forEach { status ->
                                                val active = order.status == status
                                                Surface(
                                                    onClick = { onUpdateOrderStatus(order.id, status) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (active) BellisGold else Color.Transparent,
                                                    border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                                                    modifier = Modifier.testTag("order_${order.id}_status_$status")
                                                ) {
                                                    Text(
                                                        text = status.replace('_', ' '),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (active) BellisPureBlack else BellisTextMuted,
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
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = BellisTextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = BellisLime)
        }
    }
}
