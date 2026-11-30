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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelReviewEntity
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.MenuItemEntity
import com.example.domain.CartItem
import com.example.ui.components.ClassicMealSymbolBadge
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.HotelReviewsSection
import com.example.ui.components.LightHotelDetailSkeletonScreen
import com.example.ui.components.LightProductCard
import com.example.ui.components.MidnightPageHeader
import com.example.ui.components.foodCategoryVectorIcon
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisMidnightNavy
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailScreen(
    hotelWithItems: HotelWithMenuItems?,
    reviews: List<HotelReviewEntity>,
    isCatalogLoading: Boolean = false,
    isSignedIn: Boolean,
    userEmail: String,
    onBack: () -> Unit,
    onAddToCart: (CartItem) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onSubmitReview: (Long, String, Int, String) -> Unit,
    onOpenAuth: () -> Unit
) {
    val colors = BellisTheme.colors
    if (hotelWithItems == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas)
        ) {
            MidnightPageHeader(
                eyebrow = "Kitchen menu",
                title = if (isCatalogLoading) "Loading menu..." else "Unavailable",
                onBack = onBack
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (isCatalogLoading) {
                LightHotelDetailSkeletonScreen()
            } else {
                EmptyPlaceholderState(
                    title = "Kitchen not found",
                    subtitle = "Head back to choose another campus spot.",
                    lightSurface = !colors.isDark,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        return
    }

    val hotel = hotelWithItems.hotel
    var activeTab by remember(hotel.id) { mutableStateOf("All items") }
    var searchQuery by remember(hotel.id) { mutableStateOf("") }
    var selectedMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var quantity by remember { mutableIntStateOf(1) }

    val tabs = remember(hotelWithItems.items) {
        val preferredOrder = listOf("Rice", "Ugali", "Chapati", "Chips & Fast Food", "Breakfast", "Drinks", "Sides & Extras")
        val present = hotelWithItems.items.map { it.category }.distinct()
        val ordered = preferredOrder.filter { it in present } + present.filterNot { it in preferredOrder }
        listOf("All items") + ordered
    }
    val minPrice = remember(hotelWithItems.items) { hotelWithItems.items.minOfOrNull { it.priceKsh } ?: 20 }

    val visibleItems = remember(hotelWithItems.items, activeTab, searchQuery) {
        val q = searchQuery.trim().lowercase()
        hotelWithItems.items.filter { item ->
            val tabMatch = activeTab == "All items" || item.category.equals(activeTab, ignoreCase = true)
            val searchMatch = q.isBlank() || item.name.lowercase().contains(q) || item.description.lowercase().contains(q)
            tabMatch && searchMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        MidnightPageHeader(
            eyebrow = "Kitchen menu · ${hotelWithItems.items.size} items",
            title = hotel.name,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(200.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, colors.border, RoundedCornerShape(22.dp))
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
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BellisMidnightNavy.copy(alpha = 0.94f))))
                    )
                    IconButton(
                        onClick = { onToggleFavorite(hotel.id, hotel.isFavorite) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(BellisMidnightNavy.copy(alpha = 0.78f))
                            .testTag("hotel_favorite_button_${hotel.id}")
                    ) {
                        Icon(
                            imageVector = if (hotel.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (hotel.isFavorite) "Remove from favorites" else "Save to favorites",
                            tint = if (hotel.isFavorite) Color(0xFFFF5E7E) else BellisTextPrimary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(hotel.category.uppercase(), style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(hotel.name, style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${hotel.area} · ${hotel.deliveryTime} · From KES $minPrice",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(shape = CircleShape, color = BellisGold) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = BellisDarkText, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (hotel.reviewCount > 0) "${hotel.rating} (${hotel.reviewCount})" else hotel.rating,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BellisDarkText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // In-hotel Menu Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search ${hotel.name} menu...", color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.goldInk) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear menu search", tint = colors.textMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        focusedBorderColor = colors.goldInk,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.goldInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("hotel_menu_search_input")
                )
            }

            // Dynamic Menu Category Tabs with Classic Gold Vector Symbols
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tabs) { tab ->
                        val selected = activeTab == tab
                        val tabIcon = remember(tab) { foodCategoryVectorIcon(tab) }
                        Surface(
                            onClick = { activeTab = tab },
                            shape = CircleShape,
                            color = if (selected) BellisGold else colors.surface,
                            border = BorderStroke(1.dp, if (selected) BellisGold else colors.border),
                            shadowElevation = if (selected) 2.dp else 0.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hotel_tab_$tab")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = tabIcon,
                                    contentDescription = null,
                                    tint = if (selected) BellisDarkText else colors.goldInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tab,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) BellisDarkText else colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            if (visibleItems.isEmpty()) {
                item {
                    EmptyPlaceholderState(
                        title = "No matching dishes",
                        subtitle = "Try clearing the filter or search to see all meals from ${hotel.name}.",
                        lightSurface = !colors.isDark,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(visibleItems, key = { it.id }) { menuItem ->
                    LightProductCard(
                        onClick = {
                            selectedMenuItem = menuItem
                            quantity = 1
                        },
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("menu_item_row_${menuItem.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClassicMealSymbolBadge(
                                mealName = menuItem.name,
                                category = menuItem.category,
                                featured = menuItem.featured,
                                modifier = Modifier.size(54.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = menuItem.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (menuItem.featured) {
                                        Surface(shape = CircleShape, color = colors.goldSoft) {
                                            Text(
                                                text = "POPULAR",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.goldInk,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = menuItem.description.ifBlank { "${menuItem.category} · Freshly prepared." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "KES ${menuItem.priceKsh}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Surface(
                                onClick = {
                                    onAddToCart(
                                        CartItem(
                                            id = "${hotel.name}-${menuItem.name}",
                                            name = menuItem.name,
                                            hotel = hotel.name,
                                            priceKsh = menuItem.priceKsh,
                                            qty = 1,
                                            type = "food"
                                        )
                                    )
                                },
                                shape = CircleShape,
                                color = BellisGold,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("select_menu_item_${menuItem.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add ${menuItem.name}", tint = BellisDarkText, modifier = Modifier.size(16.dp))
                                    Text("Add", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BellisDarkText, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                HotelReviewsSection(
                    hotel = hotel,
                    reviews = reviews,
                    isSignedIn = isSignedIn,
                    userEmail = userEmail,
                    onSubmitReview = onSubmitReview,
                    onOpenAuth = onOpenAuth,
                    lightSurface = !colors.isDark
                )
            }
        }
    }

    selectedMenuItem?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { selectedMenuItem = null },
            containerColor = colors.surface,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 30.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ClassicMealSymbolBadge(
                        mealName = item.name,
                        category = item.category,
                        featured = item.featured,
                        modifier = Modifier.size(62.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(hotel.name.uppercase(), style = MaterialTheme.typography.labelMedium, color = colors.goldInk, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.name, style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.description.ifBlank { "Freshly prepared for your trip." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KES ${item.priceKsh * quantity}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.dp, colors.border, CircleShape)
                            .background(colors.surfaceElevated)
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { quantity = (quantity - 1).coerceAtLeast(1) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sheet_qty_minus")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = colors.textPrimary)
                            }
                        }
                        Text(
                            text = "$quantity",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.width(24.dp)
                        )
                        IconButton(
                            onClick = { quantity = (quantity + 1).coerceAtMost(20) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sheet_qty_plus")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(BellisGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = BellisDarkText)
                            }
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
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("add_to_cart_confirm")
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add $quantity to trip bag · KES ${item.priceKsh * quantity}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
