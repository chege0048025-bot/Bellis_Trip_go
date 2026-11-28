package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BellisDatabase
import com.example.data.local.BellisRepository
import com.example.data.local.HotelWithMenuItems
import com.example.data.local.OrderEntity
import com.example.data.local.UserProfileEntity
import com.example.domain.CartItem
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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

    private val _splashVisible = MutableStateFlow(true)
    val splashVisible: StateFlow<Boolean> = _splashVisible.asStateFlow()

    private val _welcomeBannerVisible = MutableStateFlow(true)
    val welcomeBannerVisible: StateFlow<Boolean> = _welcomeBannerVisible.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    private val _redeemRewards = MutableStateFlow(false)
    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages = _toastMessages.asSharedFlow()

    val hotels: StateFlow<List<HotelWithMenuItems>> = repository.hotelsWithItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfileEntity> = repository.profile
        .combine(MutableStateFlow(Unit)) { entity, _ -> entity ?: UserProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val cartPricing: StateFlow<CartPricingState> = combine(
        _cart,
        _redeemRewards,
        profile
    ) { items, redeem, user ->
        val subtotal = items.sumOf { it.priceKsh * it.qty }
        val baseFee = PricingEngine.deliveryFeeForLocation(user.defaultLocation)
        val firstOrderDisc = PricingEngine.firstOrderDiscount(
            hasOrderedBefore = user.hasOrderedBefore,
            cartNotEmpty = items.isNotEmpty(),
            deliveryFee = baseFee
        )
        val rewardsDisc = PricingEngine.rewardsDiscount(
            redeemRewards = redeem,
            bellisPoints = user.bellisPoints,
            deliveryFee = baseFee,
            firstOrderDiscount = firstOrderDisc
        )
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
            redeemRewards = redeem
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartPricingState())

    init {
        viewModelScope.launch {
            repository.initializeSeedData()
        }
        viewModelScope.launch {
            delay(1100)
            _splashVisible.value = false
        }
        viewModelScope.launch {
            delay(5000)
            _welcomeBannerVisible.value = false
        }
    }

    fun dismissWelcomeBanner() {
        _welcomeBannerVisible.value = false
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
        _redeemRewards.value = redeem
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

    fun signInStudent(email: String) {
        viewModelScope.launch {
            repository.signInStudent(email)
            _toastMessages.tryEmit("Welcome back to Bellis Trips! 40 Bellis Points await your first order.")
        }
    }

    fun createStudentAccount(
        name: String,
        whatsapp: String,
        campus: String,
        yearOfStudy: String,
        email: String
    ) {
        viewModelScope.launch {
            repository.createStudentAccount(name, whatsapp, campus, yearOfStudy, email)
            _toastMessages.tryEmit("Account created! Welcome to Bellis Trips.")
        }
    }

    fun signOutStudent() {
        viewModelScope.launch {
            repository.signOutStudent()
            _toastMessages.tryEmit("Signed out")
        }
    }

    fun unlockAdmin(code: String): Boolean {
        val valid = code == PricingEngine.ADMIN_PASSCODE
        if (valid) _isAdminUnlocked.value = true
        return valid
    }

    fun placeOrder(
        paymentMethod: PaymentMethod,
        customerName: String,
        customerPhone: String,
        deliveryLocation: String,
        onWhatsAppMessageReady: (String) -> Unit
    ) {
        val state = cartPricing.value
        if (state.cart.isEmpty()) return
        val currentProfile = profile.value
        val wasFirstOrder = !currentProfile.hasOrderedBefore
        val summaryLines = state.cart.joinToString(", ") { "${it.qty}x ${it.name}" }
        val orderType = if (state.cart.any { it.type == "errand" }) "request" else "food"

        val whatsAppText = PricingEngine.buildWhatsAppOrderSummary(
            customerName = customerName,
            cart = state.cart,
            subtotalKsh = state.subtotalKsh,
            deliveryFeeKsh = state.finalDeliveryFeeKsh,
            grandTotalKsh = state.grandTotalKsh,
            payment = paymentMethod,
            location = deliveryLocation,
            firstOrderPromoApplied = state.firstOrderDiscountKsh > 0,
            rewardsRedeemed = state.rewardsDiscountKsh > 0
        )

        viewModelScope.launch {
            repository.updateProfileDetails(
                name = customerName,
                phone = customerPhone,
                location = deliveryLocation
            )
            repository.saveOrderAndRewards(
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
                    rewardsRedeemed = state.rewardsDiscountKsh > 0
                ),
                redeemRewards = state.rewardsDiscountKsh > 0,
                wasFirstOrder = wasFirstOrder
            )
            _cart.value = emptyList()
            _redeemRewards.value = false
            _toastMessages.tryEmit("Order recorded! Opening WhatsApp summary.")
            onWhatsAppMessageReady(whatsAppText)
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
            _toastMessages.tryEmit(if (editingItemId != null) "Menu item updated" else "Menu item saved")
        }
    }

    fun deleteMenuItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteMenuItem(itemId)
            _toastMessages.tryEmit("Menu item removed")
        }
    }

    fun updateOrderStatus(orderId: Long, status: String, runner: String? = null) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status, runner)
            _toastMessages.tryEmit("Order BT-${orderId.toString().padStart(4, '0')} -> ${status.replace('_', ' ')}")
        }
    }
}
