package com.example.domain

import kotlin.math.roundToInt

enum class PricingMode {
    CAMPUS_HOTSPOTS,
    NJORO_BEYOND
}

enum class PaymentMethod(val label: String) {
    MPESA("M-PESA"),
    EQUITY("Equity"),
    AIRTEL("Airtel"),
    TKASH("T-Kash"),
    CASH("Cash")
}

data class CampusZone(
    val title: String,
    val places: String,
    val priceKsh: Int
)

data class CartItem(
    val id: String,
    val name: String,
    val hotel: String? = null,
    val priceKsh: Int,
    val qty: Int,
    val type: String, // "food" or "errand"
    val details: String? = null
)

object PricingEngine {
    const val SUPPORT_PHONE = "0748088655"
    const val WHATSAPP_NUMBER = "254748088655"
    const val ADMIN_PASSCODE = "4201"

    val campusLocationOptions = listOf(
        "Njoro hostels",
        "Main gate",
        "CBD",
        "Maringo",
        "Buruburu",
        "Riverside",
        "Njokerio",
        "Ahero",
        "Tatton"
    )

    val errandCategories = listOf(
        "Food", "Groceries", "Clothes", "Medics",
        "Documents", "Books", "Shopping", "Parcels"
    )

    val campusZones = listOf(
        CampusZone(
            title = "Inside Campus Errands",
            places = "Hostels, offices, messes",
            priceKsh = 40
        ),
        CampusZone(
            title = "Njokerio, Ahero, Mazalendo, Brothers",
            places = "Nearby hotspots",
            priceKsh = 50
        ),
        CampusZone(
            title = "Gate to CBD, Ruwenzori, Uganda, Mama Ngina, Barret, OldHall, Thornton",
            places = "Campus edge routes",
            priceKsh = 70
        ),
        CampusZone(
            title = "Gate to Buruburu, Riverside, Riverview, Hollywood, Maringo, Tatton",
            places = "Longer campus routes",
            priceKsh = 80
        )
    )

    fun deliveryFeeForLocation(location: String): Int {
        val value = location.lowercase()
        if (value.contains("buruburu") || value.contains("riverside") ||
            value.contains("maringo") || value.contains("tatton")
        ) return 80
        if (value.contains("cbd") || value.contains("ruwenzori") ||
            value.contains("uganda") || value.contains("mama ngina") ||
            value.contains("barret") || value.contains("oldhall") ||
            value.contains("thornton")
        ) return 70
        if (value.contains("njokerio") || value.contains("ahero") ||
            value.contains("mazalendo") || value.contains("brothers")
        ) return 50
        return 40
    }

    fun calculateSmartFee(
        mode: PricingMode,
        zoneIndex: Int,
        additionalKm: Float,
        isBulky: Boolean
    ): Int {
        val base = if (mode == PricingMode.CAMPUS_HOTSPOTS) {
            campusZones.getOrElse(zoneIndex) { campusZones.first() }.priceKsh
        } else {
            150 + (additionalKm.coerceAtLeast(0f) * 25f).roundToInt()
        }
        return (base + if (isBulky) 50 else 0).coerceAtLeast(0)
    }

    fun firstOrderDiscount(hasOrderedBefore: Boolean, cartNotEmpty: Boolean, deliveryFee: Int): Int {
        return if (!hasOrderedBefore && cartNotEmpty) (deliveryFee * 0.4).roundToInt() else 0
    }

    fun rewardsDiscount(
        redeemRewards: Boolean,
        bellisPoints: Int,
        deliveryFee: Int,
        firstOrderDiscount: Int
    ): Int {
        return if (redeemRewards && bellisPoints >= 40) {
            minOf(40, maxOf(0, deliveryFee - firstOrderDiscount))
        } else {
            0
        }
    }

    fun buildWhatsAppOrderSummary(
        customerName: String,
        cart: List<CartItem>,
        subtotalKsh: Int,
        deliveryFeeKsh: Int,
        grandTotalKsh: Int,
        payment: PaymentMethod,
        location: String,
        firstOrderPromoApplied: Boolean,
        rewardsRedeemed: Boolean
    ): String {
        val grouped = linkedMapOf<String, Pair<CartItem, Int>>()
        cart.forEach { item ->
            val key = "${item.name}|${item.hotel.orEmpty()}|${item.priceKsh}|${item.details.orEmpty()}"
            val current = grouped[key]
            grouped[key] = if (current == null) item to item.qty else current.first to (current.second + item.qty)
        }
        val lines = if (grouped.isEmpty()) {
            "No items listed"
        } else {
            grouped.values.joinToString("\n") { (item, qty) ->
                val emoji = if (item.type == "errand") "\uD83D\uDEF5" else "\uD83C\uDF72"
                val hotelPart = item.hotel?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                val detailPart = item.details?.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
                "${qty}x $emoji ${item.name}$hotelPart$detailPart - KES ${item.priceKsh * qty}"
            }
        }
        val safeName = customerName.trim().ifBlank { "there" }
        val safeLoc = location.trim().ifBlank { "To be confirmed" }
        val promoSection = buildString {
            if (firstOrderPromoApplied) append("\n\n\uD83C\uDF89 First-order delivery promotion applied")
            if (rewardsRedeemed) append("\n\uD83C\uDF1F Rewards redeemed successfully")
        }
        return """
            Hello $safeName!

            Welcome to Bellis Trips ✨
            Here is your order summary:

            🍽️ ITEMS
            $lines

            🍽️ Food Subtotal: KES $subtotalKsh
            🛵 Base Delivery Fee: KES $deliveryFeeKsh
            💰 GRAND TOTAL: KES $grandTotalKsh

            💳 Payment: ${payment.label}
            📍 Delivery location: $safeLoc$promoSection

            ✨ Woohoo! You just earned 5 Bellis Points on this trip!

            Thank you for choosing Bellis Trips. Please confirm availability and delivery timing.
        """.trimIndent()
    }
}
