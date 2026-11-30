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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.MenuItemEntity
import com.example.data.local.OfflineCacheMetadataEntity
import com.example.domain.CartItem
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import com.example.ui.components.BellisCategoryIconItem
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.LightFoodDirectorySkeletonList
import com.example.ui.components.LightProductCard
import com.example.ui.components.MealPhotoImage
import com.example.ui.components.MidnightPageHeader
import com.example.ui.components.OfflineCacheStatusBanner
import com.example.ui.components.foodCategoryVectorIcon
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisMidnightNavy
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDirectoryScreen(
    hotels: List<HotelWithMenuItems>,
    isCatalogLoading: Boolean = false,
    isOnline: Boolean = true,
    cacheMetadata: OfflineCacheMetadataEntity = OfflineCacheMetadataEntity(),
    initialQuery: String = "",
    initialCategory: String = "All",
    onQueryChange: ((String) -> Unit)? = null,
    onCategoryChange: ((String) -> Unit)? = null,
    onRefreshCache: () -> Unit = {},
    onBack: () -> Unit,
    onSelectHotel: (Long) -> Unit,
    onAddToCart: (CartItem) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onOpenMarket: () -> Unit
) {
    var localQuery by remember { mutableStateOf(initialQuery) }
    var localCategory by remember { mutableStateOf(initialCategory) }
    val query = if (onQueryChange != null) initialQuery else localQuery
    val selectedCategory = if (onCategoryChange != null) initialCategory else localCategory
    val updateQuery: (String) -> Unit = { newQ ->
        if (onQueryChange != null) onQueryChange(newQ) else localQuery = newQ
    }
    val updateCategory: (String) -> Unit = { newCat ->
        if (onCategoryChange != null) onCategoryChange(newCat) else localCategory = newCat
    }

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

    // Cross-hotel meal matches when searching or picking a category/budget filter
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
    val colors = BellisTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        // Brand Header + Pinned Pill Search Bar (Light & Dark adaptive)
        Surface(
            color = colors.headerBg,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            border = if (!colors.isDark) BorderStroke(1.dp, colors.headerBorder) else null,
            shadowElevation = if (!colors.isDark) 2.dp else 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                MidnightPageHeader(
                    eyebrow = "${hotels.size} verified Njoro kitchens",
                    title = "Campus Menu",
                    onBack = onBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "Search hotels or meals (pilau, smocha...)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = updateQuery,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                                    cursorBrush = SolidColor(colors.goldInk),
                                    keyboardOptions = KeyboardOptions.Default,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("food_search_input")
                                )
                            }
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { updateQuery("") },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("clear_food_search_button")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                            Surface(
                                onClick = { filterSheetOpen = true },
                                shape = CircleShape,
                                color = BellisGold,
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("open_filters_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Tune, contentDescription = "Open filters", tint = BellisDarkText, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    if (hasActiveFilters) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${filteredHotels.size} kitchen${if (filteredHotels.size == 1) "" else "s"} · ${matchingMeals.size} meal${if (matchingMeals.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.goldInk,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("food_search_summary")
                            )
                            Surface(
                                onClick = {
                                    updateQuery("")
                                    updateCategory("All")
                                    under20MinOnly = false
                                    under100KshOnly = false
                                },
                                shape = CircleShape,
                                color = colors.surfaceElevated,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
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
                contentPadding = PaddingValues(top = 14.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    OfflineCacheStatusBanner(
                        isOnline = isOnline,
                        cacheMetadata = cacheMetadata,
                        mode = "menu",
                        onRefreshCache = onRefreshCache,
                        lightSurface = !colors.isDark,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                // Category Vector Icon Filter Strip
                item {
                    LightProductCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(categories) { category ->
                                val active = selectedCategory == category
                                val shortLabel = when (category) {
                                    "Chips & Fast Food" -> "Snacks"
                                    "Sides & Extras" -> "Sides"
                                    else -> category
                                }
                                BellisCategoryIconItem(
                                    label = shortLabel,
                                    icon = foodCategoryVectorIcon(category),
                                    selected = active,
                                    onClick = { updateCategory(category) },
                                    testTag = "food_category_$category"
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("COMPARE EXACT PRICES", style = MaterialTheme.typography.labelMedium, color = colors.goldInk, maxLines = 1, softWrap = false)
                                    Text("Best meal matches", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                                }
                                Text("${matchingMeals.size} sorted by price", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(matchingMeals, key = { "meal_${it.second.id}" }) { (hotelEntry, meal) ->
                                    LightProductCard(
                                        onClick = { onSelectHotel(hotelEntry.hotel.id) },
                                        cornerRadius = 18.dp,
                                        modifier = Modifier
                                            .width(210.dp)
                                            .testTag("meal_match_${meal.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(108.dp)
                                        ) {
                                            MealPhotoImage(
                                                mealName = meal.name,
                                                category = meal.category,
                                                contentDescription = meal.name,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Transparent,
                                                                Color.Transparent,
                                                                BellisBlack.copy(alpha = 0.72f)
                                                            )
                                                        )
                                                    )
                                            )
                                            if (meal.featured) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = BellisMidnightNavy.copy(alpha = 0.88f),
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(8.dp)
                                                ) {
                                                    Text(
                                                        text = "POPULAR",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = BellisGold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = BellisBlack.copy(alpha = 0.72f),
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(Icons.Filled.Star, contentDescription = null, tint = BellisGold, modifier = Modifier.size(11.dp))
                                                    Text(
                                                        text = "${hotelEntry.hotel.rating} · ${hotelEntry.hotel.deliveryTime}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = meal.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = hotelEntry.hotel.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "KES ${meal.priceKsh}",
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = colors.textPrimary,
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
                                                        Text("Add", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BellisDarkText, maxLines = 1, softWrap = false)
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("TRUSTED NEARBY", style = MaterialTheme.typography.labelMedium, color = colors.goldInk)
                                    Text("Top campus spots", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                                }
                                Text("${hotels.sumOf { it.items.size }} meals", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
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
                                            .clip(RoundedCornerShape(22.dp))
                                            .border(1.dp, colors.border, RoundedCornerShape(22.dp))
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
                                                        .background(Brush.verticalGradient(listOf(Color.Transparent, BellisMidnightNavy.copy(alpha = 0.92f))))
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
                                                            style = MaterialTheme.typography.bodySmall,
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BROWSE ALL", style = MaterialTheme.typography.labelMedium, color = colors.goldInk, maxLines = 1, softWrap = false)
                            Text("Choose your kitchen", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                        }
                        Text("${filteredHotels.size} found", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                    }
                }

                if (isCatalogLoading && hotels.isEmpty()) {
                    item {
                        LightFoodDirectorySkeletonList()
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
                                subtitle = "Try another food, kitchen, or ask us to scout any shop nearby.",
                                lightSurface = !colors.isDark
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
                                Text("Scout any shop instead", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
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
            containerColor = colors.surface,
            contentColor = colors.textPrimary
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
                Text("REFINE DISCOVERY", style = MaterialTheme.typography.labelMedium, color = colors.goldInk)
                Text("Find your fastest bite", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)

                Text("Sort by", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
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
                                    color = if (active) BellisGold else colors.surfaceElevated,
                                    border = BorderStroke(1.dp, if (active) BellisGold else colors.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) BellisDarkText else colors.textPrimary,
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
                        color = if (under100KshOnly) BellisGold else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (under100KshOnly) BellisGold else colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Meals <= KES 100",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (under100KshOnly) BellisDarkText else colors.textPrimary,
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
                        color = if (under20MinOnly) BellisGold else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (under20MinOnly) BellisGold else colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Under 20 min",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (under20MinOnly) BellisDarkText else colors.textPrimary,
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
                        text = "Show ${filteredHotels.size} kitchens",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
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
    val colors = BellisTheme.colors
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
    LightProductCard(
        onClick = { onSelectHotel(hotel.id) },
        cornerRadius = 18.dp,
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
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hotel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${hotel.category} · ${hotel.area}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (matchedDishesText != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = matchedDishesText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.goldInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = colors.goldInk, modifier = Modifier.size(14.dp))
                    val countPart = if (hotel.reviewCount > 0) " (${hotel.reviewCount})" else ""
                    Text(
                        text = "${hotel.rating}$countPart · From KES $minPrice · ${entry.items.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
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
                    tint = if (hotel.isFavorite) Color(0xFFE11D48) else colors.textMuted
                )
            }
        }
    }
}
