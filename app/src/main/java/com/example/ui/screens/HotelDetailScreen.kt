package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.MenuItemEntity
import com.example.domain.CartItem
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.GlassCard
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailScreen(
    hotelWithItems: HotelWithMenuItems?,
    onBack: () -> Unit,
    onAddToCart: (CartItem) -> Unit
) {
    if (hotelWithItems == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            PageHeader(eyebrow = "Hotel menu", title = "Unavailable", onBack = onBack)
            EmptyPlaceholderState(
                title = "Hotel not found",
                subtitle = "Head back to choose another campus spot.",
                modifier = Modifier.padding(20.dp)
            )
        }
        return
    }

    val hotel = hotelWithItems.hotel
    var activeTab by remember { mutableStateOf("All items") }
    var selectedMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var quantity by remember { mutableIntStateOf(1) }

    val tabs = listOf("All items", "Mains", "Sides", "Drinks")
    val visibleItems = remember(hotelWithItems.items, activeTab) {
        if (activeTab == "All items") hotelWithItems.items
        else hotelWithItems.items.filter { it.category.equals(activeTab, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(eyebrow = "Hotel menu", title = hotel.name, onBack = onBack)
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, BellisGlassBorder, RoundedCornerShape(28.dp))
            ) {
                HotelCoverImage(
                    coverKey = hotel.coverKey,
                    customImageUri = hotel.customImageUri,
                    contentDescription = "${hotel.name} cover",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, BellisPureBlack.copy(alpha = 0.92f))))
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CAMPUS FAVORITE", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(hotel.name, style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${hotel.area} · ${hotel.deliveryTime} · ${hotel.priceRange}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextSecondary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = BellisGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = BellisPureBlack,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(hotel.rating, style = MaterialTheme.typography.labelLarge, color = BellisPureBlack)
                        }
                    }
                }
            }
        }

        // Menu Category Tabs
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
                        color = if (selected) BellisGold else Color.White.copy(alpha = 0.045f),
                        border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hotel_tab_$tab")
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) BellisPureBlack else BellisTextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Menu Items List
        item {
            if (visibleItems.isEmpty()) {
                EmptyPlaceholderState(
                    title = "No items in $activeTab",
                    subtitle = "Switch tabs to explore all meals from ${hotel.name}.",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    cornerRadius = 26.dp
                ) {
                    visibleItems.forEachIndexed { index, menuItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                                .testTag("menu_item_row_${menuItem.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = menuItem.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BellisTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = menuItem.description.ifBlank { "Freshly prepared and ready to go." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = {
                                    selectedMenuItem = menuItem
                                    quantity = 1
                                },
                                shape = CircleShape,
                                color = BellisGold,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("select_menu_item_${menuItem.id}")
                            ) {
                                Text(
                                    text = "KES ${menuItem.priceKsh}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BellisPureBlack,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                        if (index < visibleItems.lastIndex) {
                            HorizontalDivider(color = BellisGlassBorder)
                        }
                    }
                }
            }
        }
    }

    selectedMenuItem?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { selectedMenuItem = null },
            containerColor = Color(0xFF11120D),
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 30.dp)
            ) {
                Text(hotel.name.uppercase(), style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(item.name, style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.description.ifBlank { "Freshly prepared for your trip." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = BellisTextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KES ${item.priceKsh * quantity}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BellisGold
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.dp, BellisGlassBorder, CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { quantity = (quantity - 1).coerceAtLeast(1) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                                .testTag("sheet_qty_minus")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = BellisTextPrimary)
                        }
                        Text(
                            text = "$quantity",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(24.dp)
                        )
                        IconButton(
                            onClick = { quantity = (quantity + 1).coerceAtMost(20) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BellisGold)
                                .testTag("sheet_qty_plus")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = BellisPureBlack)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        onAddToCart(
                            CartItem(
                                id = "${hotel.name}-${item.name}",
                                name = item.name,
                                hotel = hotel.name,
                                priceKsh = item.priceKsh,
                                qty = quantity,
                                type = "food"
                            )
                        )
                        selectedMenuItem = null
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("add_to_cart_confirm")
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add to cart",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
