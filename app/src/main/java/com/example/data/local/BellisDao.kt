package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.Locale

data class DeliveryRewardOutcome(
    val pointsAwarded: Int,
    val pointsRefunded: Int = 0,
    val statusUpdated: Boolean = true,
    val referralBonusAwarded: Int = 0,
    val welcomeReferralBonus: Int = 0,
    val referrerEmail: String = ""
)

@Dao
interface BellisDao {
    @Transaction
    @Query("SELECT * FROM hotels ORDER BY isFavorite DESC, CAST(rating AS REAL) DESC, id ASC")
    fun observeHotelsWithItems(): Flow<List<HotelWithMenuItems>>

    @Query("SELECT * FROM hotels WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getHotelByName(name: String): HotelEntity?

    @Query("SELECT * FROM hotels WHERE id = :hotelId LIMIT 1")
    suspend fun getHotelById(hotelId: Long): HotelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotel(hotel: HotelEntity): Long

    @Update
    suspend fun updateHotel(hotel: HotelEntity)

    @Query("UPDATE hotels SET isFavorite = :isFavorite WHERE id = :hotelId")
    suspend fun updateHotelFavorite(hotelId: Long, isFavorite: Boolean)

    @Query("UPDATE hotels SET isBanned = :isBanned WHERE id = :hotelId")
    suspend fun updateHotelBanned(hotelId: Long, isBanned: Boolean)

    @Query("UPDATE hotels SET rating = :rating, reviewCount = :reviewCount WHERE id = :hotelId")
    suspend fun updateHotelRatingSummary(hotelId: Long, rating: String, reviewCount: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Query("DELETE FROM menu_items WHERE id = :itemId")
    suspend fun deleteMenuItemById(itemId: Long)

    @Query("SELECT * FROM menu_items WHERE id = :itemId LIMIT 1")
    suspend fun getMenuItemById(itemId: Long): MenuItemEntity?

    @Query("UPDATE menu_items SET available = :available WHERE id = :itemId")
    suspend fun updateMenuItemAvailability(itemId: Long, available: Boolean)

    @Query("UPDATE menu_items SET priceKsh = :priceKsh WHERE id = :itemId")
    suspend fun updateMenuItemPrice(itemId: Long, priceKsh: Int)

    @Query("UPDATE menu_items SET featured = :featured WHERE id = :itemId")
    suspend fun updateMenuItemFeatured(itemId: Long, featured: Boolean)

    @Query("SELECT COUNT(*) FROM hotels")
    suspend fun countHotels(): Int

    @Query("SELECT COUNT(*) FROM hotels WHERE name IN (:names)")
    suspend fun countHotelsByNames(names: List<String>): Int

    @Query("DELETE FROM menu_items WHERE hotelName IN (:names)")
    suspend fun deleteMenuItemsByHotelNames(names: List<String>)

    @Query("DELETE FROM hotels WHERE name IN (:names)")
    suspend fun deleteHotelsByNames(names: List<String>)

    @Transaction
    suspend fun seedRealCatalogReplacingFake(
        fakeNames: List<String>,
        specs: List<SeedHotelSpec>
    ) {
        deleteMenuItemsByHotelNames(fakeNames)
        deleteHotelsByNames(fakeNames)

        for (spec in specs) {
            val existing = getHotelByName(spec.hotel.name)
            if (existing == null) {
                val hotelId = insertHotel(spec.hotel)
                val entities = spec.items.map { item ->
                    MenuItemEntity(
                        hotelId = hotelId,
                        hotelName = spec.hotel.name,
                        name = item.name,
                        description = item.description,
                        priceKsh = item.priceKsh,
                        category = item.category,
                        available = true,
                        featured = item.featured
                    )
                }
                insertMenuItems(entities)
            }
        }
    }

    // Hotel Reviews & Star Ratings
    @Query("SELECT * FROM hotel_reviews ORDER BY createdAtMillis DESC")
    fun observeAllReviews(): Flow<List<HotelReviewEntity>>

    @Query("SELECT * FROM hotel_reviews WHERE hotelId = :hotelId ORDER BY createdAtMillis DESC")
    fun observeReviewsForHotel(hotelId: Long): Flow<List<HotelReviewEntity>>

    @Query("SELECT * FROM hotel_reviews WHERE hotelId = :hotelId AND LOWER(reviewerEmail) = LOWER(:email) LIMIT 1")
    suspend fun getReviewByUserAndHotel(hotelId: Long, email: String): HotelReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: HotelReviewEntity): Long

    @Update
    suspend fun updateReview(review: HotelReviewEntity)

    @Query("SELECT AVG(CAST(stars AS REAL)) FROM hotel_reviews WHERE hotelId = :hotelId")
    suspend fun getAverageStarsForHotel(hotelId: Long): Double?

    @Query("SELECT COUNT(*) FROM hotel_reviews WHERE hotelId = :hotelId")
    suspend fun getReviewCountForHotel(hotelId: Long): Int

    @Transaction
    suspend fun upsertReviewAndRecalculateRating(
        hotelId: Long,
        hotelName: String,
        reviewerName: String,
        reviewerEmail: String,
        stars: Int,
        comment: String
    ) {
        val clampedStars = stars.coerceIn(1, 5)
        val existing = getReviewByUserAndHotel(hotelId, reviewerEmail)
        if (existing != null) {
            updateReview(
                existing.copy(
                    reviewerName = reviewerName,
                    stars = clampedStars,
                    comment = comment.trim(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        } else {
            insertReview(
                HotelReviewEntity(
                    hotelId = hotelId,
                    hotelName = hotelName,
                    reviewerName = reviewerName,
                    reviewerEmail = reviewerEmail,
                    stars = clampedStars,
                    comment = comment.trim()
                )
            )
        }
        val avg = getAverageStarsForHotel(hotelId) ?: clampedStars.toDouble()
        val count = getReviewCountForHotel(hotelId)
        val formatted = String.format(Locale.US, "%.1f", avg)
        updateHotelRatingSummary(hotelId, formatted, count)
    }

    // Orders & Intelligent Delivery-Verified Rewards
    @Query("SELECT * FROM delivery_orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM delivery_orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Transaction
    suspend fun updateOrderStatusAndProcessRewards(
        orderId: Long,
        newStatus: String,
        runner: String?
    ): DeliveryRewardOutcome {
        val order = getOrderById(orderId) ?: return DeliveryRewardOutcome(0, 0, false)
        val profile = getProfileOnce() ?: UserProfileEntity()
        val customerEmailLower = order.accountEmail.trim().lowercase()
        val hasAccount = customerEmailLower.isNotBlank()
        val customerMatchesActiveProfile = hasAccount &&
            profile.isSignedIn &&
            profile.email.trim().equals(customerEmailLower, ignoreCase = true)

        var pointsAwarded = 0
        var pointsRefunded = 0
        var referralBonusAwarded = 0
        var welcomeReferralBonus = 0
        var creditedReferrerEmail = ""
        var nextRewardAwarded = order.rewardAwarded
        var nextRewardsRedeemed = order.rewardsRedeemed
        var customerMarkedOrdered = false

        var nextProfilePoints = profile.bellisPoints
        var nextProfileHasOrdered = profile.hasOrderedBefore
        var nextProfileReferralCount = profile.referralCount
        var nextProfileReferralBonusEarned = profile.referralBonusEarned
        var shouldUpdateProfile = false

        // Only award +5 points once when order is successfully delivered AND belongs to a registered student account
        if (newStatus == "delivered" && !order.rewardAwarded && order.totalKsh > 0 && hasAccount) {
            pointsAwarded = 5
            nextRewardAwarded = true
            customerMarkedOrdered = true

            // Check if this student signed up via a campus referral and settle referral bonus on first delivery
            val pendingReferral = getPendingReferralByInvitedEmail(customerEmailLower)
            if (pendingReferral != null &&
                !pendingReferral.referrerEmail.equals(customerEmailLower, ignoreCase = true)
            ) {
                val referrerAccount = getStudentAccountByEmail(pendingReferral.referrerEmail.lowercase())
                val now = System.currentTimeMillis()
                updateReferral(
                    pendingReferral.copy(
                        status = "completed",
                        completedAtMillis = now
                    )
                )
                welcomeReferralBonus = 5

                if (referrerAccount != null) {
                    val updatedReferrer = referrerAccount.copy(
                        bellisPoints = referrerAccount.bellisPoints + pendingReferral.bonusPoints,
                        referralCount = referrerAccount.referralCount + 1,
                        referralBonusEarned = referrerAccount.referralBonusEarned + pendingReferral.bonusPoints
                    )
                    upsertStudentAccount(updatedReferrer)
                    referralBonusAwarded = pendingReferral.bonusPoints
                    creditedReferrerEmail = referrerAccount.email
                    if (profile.isSignedIn && profile.email.trim().equals(referrerAccount.email, ignoreCase = true)) {
                        nextProfilePoints += pendingReferral.bonusPoints
                        nextProfileReferralCount = updatedReferrer.referralCount
                        nextProfileReferralBonusEarned = updatedReferrer.referralBonusEarned
                        shouldUpdateProfile = true
                    }
                }
            }
        }

        // Intelligently refund redeemed 40 points if an order with redeemed points gets cancelled before delivery
        if (newStatus == "cancelled" && order.status != "cancelled" && order.rewardsRedeemed && !order.rewardAwarded && hasAccount) {
            pointsRefunded = 40
            nextRewardsRedeemed = false
        }

        updateOrder(
            order.copy(
                status = newStatus,
                assignedRunner = runner ?: order.assignedRunner,
                rewardAwarded = nextRewardedStatus(nextRewardAwarded),
                rewardsRedeemed = nextRewardsRedeemed
            )
        )

        val totalCustomerPointsDelta = pointsAwarded + welcomeReferralBonus + pointsRefunded
        if (hasAccount && (totalCustomerPointsDelta > 0 || customerMarkedOrdered)) {
            val existingCustomerAcct = getStudentAccountByEmail(customerEmailLower)
            if (existingCustomerAcct != null && !creditedReferrerEmail.equals(customerEmailLower, ignoreCase = true)) {
                upsertStudentAccount(
                    existingCustomerAcct.copy(
                        bellisPoints = (existingCustomerAcct.bellisPoints + totalCustomerPointsDelta).coerceAtLeast(0),
                        hasOrderedBefore = existingCustomerAcct.hasOrderedBefore || customerMarkedOrdered
                    )
                )
            }
            if (customerMatchesActiveProfile) {
                nextProfilePoints += totalCustomerPointsDelta
                nextProfileHasOrdered = nextProfileHasOrdered || customerMarkedOrdered
                shouldUpdateProfile = true
            }
        }

        if (shouldUpdateProfile) {
            upsertProfile(
                profile.copy(
                    bellisPoints = nextProfilePoints.coerceAtLeast(0),
                    hasOrderedBefore = nextProfileHasOrdered,
                    referralCount = nextProfileReferralCount,
                    referralBonusEarned = nextProfileReferralBonusEarned
                )
            )
        }

        return DeliveryRewardOutcome(
            pointsAwarded = pointsAwarded,
            pointsRefunded = pointsRefunded,
            statusUpdated = true,
            referralBonusAwarded = referralBonusAwarded,
            welcomeReferralBonus = welcomeReferralBonus,
            referrerEmail = creditedReferrerEmail
        )
    }

    private fun nextRewardedStatus(value: Boolean): Boolean = value

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Campus Student Accounts & Referral System
    @Query("SELECT * FROM student_accounts ORDER BY createdAtMillis DESC")
    fun observeAllStudentAccounts(): Flow<List<StudentAccountEntity>>

    @Query("SELECT * FROM student_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getStudentAccountByEmail(email: String): StudentAccountEntity?

    @Query("SELECT * FROM student_accounts WHERE UPPER(referralCode) = UPPER(:code) LIMIT 1")
    suspend fun getStudentAccountByReferralCode(code: String): StudentAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudentAccount(account: StudentAccountEntity)

    @Query("SELECT * FROM referrals ORDER BY createdAtMillis DESC")
    fun observeAllReferrals(): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals WHERE LOWER(invitedEmail) = LOWER(:email) AND status = 'signed_up' LIMIT 1")
    suspend fun getPendingReferralByInvitedEmail(email: String): ReferralEntity?

    @Query("SELECT * FROM referrals WHERE LOWER(invitedEmail) = LOWER(:email) LIMIT 1")
    suspend fun getAnyReferralByInvitedEmail(email: String): ReferralEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: ReferralEntity): Long

    @Update
    suspend fun updateReferral(referral: ReferralEntity)

    // Password Reset Requests & Admin Verification Recovery
    @Query("SELECT * FROM password_reset_requests ORDER BY createdAtMillis DESC")
    fun observeAllPasswordResetRequests(): Flow<List<PasswordResetRequestEntity>>

    @Query("SELECT * FROM password_reset_requests WHERE id = :id LIMIT 1")
    suspend fun getPasswordResetById(id: Long): PasswordResetRequestEntity?

    @Query("SELECT * FROM password_reset_requests WHERE LOWER(studentEmail) = LOWER(:email) AND status = 'pending' ORDER BY createdAtMillis DESC LIMIT 1")
    suspend fun getPendingPasswordResetByEmail(email: String): PasswordResetRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPasswordResetRequest(request: PasswordResetRequestEntity): Long

    @Update
    suspend fun updatePasswordResetRequest(request: PasswordResetRequestEntity)

    // Room Offline Cache Metadata
    @Query("SELECT * FROM cache_metadata WHERE id = 1")
    fun observeCacheMetadata(): Flow<OfflineCacheMetadataEntity?>

    @Query("SELECT * FROM cache_metadata WHERE id = 1")
    suspend fun getCacheMetadataOnce(): OfflineCacheMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCacheMetadata(metadata: OfflineCacheMetadataEntity)

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun countMenuItems(): Int

    @Query("SELECT COUNT(*) FROM delivery_orders")
    suspend fun countOrders(): Int

    @Query("SELECT * FROM admin_security WHERE id = 1")
    fun observeAdminSecurity(): Flow<AdminSecurityEntity?>

    @Query("SELECT * FROM admin_security WHERE id = 1")
    suspend fun getAdminSecurityOnce(): AdminSecurityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdminSecurity(security: AdminSecurityEntity)
}
