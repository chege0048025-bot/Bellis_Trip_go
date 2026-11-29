package com.example.data.local

import kotlinx.coroutines.flow.Flow

class TripRequestRepository(private val dao: TripRequestDao) {
    val allTripRequests: Flow<List<TripRequestEntity>> = dao.observeAllTripRequests()
    val scheduledTripRequests: Flow<List<TripRequestEntity>> = dao.observeScheduledTripRequests()
    val activeScheduledCount: Flow<Int> = dao.observeActiveScheduledCount()

    fun observeByStatus(status: String): Flow<List<TripRequestEntity>> =
        dao.observeTripRequestsByStatus(status)

    fun observeByServiceType(serviceType: String): Flow<List<TripRequestEntity>> =
        dao.observeTripRequestsByServiceType(serviceType)

    suspend fun getById(id: Long): TripRequestEntity? = dao.getTripRequestById(id)

    suspend fun createTripRequest(request: TripRequestEntity): Long =
        dao.insertTripRequest(request)

    suspend fun updateTripRequest(request: TripRequestEntity) =
        dao.updateTripRequest(request.copy(updatedAtMillis = System.currentTimeMillis()))

    suspend fun rescheduleTrip(
        id: Long,
        isScheduled: Boolean,
        dateLabel: String,
        timeWindow: String,
        scheduledForMillis: Long
    ) = dao.updateTripSchedule(
        id = id,
        isScheduled = isScheduled,
        dateLabel = dateLabel,
        timeWindow = timeWindow,
        scheduledForMillis = scheduledForMillis,
        updatedAtMillis = System.currentTimeMillis()
    )

    suspend fun updateStatus(id: Long, status: String, runner: String? = null) =
        dao.updateTripRequestStatus(
            id = id,
            status = status,
            runner = runner,
            updatedAtMillis = System.currentTimeMillis()
        )

    suspend fun deleteTripRequest(id: Long) = dao.deleteTripRequestById(id)
}
