package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminAuthOutcome
import com.example.data.local.AdminSecurityEntity
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PasswordResetRequestEntity
import com.example.data.local.StudentAccountEntity
import com.example.data.local.TripRequestEntity
import com.example.security.AdminSecurityHelper
import com.example.ui.components.AdminAddHotelCard
import com.example.ui.components.AdminHotelsModerationCard
import com.example.ui.components.AdminOrdersAndTripsColumn
import com.example.ui.components.AdminPasswordResetCenter
import com.example.ui.components.AdminQuickPriceDialog
import com.example.ui.components.AdminSecurityDashboardCard
import com.example.ui.components.BellisTextField
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.GlassCard
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.PageHeader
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    isAdminEmailAuthorized: Boolean,
    isAdminUnlocked: Boolean,
    adminSecurity: AdminSecurityEntity,
    hotels: List<HotelWithMenuItems>,
    orders: List<OrderEntity>,
    tripRequests: List<TripRequestEntity>,
    studentAccounts: List<StudentAccountEntity>,
    passwordResetRequests: List<PasswordResetRequestEntity>,
    onExit: () -> Unit,
    onLockAdmin: () -> Unit,
    onUpdatePasswordInDashboard: suspend (String, String) -> AdminAuthOutcome,
    onAddHotel: (String, String, String, String, String, String?) -> Unit,
    onToggleHotelBan: (Long, String, Boolean) -> Unit,
    onSaveMenuItem: (Long?, String, String, String, Int, String, String?) -> Unit,
    onToggleMealAvailability: (Long, String, Boolean) -> Unit,
    onModifyMealPrice: (Long, String, Int) -> Unit,
    onToggleMealFeatured: (Long, String, Boolean) -> Unit,
    onDeleteMenuItem: (Long) -> Unit,
    onUpdateOrderStatus: (Long, String) -> Unit,
    onUpdateTripStatus: (Long, String) -> Unit,
    onDeleteTripRequest: (Long) -> Unit,
    onBroadcastDeal: (String, String, Int) -> Unit,
    onResetStudentPassword: suspend (Long?, String, String, Boolean) -> Result<String>,
    onDismissResetRequest: (PasswordResetRequestEntity) -> Unit
) {
    if (!isAdminEmailAuthorized || !isAdminUnlocked) {
        Column(modifier = Modifier.fillMaxSize()) {
            PageHeader(eyebrow = "Restricted", title = "Access Denied", onBack = onExit)
            EmptyPlaceholderState(
                icon = Icons.Filled.Lock,
                title = "Admin access restricted",
                subtitle = "Sign in as ${AdminSecurityHelper.ADMIN_EMAIL} and enter your valid admin password.",
                modifier = Modifier.padding(20.dp)
            )
        }
        return
    }

    BackHandler {
        onLockAdmin()
        onExit()
    }

    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Overview") }
    val pendingResetsCount = remember(passwordResetRequests) {
        passwordResetRequests.count { it.status == "pending" }
    }
    val tabs = listOf("Overview", "Manage Hotels", "Active Orders", "Password Resets")

    var editingItemId by remember { mutableStateOf<Long?>(null) }
    var hotelName by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("") }
    var itemDesc by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("Mains") }
    var hotelPhotoUri by remember { mutableStateOf<String?>(null) }
    var selectedHotelFilter by remember { mutableStateOf("") }
    var catalogQuery by remember { mutableStateOf("") }
    var priceEditingItem by remember { mutableStateOf<MenuItemEntity?>(null) }

    var dealHotel by remember { mutableStateOf("Amana Hotdishes") }
    var dealItem by remember { mutableStateOf("Beef Pilau") }
    var dealPrice by remember { mutableStateOf("100") }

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
    val bannedHotelsCount = hotels.count { it.hotel.isBanned }
    val bannedMealsCount = hotels.sumOf { entry -> entry.items.count { !it.available } }
    val allMenuItems = remember(hotels) { hotels.flatMap { it.items } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen"),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "Admin · ${AdminSecurityHelper.ADMIN_EMAIL}",
                title = activeTab,
                onBack = {
                    onLockAdmin()
                    onExit()
                }
            )
        }

        // Tab Switcher
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { tab ->
                    val selected = activeTab == tab
                    val tabLabel = if (tab == "Password Resets" && pendingResetsCount > 0) {
                        "Password Resets ($pendingResetsCount)"
                    } else {
                        tab
                    }
                    Surface(
                        onClick = { activeTab = tab },
                        shape = CircleShape,
                        color = if (selected) BellisGold else BellisGlassSurface,
                        border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_tab_$tab")
                    ) {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) BellisDarkText else BellisTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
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
                        AdminSecurityDashboardCard(
                            adminSecurity = adminSecurity,
                            onUpdatePasswordInDashboard = onUpdatePasswordInDashboard,
                            onLockAdmin = onLockAdmin,
                            onExit = onExit
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AdminStatCard("TOTAL EARNINGS", "KES $totalRevenue", Modifier.weight(1f))
                            AdminStatCard("ACTIVE ORDERS", "$activeOrdersCount", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AdminStatCard("HOTELS / BANNED", "${hotels.size} / $bannedHotelsCount", Modifier.weight(1f))
                            AdminStatCard("MEALS / BANNED", "${allMenuItems.size} / $bannedMealsCount", Modifier.weight(1f))
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("QUICK ACTIONS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                Button(
                                    onClick = { activeTab = "Manage Hotels" },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Store, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Hotels, Bans, Prices & Meals (${allMenuItems.size})", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = { activeTab = "Active Orders" },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open runner queue ($activeOrdersCount active)", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { activeTab = "Password Resets" },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, if (pendingResetsCount > 0) BellisGold else BellisGlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_quick_password_resets_button")
                                ) {
                                    Icon(Icons.Filled.Key, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (pendingResetsCount > 0) {
                                            "Student Password Resets ($pendingResetsCount pending!)"
                                        } else {
                                            "Student Password Reset Center (${studentAccounts.size} users)"
                                        },
                                        color = BellisGold,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("CAMPUS DEAL ALERTS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                Text("Push a student deal notification", style = MaterialTheme.typography.titleLarge)
                                BellisTextField(
                                    label = "Hotel Name",
                                    value = dealHotel,
                                    onValueChange = { dealHotel = it },
                                    placeholder = "Amana Hotdishes",
                                    testTag = "admin_deal_hotel_input"
                                )
                                BellisTextField(
                                    label = "Deal Meal",
                                    value = dealItem,
                                    onValueChange = { dealItem = it },
                                    placeholder = "Beef Pilau",
                                    testTag = "admin_deal_item_input"
                                )
                                BellisTextField(
                                    label = "Promo Price (KSh)",
                                    value = dealPrice,
                                    onValueChange = { dealPrice = it.filter(Char::isDigit) },
                                    placeholder = "100",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    testTag = "admin_deal_price_input"
                                )
                                Button(
                                    onClick = {
                                        val p = dealPrice.toIntOrNull() ?: 100
                                        if (dealHotel.isNotBlank() && dealItem.isNotBlank()) {
                                            onBroadcastDeal(dealHotel.trim(), dealItem.trim(), p)
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_broadcast_deal_button")
                                ) {
                                    Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send Deal Notification", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        AdminAddHotelCard(onAddHotel = onAddHotel)

                        AdminHotelsModerationCard(
                            hotels = hotels,
                            selectedHotelFilter = selectedHotelFilter,
                            onSelectHotelFilter = { next ->
                                selectedHotelFilter = next
                                if (next.isNotBlank()) hotelName = next
                            },
                            onToggleHotelBan = onToggleHotelBan
                        )

                        // Add / Edit Menu Item Studio
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("HOTEL MENU STUDIO", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                Text(
                                    text = if (editingItemId != null) "Edit meal & price" else "Add meal to a hotel",
                                    style = MaterialTheme.typography.headlineMedium
                                )

                                BellisTextField(
                                    label = "Hotel Name",
                                    value = hotelName,
                                    onValueChange = { hotelName = it },
                                    placeholder = "e.g. Amana Hotdishes",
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

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Rice", "Ugali", "Chapati", "Chips & Fast Food", "Breakfast", "Drinks", "Sides & Extras").forEach { cat ->
                                        val selected = itemCategory == cat
                                        Surface(
                                            onClick = { itemCategory = cat },
                                            shape = CircleShape,
                                            color = if (selected) BellisGold else BellisGlassSurface,
                                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) BellisDarkText else BellisTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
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
                                    color = BellisCardElevated,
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
                                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_save_item_button")
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (editingItemId != null) "Update Meal" else "Save Meal", style = MaterialTheme.typography.titleMedium, maxLines = 1, softWrap = false)
                                }
                            }
                        }

                        // Existing Catalog Items with Search, Quick Price, Ban/Restore Meal, Featured, Edit, Delete
                        val visibleItems = remember(allMenuItems, selectedHotelFilter, catalogQuery) {
                            val q = catalogQuery.trim().lowercase()
                            allMenuItems.filter { row ->
                                val hotelMatch = selectedHotelFilter.isBlank() || row.hotelName == selectedHotelFilter
                                val queryMatch = q.isBlank() || row.name.lowercase().contains(q) || row.hotelName.lowercase().contains(q)
                                hotelMatch && queryMatch
                            }
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("MEALS CATALOG (${visibleItems.size} ITEMS)", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                                BellisTextField(
                                    label = "Search meals or hotel",
                                    value = catalogQuery,
                                    onValueChange = { catalogQuery = it },
                                    placeholder = "Search pilau, smocha, price...",
                                    leadingIcon = Icons.Filled.Search,
                                    testTag = "admin_catalog_search_input"
                                )

                                visibleItems.forEachIndexed { idx, row ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = row.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = if (row.available) BellisTextPrimary else BellisError,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (!row.available) {
                                                        Surface(shape = CircleShape, color = BellisError.copy(alpha = 0.18f)) {
                                                            Text(
                                                                text = "BANNED",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = BellisError,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "${row.hotelName} · KES ${row.priceKsh}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = BellisTextMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { priceEditingItem = row },
                                                modifier = Modifier.testTag("admin_price_item_${row.id}")
                                            ) {
                                                Icon(Icons.Filled.AttachMoney, contentDescription = "Modify price for ${row.name}", tint = BellisGold)
                                            }
                                            IconButton(
                                                onClick = { onToggleMealFeatured(row.id, row.name, row.featured) },
                                                modifier = Modifier.testTag("admin_feature_item_${row.id}")
                                            ) {
                                                Icon(
                                                    imageVector = if (row.featured) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = "Toggle featured for ${row.name}",
                                                    tint = if (row.featured) BellisGold else BellisTextMuted
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleMealAvailability(row.id, row.name, row.available) },
                                                modifier = Modifier.testTag("admin_ban_item_${row.id}")
                                            ) {
                                                Icon(
                                                    imageVector = if (row.available) Icons.Filled.Block else Icons.Filled.CheckCircle,
                                                    contentDescription = if (row.available) "Ban ${row.name}" else "Restore ${row.name}",
                                                    tint = if (row.available) BellisError else BellisSuccess
                                                )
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
                    AdminOrdersAndTripsColumn(
                        orders = orders,
                        tripRequests = tripRequests,
                        onUpdateOrderStatus = onUpdateOrderStatus,
                        onUpdateTripStatus = onUpdateTripStatus,
                        onDeleteTripRequest = onDeleteTripRequest
                    )
                }
            }

            "Password Resets" -> {
                item {
                    AdminPasswordResetCenter(
                        requests = passwordResetRequests,
                        studentAccounts = studentAccounts,
                        onResetStudentPassword = onResetStudentPassword,
                        onDismissRequest = onDismissResetRequest
                    )
                }
            }
        }
    }

    priceEditingItem?.let { target ->
        AdminQuickPriceDialog(
            menuItem = target,
            onDismiss = { priceEditingItem = null },
            onConfirmPrice = onModifyMealPrice
        )
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = BellisTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = BellisGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
