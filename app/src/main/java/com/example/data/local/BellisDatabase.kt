package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        HotelEntity::class,
        MenuItemEntity::class,
        OrderEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BellisDatabase : RoomDatabase() {
    abstract fun bellisDao(): BellisDao

    companion object {
        @Volatile
        private var INSTANCE: BellisDatabase? = null

        fun getInstance(context: Context): BellisDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BellisDatabase::class.java,
                    "bellis_trips_db"
                )
                    .addCallback(SeedCallback())
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(dao: BellisDao) {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(UserProfileEntity())
            }
            if (dao.countHotels() > 0) return

            val grillId = dao.insertHotel(
                HotelEntity(
                    name = "The Grill Master Njoro",
                    category = "Fast Food & Snacks",
                    area = "Main Gate Area",
                    deliveryTime = "15-20 min",
                    rating = "4.7",
                    priceRange = "$$",
                    coverKey = "grill"
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = grillId,
                    hotelName = "The Grill Master Njoro",
                    name = "Double Cheddar Burger",
                    description = "Flame-grilled beef patty, melted cheddar, smoky house sauce & brioche bun.",
                    priceKsh = 350,
                    category = "Mains",
                    featured = true
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = grillId,
                    hotelName = "The Grill Master Njoro",
                    name = "Masala Fries Box",
                    description = "Crispy golden potato chips tossed in signature Njoro spice mix.",
                    priceKsh = 180,
                    category = "Sides",
                    featured = true
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = grillId,
                    hotelName = "The Grill Master Njoro",
                    name = "Nyama Choma Skewers",
                    description = "Charcoal-seared beef skewers with kachumbari salsa.",
                    priceKsh = 420,
                    category = "Mains",
                    featured = false
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = grillId,
                    hotelName = "The Grill Master Njoro",
                    name = "Chilled Mango Juice",
                    description = "Fresh blended mango juice served ice cold.",
                    priceKsh = 100,
                    category = "Drinks",
                    featured = false
                )
            )

            val messId = dao.insertHotel(
                HotelEntity(
                    name = "Mess B Main",
                    category = "Featured Spots",
                    area = "Internal Messes",
                    deliveryTime = "10-15 min",
                    rating = "4.5",
                    priceRange = "$",
                    coverKey = "mess"
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = messId,
                    hotelName = "Mess B Main",
                    name = "Spiced Beef Pilau",
                    description = "Fragrant coastal rice slow-cooked with tender beef and fresh kachumbari.",
                    priceKsh = 250,
                    category = "Mains",
                    featured = true
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = messId,
                    hotelName = "Mess B Main",
                    name = "Chapati & Beef Stew",
                    description = "Two soft layered chapatis with rich slow-simmered beef stew.",
                    priceKsh = 220,
                    category = "Mains",
                    featured = true
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = messId,
                    hotelName = "Mess B Main",
                    name = "Campus Breakfast Combo",
                    description = "Spiced Kenyan chai, two mandazis, and a Spanish omelette.",
                    priceKsh = 160,
                    category = "Mains",
                    featured = false
                )
            )

            val njokerioId = dao.insertHotel(
                HotelEntity(
                    name = "Njokerio Delight",
                    category = "Featured Spots",
                    area = "Njokerio & Off-Campus",
                    deliveryTime = "25-35 min",
                    rating = "4.8",
                    priceRange = "$$",
                    coverKey = "food_hero"
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = njokerioId,
                    hotelName = "Njokerio Delight",
                    name = "Chicken Pilau Special",
                    description = "Aromatic spiced rice with roasted chicken quarters and fresh lime.",
                    priceKsh = 280,
                    category = "Mains",
                    featured = true
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = njokerioId,
                    hotelName = "Njokerio Delight",
                    name = "Beef Samosa Trio",
                    description = "Three crunchy hand-folded samosas with chilli tamarind dip.",
                    priceKsh = 120,
                    category = "Sides",
                    featured = false
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = njokerioId,
                    hotelName = "Njokerio Delight",
                    name = "Passion Fruit Refresher",
                    description = "Freshly pressed passion fruit juice with mint.",
                    priceKsh = 90,
                    category = "Drinks",
                    featured = false
                )
            )

            val gate420Id = dao.insertHotel(
                HotelEntity(
                    name = "Gate 420 Kitchen",
                    category = "Fast Food & Snacks",
                    area = "Main Gate Area",
                    deliveryTime = "15-25 min",
                    rating = "4.6",
                    priceRange = "$",
                    coverKey = "food_hero"
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = gate420Id,
                    hotelName = "Gate 420 Kitchen",
                    name = "Loaded Chicken Shawarma",
                    description = "Warm pita wrap stuffed with garlic chicken, fries, and house mayo.",
                    priceKsh = 260,
                    category = "Mains",
                    featured = true
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = gate420Id,
                    hotelName = "Gate 420 Kitchen",
                    name = "Smokie Pasua & Chips",
                    description = "Two street-style smokies with kachumbari and crispy chips.",
                    priceKsh = 190,
                    category = "Sides",
                    featured = false
                )
            )
            dao.insertMenuItem(
                MenuItemEntity(
                    hotelId = gate420Id,
                    hotelName = "Gate 420 Kitchen",
                    name = "Cold Soda 500ml",
                    description = "Chilled bottled soft drink.",
                    priceKsh = 80,
                    category = "Drinks",
                    featured = false
                )
            )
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
