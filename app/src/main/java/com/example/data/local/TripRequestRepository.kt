package com.example.data.local

import kotlinx.coroutines.flow.Flow

class TripRequestRepository(private val dao: TripRequestDao) {
    val allTripRequests: Flow<List<TripRequestEntity>> = dao.observeAllTripRequests()

    fun observeByStatus(status: String): Flow<List<TripRequestEntity>> =
        dao.observeTripRequestsByStatus(status)

    fun observeByServiceType(serviceType: String): Flow<List<TripRequestEntity>> =
        dao.observeTripRequestsByServiceType(serviceType)

    suspend fun getById(id: Long): TripRequestEntity? = dao.getTripRequestById(id)

    suspend fun createTripRequest(request: TripRequestEntity): Long =
        dao.insertTripRequest(request)

    suspend fun updateTripRequest(request: TripRequestEntity) =
        dao.updateTripRequest(request.copy(updatedAtMillis = System.currentTimeMillis()))

    suspend fun updateStatus(id: Long, status: String, runner: String? = null) =
        dao.updateTripRequestStatus(
            id = id,
            status = status,
            runner = runner,
            updatedAtMillis = System.currentTimeMillis()
        )

    suspend fun deleteTripRequest(id: Long) = dao.deleteTripRequestById(id)
}
