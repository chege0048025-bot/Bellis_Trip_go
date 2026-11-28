package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HotelWithMenuItems
import com.example.domain.PricingEngine
import com.example.ui.components.BellisLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.HotelCoverImage
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisLime
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

private data class HomeSlide(
    val eyebrow: String,
    val title: String,
    val body: String,
    val showFoodBackdrop: Boolean,
    val gradientColors: List<Color>
)

private val homeSlides = listOf(
    HomeSlide(
        eyebrow = "Campus, handled",
        title = "Good food,\nzero queue.",
        body = "Find your next meal from the spots you already love.",
        showFoodBackdrop = true,
        gradientColors = listOf(Color(0xFF2C2700), Color(0xFF14160D), BellisPureBlack)
    ),
    HomeSlide(
        eyebrow = "First trip bonus",
        title = "Your first delivery\nis on us.",
        body = "Get 40% off the first delivery fee and start earning Bellis Points.",
        showFoodBackdrop = false,
        gradientColors = listOf(Color(0xFF392B00), Color(0xFF17150B), BellisPureBlack)
    ),
    HomeSlide(
        eyebrow = "Quick errands",
        title = "Need it?\nWe move it.",
        body = "Groceries, parcels, documents and campus runs in one clever trip.",
        showFoodBackdrop = false,
        gradientColors = listOf(Color(0xFF1A2514), Color(0xFF10140D), BellisPureBlack)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    hotels: List<HotelWithMenuItems>,
    selectedLocation: String,
    bellisPoints: Int,
    hasOrderedBefore: Boolean,
    cartCount: Int,
    onSelectLocation: (String) -> Unit,
    onOpenFood: () -> Unit,
    onOpenHotel: (Long) -> Unit,
    onOpenMarket: () -> Unit,
    onOpenMove: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProfile: () -> Unit
) {
    var locationSheetOpen by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { homeSlides.size })

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header Bar with Logo, Location Picker, Points, Profile
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BellisLogo()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BellisGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.3f)),
                            modifier = Modifier.testTag("bellis_points_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Bellis Points",
                                    tint = BellisGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$bellisPoints",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BellisGold
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, BellisGlassBorder, CircleShape)
                                .testTag("home_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Open profile",
                                tint = BellisTextPrimary
                            )
                        }
                    }
                }

                // Location Selector Row
                Surface(
                    onClick = { locationSheetOpen = true },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.045f),
                    border = BorderStroke(1.dp, BellisGlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("location_picker_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = BellisGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "DELIVER TO",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BellisTextMuted
                                )
                                Text(
                                    text = selectedLocation.ifBlank { "Choose your campus spot" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BellisTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "KES ${PricingEngine.deliveryFeeForLocation(selectedLocation)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BellisGold
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Change delivery location",
                                tint = BellisTextMuted
                            )
                        }
                    }
                }

                if (!hasOrderedBefore) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = BellisGold.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = BellisGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Welcome Bonus! Get 40% OFF your first delivery fee.",
                                style = MaterialTheme.typography.labelLarge,
                                color = BellisGold
                            )
                        }
                    }
                }
            }
        }

        // Hero Carousel (HorizontalPager)
        item {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 14.dp
            ) { page ->
                val slide = homeSlides[page]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .border(1.dp, BellisGlassBorder, RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(slide.gradientColors))
                ) {
                    if (slide.showFoodBackdrop) {
                        Image(
                            painter = painterResource(id = R.drawable.img_food_hero),
                            contentDescription = "Fresh Kenyan pilau, chapati, fries and burgers",
                            contentScale = ContentScale.Crop,
                            alpha = 0.42f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, BellisPureBlack.copy(alpha = 0.92f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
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
                                text = slide.eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = BellisGold
                            )
                        }
                        Column {
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = BellisTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = slide.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = if (page == 2) onOpenMove else onOpenFood,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (page == 0) BellisLime else BellisGold,
                                    contentColor = BellisPureBlack
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hero_cta_$page")
                            ) {
                                Text(
                                    text = if (page == 2) "Move something" else "Feed me",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = if (page == 2) Icons.Filled.LocalShipping else Icons.Filled.Restaurant,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Browse by Mood Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "BROWSE BY MOOD",
                        style = MaterialTheme.typography.labelMedium,
                        color = BellisGold
                    )
                    Text(
                        text = "What are you after?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BellisTextPrimary
                    )
                }
                val moods = listOf("Food", "Breakfast", "Groceries", "Medics", "Documents", "Parcels")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(moods) { mood ->
                        Surface(
                            onClick = {
                                when (mood) {
                                    "Food", "Breakfast" -> onOpenFood()
                                    "Groceries" -> onOpenMarket()
                                    else -> onOpenMove()
                                }
                            },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.055f),
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mood_chip_$mood")
                        ) {
                            Text(
                                text = mood,
                                style = MaterialTheme.typography.labelLarge,
                                color = BellisTextPrimary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dual Action Visual Cards ("Eat in / Cozy spots" & "Errands / We move it")
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(144.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, BellisGlassBorder, RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenFood)
                        .testTag("home_card_eat_in")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_mess),
                        contentDescription = "Cozy spots nearby",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BellisPureBlack)))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text("EAT IN", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                        Text("Cozy spots nearby", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(144.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, BellisGlassBorder, RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenMove)
                        .testTag("home_card_errands")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_delivery_scooter),
                        contentDescription = "Campus errands",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BellisPureBlack)))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text("ERRANDS", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                        Text("We move it", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                    }
                }
            }
        }

        // Campus Favorites Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("POPULAR NEARBY", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                        Text("Campus favorites", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                    }
                    Surface(
                        onClick = onOpenFood,
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, BellisGlassBorder),
                        modifier = Modifier.testTag("home_view_all_hotels")
                    ) {
                        Text(
                            text = "Browse all",
                            style = MaterialTheme.typography.labelLarge,
                            color = BellisTextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(hotels, key = { it.hotel.id }) { hotelWithItems ->
                        val hotel = hotelWithItems.hotel
                        GlassCard(
                            modifier = Modifier
                                .width(236.dp)
                                .testTag("home_hotel_card_${hotel.id}"),
                            cornerRadius = 26.dp,
                            onClick = { onOpenHotel(hotel.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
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
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.68f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "${hotel.rating} ★",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BellisGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = hotel.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BellisTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${hotelWithItems.items.size} picks · ${hotel.deliveryTime}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scout a Shop & Move Something Action Rows
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    onClick = onOpenMarket,
                    borderColor = BellisGold.copy(alpha = 0.25f),
                    containerColor = BellisGold.copy(alpha = 0.06f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_scout_shop_button")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBasket,
                            contentDescription = null,
                            tint = BellisGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Find something from any shop",
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary
                            )
                            Text(
                                text = "Hotels, kiosks, supermarkets, and more.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BellisGold
                        )
                    }
                }

                GlassCard(
                    onClick = onOpenCart,
                    borderColor = BellisGold.copy(alpha = 0.28f),
                    containerColor = BellisCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_trip_bag_button")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBag,
                            contentDescription = null,
                            tint = BellisGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Your trip bag",
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary
                            )
                            Text(
                                text = if (cartCount > 0) "$cartCount item${if (cartCount > 1) "s" else ""} ready to go" else "Nothing here yet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BellisGold
                        )
                    }
                }
            }
        }
    }

    if (locationSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { locationSheetOpen = false },
            containerColor = Color(0xFF111311),
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("DELIVER TO", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text("Choose your campus spot", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(6.dp))
                PricingEngine.campusLocationOptions.forEach { spot ->
                    val isSelected = spot.equals(selectedLocation, ignoreCase = true)
                    Surface(
                        onClick = {
                            onSelectLocation(spot)
                            locationSheetOpen = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) BellisGold.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, if (isSelected) BellisGold else BellisGlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("location_option_$spot")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(spot, style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "KES ${PricingEngine.deliveryFeeForLocation(spot)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BellisGold
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = BellisGold,
                                        modifier = Modifier.size(18.dp)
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
