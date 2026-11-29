package com.example.data.local

import com.example.security.AccountSecurityHelper
import com.example.security.AdminSecurityHelper
import kotlinx.coroutines.flow.Flow

sealed interface AdminAuthOutcome {
    data object Authorized : AdminAuthOutcome
    data object NeedsInitialSetup : AdminAuthOutcome
    data class ExpiredRotationRequired(val message: String) : AdminAuthOutcome
    data class LockedOut(val remainingSeconds: Long) : AdminAuthOutcome
    data class InvalidCredentials(val message: String) : AdminAuthOutcome
    data object UnauthorizedUser : AdminAuthOutcome
}

class BellisRepository(private val dao: BellisDao) {
    val hotelsWithItems: Flow<List<HotelWithMenuItems>> = dao.observeHotelsWithItems()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val allReviews: Flow<List<HotelReviewEntity>> = dao.observeAllReviews()
    val referrals: Flow<List<ReferralEntity>> = dao.observeAllReferrals()
    val studentAccounts: Flow<List<StudentAccountEntity>> = dao.observeAllStudentAccounts()
    val passwordResetRequests: Flow<List<PasswordResetRequestEntity>> = dao.observeAllPasswordResetRequests()
    val cacheMetadata: Flow<OfflineCacheMetadataEntity?> = dao.observeCacheMetadata()
    val adminSecurity: Flow<AdminSecurityEntity?> = dao.observeAdminSecurity()

    suspend fun initializeSeedData() {
        BellisDatabase.ensureSeeded(dao)
    }

    suspend fun refreshOfflineCacheMetadata() {
        val now = System.currentTimeMillis()
        dao.upsertCacheMetadata(
            OfflineCacheMetadataEntity(
                id = 1,
                lastCatalogSyncedAtMillis = now,
                lastOrderSyncedAtMillis = now,
                cachedHotelCount = dao.countHotels(),
                cachedMenuItemCount = dao.countMenuItems(),
                cachedOrderCount = dao.countOrders()
            )
        )
    }

    suspend fun addHotel(
        name: String,
        category: String,
        area: String,
        deliveryTime: String,
        priceRange: String,
        customImageUri: String? = null
    ): Result<String> {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a hotel name."))
        }
        val existing = dao.getHotelByName(cleanName)
        if (existing != null) {
            return Result.failure(IllegalStateException("$cleanName already exists in catalog."))
        }
        dao.insertHotel(
            HotelEntity(
                name = cleanName,
                category = category.trim().ifBlank { "Featured Spots" },
                area = area.trim().ifBlank { "Egerton Gate" },
                deliveryTime = deliveryTime.trim().ifBlank { "20-30 min" },
                rating = "4.7",
                priceRange = priceRange.trim().ifBlank { "$" },
                coverKey = "food_hero",
                customImageUri = customImageUri,
                isBanned = false
            )
        )
        return Result.success("$cleanName added to campus directory.")
    }

    suspend fun setHotelBanned(hotelId: Long, isBanned: Boolean) {
        dao.updateHotelBanned(hotelId, isBanned)
    }

    suspend fun setMenuItemAvailability(itemId: Long, available: Boolean) {
        dao.updateMenuItemAvailability(itemId, available)
    }

    suspend fun updateMenuItemPrice(itemId: Long, priceKsh: Int) {
        if (priceKsh >= 0) {
            dao.updateMenuItemPrice(itemId, priceKsh)
        }
    }

    suspend fun setMenuItemFeatured(itemId: Long, featured: Boolean) {
        dao.updateMenuItemFeatured(itemId, featured)
    }

    suspend fun saveMenuItem(
        editingItemId: Long?,
        hotelName: String,
        itemName: String,
        description: String,
        priceKsh: Int,
        category: String = "Rice",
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
                    priceRange = "$",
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

    suspend fun toggleHotelFavorite(hotelId: Long, isFavorite: Boolean) {
        dao.updateHotelFavorite(hotelId, isFavorite)
    }

    suspend fun submitHotelReview(
        hotelId: Long,
        hotelName: String,
        stars: Int,
        comment: String
    ): Result<String> {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        if (!current.isSignedIn || current.email.isBlank()) {
            return Result.failure(IllegalStateException("Sign in with an account to rate hotels."))
        }
        val reviewerName = current.name.ifBlank {
            current.email.substringBefore('@').replace('.', ' ').replaceFirstChar { it.uppercase() }
        }
        dao.upsertReviewAndRecalculateRating(
            hotelId = hotelId,
            hotelName = hotelName,
            reviewerName = reviewerName,
            reviewerEmail = current.email,
            stars = stars,
            comment = comment
        )
        return Result.success("Thanks! Rated $hotelName $stars/5 ★")
    }

    suspend fun generateOneTimeAdminPassword(): Result<String> {
        val currentUser = dao.getProfileOnce() ?: UserProfileEntity()
        if (!currentUser.isSignedIn || !AdminSecurityHelper.isAdminEmail(currentUser.email)) {
            return Result.failure(IllegalStateException("Restricted to ${AdminSecurityHelper.ADMIN_EMAIL}."))
        }
        val security = dao.getAdminSecurityOnce() ?: AdminSecurityEntity()
        val now = System.currentTimeMillis()
        if (security.lockoutUntilMillis > now) {
            val remainingSec = ((security.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
            return Result.failure(IllegalStateException("Locked out for ${remainingSec}s."))
        }
        val oneTimeCode = AdminSecurityHelper.generateOneTimePassword()
        val otpSalt = AdminSecurityHelper.generateSaltBase64()
        val otpHash = AdminSecurityHelper.hashPassword(oneTimeCode, otpSalt)
        dao.upsertAdminSecurity(
            security.copy(
                adminEmail = AdminSecurityHelper.ADMIN_EMAIL,
                oneTimePasswordHash = otpHash,
                oneTimeSaltBase64 = otpSalt,
                oneTimeExpiresAtMillis = now + AdminSecurityHelper.OTP_EXPIRY_MILLIS
            )
        )
        return Result.success(oneTimeCode)
    }

    suspend fun configureInitialAdminPassword(newPassword: String): AdminAuthOutcome {
        val currentUser = dao.getProfileOnce() ?: UserProfileEntity()
        if (!currentUser.isSignedIn || !AdminSecurityHelper.isAdminEmail(currentUser.email)) {
            return AdminAuthOutcome.UnauthorizedUser
        }
        val strengthError = AdminSecurityHelper.validatePasswordStrength(newPassword)
        if (strengthError != null) {
            return AdminAuthOutcome.InvalidCredentials(strengthError)
        }
        val existing = dao.getAdminSecurityOnce() ?: AdminSecurityEntity()
        if (existing.passwordHash.isNotBlank()) {
            return AdminAuthOutcome.InvalidCredentials("Admin password is already set. Enter your password.")
        }
        val salt = AdminSecurityHelper.generateSaltBase64()
        val hash = AdminSecurityHelper.hashPassword(newPassword, salt)
        dao.upsertAdminSecurity(
            existing.copy(
                adminEmail = AdminSecurityHelper.ADMIN_EMAIL,
                passwordHash = hash,
                saltBase64 = salt,
                passwordSetAtMillis = System.currentTimeMillis(),
                failedAttempts = 0,
                lockoutUntilMillis = 0L,
                oneTimePasswordHash = "",
                oneTimeSaltBase64 = "",
                oneTimeExpiresAtMillis = 0L,
                loggedInWithOneTimePassword = false
            )
        )
        return AdminAuthOutcome.Authorized
    }

    suspend fun verifyAdminPassword(inputPassword: String): AdminAuthOutcome {
        val currentUser = dao.getProfileOnce() ?: UserProfileEntity()
        if (!currentUser.isSignedIn || !AdminSecurityHelper.isAdminEmail(currentUser.email)) {
            return AdminAuthOutcome.UnauthorizedUser
        }
        val security = dao.getAdminSecurityOnce() ?: AdminSecurityEntity()
        val now = System.currentTimeMillis()
        if (security.lockoutUntilMillis > now) {
            val remainingSec = ((security.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
            return AdminAuthOutcome.LockedOut(remainingSec)
        }

        // Check active single-use One-Time Access Password first
        if (security.oneTimePasswordHash.isNotBlank()) {
            val otpMatches = AdminSecurityHelper.verifyPassword(
                password = inputPassword,
                expectedHashBase64 = security.oneTimePasswordHash,
                saltBase64 = security.oneTimeSaltBase64
            )
            if (otpMatches) {
                if (now > security.oneTimeExpiresAtMillis) {
                    dao.upsertAdminSecurity(
                        security.copy(
                            oneTimePasswordHash = "",
                            oneTimeSaltBase64 = "",
                            oneTimeExpiresAtMillis = 0L
                        )
                    )
                    return AdminAuthOutcome.InvalidCredentials("One-time access password expired. Generate a new one.")
                }
                // Consume immediately so it strictly works only once
                dao.upsertAdminSecurity(
                    security.copy(
                        failedAttempts = 0,
                        lockoutUntilMillis = 0L,
                        oneTimePasswordHash = "",
                        oneTimeSaltBase64 = "",
                        oneTimeExpiresAtMillis = 0L,
                        loggedInWithOneTimePassword = true
                    )
                )
                return AdminAuthOutcome.Authorized
            }
        }

        if (security.passwordHash.isBlank()) {
            return if (security.oneTimePasswordHash.isNotBlank() && inputPassword.isNotBlank()) {
                AdminAuthOutcome.InvalidCredentials("One-time access password does not match.")
            } else {
                AdminAuthOutcome.NeedsInitialSetup
            }
        }

        val matches = AdminSecurityHelper.verifyPassword(
            password = inputPassword,
            expectedHashBase64 = security.passwordHash,
            saltBase64 = security.saltBase64
        )
        if (!matches) {
            val nextAttempts = security.failedAttempts + 1
            val lockoutUntil = if (nextAttempts >= AdminSecurityHelper.MAX_FAILED_ATTEMPTS) {
                now + AdminSecurityHelper.LOCKOUT_DURATION_MILLIS
            } else {
                0L
            }
            dao.upsertAdminSecurity(
                security.copy(
                    failedAttempts = if (lockoutUntil > 0L) 0 else nextAttempts,
                    lockoutUntilMillis = lockoutUntil
                )
            )
            return if (lockoutUntil > 0L) {
                AdminAuthOutcome.LockedOut(AdminSecurityHelper.LOCKOUT_DURATION_MILLIS / 1000L)
            } else {
                val left = AdminSecurityHelper.MAX_FAILED_ATTEMPTS - nextAttempts
                AdminAuthOutcome.InvalidCredentials("Incorrect password. $left attempt${if (left == 1) "" else "s"} left.")
            }
        }

        if (security.failedAttempts > 0 || security.lockoutUntilMillis > 0L || security.loggedInWithOneTimePassword) {
            dao.upsertAdminSecurity(
                security.copy(
                    failedAttempts = 0,
                    lockoutUntilMillis = 0L,
                    loggedInWithOneTimePassword = false
                )
            )
        }

        if (AdminSecurityHelper.isPasswordExpired(security.passwordSetAtMillis, now)) {
            return AdminAuthOutcome.ExpiredRotationRequired(
                "Your 7-day admin password has expired. Enter a new password or use Quick One-Time Access."
            )
        }
        return AdminAuthOutcome.Authorized
    }

    suspend fun rotateAdminPassword(
        currentPassword: String,
        newPassword: String,
        allowOtpBypassFromDashboard: Boolean = false
    ): AdminAuthOutcome {
        val currentUser = dao.getProfileOnce() ?: UserProfileEntity()
        if (!currentUser.isSignedIn || !AdminSecurityHelper.isAdminEmail(currentUser.email)) {
            return AdminAuthOutcome.UnauthorizedUser
        }
        val security = dao.getAdminSecurityOnce() ?: AdminSecurityEntity()
        val now = System.currentTimeMillis()
        if (security.lockoutUntilMillis > now) {
            val remainingSec = ((security.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
            return AdminAuthOutcome.LockedOut(remainingSec)
        }

        val bypassCurrentCheck = allowOtpBypassFromDashboard &&
            (security.loggedInWithOneTimePassword || security.passwordHash.isBlank())

        if (!bypassCurrentCheck) {
            if (security.passwordHash.isBlank()) {
                return configureInitialAdminPassword(newPassword)
            }
            val currentMatches = AdminSecurityHelper.verifyPassword(
                password = currentPassword,
                expectedHashBase64 = security.passwordHash,
                saltBase64 = security.saltBase64
            )
            if (!currentMatches) {
                return AdminAuthOutcome.InvalidCredentials("Current password is incorrect.")
            }
        }

        val strengthError = AdminSecurityHelper.validatePasswordStrength(newPassword)
        if (strengthError != null) {
            return AdminAuthOutcome.InvalidCredentials(strengthError)
        }
        if (security.passwordHash.isNotBlank()) {
            val reusedCurrent = AdminSecurityHelper.verifyPassword(
                password = newPassword,
                expectedHashBase64 = security.passwordHash,
                saltBase64 = security.saltBase64
            )
            val reusedPrevious = AdminSecurityHelper.verifyPassword(
                password = newPassword,
                expectedHashBase64 = security.previousPasswordHash,
                saltBase64 = security.previousSaltBase64
            )
            if (reusedCurrent || reusedPrevious) {
                return AdminAuthOutcome.InvalidCredentials("Choose a brand-new password not used recently.")
            }
        }

        val nextSalt = AdminSecurityHelper.generateSaltBase64()
        val nextHash = AdminSecurityHelper.hashPassword(newPassword, nextSalt)
        dao.upsertAdminSecurity(
            security.copy(
                adminEmail = AdminSecurityHelper.ADMIN_EMAIL,
                passwordHash = nextHash,
                saltBase64 = nextSalt,
                passwordSetAtMillis = now,
                failedAttempts = 0,
                lockoutUntilMillis = 0L,
                previousPasswordHash = security.passwordHash,
                previousSaltBase64 = security.saltBase64,
                oneTimePasswordHash = "",
                oneTimeSaltBase64 = "",
                oneTimeExpiresAtMillis = 0L,
                loggedInWithOneTimePassword = false
            )
        )
        return AdminAuthOutcome.Authorized
    }

    /**
     * Places an order without granting delivery points upfront.
     * Only signed-in accounts may redeem 40 Bellis Points upon checkout.
     * Points (+5) are strictly awarded when the order reaches 'delivered'.
     */
    suspend fun placeOrder(
        order: OrderEntity,
        redeemRewards: Boolean
    ): Long {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val canRedeem = current.isSignedIn && redeemRewards && current.bellisPoints >= 40
        val sanitizedOrder = order.copy(
            accountEmail = if (current.isSignedIn) current.email else "",
            rewardsRedeemed = canRedeem,
            rewardAwarded = false
        )
        val orderId = dao.insertOrder(sanitizedOrder)
        if (canRedeem) {
            val nextPoints = (current.bellisPoints - 40).coerceAtLeast(0)
            dao.upsertProfile(current.copy(bellisPoints = nextPoints))
            val emailLower = current.email.trim().lowercase()
            if (emailLower.isNotBlank()) {
                dao.getStudentAccountByEmail(emailLower)?.let { acct ->
                    dao.upsertStudentAccount(acct.copy(bellisPoints = nextPoints))
                }
            }
        }
        refreshOfflineCacheMetadata()
        return orderId
    }

    suspend fun updateOrderStatus(
        orderId: Long,
        status: String,
        runner: String? = null
    ): DeliveryRewardOutcome {
        val outcome = dao.updateOrderStatusAndProcessRewards(orderId, status, runner)
        refreshOfflineCacheMetadata()
        return outcome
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
        if (current.isSignedIn && current.email.isNotBlank()) {
            dao.getStudentAccountByEmail(current.email.trim().lowercase())?.let { acct ->
                dao.upsertStudentAccount(acct.copy(name = name))
            }
        }
    }

    suspend fun updateDefaultLocation(location: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(defaultLocation = location))
    }

    suspend fun updateNotificationPreferences(
        mealRemindersEnabled: Boolean,
        dealAlertsEnabled: Boolean
    ) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                mealRemindersEnabled = mealRemindersEnabled,
                dealAlertsEnabled = dealAlertsEnabled
            )
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(hasCompletedOnboarding = completed))
    }

    private suspend fun ensureUniqueReferralCode(name: String, emailLower: String): String {
        val base = BellisDatabase.buildDeterministicReferralCode(name, emailLower)
        val owner = dao.getStudentAccountByReferralCode(base)
        if (owner == null || owner.email.equals(emailLower, ignoreCase = true)) {
            return base
        }
        var suffix = 1
        while (suffix < 100) {
            val candidate = "$base$suffix"
            val conflict = dao.getStudentAccountByReferralCode(candidate)
            if (conflict == null || conflict.email.equals(emailLower, ignoreCase = true)) {
                return candidate
            }
            suffix++
        }
        return "BELLIS-${(System.currentTimeMillis() % 100000).toString().padStart(5, '0')}"
    }

    suspend fun signInStudent(email: String, password: String): Result<Boolean> {
        val cleanEmail = email.trim()
        val emailLower = cleanEmail.lowercase()
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val savedAcct = dao.getStudentAccountByEmail(emailLower)
        val now = System.currentTimeMillis()

        if (savedAcct != null) {
            val hasStoredPassword = savedAcct.passwordHash.isNotBlank()
            val hasTempReset = savedAcct.adminResetTempPasswordHash.isNotBlank() &&
                now <= savedAcct.adminResetExpiresAtMillis

            val verified = when {
                hasStoredPassword && AccountSecurityHelper.verifySecret(
                    raw = password,
                    expectedHash = savedAcct.passwordHash,
                    saltBase64 = savedAcct.passwordSaltBase64
                ) -> true
                hasTempReset && AccountSecurityHelper.verifySecret(
                    raw = password,
                    expectedHash = savedAcct.adminResetTempPasswordHash,
                    saltBase64 = savedAcct.adminResetTempSaltBase64
                ) -> true
                !hasStoredPassword && password.length >= 8 -> true // legacy migrated account
                else -> false
            }

            if (!verified) {
                return Result.failure(
                    IllegalArgumentException("Incorrect password for $cleanEmail. Use Forgot Password to recover it.")
                )
            }

            val finalAccount = if (!hasStoredPassword) {
                val salt = AccountSecurityHelper.generateSaltBase64()
                val hash = AccountSecurityHelper.hashSecret(password, salt)
                savedAcct.copy(
                    passwordHash = hash,
                    passwordSaltBase64 = salt,
                    failedRecoveryAttempts = 0,
                    recoveryLockoutUntilMillis = 0L
                )
            } else {
                savedAcct.copy(
                    failedRecoveryAttempts = 0,
                    recoveryLockoutUntilMillis = 0L,
                    adminResetTempPasswordHash = "",
                    adminResetTempSaltBase64 = "",
                    adminResetExpiresAtMillis = 0L
                )
            }
            dao.upsertStudentAccount(finalAccount)
            dao.upsertProfile(
                current.copy(
                    email = cleanEmail,
                    name = finalAccount.name,
                    whatsapp = finalAccount.whatsapp,
                    campus = finalAccount.campus,
                    yearOfStudy = finalAccount.yearOfStudy,
                    isSignedIn = true,
                    bellisPoints = finalAccount.bellisPoints,
                    hasOrderedBefore = finalAccount.hasOrderedBefore,
                    referralCode = finalAccount.referralCode,
                    referredByCode = finalAccount.referredByCode,
                    referralCount = finalAccount.referralCount,
                    referralBonusEarned = finalAccount.referralBonusEarned
                )
            )
            return Result.success(finalAccount.mustChangePassword)
        }

        // First-time sign-in with an email not registered locally yet
        val derivedName = current.name.takeIf { current.email.equals(cleanEmail, ignoreCase = true) }?.ifBlank { null }
            ?: cleanEmail.substringBefore('@').replace('.', ' ').replaceFirstChar { it.uppercase() }
        val referralCode = ensureUniqueReferralCode(derivedName, emailLower)
        val pwSalt = AccountSecurityHelper.generateSaltBase64()
        val pwHash = AccountSecurityHelper.hashSecret(password, pwSalt)
        val isSameSavedEmail = current.email.equals(cleanEmail, ignoreCase = true)

        val account = StudentAccountEntity(
            email = emailLower,
            name = derivedName,
            whatsapp = if (isSameSavedEmail) current.whatsapp else "",
            campus = if (isSameSavedEmail) current.campus else "",
            yearOfStudy = if (isSameSavedEmail) current.yearOfStudy else "",
            bellisPoints = if (isSameSavedEmail) current.bellisPoints else 0,
            hasOrderedBefore = if (isSameSavedEmail) current.hasOrderedBefore else false,
            referralCode = referralCode,
            referredByCode = if (isSameSavedEmail) current.referredByCode else "",
            referralCount = if (isSameSavedEmail) current.referralCount else 0,
            referralBonusEarned = if (isSameSavedEmail) current.referralBonusEarned else 0,
            passwordHash = pwHash,
            passwordSaltBase64 = pwSalt
        )
        dao.upsertStudentAccount(account)
        dao.upsertProfile(
            current.copy(
                email = cleanEmail,
                name = account.name,
                whatsapp = account.whatsapp,
                campus = account.campus,
                yearOfStudy = account.yearOfStudy,
                isSignedIn = true,
                bellisPoints = account.bellisPoints,
                hasOrderedBefore = account.hasOrderedBefore,
                referralCode = account.referralCode,
                referredByCode = account.referredByCode,
                referralCount = account.referralCount,
                referralBonusEarned = account.referralBonusEarned
            )
        )
        return Result.success(false)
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
        inviteCodeInput: String = ""
    ): Result<String> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val emailLower = cleanEmail.lowercase()
        val cleanWhatsapp = whatsapp.trim()
        val cleanCampus = campus.trim()
        val cleanInviteCode = inviteCodeInput.trim().uppercase()

        AccountSecurityHelper.validateStudentPassword(password)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        if (question1.isBlank() || question2.isBlank() || question1 == question2) {
            return Result.failure(IllegalArgumentException("Choose two different security questions."))
        }
        AccountSecurityHelper.validateSecurityAnswer(answer1)?.let {
            return Result.failure(IllegalArgumentException("Answer 1: $it"))
        }
        AccountSecurityHelper.validateSecurityAnswer(answer2)?.let {
            return Result.failure(IllegalArgumentException("Answer 2: $it"))
        }

        val existingAcct = dao.getStudentAccountByEmail(emailLower)
        if (existingAcct != null && existingAcct.passwordHash.isNotBlank()) {
            return Result.failure(IllegalStateException("An account for $cleanEmail already exists. Sign in or recover your password."))
        }
        val myReferralCode = existingAcct?.referralCode ?: ensureUniqueReferralCode(cleanName, emailLower)

        if (cleanInviteCode.isNotBlank() && cleanInviteCode == myReferralCode) {
            return Result.failure(IllegalArgumentException("You cannot use your own referral code."))
        }

        var linkedReferrerNotice = ""
        var acceptedReferredByCode = existingAcct?.referredByCode.orEmpty()
        if (cleanInviteCode.isNotBlank() && dao.getAnyReferralByInvitedEmail(emailLower) == null && existingAcct == null) {
            val referrerAcct = dao.getStudentAccountByReferralCode(cleanInviteCode)
            if (referrerAcct != null) {
                if (referrerAcct.email.equals(emailLower, ignoreCase = true)) {
                    return Result.failure(IllegalArgumentException("Self-referral is not allowed."))
                }
                dao.insertReferral(
                    ReferralEntity(
                        referrerEmail = referrerAcct.email,
                        referrerCode = referrerAcct.referralCode,
                        invitedEmail = emailLower,
                        invitedName = cleanName,
                        status = "signed_up",
                        bonusPoints = 15
                    )
                )
                acceptedReferredByCode = cleanInviteCode
                linkedReferrerNotice = " Invite linked — you get +5 welcome pts & your friend gets +15 pts on your 1st delivery!"
            } else {
                return Result.failure(IllegalArgumentException("Referral code '$cleanInviteCode' was not found. Leave blank or check the code."))
            }
        }

        val pwSalt = AccountSecurityHelper.generateSaltBase64()
        val pwHash = AccountSecurityHelper.hashSecret(password, pwSalt)
        val a1Salt = AccountSecurityHelper.generateSaltBase64()
        val a1Hash = AccountSecurityHelper.hashSecret(AccountSecurityHelper.normalizeAnswer(answer1), a1Salt)
        val a2Salt = AccountSecurityHelper.generateSaltBase64()
        val a2Hash = AccountSecurityHelper.hashSecret(AccountSecurityHelper.normalizeAnswer(answer2), a2Salt)

        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val account = (existingAcct ?: StudentAccountEntity(
            email = emailLower,
            name = cleanName,
            whatsapp = cleanWhatsapp,
            campus = cleanCampus,
            yearOfStudy = yearOfStudy,
            referralCode = myReferralCode,
            referredByCode = acceptedReferredByCode
        )).copy(
            name = cleanName,
            whatsapp = cleanWhatsapp,
            campus = cleanCampus,
            yearOfStudy = yearOfStudy,
            referredByCode = acceptedReferredByCode,
            passwordHash = pwHash,
            passwordSaltBase64 = pwSalt,
            securityQuestion1 = question1,
            securityAnswer1Hash = a1Hash,
            securityAnswer1Salt = a1Salt,
            securityQuestion2 = question2,
            securityAnswer2Hash = a2Hash,
            securityAnswer2Salt = a2Salt,
            mustChangePassword = false
        )
        dao.upsertStudentAccount(account)
        dao.upsertProfile(
            current.copy(
                name = cleanName,
                phone = current.phone.ifBlank { cleanWhatsapp },
                whatsapp = cleanWhatsapp,
                campus = cleanCampus,
                defaultLocation = current.defaultLocation.ifBlank { cleanCampus },
                yearOfStudy = yearOfStudy,
                email = cleanEmail,
                isSignedIn = true,
                bellisPoints = account.bellisPoints,
                hasOrderedBefore = account.hasOrderedBefore,
                referralCode = account.referralCode,
                referredByCode = account.referredByCode,
                referralCount = account.referralCount,
                referralBonusEarned = account.referralBonusEarned
            )
        )
        return Result.success("Account ready!$linkedReferrerNotice")
    }

    suspend fun lookupSecurityQuestions(email: String): Result<Pair<String, String>> {
        val emailLower = email.trim().lowercase()
        val account = dao.getStudentAccountByEmail(emailLower)
            ?: return Result.failure(IllegalArgumentException("No registered account found for $email. Request an Admin reset if needed."))
        if (account.securityQuestion1.isBlank() || account.securityQuestion2.isBlank()) {
            return Result.failure(IllegalStateException("Security questions are not set for this account. Request an Admin password reset below."))
        }
        return Result.success(account.securityQuestion1 to account.securityQuestion2)
    }

    suspend fun verifySecurityQuestionsAndResetPassword(
        email: String,
        answer1: String,
        answer2: String,
        newPassword: String
    ): Result<String> {
        val emailLower = email.trim().lowercase()
        val account = dao.getStudentAccountByEmail(emailLower)
            ?: return Result.failure(IllegalArgumentException("Account not found."))
        val now = System.currentTimeMillis()
        if (account.recoveryLockoutUntilMillis > now) {
            val secLeft = ((account.recoveryLockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
            return Result.failure(IllegalStateException("Too many failed recovery attempts. Try again in ${secLeft}s or request Admin reset."))
        }

        AccountSecurityHelper.validateStudentPassword(newPassword)?.let {
            return Result.failure(IllegalArgumentException(it))
        }

        val norm1 = AccountSecurityHelper.normalizeAnswer(answer1)
        val norm2 = AccountSecurityHelper.normalizeAnswer(answer2)
        val a1Ok = AccountSecurityHelper.verifySecret(norm1, account.securityAnswer1Hash, account.securityAnswer1Salt)
        val a2Ok = AccountSecurityHelper.verifySecret(norm2, account.securityAnswer2Hash, account.securityAnswer2Salt)

        if (!a1Ok || !a2Ok) {
            val nextFailed = account.failedRecoveryAttempts + 1
            val lockoutUntil = if (nextFailed >= AdminSecurityHelper.MAX_FAILED_ATTEMPTS) {
                now + AdminSecurityHelper.LOCKOUT_DURATION_MILLIS
            } else 0L
            dao.upsertStudentAccount(
                account.copy(
                    failedRecoveryAttempts = if (lockoutUntil > 0L) 0 else nextFailed,
                    recoveryLockoutUntilMillis = lockoutUntil
                )
            )
            return if (lockoutUntil > 0L) {
                Result.failure(IllegalStateException("Recovery locked for 5 minutes. You can request an Admin password reset below."))
            } else {
                val left = AdminSecurityHelper.MAX_FAILED_ATTEMPTS - nextFailed
                Result.failure(IllegalArgumentException("Security answers don't match ($left attempt${if (left == 1) "" else "s"} left). Or request an Admin reset."))
            }
        }

        val nextSalt = AccountSecurityHelper.generateSaltBase64()
        val nextHash = AccountSecurityHelper.hashSecret(newPassword, nextSalt)
        dao.upsertStudentAccount(
            account.copy(
                passwordHash = nextHash,
                passwordSaltBase64 = nextSalt,
                failedRecoveryAttempts = 0,
                recoveryLockoutUntilMillis = 0L,
                adminResetTempPasswordHash = "",
                adminResetTempSaltBase64 = "",
                adminResetExpiresAtMillis = 0L,
                mustChangePassword = false
            )
        )
        dao.getPendingPasswordResetByEmail(emailLower)?.let { pending ->
            dao.updatePasswordResetRequest(
                pending.copy(
                    status = "completed",
                    resolvedAtMillis = now,
                    resolutionNote = "Student verified security questions"
                )
            )
        }
        return Result.success("Password updated! Sign in now with your new password.")
    }

    suspend fun requestAdminPasswordReset(
        email: String,
        verificationNote: String
    ): Result<String> {
        val cleanEmail = email.trim()
        val emailLower = cleanEmail.lowercase()
        if (!cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter your valid account email first."))
        }
        val cleanNote = verificationNote.trim()
        if (cleanNote.length < 4) {
            return Result.failure(IllegalArgumentException("Add a short note (WhatsApp/Hostel/Name) so Admin can confirm it's you."))
        }
        val account = dao.getStudentAccountByEmail(emailLower)
        val existingPending = dao.getPendingPasswordResetByEmail(emailLower)
        if (existingPending != null) {
            dao.updatePasswordResetRequest(
                existingPending.copy(
                    verificationNote = cleanNote,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            return Result.success("Reset request updated for Admin (${AdminSecurityHelper.ADMIN_EMAIL}) review.")
        }
        dao.insertPasswordResetRequest(
            PasswordResetRequestEntity(
                studentEmail = emailLower,
                studentName = account?.name.orEmpty(),
                studentWhatsapp = account?.whatsapp.orEmpty(),
                verificationNote = cleanNote,
                status = "pending"
            )
        )
        return Result.success("Password reset request sent to Admin (${AdminSecurityHelper.ADMIN_EMAIL})!")
    }

    suspend fun adminResetStudentPassword(
        requestId: Long?,
        targetEmail: String,
        customTemporaryPassword: String,
        identityConfirmed: Boolean
    ): Result<String> {
        val currentUser = dao.getProfileOnce() ?: UserProfileEntity()
        if (!currentUser.isSignedIn || !AdminSecurityHelper.isAdminEmail(currentUser.email)) {
            return Result.failure(IllegalStateException("Restricted strictly to ${AdminSecurityHelper.ADMIN_EMAIL}."))
        }
        if (!identityConfirmed) {
            return Result.failure(IllegalStateException("Confirm the student's identity before resetting their password."))
        }
        val emailLower = targetEmail.trim().lowercase()
        val account = dao.getStudentAccountByEmail(emailLower)
            ?: return Result.failure(IllegalArgumentException("No student account found for $targetEmail."))

        val assignedPassword = customTemporaryPassword.trim().ifBlank {
            AccountSecurityHelper.generateTemporaryResetPassword()
        }
        AccountSecurityHelper.validateStudentPassword(assignedPassword)?.let {
            return Result.failure(IllegalArgumentException(it))
        }

        val now = System.currentTimeMillis()
        val salt = AccountSecurityHelper.generateSaltBase64()
        val hash = AccountSecurityHelper.hashSecret(assignedPassword, salt)

        dao.upsertStudentAccount(
            account.copy(
                passwordHash = hash,
                passwordSaltBase64 = salt,
                failedRecoveryAttempts = 0,
                recoveryLockoutUntilMillis = 0L,
                adminResetTempPasswordHash = hash,
                adminResetTempSaltBase64 = salt,
                adminResetExpiresAtMillis = now + 24L * 60L * 60L * 1000L,
                mustChangePassword = true
            )
        )

        val requestToUpdate = if (requestId != null) {
            dao.getPasswordResetById(requestId) ?: dao.getPendingPasswordResetByEmail(emailLower)
        } else {
            dao.getPendingPasswordResetByEmail(emailLower)
        }
        if (requestToUpdate != null) {
            dao.updatePasswordResetRequest(
                requestToUpdate.copy(
                    status = "reset_issued",
                    resolvedAtMillis = now,
                    resolutionNote = "Identity confirmed by Admin (${AdminSecurityHelper.ADMIN_EMAIL})"
                )
            )
        }
        return Result.success(assignedPassword)
    }

    suspend fun dismissPasswordResetRequest(request: PasswordResetRequestEntity) {
        val currentUser = dao.getProfileOnce() ?: UserProfileEntity()
        if (!currentUser.isSignedIn || !AdminSecurityHelper.isAdminEmail(currentUser.email)) return
        dao.updatePasswordResetRequest(
            request.copy(
                status = "dismissed",
                resolvedAtMillis = System.currentTimeMillis(),
                resolutionNote = "Dismissed by Admin"
            )
        )
    }

    suspend fun signOutStudent() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        if (current.isSignedIn && current.email.isNotBlank()) {
            val emailLower = current.email.trim().lowercase()
            val saved = dao.getStudentAccountByEmail(emailLower)
            if (saved != null) {
                dao.upsertStudentAccount(
                    saved.copy(
                        bellisPoints = current.bellisPoints,
                        hasOrderedBefore = current.hasOrderedBefore,
                        referralCount = current.referralCount,
                        referralBonusEarned = current.referralBonusEarned
                    )
                )
            }
        }
        dao.upsertProfile(current.copy(isSignedIn = false))
    }
}
