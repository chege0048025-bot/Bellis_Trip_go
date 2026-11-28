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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelWithMenuItems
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
fun FoodDirectoryScreen(
    hotels: List<HotelWithMenuItems>,
    onBack: () -> Unit,
    onSelectHotel: (Long) -> Unit,
    onOpenMarket: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortOption by remember { mutableStateOf("Popular") }
    var under20MinOnly by remember { mutableStateOf(false) }
    var under300KshOnly by remember { mutableStateOf(false) }
    var filterSheetOpen by remember { mutableStateOf(false) }

    val categories = listOf("All", "Kenyan", "Fast Food", "Breakfast", "Drinks", "Snacks")

    val filteredHotels = remember(hotels, query, selectedCategory, sortOption, under20MinOnly, under300KshOnly) {
        hotels.filter { entry ->
            val hotel = entry.hotel
            val haystack = buildString {
                append(hotel.name).append(' ')
                append(hotel.category).append(' ')
                append(hotel.area).append(' ')
                entry.items.forEach { append(it.name).append(' ') }
            }.lowercase()
            val matchesQuery = query.isBlank() || haystack.contains(query.trim().lowercase())
            val matchesCategory = when (selectedCategory) {
                "All" -> true
                "Fast Food" -> hotel.category.contains("Fast Food", ignoreCase = true) ||
                    entry.items.any { it.name.contains("burger", true) || it.name.contains("fries", true) || it.name.contains("shawarma", true) }
                "Kenyan" -> entry.items.any {
                    it.name.contains("pilau", true) || it.name.contains("chapati", true) ||
                        it.name.contains("samosa", true) || it.name.contains("choma", true)
                }
                "Breakfast" -> entry.items.any {
                    it.name.contains("breakfast", true) || it.name.contains("chai", true) || it.name.contains("mandazi", true)
                }
                "Drinks" -> entry.items.any {
                    it.category.equals("Drinks", true) || it.name.contains("juice", true) || it.name.contains("soda", true)
                }
                "Snacks" -> hotel.category.contains("Snacks", true) || entry.items.any {
                    it.category.equals("Sides", true) || it.name.contains("samosa", true) || it.name.contains("smokie", true)
                }
                else -> true
            }
            val minMinutes = hotel.deliveryTime.substringBefore("-").trim().toIntOrNull() ?: 25
            val matchesTime = !under20MinOnly || minMinutes < 20
            val matchesPrice = !under300KshOnly || entry.items.any { it.priceKsh <= 300 }
            matchesQuery && matchesCategory && matchesTime && matchesPrice
        }.let { list ->
            when (sortOption) {
                "Fastest" -> list.sortedBy { it.hotel.deliveryTime }
                "Rating" -> list.sortedByDescending { it.hotel.rating.toDoubleOrNull() ?: 0.0 }
                else -> list
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "Njoro food delivery",
                title = "Feed Me",
                onBack = onBack
            )
        }

        // Search & Filter Bar
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text("Search hotel, food, cuisine, or shop", color = BellisTextMuted)
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = BellisTextMuted)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { filterSheetOpen = true },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BellisGold)
                                .testTag("open_filters_button")
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = "Open filters", tint = BellisPureBlack)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.06f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.045f),
                        focusedBorderColor = BellisGold,
                        unfocusedBorderColor = BellisGlassBorder,
                        focusedTextColor = BellisTextPrimary,
                        unfocusedTextColor = BellisTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("food_search_input")
                )
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val active = selectedCategory == category
                    Surface(
                        onClick = { selectedCategory = category },
                        shape = CircleShape,
                        color = if (active) BellisGold else Color.White.copy(alpha = 0.045f),
                        border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("food_category_$category")
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) BellisPureBlack else BellisTextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Featured Horizontal Strip
        if (hotels.isNotEmpty() && query.isBlank() && selectedCategory == "All") {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("TRUSTED NEARBY", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                            Text("Featured hotels", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                        }
                        Text("Swipe to explore", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hotels.take(4), key = { "feat_${it.hotel.id}" }) { entry ->
                            val hotel = entry.hotel
                            Box(
                                modifier = Modifier
                                    .width(248.dp)
                                    .height(142.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(1.dp, BellisGlassBorder, RoundedCornerShape(24.dp))
                                    .testTag("featured_hotel_${hotel.id}")
                            ) {
                                Surface(
                                    onClick = { onSelectHotel(hotel.id) },
                                    color = Color.Transparent,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        HotelCoverImage(
                                            coverKey = hotel.coverKey,
                                            customImageUri = hotel.customImageUri,
                                            contentDescription = "${hotel.name} featured",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, BellisPureBlack.copy(alpha = 0.9f))))
                                        )
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(14.dp)
                                        ) {
                                            Text(
                                                text = hotel.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = BellisTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = BellisGold,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "${hotel.rating} · ${hotel.deliveryTime}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = BellisTextSecondary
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

        // Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("BROWSE ALL", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                    Text("Choose your hotel", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                }
                Text("${filteredHotels.size} found", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
            }
        }

        if (filteredHotels.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EmptyPlaceholderState(
                        icon = Icons.Filled.Restaurant,
                        title = "No matches yet",
                        subtitle = "Try another food, hotel, or ask us to scout any shop nearby."
                    )
                    Button(
                        onClick = onOpenMarket,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("empty_scout_shop_button")
                    ) {
                        Text("Scout any shop instead", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            items(filteredHotels, key = { it.hotel.id }) { entry ->
                val hotel = entry.hotel
                GlassCard(
                    onClick = { onSelectHotel(hotel.id) },
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("hotel_list_item_${hotel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HotelCoverImage(
                            coverKey = hotel.coverKey,
                            customImageUri = hotel.customImageUri,
                            contentDescription = "${hotel.name} photo",
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hotel.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${hotel.category} · ${hotel.area}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = BellisGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${hotel.rating} · ${hotel.deliveryTime} · ${entry.items.size} items",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BellisTextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BellisTextMuted
                        )
                    }
                }
            }
        }
    }

    if (filterSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { filterSheetOpen = false },
            containerColor = Color(0xFF111311),
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("REFINE DISCOVERY", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text("Find your fastest bite", style = MaterialTheme.typography.headlineMedium)

                Text("Sort by", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Popular", "Fastest", "Rating").forEach { option ->
                        val active = sortOption == option
                        Surface(
                            onClick = { sortOption = option },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) BellisGold else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) BellisPureBlack else BellisTextPrimary
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { under300KshOnly = !under300KshOnly },
                        shape = RoundedCornerShape(16.dp),
                        color = if (under300KshOnly) BellisGold else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, if (under300KshOnly) BellisGold else BellisGlassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Under KES 300",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (under300KshOnly) BellisPureBlack else BellisTextPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Surface(
                        onClick = { under20MinOnly = !under20MinOnly },
                        shape = RoundedCornerShape(16.dp),
                        color = if (under20MinOnly) BellisGold else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, if (under20MinOnly) BellisGold else BellisGlassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Under 20 min",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (under20MinOnly) BellisPureBlack else BellisTextPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Button(
                    onClick = { filterSheetOpen = false },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = "Show ${filteredHotels.size} hotels",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}
