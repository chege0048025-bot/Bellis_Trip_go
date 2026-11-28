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
    val customImageUri: String? = null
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
    val hasOrderedBefore: Boolean = false
)
