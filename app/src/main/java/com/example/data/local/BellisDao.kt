package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BellisDao {
    @Transaction
    @Query("SELECT * FROM hotels ORDER BY id ASC")
    fun observeHotelsWithItems(): Flow<List<HotelWithMenuItems>>

    @Query("SELECT * FROM hotels WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getHotelByName(name: String): HotelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotel(hotel: HotelEntity): Long

    @Update
    suspend fun updateHotel(hotel: HotelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Query("DELETE FROM menu_items WHERE id = :itemId")
    suspend fun deleteMenuItemById(itemId: Long)

    @Query("SELECT * FROM menu_items WHERE id = :itemId LIMIT 1")
    suspend fun getMenuItemById(itemId: Long): MenuItemEntity?

    @Query("SELECT COUNT(*) FROM hotels")
    suspend fun countHotels(): Int

    @Query("SELECT * FROM delivery_orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE delivery_orders SET status = :status, assignedRunner = :runner WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String, runner: String?)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}
