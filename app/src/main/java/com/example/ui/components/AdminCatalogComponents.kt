package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.MenuItemEntity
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAddHotelCard(
    onAddHotel: (String, String, String, String, String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("Egerton Gate") }
    var deliveryTime by remember { mutableStateOf("20-30 min") }
    var category by remember { mutableStateOf("Featured Spots") }
    var priceRange by remember { mutableStateOf("$") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString()
        }
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PARTNER EXPANSION", style = MaterialTheme.typography.labelMedium, color = BellisGold)
            Text("Add a new Njoro hotel", style = MaterialTheme.typography.headlineMedium)

            BellisTextField(
                label = "Hotel Name",
                value = name,
                onValueChange = { name = it },
                placeholder = "e.g. Egerton View Kitchen",
                testTag = "admin_new_hotel_name"
            )
            BellisTextField(
                label = "Campus Area / Stage",
                value = area,
                onValueChange = { area = it },
                placeholder = "e.g. Njokerio, Gate, CBD",
                testTag = "admin_new_hotel_area"
            )
            BellisTextField(
                label = "Estimated Delivery Time",
                value = deliveryTime,
                onValueChange = { deliveryTime = it },
                placeholder = "15-25 min",
                testTag = "admin_new_hotel_eta"
            )

            Text("Category", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Featured Spots", "Grill & Chips", "Traditional", "Fast Food & Snacks").forEach { cat ->
                    val selected = category == cat
                    Surface(
                        onClick = { category = cat },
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("$", "$$").forEach { tier ->
                    val selected = priceRange == tier
                    Surface(
                        onClick = { priceRange = tier },
                        shape = CircleShape,
                        color = if (selected) BellisGold else BellisGlassSurface,
                        border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (tier == "$") "Budget ($)" else "Standard ($$)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) BellisDarkText else BellisTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(14.dp),
                color = BellisCardElevated,
                border = BorderStroke(1.dp, BellisGlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = BellisGold)
                    Text(
                        text = if (photoUri != null) "Cover photo selected (tap to change)" else "Choose hotel cover photo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextSecondary
                    )
                }
            }

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAddHotel(name, category, area, deliveryTime, priceRange, photoUri)
                        name = ""
                        photoUri = null
                    }
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_add_hotel_submit")
            ) {
                Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Hotel to Directory", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun AdminHotelsModerationCard(
    hotels: List<HotelWithMenuItems>,
    selectedHotelFilter: String,
    onSelectHotelFilter: (String) -> Unit,
    onToggleHotelBan: (Long, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("HOTELS & MODERATION", style = MaterialTheme.typography.labelMedium, color = BellisGold)
            Text("Filter menus or ban/restore kitchens", style = MaterialTheme.typography.titleLarge)

            hotels.forEachIndexed { index, entry ->
                val hotel = entry.hotel
                val selected = selectedHotelFilter == hotel.name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { onSelectHotelFilter(if (selected) "" else hotel.name) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) BellisGold.copy(alpha = 0.14f) else BellisGlassSurface,
                        border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .testTag("admin_hotel_row_${hotel.id}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = hotel.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (hotel.isBanned) BellisError else BellisTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (hotel.isBanned) {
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
                                text = "${entry.items.size} items · ${hotel.area}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onToggleHotelBan(hotel.id, hotel.name, hotel.isBanned) },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (hotel.isBanned) BellisSuccess else BellisError),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_ban_hotel_${hotel.id}")
                    ) {
                        Icon(
                            imageVector = if (hotel.isBanned) Icons.Filled.CheckCircle else Icons.Filled.Block,
                            contentDescription = if (hotel.isBanned) "Unban ${hotel.name}" else "Ban ${hotel.name}",
                            tint = if (hotel.isBanned) BellisSuccess else BellisError,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hotel.isBanned) "Restore" else "Ban",
                            color = if (hotel.isBanned) BellisSuccess else BellisError,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                if (index < hotels.lastIndex) {
                    HorizontalDivider(color = BellisGlassBorder)
                }
            }
        }
    }
}

@Composable
fun AdminQuickPriceDialog(
    menuItem: MenuItemEntity,
    onDismiss: () -> Unit,
    onConfirmPrice: (Long, String, Int) -> Unit
) {
    var priceText by remember(menuItem.id) { mutableStateOf(menuItem.priceKsh.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BellisCard,
        titleContentColor = BellisTextPrimary,
        textContentColor = BellisTextSecondary,
        title = {
            Column {
                Text("MODIFY PRICE", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(menuItem.name, style = MaterialTheme.typography.headlineMedium)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${menuItem.hotelName} · Current price KES ${menuItem.priceKsh}", color = BellisTextMuted)
                BellisTextField(
                    label = "New Price (KSh)",
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    placeholder = "120",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    testTag = "admin_quick_price_input"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = priceText.toIntOrNull()
                    if (parsed != null && parsed >= 0) {
                        onConfirmPrice(menuItem.id, menuItem.name, parsed)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                modifier = Modifier.testTag("admin_quick_price_save")
            ) {
                Text("Update Price")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BellisTextSecondary)
            }
        }
    )
}
