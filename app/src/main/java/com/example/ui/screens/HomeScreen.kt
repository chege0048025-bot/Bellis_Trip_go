package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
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
import com.example.data.local.OrderEntity
import com.example.domain.CartItem
import com.example.domain.PricingEngine
import com.example.ui.components.ActiveOrderTrackerCard
import com.example.ui.components.BellisLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.HomeCatalogSkeletonSection
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.NotificationPreferencesCard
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
        gradientColors = listOf(Color(0xFF261F09), Color(0xFF171A21), BellisBlack)
    ),
    HomeSlide(
        eyebrow = "First trip bonus",
        title = "Your first delivery\nis on us.",
        body = "Get 40% off the first delivery fee and start earning Bellis Points.",
        showFoodBackdrop = false,
        gradientColors = listOf(Color(0xFF2C2208), Color(0xFF171A21), BellisBlack)
    ),
    HomeSlide(
        eyebrow = "Quick errands",
        title = "Need it?\nWe move it.",
        body = "Groceries, parcels, documents and campus runs in one clever trip.",
        showFoodBackdrop = false,
        gradientColors = listOf(Color(0xFF1B202A), Color(0xFF171A21), BellisBlack)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    hotels: List<HotelWithMenuItems>,
    orders: List<OrderEntity>,
    isCatalogLoading: Boolean = false,
    selectedLocation: String,
    bellisPoints: Int,
    hasOrderedBefore: Boolean,
    isSignedIn: Boolean,
    mealRemindersEnabled: Boolean,
    dealAlertsEnabled: Boolean,
    cartCount: Int,
    onSelectLocation: (String) -> Unit,
    onOpenFood: () -> Unit,
    onOpenHotel: (Long) -> Unit,
    onOpenMarket: () -> Unit,
    onOpenMove: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onOpenAuth: () -> Unit,
    onAddToCart: (CartItem) -> Unit,
    onConfirmDelivered: (Long) -> Unit,
    onUpdateNotificationPreferences: (Boolean, Boolean) -> Unit,
    onSendTestDealAlert: () -> Unit
) {
    var locationSheetOpen by remember { mutableStateOf(false) }
    var notificationsSheetOpen by remember { mutableStateOf(false) }
    var promoBannerDismissed by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { homeSlides.size })
    val studentBudgetPicks = remember(hotels) {
        hotels.flatMap { entry ->
            entry.items.filter { it.featured && it.priceKsh <= 120 }.take(2).map { entry.hotel to it }
        }.sortedBy { it.second.priceKsh }.take(10)
    }
    val activeOrder = remember(orders) {
        orders.firstOrNull { it.status !in listOf("delivered", "cancelled") }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar with Logo, Points Badge, Notifications, Profile & Location Selector
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompactWidth = maxWidth < 360.dp
                val hPad = if (isCompactWidth) 16.dp else 20.dp
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BellisLogo(
                            compact = isCompactWidth && isSignedIn && bellisPoints >= 1000,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 8.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 6.dp else 8.dp)
                        ) {
                            Surface(
                                onClick = { if (isSignedIn) onOpenProfile() else onOpenAuth() },
                                shape = CircleShape,
                                color = BellisGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("bellis_points_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = if (isCompactWidth) 10.dp else 12.dp,
                                        vertical = 7.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "Bellis Points",
                                        tint = BellisGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isSignedIn) "$bellisPoints pts" else "Sign in",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BellisGold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = { notificationsSheetOpen = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_notifications_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCompactWidth) 40.dp else 44.dp)
                                        .clip(CircleShape)
                                        .background(BellisCard)
                                        .border(1.dp, BellisGlassBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = "Notification alerts",
                                        tint = BellisGold,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_profile_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCompactWidth) 40.dp else 44.dp)
                                        .clip(CircleShape)
                                        .background(BellisCard)
                                        .border(1.dp, BellisGlassBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "Open profile",
                                        tint = BellisTextPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                // Location Selector Row
                Surface(
                    onClick = { locationSheetOpen = true },
                    shape = RoundedCornerShape(16.dp),
                    color = BellisCard,
                    border = BorderStroke(1.dp, BellisGlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("location_picker_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = BellisGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DELIVER TO",
                                style = MaterialTheme.typography.labelMedium,
                                color = BellisTextMuted,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = selectedLocation.ifBlank { "Choose your campus spot" },
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = BellisGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "KES ${PricingEngine.deliveryFeeForLocation(selectedLocation)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BellisGold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Change delivery location",
                            tint = BellisTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Modern Quick Search Trigger Pill
                Surface(
                    onClick = onOpenFood,
                    shape = RoundedCornerShape(16.dp),
                    color = BellisCardElevated,
                    border = BorderStroke(1.dp, BellisGlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("home_quick_search_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search kitchens and meals",
                            tint = BellisGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Search kitchens, pilau, chapati, fries...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextMuted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = BellisGold.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Menu",
                                style = MaterialTheme.typography.labelSmall,
                                color = BellisGold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Sleek, compact dismissible highlight banner so Hero + Menus stay high above the fold
                if (!promoBannerDismissed && (!isSignedIn || !hasOrderedBefore)) {
                    val bannerText = if (!isSignedIn) {
                        "Sign in: earn +5 pts per delivery & 40% OFF first drop"
                    } else {
                        "Welcome Bonus: 40% OFF first delivery + 5 pts on arrival"
                    }
                    Surface(
                        onClick = { if (!isSignedIn) onOpenAuth() },
                        shape = RoundedCornerShape(14.dp),
                        color = BellisCard,
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_account_gate_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = BellisGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = bannerText,
                                style = MaterialTheme.typography.labelLarge,
                                color = BellisGold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { promoBannerDismissed = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dismiss_promo_banner")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss promo banner",
                                    tint = BellisTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (activeOrder != null) {
                    ActiveOrderTrackerCard(
                        order = activeOrder,
                        isSignedIn = isSignedIn,
                        onConfirmDelivered = onConfirmDelivered
                    )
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
                        .heightIn(min = 216.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, BellisGlassBorder, RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(slide.gradientColors))
                ) {
                    if (slide.showFoodBackdrop) {
                        Image(
                            painter = painterResource(id = R.drawable.img_food_hero),
                            contentDescription = "Fresh Kenyan pilau, chapati, fries and burgers",
                            contentScale = ContentScale.Crop,
                            alpha = 0.42f,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, BellisBlack.copy(alpha = 0.92f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                                color = BellisGold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Column {
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = BellisTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = slide.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = if (page == 2) onOpenMove else onOpenFood,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BellisGold,
                                    contentColor = BellisDarkText
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hero_cta_$page")
                            ) {
                                Text(
                                    text = if (page == 2) "Move something" else "Feed me",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false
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
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(homeSlides.size) { idx ->
                    val active = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 22.dp else 7.dp,
                        label = "heroDotWidth"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (active) BellisGold else BellisGlassBorder)
                    )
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
                        color = BellisGold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "What are you after?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BellisTextPrimary
                    )
                }
                val moods = listOf(
                    "Food" to Icons.Filled.Restaurant,
                    "Breakfast" to Icons.Filled.LocalCafe,
                    "Groceries" to Icons.Filled.ShoppingBasket,
                    "Medics" to Icons.Filled.MedicalServices,
                    "Documents" to Icons.Filled.Description,
                    "Parcels" to Icons.Filled.Inventory2
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(moods) { (mood, moodIcon) ->
                        Surface(
                            onClick = {
                                when (mood) {
                                    "Food", "Breakfast" -> onOpenFood()
                                    "Groceries" -> onOpenMarket()
                                    else -> onOpenMove()
                                }
                            },
                            shape = CircleShape,
                            color = BellisCard,
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mood_chip_$mood")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = moodIcon,
                                    contentDescription = null,
                                    tint = BellisGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = mood,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BellisTextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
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
                        .heightIn(min = 136.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, BellisGlassBorder, RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenFood)
                        .testTag("home_card_eat_in")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_mess),
                        contentDescription = "Cozy spots nearby",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BellisBlack)))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text("EAT IN", style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                        Text("Cozy spots nearby", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 136.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, BellisGlassBorder, RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenMove)
                        .testTag("home_card_errands")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_delivery_scooter),
                        contentDescription = "Campus errands",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BellisBlack)))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text("ERRANDS", style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                        Text("Schedule a trip", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Campus Favorites Carousel
        item {
            if (isCatalogLoading && hotels.isEmpty()) {
                HomeCatalogSkeletonSection()
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("POPULAR NEARBY", style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                            Text("Campus favorites", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Surface(
                            onClick = onOpenFood,
                            shape = CircleShape,
                            color = BellisCard,
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_view_all_hotels")
                        ) {
                            Text(
                                text = "Browse all",
                                style = MaterialTheme.typography.labelLarge,
                                color = BellisTextSecondary,
                                maxLines = 1,
                                softWrap = false,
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
                                    if (hotel.isFavorite) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.68f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = "Favorite kitchen",
                                                tint = Color(0xFFFF5E7E),
                                                modifier = Modifier.padding(6.dp).size(14.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = BellisBlack.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        val countTag = if (hotel.reviewCount > 0) " (${hotel.reviewCount})" else ""
                                        Text(
                                            text = "${hotel.rating} ★$countTag",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BellisGold,
                                            maxLines = 1,
                                            softWrap = false,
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
                                    val startPrice = hotelWithItems.items.minOfOrNull { it.priceKsh } ?: 20
                                    Text(
                                        text = "${hotelWithItems.items.size} meals · From KES $startPrice",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BellisTextMuted,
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

        // Student Budget Picks (Real Menu Deals <= 120 KSh)
        if (studentBudgetPicks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("CAMPUS DEALS", style = MaterialTheme.typography.labelMedium, color = BellisGold, maxLines = 1, softWrap = false)
                        Text("Student budget picks", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(studentBudgetPicks, key = { "deal_${it.second.id}" }) { (hotel, item) ->
                            GlassCard(
                                onClick = { onOpenHotel(hotel.id) },
                                cornerRadius = 20.dp,
                                modifier = Modifier
                                    .width(210.dp)
                                    .testTag("home_budget_deal_${item.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BellisTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hotel.name,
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
                                            text = "KES ${item.priceKsh}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = BellisGold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Surface(
                                            onClick = {
                                                onAddToCart(
                                                    CartItem(
                                                        id = "${hotel.name}-${item.name}",
                                                        name = item.name,
                                                        hotel = hotel.name,
                                                        priceKsh = item.priceKsh,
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
                                                Icon(Icons.Filled.Add, contentDescription = "Quick add ${item.name}", tint = BellisDarkText, modifier = Modifier.size(14.dp))
                                                Text(
                                                    text = "Add",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = BellisDarkText,
                                                    maxLines = 1,
                                                    softWrap = false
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

                GlassCard(
                    onClick = onOpenOrderHistory,
                    borderColor = BellisGold.copy(alpha = 0.25f),
                    containerColor = BellisCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_order_history_button")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = BellisGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Order History",
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary
                            )
                            Text(
                                text = if (isSignedIn) "View past deliveries, hotels & statuses" else "Sign in to view your delivery history",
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
                        color = if (isSelected) BellisGold.copy(alpha = 0.14f) else BellisGlassSurface,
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
                            Text(
                                text = spot,
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "KES ${PricingEngine.deliveryFeeForLocation(spot)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BellisGold,
                                    maxLines = 1,
                                    softWrap = false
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

    if (notificationsSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { notificationsSheetOpen = false },
            containerColor = BellisCard,
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                NotificationPreferencesCard(
                    mealRemindersEnabled = mealRemindersEnabled,
                    dealAlertsEnabled = dealAlertsEnabled,
                    onUpdatePreferences = onUpdateNotificationPreferences,
                    onSendTestDealAlert = onSendTestDealAlert
                )
            }
        }
    }
}
