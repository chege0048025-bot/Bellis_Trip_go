package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        HotelEntity::class,
        MenuItemEntity::class,
        OrderEntity::class,
        UserProfileEntity::class,
        StudentAccountEntity::class,
        ReferralEntity::class,
        PasswordResetRequestEntity::class,
        OfflineCacheMetadataEntity::class,
        TripRequestEntity::class,
        HotelReviewEntity::class,
        AdminSecurityEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class BellisDatabase : RoomDatabase() {
    abstract fun bellisDao(): BellisDao
    abstract fun tripRequestDao(): TripRequestDao

    companion object {
        @Volatile
        private var INSTANCE: BellisDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `trip_requests` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `pickupLocation` TEXT NOT NULL,
                        `destination` TEXT NOT NULL,
                        `serviceType` TEXT NOT NULL,
                        `itemCategory` TEXT NOT NULL,
                        `itemDescription` TEXT NOT NULL,
                        `pricingMode` TEXT NOT NULL,
                        `zoneTitle` TEXT NOT NULL,
                        `distanceKm` REAL NOT NULL,
                        `isBulky` INTEGER NOT NULL,
                        `priority` TEXT NOT NULL,
                        `estimatedItemBudgetKsh` INTEGER NOT NULL,
                        `deliveryFeeKsh` INTEGER NOT NULL,
                        `contactPhone` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `assignedRunner` TEXT,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    DELETE FROM menu_items WHERE hotelName IN (
                        'The Grill Master Njoro', 'Mess B Main', 'Njokerio Delight', 'Gate 420 Kitchen'
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    DELETE FROM hotels WHERE name IN (
                        'The Grill Master Njoro', 'Mess B Main', 'Njokerio Delight', 'Gate 420 Kitchen'
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `hotels` ADD COLUMN `reviewCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `hotels` ADD COLUMN `isFavorite` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `delivery_orders` ADD COLUMN `accountEmail` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `delivery_orders` ADD COLUMN `rewardAwarded` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `delivery_orders` ADD COLUMN `hotelName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `mealRemindersEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `dealAlertsEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hotel_reviews` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `hotelId` INTEGER NOT NULL,
                        `hotelName` TEXT NOT NULL,
                        `reviewerName` TEXT NOT NULL,
                        `reviewerEmail` TEXT NOT NULL,
                        `stars` INTEGER NOT NULL,
                        `comment` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `hotels` ADD COLUMN `isBanned` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `admin_security` (
                        `id` INTEGER PRIMARY KEY NOT NULL,
                        `adminEmail` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `saltBase64` TEXT NOT NULL,
                        `passwordSetAtMillis` INTEGER NOT NULL,
                        `failedAttempts` INTEGER NOT NULL,
                        `lockoutUntilMillis` INTEGER NOT NULL,
                        `previousPasswordHash` TEXT NOT NULL,
                        `previousSaltBase64` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `admin_security` ADD COLUMN `oneTimePasswordHash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `admin_security` ADD COLUMN `oneTimeSaltBase64` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `admin_security` ADD COLUMN `oneTimeExpiresAtMillis` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `admin_security` ADD COLUMN `loggedInWithOneTimePassword` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `referralCode` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `referredByCode` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `referralCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `referralBonusEarned` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `student_accounts` (
                        `email` TEXT PRIMARY KEY NOT NULL,
                        `name` TEXT NOT NULL,
                        `whatsapp` TEXT NOT NULL,
                        `campus` TEXT NOT NULL,
                        `yearOfStudy` TEXT NOT NULL,
                        `bellisPoints` INTEGER NOT NULL,
                        `hasOrderedBefore` INTEGER NOT NULL,
                        `referralCode` TEXT NOT NULL,
                        `referredByCode` TEXT NOT NULL,
                        `referralCount` INTEGER NOT NULL,
                        `referralBonusEarned` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `referrals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `referrerEmail` TEXT NOT NULL,
                        `referrerCode` TEXT NOT NULL,
                        `invitedEmail` TEXT NOT NULL,
                        `invitedName` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `bonusPoints` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `completedAtMillis` INTEGER
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `passwordHash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `passwordSaltBase64` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `securityQuestion1` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `securityAnswer1Hash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `securityAnswer1Salt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `securityQuestion2` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `securityAnswer2Hash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `securityAnswer2Salt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `failedRecoveryAttempts` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `recoveryLockoutUntilMillis` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `adminResetTempPasswordHash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `adminResetTempSaltBase64` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `adminResetExpiresAtMillis` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_accounts` ADD COLUMN `mustChangePassword` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `password_reset_requests` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `studentEmail` TEXT NOT NULL,
                        `studentName` TEXT NOT NULL,
                        `studentWhatsapp` TEXT NOT NULL,
                        `verificationNote` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `resolvedAtMillis` INTEGER,
                        `resolutionNote` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cache_metadata` (
                        `id` INTEGER PRIMARY KEY NOT NULL,
                        `lastCatalogSyncedAtMillis` INTEGER NOT NULL,
                        `lastOrderSyncedAtMillis` INTEGER NOT NULL,
                        `cachedHotelCount` INTEGER NOT NULL,
                        `cachedMenuItemCount` INTEGER NOT NULL,
                        `cachedOrderCount` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `user_profile` ADD COLUMN `hasCompletedOnboarding` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trip_requests` ADD COLUMN `notes` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `trip_requests` ADD COLUMN `isScheduled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `trip_requests` ADD COLUMN `scheduledDateLabel` TEXT NOT NULL DEFAULT 'Today'")
                db.execSQL("ALTER TABLE `trip_requests` ADD COLUMN `scheduledTimeWindow` TEXT NOT NULL DEFAULT 'ASAP (Now)'")
                db.execSQL("ALTER TABLE `trip_requests` ADD COLUMN `scheduledForMillis` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `trip_requests` SET `notes` = `itemDescription` WHERE `notes` = '' AND `itemDescription` != ''")
            }
        }

        fun getInstance(context: Context): BellisDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BellisDatabase::class.java,
                    "bellis_trips_db"
                )
                    .addMigrations(
                        MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4,
                        MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7,
                        MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(SeedCallback())
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(dao: BellisDao) {
            val savedProfile = dao.getProfileOnce()
            if (savedProfile == null) {
                dao.upsertProfile(UserProfileEntity())
            } else if (savedProfile.isSignedIn && savedProfile.email.isNotBlank() && savedProfile.referralCode.isBlank()) {
                val emailLower = savedProfile.email.trim().lowercase()
                val existingAcct = dao.getStudentAccountByEmail(emailLower)
                val code = existingAcct?.referralCode ?: buildDeterministicReferralCode(savedProfile.name, emailLower)
                dao.upsertProfile(savedProfile.copy(referralCode = code))
                if (existingAcct == null) {
                    dao.upsertStudentAccount(
                        StudentAccountEntity(
                            email = emailLower,
                            name = savedProfile.name,
                            whatsapp = savedProfile.whatsapp,
                            campus = savedProfile.campus,
                            yearOfStudy = savedProfile.yearOfStudy,
                            bellisPoints = savedProfile.bellisPoints,
                            hasOrderedBefore = savedProfile.hasOrderedBefore,
                            referralCode = code,
                            referredByCode = savedProfile.referredByCode,
                            referralCount = savedProfile.referralCount,
                            referralBonusEarned = savedProfile.referralBonusEarned
                        )
                    )
                }
            }
            if (dao.getAdminSecurityOnce() == null) {
                dao.upsertAdminSecurity(AdminSecurityEntity())
            }
            val hasFake = dao.countHotelsByNames(RealHotelCatalog.legacyFakeHotelNames) > 0
            val hotelCount = dao.countHotels()
            if (hasFake || hotelCount == 0) {
                dao.seedRealCatalogReplacingFake(
                    fakeNames = RealHotelCatalog.legacyFakeHotelNames,
                    specs = RealHotelCatalog.realHotels
                )
            }
            val now = System.currentTimeMillis()
            val finalHotelCount = dao.countHotels()
            val finalMenuCount = dao.countMenuItems()
            val finalOrderCount = dao.countOrders()
            val existingCache = dao.getCacheMetadataOnce()
            dao.upsertCacheMetadata(
                (existingCache ?: OfflineCacheMetadataEntity()).copy(
                    lastCatalogSyncedAtMillis = existingCache?.lastCatalogSyncedAtMillis?.takeIf { it > 0L } ?: now,
                    lastOrderSyncedAtMillis = existingCache?.lastOrderSyncedAtMillis?.takeIf { it > 0L } ?: now,
                    cachedHotelCount = finalHotelCount,
                    cachedMenuItemCount = finalMenuCount,
                    cachedOrderCount = finalOrderCount
                )
            )
        }

        fun buildDeterministicReferralCode(name: String, emailLower: String): String {
            val letters = name.ifBlank { emailLower.substringBefore('@') }
                .uppercase()
                .filter { it in 'A'..'Z' }
                .take(4)
                .padEnd(4, 'B')
            val hashNum = ((emailLower.hashCode() and 0x7FFFFFFF) % 90) + 10
            return "BELLIS-$letters$hashNum"
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    ensureSeeded(database.bellisDao())
                }
            }
        }
    }
}
