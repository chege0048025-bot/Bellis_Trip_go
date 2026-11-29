package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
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
import com.example.data.local.OfflineCacheMetadataEntity
import com.example.domain.CartItem
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.FoodDirectorySkeletonList
import com.example.ui.components.GlassCard
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.OfflineCacheStatusBanner
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGlassSurface
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDirectoryScreen(
    hotels: List<HotelWithMenuItems>,
    isCatalogLoading: Boolean = false,
    isOnline: Boolean = true,
    cacheMetadata: OfflineCacheMetadataEntity = OfflineCacheMetadataEntity(),
    onRefreshCache: () -> Unit = {},
    onBack: () -> Unit,
    onSelectHotel: (Long) -> Unit,
    onAddToCart: (CartItem) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onOpenMarket: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortOption by remember { mutableStateOf("Popular") }
    var under20MinOnly by remember { mutableStateOf(false) }
    var under100KshOnly by remember { mutableStateOf(false) }
    var filterSheetOpen by remember { mutableStateOf(false) }

    val categories = listOf(
        "All", "Favorites", "Ugali", "Rice", "Chapati", "Chips & Fast Food", "Breakfast", "Drinks", "Sides & Extras"
    )

    val filteredHotels = remember(hotels, query, selectedCategory, sortOption, under20MinOnly, under100KshOnly) {
        val trimmedQuery = query.trim().lowercase()
        hotels.filter { entry ->
            val hotel = entry.hotel
            val haystack = buildString {
                append(hotel.name).append(' ')
                append(hotel.category).append(' ')
                append(hotel.area).append(' ')
                entry.items.forEach {
                    append(it.name).append(' ').append(it.description).append(' ').append(it.category).append(' ')
                }
            }.lowercase()
            val matchesQuery = trimmedQuery.isBlank() || haystack.contains(trimmedQuery)
            val matchesCategory = when (selectedCategory) {
                "All" -> true
                "Favorites" -> hotel.isFavorite
                else -> entry.items.any { it.category.equals(selectedCategory, ignoreCase = true) }
            }
            val minMinutes = hotel.deliveryTime.substringBefore("-").trim().toIntOrNull() ?: 25
            val matchesTime = !under20MinOnly || minMinutes <= 20
            val matchesPrice = !under100KshOnly || entry.items.any { it.priceKsh <= 100 }
            matchesQuery && matchesCategory && matchesTime && matchesPrice
        }.let { list ->
            when (sortOption) {
                "Fastest" -> list.sortedBy { it.hotel.deliveryTime.substringBefore("-").trim().toIntOrNull() ?: 25 }
                "Rating" -> list.sortedByDescending { (it.hotel.rating.toDoubleOrNull() ?: 0.0) * 100 + it.hotel.reviewCount }
                "Budget" -> list.sortedBy { entry -> entry.items.minOfOrNull { it.priceKsh } ?: Int.MAX_VALUE }
                else -> list
            }
        }
    }

    // Cross-hotel meal matches when searching (>= 1 char) or picking a specific category/budget filter
    val matchingMeals: List<Pair<HotelWithMenuItems, MenuItemEntity>> = remember(
        hotels, query, selectedCategory, under100KshOnly
    ) {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty() && (selectedCategory == "All" || selectedCategory == "Favorites") && !under100KshOnly) {
            emptyList()
        } else {
            hotels.flatMap { entry ->
                entry.items.filter { item ->
                    val qOk = trimmed.isBlank() ||
                        item.name.lowercase().contains(trimmed) ||
                        item.description.lowercase().contains(trimmed) ||
                        item.hotelName.lowercase().contains(trimmed)
                    val cOk = selectedCategory == "All" ||
                        (selectedCategory == "Favorites" && entry.hotel.isFavorite) ||
                        item.category.equals(selectedCategory, ignoreCase = true)
                    val pOk = !under100KshOnly || item.priceKsh <= 100
                    qOk && cOk && pOk
                }.map { entry to it }
            }.sortedBy { it.second.priceKsh }.take(24)
        }
    }

    val hasActiveFilters = query.isNotBlank() || selectedCategory != "All" || under20MinOnly || under100KshOnly

    Column(modifier = Modifier.fillMaxSize()) {
        PageHeader(
            eyebrow = "${hotels.size} verified Njoro kitchens",
            title = "Feed Me",
            onBack = onBack
        )

        // Pinned Search & Filter Bar at the top of the restaurant/meals screen
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = "Search hotels or meals (pilau, smocha, ugali...)",
                        color = BellisTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = "Search", tint = BellisGold)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.testTag("clear_food_search_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = BellisTextMuted)
                            }
                        }
                        IconButton(
                            onClick = { filterSheetOpen = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_filters_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BellisGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = "Open filters", tint = BellisDarkText)
                            }
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BellisCardElevated,
                    unfocusedContainerColor = BellisCard,
                    focusedBorderColor = BellisGold,
                    unfocusedBorderColor = BellisGlassBorder,
                    focusedTextColor = BellisTextPrimary,
                    unfocusedTextColor = BellisTextPrimary,
                    cursorColor = BellisGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_search_input")
            )

            if (hasActiveFilters) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredHotels.size} hotel${if (filteredHotels.size == 1) "" else "s"} · ${matchingMeals.size} meal${if (matchingMeals.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BellisGold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("food_search_summary")
                    )
                    Surface(
                        onClick = {
                            query = ""
                            selectedCategory = "All"
                            under20MinOnly = false
                            under100KshOnly = false
                        },
                        shape = CircleShape,
                        color = BellisCard,
                        border = BorderStroke(1.dp, BellisGlassBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelSmall,
                            color = BellisTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val useTwoColumns = maxWidth >= 600.dp
            val hotelRows = remember(filteredHotels, useTwoColumns) {
                if (useTwoColumns) filteredHotels.chunked(2) else filteredHotels.map { listOf(it) }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
        item {
            OfflineCacheStatusBanner(
                isOnline = isOnline,
                cacheMetadata = cacheMetadata,
                mode = "menu",
                onRefreshCache = onRefreshCache,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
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
                        color = if (active) BellisGold else BellisCard,
                        border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("food_category_$category")
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) BellisDarkText else BellisTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Live Cross-Hotel Meal Price Comparison Strip
        if (matchingMeals.isNotEmpty()) {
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
                            Text("COMPARE EXACT PRICES", style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                            Text("Best meal matches", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                        }
                        Text("${matchingMeals.size} sorted by price", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(matchingMeals, key = { "meal_${it.second.id}" }) { (hotelEntry, meal) ->
                            GlassCard(
                                onClick = { onSelectHotel(hotelEntry.hotel.id) },
                                cornerRadius = 20.dp,
                                modifier = Modifier
                                    .width(220.dp)
                                    .testTag("meal_match_${meal.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = meal.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BellisTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hotelEntry.hotel.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BellisTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "KES ${meal.priceKsh}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = BellisGold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Surface(
                                            onClick = {
                                                onAddToCart(
                                                    CartItem(
                                                        id = "${hotelEntry.hotel.name}-${meal.name}",
                                                        name = meal.name,
                                                        hotel = hotelEntry.hotel.name,
                                                        priceKsh = meal.priceKsh,
                                                        qty = 1,
                                                        type = "food"
                                                    )
                                                )
                                            },
                                            shape = CircleShape,
                                            color = BellisGold,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "Add ${meal.name}", tint = BellisDarkText, modifier = Modifier.size(14.dp))
                                                Text("Add", style = MaterialTheme.typography.labelLarge, color = BellisDarkText, maxLines = 1, softWrap = false)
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

        // Featured Horizontal Strip
        if (hotels.isNotEmpty() && query.isBlank() && selectedCategory == "All" && !under100KshOnly) {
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
                            Text("Top campus spots", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                        }
                        Text("${hotels.sumOf { it.items.size }} meals", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hotels.take(5), key = { "feat_${it.hotel.id}" }) { entry ->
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
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, BellisBlack.copy(alpha = 0.9f))))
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
                                                Icon(Icons.Filled.Star, contentDescription = null, tint = BellisGold, modifier = Modifier.size(13.dp))
                                                val revTag = if (hotel.reviewCount > 0) " (${hotel.reviewCount})" else ""
                                                Text(
                                                    text = "${hotel.rating}$revTag · ${hotel.deliveryTime} · ${entry.items.size} items",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = BellisTextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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
                    Text("BROWSE ALL", style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                    Text("Choose your hotel", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                }
                Text("${filteredHotels.size} found", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
            }
        }

        if (isCatalogLoading && hotels.isEmpty()) {
            item {
                FoodDirectorySkeletonList()
            }
        } else if (filteredHotels.isEmpty()) {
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
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("empty_scout_shop_button")
                    ) {
                        Text("Scout any shop instead", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                    }
                }
            }
        } else {
            items(hotelRows, key = { row -> row.joinToString("_") { it.hotel.id.toString() } }) { rowEntries ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowEntries.forEach { entry ->
                        HotelDirectoryRowCard(
                            entry = entry,
                            query = query,
                            onSelectHotel = onSelectHotel,
                            onToggleFavorite = onToggleFavorite,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (useTwoColumns && rowEntries.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        }
        }
    }

    if (filterSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { filterSheetOpen = false },
            containerColor = BellisCard,
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("REFINE DISCOVERY", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text("Find your fastest bite", style = MaterialTheme.typography.headlineMedium)

                Text("Sort by", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Popular", "Fastest", "Rating", "Budget").chunked(2).forEach { rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowOptions.forEach { option ->
                                val active = sortOption == option
                                Surface(
                                    onClick = { sortOption = option },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) BellisGold else BellisGlassSurface,
                                    border = BorderStroke(1.dp, if (active) BellisGold else BellisGlassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) BellisDarkText else BellisTextPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { under100KshOnly = !under100KshOnly },
                        shape = RoundedCornerShape(14.dp),
                        color = if (under100KshOnly) BellisGold else BellisGlassSurface,
                        border = BorderStroke(1.dp, if (under100KshOnly) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Meals <= KES 100",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (under100KshOnly) BellisDarkText else BellisTextPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                        )
                    }
                    Surface(
                        onClick = { under20MinOnly = !under20MinOnly },
                        shape = RoundedCornerShape(14.dp),
                        color = if (under20MinOnly) BellisGold else BellisGlassSurface,
                        border = BorderStroke(1.dp, if (under20MinOnly) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Under 20 min",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (under20MinOnly) BellisDarkText else BellisTextPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                        )
                    }
                }

                Button(
                    onClick = { filterSheetOpen = false },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = "Show ${filteredHotels.size} hotels",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HotelDirectoryRowCard(
    entry: HotelWithMenuItems,
    query: String,
    onSelectHotel: (Long) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val hotel = entry.hotel
    val minPrice = remember(entry.items) { entry.items.minOfOrNull { it.priceKsh } ?: 20 }
    val matchedDishesText = remember(entry.items, query) {
        val trimmed = query.trim().lowercase()
        if (trimmed.isBlank()) {
            null
        } else {
            val hits = entry.items.filter {
                it.name.lowercase().contains(trimmed) ||
                    it.description.lowercase().contains(trimmed)
            }
            if (hits.isEmpty()) null
            else "Matches: " + hits.take(3).joinToString(", ") { "${it.name} (KES ${it.priceKsh})" } +
                if (hits.size > 3) " +${hits.size - 3} more" else ""
        }
    }
    GlassCard(
        onClick = { onSelectHotel(hotel.id) },
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("hotel_list_item_${hotel.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HotelCoverImage(
                coverKey = hotel.coverKey,
                customImageUri = hotel.customImageUri,
                contentDescription = "${hotel.name} photo",
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(16.dp))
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
                if (matchedDishesText != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = matchedDishesText,
                        style = MaterialTheme.typography.labelSmall,
                        color = BellisGold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = BellisGold, modifier = Modifier.size(14.dp))
                    val countPart = if (hotel.reviewCount > 0) " (${hotel.reviewCount})" else ""
                    Text(
                        text = "${hotel.rating}$countPart · From KES $minPrice · ${entry.items.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = BellisTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = { onToggleFavorite(hotel.id, hotel.isFavorite) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("directory_favorite_${hotel.id}")
            ) {
                Icon(
                    imageVector = if (hotel.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (hotel.isFavorite) "Remove ${hotel.name} from favorites" else "Save ${hotel.name} to favorites",
                    tint = if (hotel.isFavorite) Color(0xFFFF5E7E) else BellisTextMuted
                )
            }
        }
    }
}
