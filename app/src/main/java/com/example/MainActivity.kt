package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.BellisViewModel
import com.example.ui.TripViewModel
import com.example.ui.components.BellisSplashOverlay
import com.example.ui.components.OnboardingTutorialOverlay
import com.example.ui.components.WelcomeBanner
import com.example.ui.components.launchWhatsAppMessage
import com.example.ui.navigation.AdminRoute
import com.example.ui.navigation.AuthRoute
import com.example.ui.navigation.CartRoute
import com.example.ui.navigation.FoodDirectoryRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.HotelDetailRoute
import com.example.ui.navigation.MarketRoute
import com.example.ui.navigation.MoveRoute
import com.example.ui.navigation.OrderHistoryRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.FoodDirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HotelDetailScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.MoveScreen
import com.example.ui.screens.OrderHistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisTheme
import com.example.ui.theme.BellisThemeMode
import com.example.ui.theme.BellisTripsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: BellisViewModel = viewModel()
            val tripViewModel: TripViewModel = viewModel()
            val themeMode by appViewModel.themeMode.collectAsStateWithLifecycle()
            val isDarkTheme = when (themeMode) {
                BellisThemeMode.SYSTEM -> isSystemInDarkTheme()
                BellisThemeMode.LIGHT -> false
                BellisThemeMode.DARK -> true
            }
            DisposableEffect(isDarkTheme) {
                val style = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            BellisTripsTheme(themeMode = themeMode) {
                BellisTripsAppRoot(
                    viewModel = appViewModel,
                    tripViewModel = tripViewModel
                )
            }
        }
    }
}

private data class TopNavItem(
    val label: String,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun BellisTripsAppRoot(
    viewModel: BellisViewModel = viewModel(),
    tripViewModel: TripViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val hotels by viewModel.hotels.collectAsStateWithLifecycle()
    val adminHotels by viewModel.adminHotels.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val referrals by viewModel.referrals.collectAsStateWithLifecycle()
    val splashGreetingSeed by viewModel.splashGreetingSeed.collectAsStateWithLifecycle()
    val adminSecurity by viewModel.adminSecurity.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val cacheMetadata by viewModel.cacheMetadata.collectAsStateWithLifecycle()
    val studentAccounts by viewModel.studentAccounts.collectAsStateWithLifecycle()
    val passwordResetRequests by viewModel.passwordResetRequests.collectAsStateWithLifecycle()
    val isAdminEmailAuthorized by viewModel.isAdminEmailAuthorized.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val cartPricing by viewModel.cartPricing.collectAsStateWithLifecycle()
    val splashVisible by viewModel.splashVisible.collectAsStateWithLifecycle()
    val profileReady by viewModel.profileReady.collectAsStateWithLifecycle()
    val isCatalogLoading by viewModel.isCatalogLoading.collectAsStateWithLifecycle()
    val isOrdersLoading by viewModel.isOrdersLoading.collectAsStateWithLifecycle()
    val welcomeVisible by viewModel.welcomeBannerVisible.collectAsStateWithLifecycle()
    val foodSearchQuery by viewModel.foodSearchQuery.collectAsStateWithLifecycle()
    val foodSelectedCategory by viewModel.foodSelectedCategory.collectAsStateWithLifecycle()
    val tripState by tripViewModel.uiState.collectAsStateWithLifecycle()
    val currentUserOrders = remember(orders, profile.isSignedIn, profile.email) {
        if (profile.isSignedIn && profile.email.isNotBlank()) {
            orders.filter { it.accountEmail.equals(profile.email, ignoreCase = true) }
        } else {
            orders.filter { it.accountEmail.isBlank() }
        }
    }

    LaunchedEffect(profile.phone) {
        tripViewModel.prefillContactPhoneIfBlank(profile.phone)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        tripViewModel.toastMessages.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navItems = remember {
        listOf(
            TopNavItem("Home", HomeRoute, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            TopNavItem("Food", FoodDirectoryRoute, Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "nav_food"),
            TopNavItem("Errands", MoveRoute, Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping, "nav_errands"),
            TopNavItem("Cart", CartRoute, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_cart"),
            TopNavItem("Profile", ProfileRoute, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val colors = BellisTheme.colors
    val isTopBarHidden = currentDestination?.hasRoute<AdminRoute>() == true ||
        currentDestination?.hasRoute<AuthRoute>() == true ||
        currentDestination?.hasRoute<OrderHistoryRoute>() == true
    val isCartRoute = currentDestination?.hasRoute<CartRoute>() == true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .drawBehind {
                if (colors.isDark) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BellisGold.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.95f
                        )
                    )
                }
            }
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !isTopBarHidden) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.canvas)
                    ) {
                        if (cartPricing.count > 0 && !isCartRoute) {
                            FloatingCartBar(
                                count = cartPricing.count,
                                totalKsh = cartPricing.grandTotalKsh,
                                onClick = { navigateTopLevel(CartRoute) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            color = colors.navBarBg,
                            border = BorderStroke(1.dp, colors.navBarBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                contentColor = colors.textPrimary,
                                modifier = Modifier.navigationBarsPadding()
                            ) {
                                navItems.forEach { item ->
                                    val selected = when (item.route) {
                                        HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                        FoodDirectoryRoute -> currentDestination?.hasRoute<FoodDirectoryRoute>() == true ||
                                            currentDestination?.hasRoute<HotelDetailRoute>() == true ||
                                            currentDestination?.hasRoute<MarketRoute>() == true
                                        MoveRoute -> currentDestination?.hasRoute<MoveRoute>() == true
                                        CartRoute -> currentDestination?.hasRoute<CartRoute>() == true
                                        ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true ||
                                            currentDestination?.hasRoute<OrderHistoryRoute>() == true
                                        else -> false
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = {
                                            if (item.route == CartRoute && cartPricing.count > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(containerColor = Color(0xFFEF4444), contentColor = Color.White) {
                                                            Text("${cartPricing.count}", maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = item.label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.goldInk,
                                            selectedTextColor = colors.goldInk,
                                            indicatorColor = colors.goldSoft,
                                            unselectedIconColor = colors.textMuted,
                                            unselectedTextColor = colors.textMuted
                                        ),
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isTopBarHidden) {
                    NavigationRail(
                        containerColor = colors.navBarBg,
                        contentColor = colors.textPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            navItems.forEach { item ->
                                val selected = when (item.route) {
                                    HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                    FoodDirectoryRoute -> currentDestination?.hasRoute<FoodDirectoryRoute>() == true ||
                                        currentDestination?.hasRoute<HotelDetailRoute>() == true ||
                                        currentDestination?.hasRoute<MarketRoute>() == true
                                    MoveRoute -> currentDestination?.hasRoute<MoveRoute>() == true
                                    CartRoute -> currentDestination?.hasRoute<CartRoute>() == true
                                    ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true ||
                                        currentDestination?.hasRoute<OrderHistoryRoute>() == true
                                    else -> false
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        if (item.route == CartRoute && cartPricing.count > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = Color(0xFFEF4444), contentColor = Color.White) {
                                                        Text("${cartPricing.count}", maxLines = 1, softWrap = false)
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.goldInk,
                                        selectedTextColor = colors.goldInk,
                                        indicatorColor = colors.goldSoft,
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted
                                    ),
                                    modifier = Modifier.testTag("${item.tag}_rail")
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .background(colors.canvas)
                    ) {
                        AnimatedVisibility(visible = welcomeVisible && !isTopBarHidden) {
                            Surface(color = colors.headerBg) {
                                WelcomeBanner(
                                    text = stringResource(id = R.string.welcome_banner),
                                    onDismiss = viewModel::dismissWelcomeBanner
                                )
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    hotels = hotels,
                                    orders = currentUserOrders,
                                    isCatalogLoading = isCatalogLoading,
                                    selectedLocation = profile.defaultLocation,
                                    bellisPoints = profile.bellisPoints,
                                    hasOrderedBefore = profile.hasOrderedBefore,
                                    isSignedIn = profile.isSignedIn,
                                    mealRemindersEnabled = profile.mealRemindersEnabled,
                                    dealAlertsEnabled = profile.dealAlertsEnabled,
                                    cartCount = cartPricing.count,
                                    cartItems = cartPricing.cart,
                                    isDarkTheme = colors.isDark,
                                    onToggleTheme = { viewModel.toggleLightDark(colors.isDark) },
                                    searchQuery = foodSearchQuery,
                                    onSearchQueryChange = viewModel::updateFoodSearchQuery,
                                    onSelectLocation = viewModel::updateDeliveryLocation,
                                    onOpenFood = {
                                        if (foodSearchQuery.isNotBlank()) {
                                            viewModel.updateFoodSelectedCategory("All")
                                        }
                                        navigateTopLevel(FoodDirectoryRoute)
                                    },
                                    onOpenFoodWithCategory = { category ->
                                        viewModel.prepareFoodDirectoryFilter(query = "", category = category)
                                        navigateTopLevel(FoodDirectoryRoute)
                                    },
                                    onOpenHotel = { hotelId -> navController.navigate(HotelDetailRoute(hotelId)) },
                                    onToggleFavorite = viewModel::toggleHotelFavorite,
                                    onOpenMarket = { navController.navigate(MarketRoute) },
                                    onOpenMove = { navigateTopLevel(MoveRoute) },
                                    onOpenCart = { navigateTopLevel(CartRoute) },
                                    onOpenProfile = { navigateTopLevel(ProfileRoute) },
                                    onOpenOrderHistory = { navController.navigate(OrderHistoryRoute) },
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    onAddToCart = viewModel::addToCart,
                                    onConfirmDelivered = viewModel::confirmOrderDelivered,
                                    onUpdateNotificationPreferences = viewModel::updateNotificationPreferences,
                                    onSendTestDealAlert = viewModel::sendTestDealAlert
                                )
                            }

                            composable<FoodDirectoryRoute> {
                                FoodDirectoryScreen(
                                    hotels = hotels,
                                    isCatalogLoading = isCatalogLoading,
                                    isOnline = isOnline,
                                    cacheMetadata = cacheMetadata,
                                    initialQuery = foodSearchQuery,
                                    initialCategory = foodSelectedCategory,
                                    onQueryChange = viewModel::updateFoodSearchQuery,
                                    onCategoryChange = viewModel::updateFoodSelectedCategory,
                                    onRefreshCache = viewModel::refreshOfflineCache,
                                    onBack = { navController.popBackStack() },
                                    onSelectHotel = { hotelId -> navController.navigate(HotelDetailRoute(hotelId)) },
                                    onAddToCart = viewModel::addToCart,
                                    onToggleFavorite = viewModel::toggleHotelFavorite,
                                    onOpenMarket = { navController.navigate(MarketRoute) }
                                )
                            }

                            composable<HotelDetailRoute> { entry ->
                                val route = entry.toRoute<HotelDetailRoute>()
                                val hotel = hotels.firstOrNull { it.hotel.id == route.hotelId }
                                val hotelReviews = reviews.filter { it.hotelId == route.hotelId }
                                HotelDetailScreen(
                                    hotelWithItems = hotel,
                                    reviews = hotelReviews,
                                    isCatalogLoading = isCatalogLoading,
                                    isSignedIn = profile.isSignedIn,
                                    userEmail = profile.email,
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = viewModel::addToCart,
                                    onToggleFavorite = viewModel::toggleHotelFavorite,
                                    onSubmitReview = viewModel::submitHotelReview,
                                    onOpenAuth = { navController.navigate(AuthRoute) }
                                )
                            }

                            composable<MarketRoute> {
                                MarketScreen(
                                    onBack = { navController.popBackStack() },
                                    onSubmitScoutRequest = { shop, itemRequest, budgetKsh, notes ->
                                        tripViewModel.createScoutTripRequest(
                                            shop = shop,
                                            itemRequest = itemRequest,
                                            destination = profile.defaultLocation,
                                            budgetKsh = budgetKsh,
                                            notes = notes,
                                            contactPhone = profile.phone,
                                            addToCart = viewModel::addToCart
                                        )
                                    }
                                )
                            }

                            composable<MoveRoute> {
                                MoveScreen(
                                    tripState = tripState,
                                    onBack = { navController.popBackStack() },
                                    onUpdatePickup = tripViewModel::updatePickupLocation,
                                    onUpdateDestination = tripViewModel::updateDestination,
                                    onSwapRoute = tripViewModel::swapRouteLocations,
                                    onSetScheduledMode = tripViewModel::setScheduledMode,
                                    onUpdateScheduledDate = tripViewModel::updateScheduledDate,
                                    onUpdateScheduledTimeWindow = tripViewModel::updateScheduledTimeWindow,
                                    onUpdateServiceType = tripViewModel::updateServiceType,
                                    onUpdateCategory = tripViewModel::updateItemCategory,
                                    onUpdateDescription = tripViewModel::updateItemDescription,
                                    onAppendQuickNote = tripViewModel::appendQuickNote,
                                    onUpdatePricingMode = tripViewModel::updatePricingMode,
                                    onUpdateZoneIndex = tripViewModel::updateZoneIndex,
                                    onUpdateDistanceKm = tripViewModel::updateDistanceKm,
                                    onToggleBulky = tripViewModel::toggleBulky,
                                    onUpdatePriority = tripViewModel::updatePriority,
                                    onUpdateContactPhone = tripViewModel::updateContactPhone,
                                    onSubmitViaWhatsApp = {
                                        tripViewModel.submitTripViaWhatsApp(
                                            customerName = profile.name,
                                            onWhatsAppMessageReady = { msg ->
                                                launchWhatsAppMessage(
                                                    context = context,
                                                    messageText = msg,
                                                    onMissingWhatsApp = viewModel::notifyUser
                                                )
                                            }
                                        )
                                    },
                                    onSubmitTripRequest = { addToBag ->
                                        tripViewModel.createTripRequest(
                                            addToCart = if (addToBag) viewModel::addToCart else null
                                        )
                                    },
                                    onSetStatusFilter = tripViewModel::setStatusFilter,
                                    onSetServiceTypeFilter = tripViewModel::setServiceTypeFilter,
                                    onUpdateTripStatus = { id, status ->
                                        tripViewModel.updateTripStatus(id, status)
                                    },
                                    onDeleteTripRequest = tripViewModel::deleteTripRequest,
                                    onSendSavedTripWhatsApp = { trip ->
                                        val msg = tripViewModel.buildWhatsAppMessageForTrip(
                                            trip = trip,
                                            customerName = profile.name
                                        )
                                        launchWhatsAppMessage(
                                            context = context,
                                            messageText = msg,
                                            onMissingWhatsApp = viewModel::notifyUser
                                        )
                                    }
                                )
                            }

                            composable<CartRoute> {
                                CartScreen(
                                    pricingState = cartPricing,
                                    profile = profile,
                                    onBack = { navigateTopLevel(HomeRoute) },
                                    onUpdateQty = viewModel::updateCartQuantity,
                                    onToggleRedeemRewards = viewModel::setRedeemRewards,
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    onShowMessage = viewModel::notifyUser,
                                    onPlaceOrder = viewModel::placeOrder
                                )
                            }

                            composable<ProfileRoute> {
                                ProfileScreen(
                                    profile = profile,
                                    orders = currentUserOrders,
                                    referrals = referrals,
                                    isAdminEmailAuthorized = isAdminEmailAuthorized,
                                    adminSecurity = adminSecurity,
                                    themeMode = themeMode,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onBack = { navigateTopLevel(HomeRoute) },
                                    onSaveDetails = viewModel::saveProfileDetails,
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    onSignOut = viewModel::signOutStudent,
                                    onConfirmDelivered = viewModel::confirmOrderDelivered,
                                    onReorderOrder = { pastOrder ->
                                        viewModel.reorderPastOrder(pastOrder)
                                        navigateTopLevel(CartRoute)
                                    },
                                    onOpenOrderHistory = { navController.navigate(OrderHistoryRoute) },
                                    onUpdateNotificationPreferences = viewModel::updateNotificationPreferences,
                                    onSendTestDealAlert = viewModel::sendTestDealAlert,
                                    onGenerateOneTimeAdminPassword = viewModel::generateOneTimeAdminPassword,
                                    onVerifyAdminPassword = viewModel::verifyAdminPassword,
                                    onConfigureInitialAdminPassword = viewModel::configureInitialAdminPassword,
                                    onRotateAdminPassword = viewModel::rotateAdminPassword,
                                    onOpenAdmin = { navController.navigate(AdminRoute) },
                                    onReplayOnboarding = viewModel::replayOnboarding
                                )
                            }

                            composable<OrderHistoryRoute> {
                                OrderHistoryScreen(
                                    profile = profile,
                                    orders = orders,
                                    isOrdersLoading = isOrdersLoading,
                                    isOnline = isOnline,
                                    cacheMetadata = cacheMetadata,
                                    onRefreshCache = viewModel::refreshOfflineCache,
                                    onBack = { navController.popBackStack() },
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    onConfirmDelivered = viewModel::confirmOrderDelivered,
                                    onReorderOrder = { pastOrder ->
                                        viewModel.reorderPastOrder(pastOrder)
                                        navigateTopLevel(CartRoute)
                                    }
                                )
                            }

                            composable<AuthRoute> {
                                AuthScreen(
                                    onBack = { navController.popBackStack() },
                                    onSignIn = viewModel::signInStudent,
                                    onCreateAccount = viewModel::createStudentAccount,
                                    onLookupQuestions = viewModel::lookupSecurityQuestions,
                                    onResetWithQuestions = viewModel::verifySecurityQuestionsAndResetPassword,
                                    onRequestAdminReset = viewModel::requestAdminPasswordReset
                                )
                            }

                            composable<AdminRoute> {
                                AdminScreen(
                                    isAdminEmailAuthorized = isAdminEmailAuthorized,
                                    isAdminUnlocked = isAdminUnlocked,
                                    adminSecurity = adminSecurity,
                                    hotels = adminHotels,
                                    orders = orders,
                                    tripRequests = tripState.allTrips,
                                    studentAccounts = studentAccounts,
                                    passwordResetRequests = passwordResetRequests,
                                    onExit = {
                                        viewModel.lockAdminSession()
                                        navController.popBackStack()
                                    },
                                    onLockAdmin = viewModel::lockAdminSession,
                                    onUpdatePasswordInDashboard = viewModel::updateAdminPasswordInDashboard,
                                    onAddHotel = viewModel::addHotel,
                                    onToggleHotelBan = viewModel::toggleHotelBan,
                                    onSaveMenuItem = viewModel::saveMenuItem,
                                    onToggleMealAvailability = viewModel::toggleMealAvailability,
                                    onModifyMealPrice = viewModel::modifyMealPrice,
                                    onToggleMealFeatured = viewModel::toggleMealFeatured,
                                    onDeleteMenuItem = viewModel::deleteMenuItem,
                                    onUpdateOrderStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                                    onUpdateTripStatus = { id, status -> tripViewModel.updateTripStatus(id, status) },
                                    onDeleteTripRequest = tripViewModel::deleteTripRequest,
                                    onBroadcastDeal = viewModel::broadcastDealNotification,
                                    onResetStudentPassword = viewModel::adminResetStudentPassword,
                                    onDismissResetRequest = viewModel::dismissPasswordResetRequest
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = useRail && !isTopBarHidden && cartPricing.count > 0 && !isCartRoute
                        ) {
                            FloatingCartBar(
                                count = cartPricing.count,
                                totalKsh = cartPricing.grandTotalKsh,
                                onClick = { navigateTopLevel(CartRoute) },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = profileReady && !splashVisible && !profile.hasCompletedOnboarding,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            OnboardingTutorialOverlay(
                onComplete = viewModel::completeOnboarding,
                onJumpToOrderHistory = {
                    viewModel.completeOnboarding()
                    navController.navigate(OrderHistoryRoute)
                },
                onJumpToProfileReferrals = {
                    viewModel.completeOnboarding()
                    navigateTopLevel(ProfileRoute)
                }
            )
        }

        AnimatedVisibility(
            visible = splashVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            BellisSplashOverlay(
                profile = profile,
                profileReady = profileReady,
                greetingSeed = splashGreetingSeed,
                onContinue = viewModel::dismissSplash
            )
        }
    }
}

@Composable
private fun FloatingCartBar(
    count: Int,
    totalKsh: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BellisTheme.colors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.surface,
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.5.dp, BellisGold),
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .testTag("floating_checkout_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.goldSoft,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBag,
                            contentDescription = null,
                            tint = colors.goldInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = "$count item${if (count > 1) "s" else ""} · KES $totalKsh",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = BellisGold
            ) {
                Text(
                    text = "Checkout →",
                    style = MaterialTheme.typography.labelLarge,
                    color = BellisDarkText,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}
