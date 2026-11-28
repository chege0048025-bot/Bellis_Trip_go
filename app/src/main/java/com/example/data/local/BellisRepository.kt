package com.example.data.local

import kotlinx.coroutines.flow.Flow

class BellisRepository(private val dao: BellisDao) {
    val hotelsWithItems: Flow<List<HotelWithMenuItems>> = dao.observeHotelsWithItems()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()

    suspend fun initializeSeedData() {
        BellisDatabase.ensureSeeded(dao)
    }

    suspend fun saveMenuItem(
        editingItemId: Long?,
        hotelName: String,
        itemName: String,
        description: String,
        priceKsh: Int,
        category: String = "Mains",
        hotelImageUri: String? = null
    ) {
        val cleanHotel = hotelName.trim()
        val existingHotel = dao.getHotelByName(cleanHotel)
        val hotelId = if (existingHotel != null) {
            if (!hotelImageUri.isNullOrBlank()) {
                dao.updateHotel(existingHotel.copy(customImageUri = hotelImageUri))
            }
            existingHotel.id
        } else {
            dao.insertHotel(
                HotelEntity(
                    name = cleanHotel,
                    category = "Featured Spots",
                    area = "Egerton University",
                    deliveryTime = "20-30 min",
                    rating = "4.7",
                    priceRange = "$$",
                    coverKey = "food_hero",
                    customImageUri = hotelImageUri
                )
            )
        }

        if (editingItemId != null) {
            val existingItem = dao.getMenuItemById(editingItemId)
            if (existingItem != null) {
                dao.updateMenuItem(
                    existingItem.copy(
                        hotelId = hotelId,
                        hotelName = cleanHotel,
                        name = itemName.trim(),
                        description = description.trim(),
                        priceKsh = priceKsh,
                        category = category
                    )
                )
                return
            }
        }

        dao.insertMenuItem(
            MenuItemEntity(
                hotelId = hotelId,
                hotelName = cleanHotel,
                name = itemName.trim(),
                description = description.trim(),
                priceKsh = priceKsh,
                category = category
            )
        )
    }

    suspend fun deleteMenuItem(itemId: Long) {
        dao.deleteMenuItemById(itemId)
    }

    suspend fun saveOrderAndRewards(
        order: OrderEntity,
        redeemRewards: Boolean,
        wasFirstOrder: Boolean
    ): Long {
        val orderId = dao.insertOrder(order)
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val delta = buildIntDelta(redeemRewards, wasFirstOrder)
        val nextPoints = (current.bellisPoints + delta).coerceAtLeast(0)
        dao.upsertProfile(
            current.copy(
                bellisPoints = nextPoints,
                hasOrderedBefore = true
            )
        )
        return orderId
    }

    private fun buildIntDelta(redeemRewards: Boolean, wasFirstOrder: Boolean): Int {
        var delta = if (wasFirstOrder) 40 else 5
        if (redeemRewards) delta -= 40
        return delta
    }

    suspend fun updateOrderStatus(orderId: Long, status: String, runner: String? = null) {
        dao.updateOrderStatus(orderId, status, runner)
    }

    suspend fun updateProfileDetails(
        name: String,
        phone: String,
        location: String
    ) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                name = name,
                phone = phone,
                defaultLocation = location
            )
        )
    }

    suspend fun updateDefaultLocation(location: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(defaultLocation = location))
    }

    suspend fun signInStudent(email: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val derivedName = current.name.ifBlank {
            email.substringBefore('@').replace('.', ' ').replaceFirstChar { it.uppercase() }
        }
        dao.upsertProfile(
            current.copy(
                email = email.trim(),
                name = derivedName,
                isSignedIn = true
            )
        )
    }

    suspend fun createStudentAccount(
        name: String,
        whatsapp: String,
        campus: String,
        yearOfStudy: String,
        email: String
    ) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                name = name.trim(),
                phone = current.phone.ifBlank { whatsapp.trim() },
                whatsapp = whatsapp.trim(),
                campus = campus.trim(),
                defaultLocation = current.defaultLocation.ifBlank { campus.trim() },
                yearOfStudy = yearOfStudy,
                email = email.trim(),
                isSignedIn = true
            )
        )
    }

    suspend fun signOutStudent() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(isSignedIn = false))
    }
}
