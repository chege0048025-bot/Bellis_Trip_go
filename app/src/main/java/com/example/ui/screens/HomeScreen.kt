package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import coil.size.Scale
import com.example.R
import com.example.data.local.HotelEntity
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderEntity
import com.example.domain.CartItem
import com.example.domain.PricingEngine
import com.example.ui.components.ActiveOrderTrackerCard
import com.example.ui.components.BellisCategoryIconItem
import com.example.ui.components.BellisLogo
import com.example.ui.components.HotelCoverImage
import com.example.ui.components.LightHomeCatalogSkeletonSection
import com.example.ui.components.LightProductCard
import com.example.ui.components.MealPhotoImage
import com.example.ui.components.NotificationPreferencesCard
import com.example.ui.components.SkeletonBlock
import com.example.ui.components.foodCategoryVectorIcon
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisMidnightNavy
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme
import kotlin.math.absoluteValue

private data class HomeSlide(
    val eyebrow: String,
    val eyebrowIcon: ImageVector,
    val headlineWhite: String,
    val headlineGold: String,
    val body: String,
    val ctaLabel: String,
    val imageRes: Int
)

private data class FoodCategoryItem(
    val label: String,
    val filterCategory: String,
    val icon: ImageVector,
    val isErrand: Boolean = false
)

private val homeSlides = listOf(
    HomeSlide(
        eyebrow = "Egerton · Njokerio · Gate",
        eyebrowIcon = Icons.Filled.LocalFireDepartment,
        headlineWhite = "GOOD FOOD,",
        headlineGold = "GREAT MOOD!",
        body = "Delicious meals, delivered hot to your door.",
        ctaLabel = "Order Now",
        imageRes = R.drawable.img_food_hero
    ),
    HomeSlide(
        eyebrow = "Welcome Offer",
        eyebrowIcon = Icons.Filled.AutoAwesome,
        headlineWhite = "HOT PILAU &",
        headlineGold = "40% OFF FEE!",
        body = "Sign in to claim first-order savings + points.",
        ctaLabel = "Browse Deals",
        imageRes = R.drawable.img_meal_pilau_beef
    ),
    HomeSlide(
        eyebrow = "Express Dispatch",
        eyebrowIcon = Icons.Filled.TwoWheeler,
        headlineWhite = "CAMPUS ERRANDS,",
        headlineGold = "ZERO HUSTLE!",
        body = "Parcels, groceries & gate trips in seconds.",
        ctaLabel = "Book Rider",
        imageRes = R.drawable.img_delivery_scooter
    )
)

private val foodCategories = listOf(
    FoodCategoryItem("All", "All", foodCategoryVectorIcon("All")),
    FoodCategoryItem("Breakfast", "Breakfast", foodCategoryVectorIcon("Breakfast")),
    FoodCategoryItem("Rice", "Rice", foodCategoryVectorIcon("Rice")),
    FoodCategoryItem("Ugali", "Ugali", foodCategoryVectorIcon("Ugali")),
    FoodCategoryItem("Chapati", "Chapati", foodCategoryVectorIcon("Chapati")),
    FoodCategoryItem("Snacks", "Chips & Fast Food", foodCategoryVectorIcon("Snacks")),
    FoodCategoryItem("Drinks", "Drinks", foodCategoryVectorIcon("Drinks")),
    FoodCategoryItem("Errands", "Errands", foodCategoryVectorIcon("Errands"), isErrand = true)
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
    cartItems: List<CartItem> = emptyList(),
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSelectLocation: (String) -> Unit,
    onOpenFood: () -> Unit,
    onOpenFoodWithCategory: (String) -> Unit = { onOpenFood() },
    onOpenHotel: (Long) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit = { _, _ -> },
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
    val colors = BellisTheme.colors
    var locationSheetOpen by remember { mutableStateOf(false) }
    var notificationsSheetOpen by remember { mutableStateOf(false) }
    var promoBannerDismissed by remember { mutableStateOf(false) }
    var selectedCategoryLabel by remember { mutableStateOf("All") }
    val pagerState = rememberPagerState(pageCount = { homeSlides.size })

    val popularMeals = remember(hotels) {
        val featured = hotels.flatMap { entry ->
            entry.items.filter { it.featured }.map { entry.hotel to it }
        }
        val source = if (featured.isNotEmpty()) {
            featured
        } else {
            hotels.flatMap { entry -> entry.items.take(2).map { entry.hotel to it } }
        }
        source.take(10)
    }

    val studentBudgetPicks = remember(hotels) {
        hotels.flatMap { entry ->
            entry.items.filter { it.priceKsh <= 120 && it.featured }.take(2).map { entry.hotel to it }
        }.ifEmpty {
            hotels.flatMap { entry ->
                entry.items.filter { it.priceKsh <= 120 }.take(2).map { entry.hotel to it }
            }
        }.sortedBy { it.second.priceKsh }.take(10)
    }

    val liveSearchMatches = remember(hotels, searchQuery) {
        val trimmed = searchQuery.trim().lowercase()
        if (trimmed.isBlank()) {
            emptyList()
        } else {
            hotels.flatMap { entry ->
                entry.items.filter { item ->
                    item.name.lowercase().contains(trimmed) ||
                        item.category.lowercase().contains(trimmed) ||
                        entry.hotel.name.lowercase().contains(trimmed)
                }.map { entry.hotel to it }
            }.sortedBy { it.second.priceKsh }.take(8)
        }
    }

    val activeOrder = remember(orders) {
        orders.firstOrNull { it.status !in listOf("delivered", "cancelled") }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1-4. Adaptive Header Shell: Logo, Points/Theme/Bell/Profile, Gold-bordered Location Pill, Search Pill & Hero Banner
        item {
            Surface(
                color = colors.headerBg,
                border = if (!colors.isDark) BorderStroke(1.dp, colors.headerBorder) else null,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                shadowElevation = if (!colors.isDark) 2.dp else 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isCompactWidth = maxWidth < 360.dp
                    val isExtraCompact = maxWidth < 340.dp
                    val hPad = if (isCompactWidth) 14.dp else 18.dp
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Compact Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BellisLogo(
                                compact = isExtraCompact,
                                subtitle = "Food. Errands. Campus Life.",
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 6.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(
                                    onClick = { if (isSignedIn) onOpenProfile() else onOpenAuth() },
                                    shape = CircleShape,
                                    color = colors.headerCard,
                                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("bellis_points_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = if (isCompactWidth) 9.dp else 11.dp,
                                            vertical = 7.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "Bellis Points",
                                            tint = colors.goldInk,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isSignedIn) "$bellisPoints pts" else "Sign in",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("home_theme_toggle_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(colors.headerCard)
                                            .border(1.dp, colors.headerBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                            contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
                                            tint = colors.goldInk,
                                            modifier = Modifier.size(17.dp)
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
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(colors.headerCard)
                                            .border(1.dp, colors.headerBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Notifications,
                                            contentDescription = "Notification alerts",
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        if (dealAlertsEnabled || mealRemindersEnabled) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = (-6).dp, y = 6.dp)
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFEF4444))
                                            )
                                        }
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
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(colors.headerCard)
                                            .border(1.dp, colors.headerBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = "Open profile",
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 2. Gold-Bordered Split Location & Fee Pill
                        Surface(
                            onClick = { locationSheetOpen = true },
                            shape = RoundedCornerShape(18.dp),
                            color = colors.headerCard,
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad)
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
                                    tint = colors.goldInk,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Deliver to",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = selectedLocation.ifBlank { "Choose your campus spot" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = "Change delivery location",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(26.dp)
                                        .background(BellisGold.copy(alpha = 0.35f))
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TwoWheeler,
                                        contentDescription = null,
                                        tint = colors.goldInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "KES ${PricingEngine.deliveryFeeForLocation(selectedLocation)}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Text(
                                            text = "Delivery fee",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = colors.textMuted,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Pill Search Bar with Gold Action Button
                        Surface(
                            shape = CircleShape,
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            shadowElevation = if (colors.isDark) 0.dp else 1.5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad)
                                .heightIn(min = 50.dp)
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
                                    contentDescription = "Search meals and kitchens",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search meals, kitchens...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                                        cursorBrush = SolidColor(colors.goldInk),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(onSearch = { onOpenFood() }),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("home_clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search",
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = onOpenFood,
                                    shape = CircleShape,
                                    color = BellisGold,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .testTag("home_quick_search_pill")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = "Open full menu search",
                                            tint = BellisDarkText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Adaptive Lazy-Loaded Hero Banner with Ken Burns & Swipe Parallax
                        val kenBurnsTransition = rememberInfiniteTransition(label = "heroKenBurns")
                        val kenBurnsScale by kenBurnsTransition.animateFloat(
                            initialValue = 1.0f,
                            targetValue = 1.05f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 10500, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "heroKenBurnsScale"
                        )
                        val kenBurnsDriftX by kenBurnsTransition.animateFloat(
                            initialValue = -4f,
                            targetValue = 5f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 10500, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "heroKenBurnsDriftX"
                        )
                        val kenBurnsDriftY by kenBurnsTransition.animateFloat(
                            initialValue = 2.5f,
                            targetValue = -2.5f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 10500, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "heroKenBurnsDriftY"
                        )

                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = hPad),
                            pageSpacing = 12.dp
                        ) { page ->
                            val slide = homeSlides[page]
                            val context = LocalContext.current
                            val density = LocalDensity.current
                            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                            val isActivePage = pagerState.currentPage == page
                            val activeKenBurnsBlend by animateFloatAsState(
                                targetValue = if (isActivePage) 1f else 0f,
                                animationSpec = tween(durationMillis = 500),
                                label = "heroActiveBlend"
                            )

                            var naturalAspect by remember(slide.imageRes) { mutableFloatStateOf(16f / 9f) }
                            val ambientRequest = remember(slide.imageRes, context) {
                                ImageRequest.Builder(context)
                                    .data(slide.imageRes)
                                    .crossfade(400)
                                    .build()
                            }
                            val heroRequest = remember(slide.imageRes, context) {
                                ImageRequest.Builder(context)
                                    .data(slide.imageRes)
                                    .crossfade(450)
                                    .scale(Scale.FIT)
                                    .build()
                            }

                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(
                                        ratio = naturalAspect.coerceIn(1.55f, 2.05f),
                                        matchHeightConstraintsFirst = false
                                    )
                                    .heightIn(min = 196.dp, max = 285.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                BellisGold.copy(alpha = 0.48f),
                                                Color.White.copy(alpha = 0.08f),
                                                BellisGold.copy(alpha = 0.25f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .background(BellisCard)
                            ) {
                                val cardWidthPx = with(density) { maxWidth.toPx() }
                                val isWideHero = maxWidth >= 500.dp
                                val driftXPx = with(density) { (kenBurnsDriftX * activeKenBurnsBlend).dp.toPx() }
                                val driftYPx = with(density) { (kenBurnsDriftY * activeKenBurnsBlend).dp.toPx() }
                                val effectiveScale = 1f + ((kenBurnsScale - 1f) * activeKenBurnsBlend)

                                // Layer 1: Soft Blurred Ambient Backdrop (eliminates letterboxing on any aspect ratio)
                                AsyncImage(
                                    model = ambientRequest,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    alpha = 0.24f,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .blur(24.dp)
                                )

                                // Layer 1.5: Warm Culinary Gold Spotlight behind Hero Dish
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    BellisGold.copy(alpha = 0.22f),
                                                    BellisGold.copy(alpha = 0.06f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(cardWidthPx * 0.74f, cardWidthPx * 0.26f),
                                                radius = cardWidthPx * 0.56f
                                            )
                                        )
                                )

                                // Layer 2: Uncropped Lazy-Loaded Primary Hero Photo with Ken Burns + Pager Parallax
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .fillMaxWidth(if (isWideHero) 0.56f else 0.65f)
                                        .fillMaxHeight()
                                        .clipToBounds()
                                ) {
                                    SubcomposeAsyncImage(
                                        model = heroRequest,
                                        contentDescription = "${slide.headlineWhite} ${slide.headlineGold}",
                                        contentScale = ContentScale.Fit,
                                        alignment = Alignment.CenterEnd,
                                        onSuccess = { state ->
                                            val size = state.painter.intrinsicSize
                                            if (size.isSpecified && size.width > 0f && size.height > 0f) {
                                                naturalAspect = size.width / size.height
                                            }
                                        },
                                        loading = {
                                            SkeletonBlock(
                                                modifier = Modifier.fillMaxSize(),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                        },
                                        success = {
                                            SubcomposeAsyncImageContent(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        scaleX = effectiveScale
                                                        scaleY = effectiveScale
                                                        transformOrigin = TransformOrigin(0.65f, 0.5f)
                                                        translationX = (pageOffset * cardWidthPx * 0.20f) + driftXPx
                                                        translationY = driftYPx
                                                    }
                                            )
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Layer 3: Editorial Gradient Scrim blending uncropped image seamlessly into charcoal
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colorStops = arrayOf(
                                                    0.00f to BellisBlack,
                                                    0.38f to BellisBlack.copy(alpha = 0.94f),
                                                    0.62f to BellisBlack.copy(alpha = 0.54f),
                                                    0.82f to BellisBlack.copy(alpha = 0.14f),
                                                    1.00f to Color.Transparent
                                                )
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    BellisBlack.copy(alpha = 0.28f),
                                                    Color.Transparent,
                                                    BellisBlack.copy(alpha = 0.42f)
                                                )
                                            )
                                        )
                                )

                                // Layer 4: Foreground Copy + CTA with subtle counter-parallax depth
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .fillMaxWidth(if (isWideHero) 0.52f else 0.66f)
                                        .padding(horizontal = 18.dp, vertical = 16.dp)
                                        .graphicsLayer {
                                            translationX = pageOffset * cardWidthPx * -0.08f
                                            alpha = (1f - (pageOffset.absoluteValue * 0.45f)).coerceIn(0.35f, 1f)
                                        },
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = BellisGold.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.42f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = slide.eyebrowIcon,
                                                contentDescription = null,
                                                tint = BellisGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = slide.eyebrow.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = BellisGold,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = BellisTextPrimary,
                                                    fontWeight = FontWeight.Black,
                                                    fontStyle = FontStyle.Italic
                                                )
                                            ) {
                                                append(slide.headlineWhite)
                                                append("\n")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = BellisGold,
                                                    fontWeight = FontWeight.Black,
                                                    fontStyle = FontStyle.Italic
                                                )
                                            ) {
                                                append(slide.headlineGold)
                                            }
                                        },
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            lineHeight = 27.sp,
                                            letterSpacing = (-0.4).sp,
                                            shadow = Shadow(
                                                color = BellisBlack.copy(alpha = 0.9f),
                                                offset = Offset(0f, 3f),
                                                blurRadius = 10f
                                            )
                                        )
                                    )
                                    Text(
                                        text = slide.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BellisTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        onClick = {
                                            when (page) {
                                                2 -> onOpenMove()
                                                1 -> onOpenFoodWithCategory("Chips & Fast Food")
                                                else -> onOpenFood()
                                            }
                                        },
                                        shape = CircleShape,
                                        color = BellisGold,
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("hero_cta_$page")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = slide.ctaLabel,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = BellisDarkText,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Icon(
                                                imageVector = if (page == 2) Icons.Filled.TwoWheeler else Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = BellisDarkText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(homeSlides.size) { idx ->
                                val active = pagerState.currentPage == idx
                                val dotWidth by animateDpAsState(
                                    targetValue = if (active) 20.dp else 6.dp,
                                    label = "heroDotWidth"
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(5.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(if (active) BellisGold else colors.textMuted.copy(alpha = 0.35f))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Instant Home Search Results when user types directly in Home search bar
        if (searchQuery.isNotBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("INSTANT MATCHES", style = MaterialTheme.typography.labelMedium, color = colors.goldInk, maxLines = 1, softWrap = false)
                            Text(
                                text = "${liveSearchMatches.size} meal${if (liveSearchMatches.size == 1) "" else "s"} for \"${searchQuery.trim()}\"",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = onOpenFood,
                            shape = CircleShape,
                            color = colors.goldSoft,
                            border = BorderStroke(1.dp, BellisGold),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "Full menu →",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.goldInk,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    if (liveSearchMatches.isEmpty()) {
                        LightProductCard(
                            onClick = onOpenFood,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = colors.goldInk)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("No direct dish match here", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    Text("Tap to search all kitchens or scout any shop nearby.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.goldInk)
                            }
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(liveSearchMatches, key = { "search_${it.second.id}" }) { (hotel, item) ->
                                val inCartQty = cartItems.firstOrNull { it.id == "${hotel.name}-${item.name}" }?.qty ?: 0
                                HomeMealProductCard(
                                    hotel = hotel,
                                    item = item,
                                    badgeLabel = if (item.featured) "Popular" else null,
                                    inCartQty = inCartQty,
                                    testTag = "home_search_meal_${item.id}",
                                    onOpenHotel = { onOpenHotel(hotel.id) },
                                    onToggleFavorite = { onToggleFavorite(hotel.id, hotel.isFavorite) },
                                    onAddToCart = {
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
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Rounded Food Category Icon Strip (Classic Gold Vector Icons)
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
                    items(foodCategories) { category ->
                        BellisCategoryIconItem(
                            label = category.label,
                            icon = category.icon,
                            selected = selectedCategoryLabel == category.label,
                            onClick = {
                                selectedCategoryLabel = category.label
                                if (category.isErrand) {
                                    onOpenMove()
                                } else {
                                    onOpenFoodWithCategory(category.filterCategory)
                                }
                            },
                            testTag = "mood_chip_${category.label}"
                        )
                    }
                }
            }
        }

        // Compact Dismissible Welcome Highlight Strip & Active Order Tracker
        if ((!promoBannerDismissed && (!isSignedIn || !hasOrderedBefore)) || activeOrder != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!promoBannerDismissed && (!isSignedIn || !hasOrderedBefore)) {
                        val bannerText = if (!isSignedIn) {
                            "Sign in: +5 pts per drop & 40% OFF first delivery"
                        } else {
                            "40% OFF your first delivery + 5 Bellis Points on arrival"
                        }
                        Surface(
                            onClick = { if (!isSignedIn) onOpenAuth() },
                            shape = RoundedCornerShape(14.dp),
                            color = colors.goldSoft,
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.65f)),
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
                                    tint = colors.goldInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = bannerText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary,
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
                                        tint = colors.textSecondary,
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
                            onConfirmDelivered = onConfirmDelivered,
                            lightSurface = !colors.isDark
                        )
                    }
                }
            }
        }

        // 6. Popular Meals Product Cards
        item {
            if (isCatalogLoading && hotels.isEmpty()) {
                LightHomeCatalogSkeletonSection()
            } else if (popularMeals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Popular Meals",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Surface(
                            onClick = onOpenFood,
                            color = Color.Transparent,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.goldInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(BellisGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = BellisDarkText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(popularMeals, key = { "pop_${it.second.id}" }) { (hotel, item) ->
                            val inCartQty = cartItems.firstOrNull { it.id == "${hotel.name}-${item.name}" }?.qty ?: 0
                            HomeMealProductCard(
                                hotel = hotel,
                                item = item,
                                badgeLabel = if (item.featured) "Popular" else null,
                                inCartQty = inCartQty,
                                testTag = "home_popular_meal_${item.id}",
                                onOpenHotel = { onOpenHotel(hotel.id) },
                                onToggleFavorite = { onToggleFavorite(hotel.id, hotel.isFavorite) },
                                onAddToCart = {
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
                                }
                            )
                        }
                    }
                }
            }
        }

        // 7. Student Deals Promotional Banner + Real Student Budget Picks (<= KES 120)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .heightIn(min = 132.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BellisMidnightNavy)
                        .clickable { onOpenFoodWithCategory("Chips & Fast Food") }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_meal_chips_chicken),
                        contentDescription = "Student deals meals",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxWidth(0.54f)
                            .height(142.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        BellisMidnightNavy,
                                        BellisMidnightNavy.copy(alpha = 0.96f),
                                        BellisMidnightNavy.copy(alpha = 0.72f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BellisGold.copy(alpha = 0.16f))
                                .border(1.dp, BellisGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalOffer,
                                contentDescription = null,
                                tint = BellisGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "STUDENT DEALS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.3.sp
                                ),
                                color = BellisGold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Eat more. Spend less.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BellisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                onClick = { onOpenFoodWithCategory("Chips & Fast Food") },
                                shape = CircleShape,
                                color = BellisGold
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Explore Deals",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BellisDarkText,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = BellisDarkText,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (studentBudgetPicks.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(studentBudgetPicks, key = { "deal_${it.second.id}" }) { (hotel, item) ->
                            val inCartQty = cartItems.firstOrNull { it.id == "${hotel.name}-${item.name}" }?.qty ?: 0
                            HomeMealProductCard(
                                hotel = hotel,
                                item = item,
                                badgeLabel = "≤ KES 120",
                                inCartQty = inCartQty,
                                testTag = "home_budget_deal_${item.id}",
                                onOpenHotel = { onOpenHotel(hotel.id) },
                                onToggleFavorite = { onToggleFavorite(hotel.id, hotel.isFavorite) },
                                onAddToCart = {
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
                                }
                            )
                        }
                    }
                }
            }
        }

        // 8. Nearby Kitchens (Appetizing Photo Tiles with Live Open Dot, Quick Favorite & Min Price)
        if (hotels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nearby Kitchens",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Surface(
                            onClick = onOpenFood,
                            color = Color.Transparent,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_view_all_hotels")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.goldInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(BellisGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = BellisDarkText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hotels, key = { it.hotel.id }) { hotelWithItems ->
                            val hotel = hotelWithItems.hotel
                            val minPrice = remember(hotelWithItems.items) {
                                hotelWithItems.items.minOfOrNull { it.priceKsh }
                            }
                            Box(
                                modifier = Modifier
                                    .width(184.dp)
                                    .height(118.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                    .clickable { onOpenHotel(hotel.id) }
                                    .testTag("home_hotel_card_${hotel.id}")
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
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    BellisBlack.copy(alpha = 0.28f),
                                                    Color.Transparent,
                                                    BellisBlack.copy(alpha = 0.92f)
                                                )
                                            )
                                        )
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = BellisBlack.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF22C55E))
                                        )
                                        Text(
                                            text = "Open · ${hotel.deliveryTime}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onToggleFavorite(hotel.id, hotel.isFavorite) },
                                    shape = CircleShape,
                                    color = BellisBlack.copy(alpha = 0.68f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(7.dp)
                                        .size(28.dp)
                                        .testTag("home_hotel_fav_${hotel.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (hotel.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = if (hotel.isFavorite) "Saved ${hotel.name}" else "Save ${hotel.name}",
                                            tint = if (hotel.isFavorite) Color(0xFFFF5E7E) else Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 6.dp)
                                    ) {
                                        Text(
                                            text = hotel.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = BellisTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (minPrice != null) {
                                            Text(
                                                text = "From KSh $minPrice",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                                color = BellisGold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = BellisGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = hotel.rating,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
            }
        }

        // 9. Campus Errands & Delivery Services
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "ERRANDS & CAMPUS DISPATCH",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.goldInk,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "More than food delivery",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 132.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenFood)
                            .testTag("home_card_eat_in")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_campus_mess),
                            contentDescription = "All verified kitchens",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, BellisBlack.copy(alpha = 0.9f))))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text("ALL KITCHENS", style = MaterialTheme.typography.labelSmall, color = BellisGold, maxLines = 1, softWrap = false)
                            Text("Explore ${hotels.size} menus", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 132.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.5.dp, BellisGold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenMove)
                            .testTag("home_card_errands")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_delivery_scooter),
                            contentDescription = "Campus errands and scheduled trips",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, BellisBlack.copy(alpha = 0.92f))))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text("ERRANDS & TRIPS", style = MaterialTheme.typography.labelSmall, color = BellisGold, maxLines = 1, softWrap = false)
                            Text("Schedule a delivery", style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                LightProductCard(
                    onClick = onOpenMarket,
                    borderColor = BellisGold.copy(alpha = 0.65f),
                    containerColor = colors.surfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_scout_shop_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BellisGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBasket,
                                contentDescription = null,
                                tint = BellisDarkText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Find something from any shop",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Supermarkets, chemists, kiosks & custom campus pickups.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = colors.goldInk
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LightProductCard(
                        onClick = onOpenCart,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_trip_bag_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.goldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = null,
                                    tint = colors.goldInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Trip Bag", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (cartCount > 0) "$cartCount items" else "Empty",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    LightProductCard(
                        onClick = onOpenOrderHistory,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_order_history_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    tint = colors.goldInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("History", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (isSignedIn) "View trips" else "Sign in",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (locationSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { locationSheetOpen = false },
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("DELIVER TO", style = MaterialTheme.typography.labelMedium, color = colors.goldInk)
                Text("Choose your campus spot", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                PricingEngine.campusLocationOptions.forEach { spot ->
                    val isSelected = spot.equals(selectedLocation, ignoreCase = true)
                    Surface(
                        onClick = {
                            onSelectLocation(spot)
                            locationSheetOpen = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) colors.goldSoft else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) BellisGold else colors.border),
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
                                color = colors.textPrimary,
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
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.goldInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = colors.goldInk,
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
            containerColor = colors.surface,
            contentColor = colors.textPrimary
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

@Composable
private fun HomeMealProductCard(
    hotel: HotelEntity,
    item: MenuItemEntity,
    badgeLabel: String?,
    inCartQty: Int = 0,
    testTag: String,
    onOpenHotel: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BellisTheme.colors
    LightProductCard(
        onClick = onOpenHotel,
        cornerRadius = 18.dp,
        modifier = modifier
            .width(176.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .padding(6.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            MealPhotoImage(
                mealName = item.name,
                category = item.category,
                contentDescription = "${item.name} from ${hotel.name}",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                BellisBlack.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            if (badgeLabel != null) {
                Surface(
                    shape = CircleShape,
                    color = BellisGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFB91C1C),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = BellisDarkText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Surface(
                onClick = onToggleFavorite,
                shape = CircleShape,
                color = colors.surface.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (hotel.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (hotel.isFavorite) "Saved kitchen" else "Save kitchen",
                        tint = if (hotel.isFavorite) Color(0xFFE11D48) else colors.textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = BellisBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = BellisGold,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "${hotel.rating} · ${hotel.deliveryTime}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = hotel.name,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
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
                    text = "KSh ${item.priceKsh}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Surface(
                    onClick = onAddToCart,
                    shape = CircleShape,
                    color = BellisGold,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTag}_add")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = "Add ${item.name}",
                            tint = BellisDarkText,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (inCartQty > 0) "Add ($inCartQty)" else "Add",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
