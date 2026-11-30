package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminAuthOutcome
import com.example.data.local.AdminSecurityEntity
import com.example.data.local.BellisDatabase
import com.example.data.local.BellisRepository
import com.example.data.local.HotelReviewEntity
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.NetworkConnectivityObserver
import com.example.data.local.OfflineCacheMetadataEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PasswordResetRequestEntity
import com.example.data.local.ReferralEntity
import com.example.data.local.StudentAccountEntity
import com.example.data.local.UserProfileEntity
import com.example.domain.CartItem
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import com.example.notifications.BellisNotificationManager
import com.example.security.AdminSecurityHelper
import com.example.ui.theme.BellisThemeMode
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartPricingState(
    val cart: List<CartItem> = emptyList(),
    val count: Int = 0,
    val subtotalKsh: Int = 0,
    val originalDeliveryFeeKsh: Int = 40,
    val firstOrderDiscountKsh: Int = 0,
    val rewardsDiscountKsh: Int = 0,
    val finalDeliveryFeeKsh: Int = 40,
    val grandTotalKsh: Int = 0,
    val redeemRewards: Boolean = false
)

class BellisViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BellisRepository(BellisDatabase.getInstance(application).bellisDao())
    private val prefs = application.getSharedPreferences("bellis_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        BellisThemeMode.fromStorage(prefs.getString("bellis_theme_mode", BellisThemeMode.SYSTEM.storageValue))
    )
    val themeMode: StateFlow<BellisThemeMode> = _themeMode.asStateFlow()

    private val _splashVisible = MutableStateFlow(true)
    val splashVisible: StateFlow<Boolean> = _splashVisible.asStateFlow()

    private val _profileReady = MutableStateFlow(false)
    val profileReady: StateFlow<Boolean> = _profileReady.asStateFlow()

    private val _welcomeBannerVisible = MutableStateFlow(true)
    val welcomeBannerVisible: StateFlow<Boolean> = _welcomeBannerVisible.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    private val _redeemRewards = MutableStateFlow(false)
    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder: StateFlow<Boolean> = _isPlacingOrder.asStateFlow()

    private val _isCatalogLoading = MutableStateFlow(true)
    val isCatalogLoading: StateFlow<Boolean> = _isCatalogLoading.asStateFlow()

    private val _isOrdersLoading = MutableStateFlow(true)
    val isOrdersLoading: StateFlow<Boolean> = _isOrdersLoading.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages = _toastMessages.asSharedFlow()

    private val _foodSearchQuery = MutableStateFlow("")
    val foodSearchQuery: StateFlow<String> = _foodSearchQuery.asStateFlow()

    private val _foodSelectedCategory = MutableStateFlow("All")
    val foodSelectedCategory: StateFlow<String> = _foodSelectedCategory.asStateFlow()

    val isOnline: StateFlow<Boolean> = NetworkConnectivityObserver.observeIsOnline(application)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val cacheMetadata: StateFlow<OfflineCacheMetadataEntity> = repository.cacheMetadata
        .map { it ?: OfflineCacheMetadataEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OfflineCacheMetadataEntity())

    // Unfiltered catalog for Admin Dashboard (includes banned hotels & unavailable meals)
    val adminHotels: StateFlow<List<HotelWithMenuItems>> = repository.hotelsWithItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Student-facing catalog (excludes banned hotels & disabled/banned meals)
    val hotels: StateFlow<List<HotelWithMenuItems>> = repository.hotelsWithItems
        .map { list ->
            list.filter { !it.hotel.isBanned }
                .map { entry -> entry.copy(items = entry.items.filter { it.available }) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviews: StateFlow<List<HotelReviewEntity>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfileEntity> = repository.profile
        .combine(MutableStateFlow(Unit)) { entity, _ -> entity ?: UserProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val referrals: StateFlow<List<ReferralEntity>> = combine(
        repository.referrals,
        profile
    ) { allReferrals, user ->
        if (!user.isSignedIn || user.email.isBlank()) emptyList()
        else allReferrals.filter { it.referrerEmail.equals(user.email, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _splashGreetingSeed = MutableStateFlow(Random.nextInt(0, 10_000))
    val splashGreetingSeed: StateFlow<Int> = _splashGreetingSeed.asStateFlow()

    val isAdminEmailAuthorized: StateFlow<Boolean> = profile
        .map { it.isSignedIn && AdminSecurityHelper.isAdminEmail(it.email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val adminSecurity: StateFlow<AdminSecurityEntity> = repository.adminSecurity
        .map { it ?: AdminSecurityEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminSecurityEntity())

    val studentAccounts: StateFlow<List<StudentAccountEntity>> = combine(
        repository.studentAccounts,
        isAdminEmailAuthorized,
        _isAdminUnlocked
    ) { list, authorized, unlocked ->
        if (authorized && unlocked) list else emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val passwordResetRequests: StateFlow<List<PasswordResetRequestEntity>> = combine(
        repository.passwordResetRequests,
        isAdminEmailAuthorized,
        _isAdminUnlocked
    ) { list, authorized, unlocked ->
        if (authorized && unlocked) list else emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartPricing: StateFlow<CartPricingState> = combine(
        _cart,
        _redeemRewards,
        profile
    ) { items, redeem, user ->
        val subtotal = items.sumOf { it.priceKsh * it.qty }
        val baseFee = PricingEngine.deliveryFeeForLocation(user.defaultLocation)
        val firstOrderDisc = if (user.isSignedIn) {
            PricingEngine.firstOrderDiscount(
                hasOrderedBefore = user.hasOrderedBefore,
                cartNotEmpty = items.isNotEmpty(),
                deliveryFee = baseFee
            )
        } else {
            0
        }
        val effectiveRedeem = user.isSignedIn && redeem && user.bellisPoints >= 40
        val rewardsDisc = if (user.isSignedIn) {
            PricingEngine.rewardsDiscount(
                redeemRewards = effectiveRedeem,
                bellisPoints = user.bellisPoints,
                deliveryFee = baseFee,
                firstOrderDiscount = firstOrderDisc
            )
        } else {
            0
        }
        val discountedFee = (baseFee - firstOrderDisc - rewardsDisc).coerceAtLeast(0)
        val total = subtotal + if (items.isNotEmpty()) discountedFee else 0
        CartPricingState(
            cart = items,
            count = items.sumOf { it.qty },
            subtotalKsh = subtotal,
            originalDeliveryFeeKsh = baseFee,
            firstOrderDiscountKsh = firstOrderDisc,
            rewardsDiscountKsh = rewardsDisc,
            finalDeliveryFeeKsh = discountedFee,
            grandTotalKsh = total,
            redeemRewards = effectiveRedeem
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartPricingState())

    init {
        BellisNotificationManager.ensureChannels(application)
        viewModelScope.launch {
            repository.initializeSeedData()
            val savedProfile = repository.profile.firstOrNull()
            _profileReady.value = true
            if (savedProfile == null || savedProfile.mealRemindersEnabled || savedProfile.dealAlertsEnabled) {
                BellisNotificationManager.schedulePeriodicReminders(getApplication())
            }
            repository.hotelsWithItems.firstOrNull()
            _isCatalogLoading.value = false
        }
        viewModelScope.launch {
            repository.orders.firstOrNull()
            _isOrdersLoading.value = false
        }
        viewModelScope.launch {
            profile.collect { user ->
                if (!user.isSignedIn || !AdminSecurityHelper.isAdminEmail(user.email)) {
                    _isAdminUnlocked.value = false
                }
            }
        }
        viewModelScope.launch {
            delay(2500)
            _splashVisible.value = false
        }
        viewModelScope.launch {
            delay(7000)
            _welcomeBannerVisible.value = false
        }
    }

    fun dismissSplash() {
        _splashVisible.value = false
    }

    fun setThemeMode(mode: BellisThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("bellis_theme_mode", mode.storageValue).apply()
        val label = when (mode) {
            BellisThemeMode.SYSTEM -> "Following system appearance"
            BellisThemeMode.LIGHT -> "Switched to Light Mode"
            BellisThemeMode.DARK -> "Switched to Dark Mode"
        }
        _toastMessages.tryEmit(label)
    }

    fun toggleLightDark(isCurrentlyDark: Boolean) {
        setThemeMode(if (isCurrentlyDark) BellisThemeMode.LIGHT else BellisThemeMode.DARK)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(true)
        }
    }

    fun replayOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(false)
        }
    }

    fun dismissWelcomeBanner() {
        _welcomeBannerVisible.value = false
    }

    fun updateFoodSearchQuery(query: String) {
        _foodSearchQuery.value = query
    }

    fun updateFoodSelectedCategory(category: String) {
        _foodSelectedCategory.value = category
    }

    fun prepareFoodDirectoryFilter(query: String = "", category: String = "All") {
        _foodSearchQuery.value = query
        _foodSelectedCategory.value = category
    }

    fun addToCart(item: CartItem) {
        val current = _cart.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == item.id }
        if (existingIdx >= 0) {
            val existing = current[existingIdx]
            current[existingIdx] = existing.copy(qty = (existing.qty + item.qty).coerceAtMost(20))
        } else {
            current.add(item)
        }
        _cart.value = current
        val detail = item.hotel?.let { "$it · KES ${item.priceKsh}" } ?: "Ready for checkout"
        _toastMessages.tryEmit("${item.name} added to your trip bag ($detail)")
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        _cart.value = _cart.value.mapNotNull { item ->
            if (item.id != itemId) item
            else {
                val nextQty = item.qty + delta
                if (nextQty <= 0) null else item.copy(qty = nextQty.coerceAtMost(20))
            }
        }
    }

    fun setRedeemRewards(redeem: Boolean) {
        val user = profile.value
        if (redeem && !user.isSignedIn) {
            _redeemRewards.value = false
            _toastMessages.tryEmit("Sign in with an account to redeem Bellis Points.")
            return
        }
        if (redeem && user.bellisPoints < 40) {
            _redeemRewards.value = false
            _toastMessages.tryEmit("You need at least 40 Bellis Points to redeem free delivery.")
            return
        }
        _redeemRewards.value = redeem
    }

    fun clearCart() {
        _cart.value = emptyList()
        _redeemRewards.value = false
    }

    fun updateDeliveryLocation(location: String) {
        viewModelScope.launch {
            repository.updateDefaultLocation(location)
        }
    }

    fun saveProfileDetails(name: String, phone: String, location: String) {
        viewModelScope.launch {
            repository.updateProfileDetails(name, phone, location)
            _toastMessages.tryEmit("Delivery details saved")
        }
    }

    fun refreshOfflineCache() {
        viewModelScope.launch {
            repository.refreshOfflineCacheMetadata()
            val meta = repository.cacheMetadata.firstOrNull()
            val hotelsCount = meta?.cachedHotelCount ?: hotels.value.size
            val ordersCount = meta?.cachedOrderCount ?: orders.value.size
            _toastMessages.tryEmit("Offline cache synced ($hotelsCount hotels, $ordersCount orders ready offline)")
        }
    }

    suspend fun signInStudent(email: String, password: String): Result<Boolean> {
        _isAdminUnlocked.value = false
        val result = repository.signInStudent(email, password)
        result.onSuccess { mustChangePassword ->
            if (mustChangePassword) {
                _toastMessages.tryEmit("Signed in with temporary admin reset password — update it via Forgot Password anytime.")
            } else {
                _toastMessages.tryEmit("Signed in! Earn +5 Bellis Points on every completed delivery.")
            }
        }
        return result
    }

    suspend fun createStudentAccount(
        name: String,
        whatsapp: String,
        campus: String,
        yearOfStudy: String,
        email: String,
        password: String,
        question1: String,
        answer1: String,
        question2: String,
        answer2: String,
        referralCodeInput: String = ""
    ): Result<String> {
        _isAdminUnlocked.value = false
        val result = repository.createStudentAccount(
            name = name,
            whatsapp = whatsapp,
            campus = campus,
            yearOfStudy = yearOfStudy,
            email = email,
            password = password,
            question1 = question1,
            answer1 = answer1,
            question2 = question2,
            answer2 = answer2,
            inviteCodeInput = referralCodeInput
        )
        result.onSuccess { msg ->
            _toastMessages.tryEmit(msg)
        }
        return result
    }

    suspend fun lookupSecurityQuestions(email: String): Result<Pair<String, String>> {
        return repository.lookupSecurityQuestions(email)
    }

    suspend fun verifySecurityQuestionsAndResetPassword(
        email: String,
        answer1: String,
        answer2: String,
        newPassword: String
    ): Result<String> {
        val result = repository.verifySecurityQuestionsAndResetPassword(
            email = email,
            answer1 = answer1,
            answer2 = answer2,
            newPassword = newPassword
        )
        result.onSuccess { msg -> _toastMessages.tryEmit(msg) }
        return result
    }

    suspend fun requestAdminPasswordReset(
        email: String,
        verificationNote: String
    ): Result<String> {
        val result = repository.requestAdminPasswordReset(email, verificationNote)
        result.onSuccess { msg -> _toastMessages.tryEmit(msg) }
        return result
    }

    suspend fun adminResetStudentPassword(
        requestId: Long?,
        targetEmail: String,
        customTemporaryPassword: String,
        identityConfirmed: Boolean
    ): Result<String> {
        if (!isAdminAuthorizedForMutation()) {
            return Result.failure(IllegalStateException("Admin authentication required."))
        }
        val result = repository.adminResetStudentPassword(
            requestId = requestId,
            targetEmail = targetEmail,
            customTemporaryPassword = customTemporaryPassword,
            identityConfirmed = identityConfirmed
        )
        result.onSuccess {
            _toastMessages.tryEmit("Temporary password issued for $targetEmail!")
        }
        return result
    }

    fun dismissPasswordResetRequest(request: PasswordResetRequestEntity) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            repository.dismissPasswordResetRequest(request)
            _toastMessages.tryEmit("Reset request dismissed.")
        }
    }

    fun signOutStudent() {
        viewModelScope.launch {
            _redeemRewards.value = false
            _isAdminUnlocked.value = false
            repository.signOutStudent()
            _toastMessages.tryEmit("Signed out. Rewards & ratings are paused until you sign back in.")
        }
    }

    suspend fun generateOneTimeAdminPassword(): Result<String> {
        return repository.generateOneTimeAdminPassword()
    }

    suspend fun verifyAdminPassword(password: String): AdminAuthOutcome {
        val outcome = repository.verifyAdminPassword(password)
        _isAdminUnlocked.value = outcome is AdminAuthOutcome.Authorized
        return outcome
    }

    suspend fun configureInitialAdminPassword(newPassword: String): AdminAuthOutcome {
        val outcome = repository.configureInitialAdminPassword(newPassword)
        if (outcome is AdminAuthOutcome.Authorized) {
            _isAdminUnlocked.value = true
            _toastMessages.tryEmit("Admin security configured. Password valid for 7 days.")
        }
        return outcome
    }

    suspend fun rotateAdminPassword(currentPassword: String, newPassword: String): AdminAuthOutcome {
        val outcome = repository.rotateAdminPassword(
            currentPassword = currentPassword,
            newPassword = newPassword,
            allowOtpBypassFromDashboard = false
        )
        if (outcome is AdminAuthOutcome.Authorized) {
            _isAdminUnlocked.value = true
            _toastMessages.tryEmit("Admin password rotated! Valid for the next 7 days.")
        }
        return outcome
    }

    suspend fun updateAdminPasswordInDashboard(currentPassword: String, newPassword: String): AdminAuthOutcome {
        if (!isAdminAuthorizedForMutation()) return AdminAuthOutcome.UnauthorizedUser
        val outcome = repository.rotateAdminPassword(
            currentPassword = currentPassword,
            newPassword = newPassword,
            allowOtpBypassFromDashboard = true
        )
        if (outcome is AdminAuthOutcome.Authorized) {
            _isAdminUnlocked.value = true
            _toastMessages.tryEmit("Custom admin password saved! Active for the next 7 days.")
        }
        return outcome
    }

    fun lockAdminSession() {
        _isAdminUnlocked.value = false
    }

    fun toggleHotelFavorite(hotelId: Long, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val next = !currentlyFavorite
            repository.toggleHotelFavorite(hotelId, next)
            _toastMessages.tryEmit(if (next) "Saved to favorite kitchens" else "Removed from favorites")
        }
    }

    fun addHotel(
        name: String,
        category: String,
        area: String,
        deliveryTime: String,
        priceRange: String,
        customImageUri: String?
    ) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            repository.addHotel(name, category, area, deliveryTime, priceRange, customImageUri)
                .onSuccess {
                    repository.refreshOfflineCacheMetadata()
                    _toastMessages.tryEmit(it)
                }
                .onFailure { _toastMessages.tryEmit(it.message ?: "Unable to add hotel.") }
        }
    }

    fun toggleHotelBan(hotelId: Long, hotelName: String, currentlyBanned: Boolean) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            val nextBanned = !currentlyBanned
            repository.setHotelBanned(hotelId, nextBanned)
            repository.refreshOfflineCacheMetadata()
            _toastMessages.tryEmit(
                if (nextBanned) "$hotelName has been banned from student catalog."
                else "$hotelName restored to student catalog."
            )
        }
    }

    fun toggleMealAvailability(itemId: Long, itemName: String, currentlyAvailable: Boolean) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            val nextAvailable = !currentlyAvailable
            repository.setMenuItemAvailability(itemId, nextAvailable)
            repository.refreshOfflineCacheMetadata()
            _toastMessages.tryEmit(
                if (nextAvailable) "$itemName is now available."
                else "$itemName has been banned/hidden from menus."
            )
        }
    }

    fun modifyMealPrice(itemId: Long, itemName: String, newPriceKsh: Int) {
        if (!isAdminAuthorizedForMutation()) return
        if (newPriceKsh < 0) return
        viewModelScope.launch {
            repository.updateMenuItemPrice(itemId, newPriceKsh)
            repository.refreshOfflineCacheMetadata()
            _toastMessages.tryEmit("$itemName price updated to KES $newPriceKsh")
        }
    }

    fun toggleMealFeatured(itemId: Long, itemName: String, currentlyFeatured: Boolean) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            val nextFeatured = !currentlyFeatured
            repository.setMenuItemFeatured(itemId, nextFeatured)
            _toastMessages.tryEmit(
                if (nextFeatured) "$itemName highlighted in Student Budget Picks"
                else "$itemName removed from Featured Picks"
            )
        }
    }

    private fun isAdminAuthorizedForMutation(): Boolean {
        val authorized = isAdminEmailAuthorized.value && _isAdminUnlocked.value
        if (!authorized) {
            _toastMessages.tryEmit("Admin authentication required.")
        }
        return authorized
    }

    fun submitHotelReview(
        hotelId: Long,
        hotelName: String,
        stars: Int,
        comment: String
    ) {
        if (!profile.value.isSignedIn || profile.value.email.isBlank()) {
            _toastMessages.tryEmit("Sign in with an account to rate hotels.")
            return
        }
        viewModelScope.launch {
            val result = repository.submitHotelReview(hotelId, hotelName, stars, comment)
            result.onSuccess { message ->
                _toastMessages.tryEmit(message)
            }.onFailure { err ->
                _toastMessages.tryEmit(err.message ?: "Unable to save rating.")
            }
        }
    }

    fun notifyUser(message: String) {
        _toastMessages.tryEmit(message)
    }

    fun placeOrder(
        paymentMethod: PaymentMethod,
        customerName: String,
        customerPhone: String,
        deliveryLocation: String,
        onWhatsAppMessageReady: (String) -> Unit
    ) {
        if (_isPlacingOrder.value) return
        val state = cartPricing.value
        if (state.cart.isEmpty()) return
        val currentProfile = profile.value
        val summaryLines = state.cart.joinToString(", ") { "${it.qty}x ${it.name}" }
        val orderType = if (state.cart.any { it.type == "errand" }) "request" else "food"
        val hotelSummary = state.cart.mapNotNull { it.hotel?.takeIf(String::isNotBlank) }.distinct().joinToString(", ")

        val whatsAppText = PricingEngine.buildWhatsAppOrderSummary(
            customerName = customerName,
            customerPhone = customerPhone,
            campusArea = currentProfile.defaultLocation,
            cart = state.cart,
            subtotalKsh = state.subtotalKsh,
            deliveryFeeKsh = state.finalDeliveryFeeKsh,
            grandTotalKsh = state.grandTotalKsh,
            payment = paymentMethod,
            location = deliveryLocation,
            firstOrderPromoApplied = state.firstOrderDiscountKsh > 0,
            rewardsRedeemed = state.rewardsDiscountKsh > 0,
            isSignedIn = currentProfile.isSignedIn
        )

        viewModelScope.launch {
            _isPlacingOrder.value = true
            try {
                repository.updateProfileDetails(
                    name = customerName,
                    phone = customerPhone,
                    location = deliveryLocation
                )
                repository.placeOrder(
                    order = OrderEntity(
                        orderType = orderType,
                        status = "todo",
                        itemsSummary = summaryLines,
                        subtotalKsh = state.subtotalKsh,
                        deliveryFeeKsh = state.finalDeliveryFeeKsh,
                        totalKsh = state.grandTotalKsh,
                        deliveryLocation = deliveryLocation.ifBlank { "Campus delivery" },
                        customerName = customerName.ifBlank { "Campus Customer" },
                        customerPhone = customerPhone,
                        paymentMethod = paymentMethod.label,
                        firstOrderDiscount = state.firstOrderDiscountKsh,
                        rewardsRedeemed = state.rewardsDiscountKsh > 0,
                        accountEmail = if (currentProfile.isSignedIn) currentProfile.email else "",
                        rewardAwarded = false,
                        hotelName = hotelSummary
                    ),
                    redeemRewards = currentProfile.isSignedIn && state.rewardsDiscountKsh > 0
                )
                _cart.value = emptyList()
                _redeemRewards.value = false
                val msg = if (currentProfile.isSignedIn) {
                    "Order placed! +5 Bellis Points will be credited upon delivery."
                } else {
                    "Order recorded! Opening WhatsApp summary."
                }
                _toastMessages.tryEmit(msg)
                onWhatsAppMessageReady(whatsAppText)
            } finally {
                _isPlacingOrder.value = false
            }
        }
    }

    fun confirmOrderDelivered(orderId: Long) {
        updateOrderStatus(orderId, "delivered", null)
    }

    fun reorderPastOrder(order: OrderEntity) {
        val currentHotels = hotels.value
        val parts = order.itemsSummary.split(",").map { it.trim() }.filter { it.isNotBlank() }
        var matchedCount = 0
        parts.forEach { token ->
            val match = Regex("^(\\d+)x\\s+(.+)$").find(token)
            val qty = match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 20) ?: 1
            val rawName = match?.groupValues?.getOrNull(2)?.trim() ?: token
            val targetHotel = currentHotels.firstOrNull { entry ->
                order.hotelName.isNotBlank() &&
                    order.hotelName.contains(entry.hotel.name, ignoreCase = true) &&
                    entry.items.any { it.name.equals(rawName, ignoreCase = true) }
            } ?: currentHotels.firstOrNull { entry ->
                entry.items.any { it.name.equals(rawName, ignoreCase = true) }
            }
            val menuItem = targetHotel?.items?.firstOrNull { it.name.equals(rawName, ignoreCase = true) }
            if (targetHotel != null && menuItem != null) {
                addToCart(
                    CartItem(
                        id = "${targetHotel.hotel.name}-${menuItem.name}",
                        name = menuItem.name,
                        hotel = targetHotel.hotel.name,
                        priceKsh = menuItem.priceKsh,
                        qty = qty,
                        type = "food"
                    )
                )
                matchedCount++
            }
        }
        if (matchedCount == 0) {
            _toastMessages.tryEmit("Items from BT-${order.id.toString().padStart(4, '0')} are currently unavailable; browse active menus instead.")
        } else {
            _toastMessages.tryEmit("Re-added $matchedCount item${if (matchedCount > 1) "s" else ""} from BT-${order.id.toString().padStart(4, '0')} to bag")
        }
    }

    fun saveMenuItem(
        editingItemId: Long?,
        hotelName: String,
        itemName: String,
        description: String,
        priceKsh: Int,
        category: String = "Mains",
        hotelImageUri: String? = null
    ) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            repository.saveMenuItem(
                editingItemId = editingItemId,
                hotelName = hotelName,
                itemName = itemName,
                description = description,
                priceKsh = priceKsh,
                category = category,
                hotelImageUri = hotelImageUri
            )
            repository.refreshOfflineCacheMetadata()
            _toastMessages.tryEmit(if (editingItemId != null) "Menu item updated" else "Menu item saved")
        }
    }

    fun deleteMenuItem(itemId: Long) {
        if (!isAdminAuthorizedForMutation()) return
        viewModelScope.launch {
            repository.deleteMenuItem(itemId)
            repository.refreshOfflineCacheMetadata()
            _toastMessages.tryEmit("Menu item removed")
        }
    }

    fun updateOrderStatus(orderId: Long, status: String, runner: String? = null) {
        viewModelScope.launch {
            val outcome = repository.updateOrderStatus(orderId, status, runner)
            val ref = "BT-${orderId.toString().padStart(4, '0')}"
            if (status in listOf("accepted", "picked_up", "delivered")) {
                BellisNotificationManager.showOrderStatusNotification(
                    context = getApplication(),
                    orderId = orderId,
                    statusLabel = status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    pointsAwarded = outcome.pointsAwarded
                )
            }
            val message = when {
                outcome.pointsAwarded > 0 && outcome.welcomeReferralBonus > 0 ->
                    "Order $ref delivered! +${outcome.pointsAwarded} pts + ${outcome.welcomeReferralBonus} referral welcome bonus! Friend earned +${outcome.referralBonusAwarded} pts."
                outcome.pointsAwarded > 0 ->
                    "Order $ref delivered! +${outcome.pointsAwarded} Bellis Points added to your account!"
                outcome.pointsRefunded > 0 ->
                    "Order $ref cancelled — ${outcome.pointsRefunded} redeemed points refunded."
                else -> "Order $ref -> ${status.replace('_', ' ')}"
            }
            _toastMessages.tryEmit(message)
        }
    }

    fun updateNotificationPreferences(mealReminders: Boolean, dealAlerts: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationPreferences(mealReminders, dealAlerts)
            if (mealReminders || dealAlerts) {
                BellisNotificationManager.schedulePeriodicReminders(getApplication())
            } else {
                BellisNotificationManager.cancelPeriodicReminders(getApplication())
            }
            _toastMessages.tryEmit("Notification preferences updated")
        }
    }

    fun sendTestDealAlert() {
        val sampleDeal = hotels.value
            .flatMap { entry -> entry.items.filter { it.priceKsh <= 100 }.map { entry.hotel.name to it } }
            .minByOrNull { it.second.priceKsh }
        val title = if (sampleDeal != null) {
            "Campus Deal · ${sampleDeal.second.name} @ KES ${sampleDeal.second.priceKsh}"
        } else {
            "Campus Deal · Hot Meal Alert!"
        }
        val body = if (sampleDeal != null) {
            "Fresh at ${sampleDeal.first}. Tap to order now — signed-in accounts earn +5 pts per completed delivery."
        } else {
            "Order from Njoro kitchens today and earn +5 Bellis Points once delivered!"
        }
        val posted = BellisNotificationManager.showDealAlert(getApplication(), title, body)
        _toastMessages.tryEmit(
            if (posted) "Campus deal alert sent to notifications!"
            else "Allow notifications first to receive campus deal alerts."
        )
    }

    fun broadcastDealNotification(hotelName: String, itemName: String, priceKsh: Int) {
        if (!isAdminAuthorizedForMutation()) return
        val posted = BellisNotificationManager.showDealAlert(
            context = getApplication(),
            title = "Hot Deal: $itemName · KES $priceKsh",
            body = "Now serving at $hotelName! Order on Bellis Trips for fast campus delivery."
        )
        _toastMessages.tryEmit(
            if (posted) "Broadcast deal notification for $hotelName!"
            else "Grant notification permission on device to preview broadcast alerts."
        )
    }
}
