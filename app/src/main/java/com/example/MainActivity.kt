package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.ui.components.BellisSplashOverlay
import com.example.ui.components.WelcomeBanner
import com.example.ui.navigation.AdminRoute
import com.example.ui.navigation.AuthRoute
import com.example.ui.navigation.CartRoute
import com.example.ui.navigation.FoodDirectoryRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.HotelDetailRoute
import com.example.ui.navigation.MarketRoute
import com.example.ui.navigation.MoveRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.FoodDirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HotelDetailScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.MoveScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTripsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BellisTripsTheme {
                BellisTripsAppRoot()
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
fun BellisTripsAppRoot(viewModel: BellisViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val hotels by viewModel.hotels.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val cartPricing by viewModel.cartPricing.collectAsStateWithLifecycle()
    val splashVisible by viewModel.splashVisible.collectAsStateWithLifecycle()
    val welcomeVisible by viewModel.welcomeBannerVisible.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { msg ->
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

    val isTopBarHidden = currentDestination?.hasRoute<AdminRoute>() == true ||
        currentDestination?.hasRoute<AuthRoute>() == true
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
            .background(BellisBlack)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = BellisBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !isTopBarHidden) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (cartPricing.count > 0 && !isCartRoute) {
                            FloatingCartBar(
                                count = cartPricing.count,
                                totalKsh = cartPricing.grandTotalKsh,
                                onClick = { navigateTopLevel(CartRoute) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            color = Color(0xFF111311).copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                contentColor = BellisTextPrimary,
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
                                        ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
                                        else -> false
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = {
                                            if (item.route == CartRoute && cartPricing.count > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(containerColor = BellisGold, contentColor = BellisPureBlack) {
                                                            Text("${cartPricing.count}")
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
                                        label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = BellisPureBlack,
                                            selectedTextColor = BellisGold,
                                            indicatorColor = BellisGold,
                                            unselectedIconColor = BellisTextMuted,
                                            unselectedTextColor = BellisTextMuted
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
                        containerColor = Color(0xFF111311),
                        contentColor = BellisTextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navItems.forEach { item ->
                            val selected = when (item.route) {
                                HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                FoodDirectoryRoute -> currentDestination?.hasRoute<FoodDirectoryRoute>() == true
                                MoveRoute -> currentDestination?.hasRoute<MoveRoute>() == true
                                CartRoute -> currentDestination?.hasRoute<CartRoute>() == true
                                ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BellisPureBlack,
                                    selectedTextColor = BellisGold,
                                    indicatorColor = BellisGold,
                                    unselectedIconColor = BellisTextMuted,
                                    unselectedTextColor = BellisTextMuted
                                ),
                                modifier = Modifier.testTag("${item.tag}_rail")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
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
                    ) {
                        AnimatedVisibility(visible = welcomeVisible && !isTopBarHidden) {
                            WelcomeBanner(
                                text = stringResource(id = R.string.welcome_banner),
                                onDismiss = viewModel::dismissWelcomeBanner
                            )
                        }

                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    hotels = hotels,
                                    selectedLocation = profile.defaultLocation,
                                    bellisPoints = profile.bellisPoints,
                                    hasOrderedBefore = profile.hasOrderedBefore,
                                    cartCount = cartPricing.count,
                                    onSelectLocation = viewModel::updateDeliveryLocation,
                                    onOpenFood = { navigateTopLevel(FoodDirectoryRoute) },
                                    onOpenHotel = { hotelId -> navController.navigate(HotelDetailRoute(hotelId)) },
                                    onOpenMarket = { navController.navigate(MarketRoute) },
                                    onOpenMove = { navigateTopLevel(MoveRoute) },
                                    onOpenCart = { navigateTopLevel(CartRoute) },
                                    onOpenProfile = { navigateTopLevel(ProfileRoute) }
                                )
                            }

                            composable<FoodDirectoryRoute> {
                                FoodDirectoryScreen(
                                    hotels = hotels,
                                    onBack = { navController.popBackStack() },
                                    onSelectHotel = { hotelId -> navController.navigate(HotelDetailRoute(hotelId)) },
                                    onOpenMarket = { navController.navigate(MarketRoute) }
                                )
                            }

                            composable<HotelDetailRoute> { entry ->
                                val route = entry.toRoute<HotelDetailRoute>()
                                val hotel = hotels.firstOrNull { it.hotel.id == route.hotelId }
                                HotelDetailScreen(
                                    hotelWithItems = hotel,
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = viewModel::addToCart
                                )
                            }

                            composable<MarketRoute> {
                                MarketScreen(
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = viewModel::addToCart
                                )
                            }

                            composable<MoveRoute> {
                                MoveScreen(
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = viewModel::addToCart
                                )
                            }

                            composable<CartRoute> {
                                CartScreen(
                                    pricingState = cartPricing,
                                    profile = profile,
                                    onBack = { navigateTopLevel(HomeRoute) },
                                    onUpdateQty = viewModel::updateCartQuantity,
                                    onToggleRedeemRewards = viewModel::setRedeemRewards,
                                    onPlaceOrder = viewModel::placeOrder
                                )
                            }

                            composable<ProfileRoute> {
                                ProfileScreen(
                                    profile = profile,
                                    orders = orders,
                                    onBack = { navigateTopLevel(HomeRoute) },
                                    onSaveDetails = viewModel::saveProfileDetails,
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    onSignOut = viewModel::signOutStudent,
                                    onUnlockAdmin = viewModel::unlockAdmin,
                                    onOpenAdmin = { navController.navigate(AdminRoute) }
                                )
                            }

                            composable<AuthRoute> {
                                AuthScreen(
                                    onBack = { navController.popBackStack() },
                                    onSignIn = viewModel::signInStudent,
                                    onCreateAccount = viewModel::createStudentAccount
                                )
                            }

                            composable<AdminRoute> {
                                AdminScreen(
                                    hotels = hotels,
                                    orders = orders,
                                    onExit = { navController.popBackStack() },
                                    onSaveMenuItem = viewModel::saveMenuItem,
                                    onDeleteMenuItem = viewModel::deleteMenuItem,
                                    onUpdateOrderStatus = { id, status -> viewModel.updateOrderStatus(id, status) }
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = splashVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            BellisSplashOverlay()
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF18180E),
        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("floating_checkout_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = BellisGold, modifier = Modifier.size(20.dp))
                Text(
                    text = "$count item${if (count > 1) "s" else ""} · KES $totalKsh",
                    style = MaterialTheme.typography.titleMedium,
                    color = BellisTextPrimary
                )
            }
            Surface(shape = CircleShape, color = BellisGold) {
                Text(
                    text = "Checkout →",
                    style = MaterialTheme.typography.labelLarge,
                    color = BellisPureBlack,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
