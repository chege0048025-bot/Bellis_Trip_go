package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "hotels")
data class HotelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Featured Spots",
    val area: String = "Egerton University",
    val deliveryTime: String = "20-30 min",
    val rating: String = "4.7",
    val priceRange: String = "$$",
    val coverKey: String = "food_hero",
    val customImageUri: String? = null,
    val reviewCount: Int = 0,
    val isFavorite: Boolean = false,
    val isBanned: Boolean = false
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hotelId: Long,
    val hotelName: String,
    val name: String,
    val description: String = "",
    val priceKsh: Int,
    val category: String = "Mains",
    val available: Boolean = true,
    val featured: Boolean = false
)

data class HotelWithMenuItems(
    @Embedded val hotel: HotelEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "hotelId"
    )
    val items: List<MenuItemEntity>
)

@Entity(tableName = "hotel_reviews")
data class HotelReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hotelId: Long,
    val hotelName: String,
    val reviewerName: String,
    val reviewerEmail: String,
    val stars: Int, // 1..5
    val comment: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "delivery_orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderType: String, // "food" or "request"
    val status: String = "todo", // todo, accepted, preparing, picked_up, delivered, cancelled
    val itemsSummary: String,
    val subtotalKsh: Int,
    val deliveryFeeKsh: Int,
    val totalKsh: Int,
    val deliveryLocation: String,
    val customerName: String,
    val customerPhone: String,
    val paymentMethod: String = "M-PESA",
    val assignedRunner: String? = null,
    val firstOrderDiscount: Int = 0,
    val rewardsRedeemed: Boolean = false,
    val accountEmail: String = "",
    val rewardAwarded: Boolean = false,
    val hotelName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val phone: String = "",
    val defaultLocation: String = "",
    val email: String = "",
    val whatsapp: String = "",
    val campus: String = "",
    val yearOfStudy: String = "",
    val isSignedIn: Boolean = false,
    val bellisPoints: Int = 0,
    val hasOrderedBefore: Boolean = false,
    val mealRemindersEnabled: Boolean = true,
    val dealAlertsEnabled: Boolean = true,
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralCount: Int = 0,
    val referralBonusEarned: Int = 0,
    val hasCompletedOnboarding: Boolean = false
)

@Entity(tableName = "student_accounts")
data class StudentAccountEntity(
    @PrimaryKey val email: String,
    val name: String = "",
    val whatsapp: String = "",
    val campus: String = "",
    val yearOfStudy: String = "",
    val bellisPoints: Int = 0,
    val hasOrderedBefore: Boolean = false,
    val referralCode: String,
    val referredByCode: String = "",
    val referralCount: Int = 0,
    val referralBonusEarned: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val passwordHash: String = "",
    val passwordSaltBase64: String = "",
    val securityQuestion1: String = "",
    val securityAnswer1Hash: String = "",
    val securityAnswer1Salt: String = "",
    val securityQuestion2: String = "",
    val securityAnswer2Hash: String = "",
    val securityAnswer2Salt: String = "",
    val failedRecoveryAttempts: Int = 0,
    val recoveryLockoutUntilMillis: Long = 0L,
    val adminResetTempPasswordHash: String = "",
    val adminResetTempSaltBase64: String = "",
    val adminResetExpiresAtMillis: Long = 0L,
    val mustChangePassword: Boolean = false
)

@Entity(tableName = "referrals")
data class ReferralEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val referrerEmail: String,
    val referrerCode: String,
    val invitedEmail: String,
    val invitedName: String = "",
    val status: String = "signed_up", // "signed_up" or "completed"
    val bonusPoints: Int = 15,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null
)

@Entity(tableName = "password_reset_requests")
data class PasswordResetRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentEmail: String,
    val studentName: String = "",
    val studentWhatsapp: String = "",
    val verificationNote: String = "",
    val status: String = "pending", // "pending", "reset_issued", "completed", "dismissed"
    val createdAtMillis: Long = System.currentTimeMillis(),
    val resolvedAtMillis: Long? = null,
    val resolutionNote: String = ""
)

@Entity(tableName = "cache_metadata")
data class OfflineCacheMetadataEntity(
    @PrimaryKey val id: Int = 1,
    val lastCatalogSyncedAtMillis: Long = 0L,
    val lastOrderSyncedAtMillis: Long = 0L,
    val cachedHotelCount: Int = 0,
    val cachedMenuItemCount: Int = 0,
    val cachedOrderCount: Int = 0
)

@Entity(tableName = "trip_requests")
data class TripRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pickupLocation: String,
    val destination: String,
    val serviceType: String,
    val itemCategory: String = "Parcels",
    val itemDescription: String = "",
    val notes: String = "",
    val isScheduled: Boolean = false,
    val scheduledDateLabel: String = "Today",
    val scheduledTimeWindow: String = "ASAP (Now)",
    val scheduledForMillis: Long = 0L,
    val pricingMode: String = "CAMPUS_HOTSPOTS",
    val zoneTitle: String = "",
    val distanceKm: Float = 0f,
    val isBulky: Boolean = false,
    val priority: String = "Standard",
    val estimatedItemBudgetKsh: Int = 0,
    val deliveryFeeKsh: Int,
    val contactPhone: String = "",
    val status: String = "pending",
    val assignedRunner: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_security")
data class AdminSecurityEntity(
    @PrimaryKey val id: Int = 1,
    val adminEmail: String = "simonkaranjac@gmail.com",
    val passwordHash: String = "",
    val saltBase64: String = "",
    val passwordSetAtMillis: Long = 0L,
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L,
    val previousPasswordHash: String = "",
    val previousSaltBase64: String = "",
    val oneTimePasswordHash: String = "",
    val oneTimeSaltBase64: String = "",
    val oneTimeExpiresAtMillis: Long = 0L,
    val loggedInWithOneTimePassword: Boolean = false
)
