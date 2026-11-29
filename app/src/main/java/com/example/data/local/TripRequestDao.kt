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

    @Query("SELECT * FROM trip_requests WHERE isScheduled = 1 ORDER BY scheduledForMillis ASC, createdAtMillis DESC")
    fun observeScheduledTripRequests(): Flow<List<TripRequestEntity>>

    @Query("SELECT COUNT(*) FROM trip_requests WHERE isScheduled = 1 AND status NOT IN ('completed', 'cancelled')")
    fun observeActiveScheduledCount(): Flow<Int>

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

    @Query(
        """
        UPDATE trip_requests
        SET isScheduled = :isScheduled,
            scheduledDateLabel = :dateLabel,
            scheduledTimeWindow = :timeWindow,
            scheduledForMillis = :scheduledForMillis,
            updatedAtMillis = :updatedAtMillis
        WHERE id = :id
        """
    )
    suspend fun updateTripSchedule(
        id: Long,
        isScheduled: Boolean,
        dateLabel: String,
        timeWindow: String,
        scheduledForMillis: Long,
        updatedAtMillis: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM trip_requests WHERE id = :id")
    suspend fun deleteTripRequestById(id: Long)
}
