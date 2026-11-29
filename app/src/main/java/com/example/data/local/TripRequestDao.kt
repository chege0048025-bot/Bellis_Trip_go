package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TripRequestDao {
    @Query("SELECT * FROM trip_requests ORDER BY createdAtMillis DESC")
    fun observeAllTripRequests(): Flow<List<TripRequestEntity>>

    @Query("SELECT * FROM trip_requests WHERE status = :status ORDER BY createdAtMillis DESC")
    fun observeTripRequestsByStatus(status: String): Flow<List<TripRequestEntity>>

    @Query("SELECT * FROM trip_requests WHERE serviceType = :serviceType ORDER BY createdAtMillis DESC")
    fun observeTripRequestsByServiceType(serviceType: String): Flow<List<TripRequestEntity>>

    @Query("SELECT * FROM trip_requests WHERE id = :id LIMIT 1")
    suspend fun getTripRequestById(id: Long): TripRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripRequest(request: TripRequestEntity): Long

    @Update
    suspend fun updateTripRequest(request: TripRequestEntity)

    @Query(
        """
        UPDATE trip_requests
        SET status = :status,
            assignedRunner = COALESCE(:runner, assignedRunner),
            updatedAtMillis = :updatedAtMillis
        WHERE id = :id
        """
    )
    suspend fun updateTripRequestStatus(
        id: Long,
        status: String,
        runner: String? = null,
        updatedAtMillis: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM trip_requests WHERE id = :id")
    suspend fun deleteTripRequestById(id: Long)
}
