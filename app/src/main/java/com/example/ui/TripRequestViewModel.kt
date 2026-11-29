package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BellisDatabase
import com.example.data.local.TripRequestEntity
import com.example.data.local.TripRequestRepository
import com.example.domain.CartItem
import com.example.domain.PricingEngine
import com.example.domain.PricingMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TripRequestsLoadState {
    data object Loading : TripRequestsLoadState
    data class Success(val items: List<TripRequestEntity>) : TripRequestsLoadState
    data class Error(val message: String) : TripRequestsLoadState
}

data class TripRequestDraft(
    val pickupLocation: String = "",
    val destination: String = "",
    val serviceType: String = PricingEngine.serviceTypes.first(),
    val itemCategory: String = "Parcels",
    val itemDescription: String = "",
    val isScheduled: Boolean = false,
    val scheduledDateLabel: String = "Today",
    val scheduledTimeWindow: String = "Past 4pm · 4:30 PM",
    val scheduledForMillis: Long = 0L,
    val pricingMode: PricingMode = PricingMode.CAMPUS_HOTSPOTS,
    val selectedZoneIndex: Int = 0,
    val distanceKm: Float = 0f,
    val isBulky: Boolean = false,
    val priority: String = "Standard",
    val contactPhone: String = "",
    val pickupError: String? = null,
    val destinationError: String? = null
) {
    val calculatedFeeKsh: Int
        get() = PricingEngine.calculateSmartFee(
            mode = pricingMode,
            zoneIndex = selectedZoneIndex,
            additionalKm = distanceKm,
            isBulky = isBulky,
            priority = priority
        )

    val activeZoneTitle: String
        get() = if (pricingMode == PricingMode.CAMPUS_HOTSPOTS) {
            PricingEngine.campusZones.getOrElse(selectedZoneIndex) { PricingEngine.campusZones.first() }.title
        } else {
            "Njoro & Beyond (${distanceKm} km)"
        }

    val scheduleSummary: String
        get() = if (isScheduled) "$scheduledDateLabel · $scheduledTimeWindow" else "ASAP (Dispatch Now)"
}

data class TripRequestScreenState(
    val draft: TripRequestDraft = TripRequestDraft(),
    val loadState: TripRequestsLoadState = TripRequestsLoadState.Loading,
    val allTrips: List<TripRequestEntity> = emptyList(),
    val filteredTrips: List<TripRequestEntity> = emptyList(),
    val statusFilter: String = "all",
    val serviceTypeFilter: String = "All",
    val totalCount: Int = 0,
    val scheduledCount: Int = 0,
    val pendingCount: Int = 0,
    val inTransitCount: Int = 0,
    val completedCount: Int = 0,
    val totalFeeKsh: Int = 0,
    val isSaving: Boolean = false
)

typealias TripViewModel = TripRequestViewModel

class TripRequestViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TripRequestRepository(
        BellisDatabase.getInstance(application).tripRequestDao()
    )

    private val _draft = MutableStateFlow(TripRequestDraft())
    private val _statusFilter = MutableStateFlow("all")
    private val _serviceTypeFilter = MutableStateFlow("All")
    private val _isSaving = MutableStateFlow(false)

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val toastMessages = _toastMessages.asSharedFlow()

    private val loadStateFlow = repository.allTripRequests
        .map<List<TripRequestEntity>, TripRequestsLoadState> { TripRequestsLoadState.Success(it) }
        .catch { emit(TripRequestsLoadState.Error(it.localizedMessage ?: "Unable to load trip requests")) }

    val uiState: StateFlow<TripRequestScreenState> = combine(
        _draft,
        loadStateFlow,
        _statusFilter,
        _serviceTypeFilter,
        _isSaving
    ) { draft, loadState, statusFilter, serviceFilter, isSaving ->
        val allTrips = (loadState as? TripRequestsLoadState.Success)?.items.orEmpty()
        val filtered = allTrips.filter { trip ->
            val matchesStatus = when (statusFilter) {
                "all" -> true
                "scheduled" -> trip.isScheduled
                else -> trip.status == statusFilter
            }
            val matchesService = serviceFilter == "All" || trip.serviceType == serviceFilter
            matchesStatus && matchesService
        }
        TripRequestScreenState(
            draft = draft,
            loadState = loadState,
            allTrips = allTrips,
            filteredTrips = filtered,
            statusFilter = statusFilter,
            serviceTypeFilter = serviceFilter,
            totalCount = allTrips.size,
            scheduledCount = allTrips.count { it.isScheduled && it.status !in listOf("completed", "cancelled") },
            pendingCount = allTrips.count { it.status == "pending" || it.status == "assigned" },
            inTransitCount = allTrips.count { it.status == "in_transit" },
            completedCount = allTrips.count { it.status == "completed" },
            totalFeeKsh = allTrips.filter { it.status != "cancelled" }.sumOf { it.deliveryFeeKsh },
            isSaving = isSaving
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TripRequestScreenState()
    )

    fun updatePickupLocation(value: String) {
        _draft.update { it.copy(pickupLocation = value, pickupError = null) }
    }

    fun updateDestination(value: String) {
        _draft.update { it.copy(destination = value, destinationError = null) }
    }

    fun updateServiceType(serviceType: String) {
        _draft.update { it.copy(serviceType = serviceType) }
    }

    fun updateItemCategory(category: String) {
        _draft.update { it.copy(itemCategory = category) }
    }

    fun updateItemDescription(description: String) {
        _draft.update { it.copy(itemDescription = description) }
    }

    fun updatePricingMode(mode: PricingMode) {
        _draft.update { it.copy(pricingMode = mode) }
    }

    fun updateZoneIndex(index: Int) {
        _draft.update { it.copy(selectedZoneIndex = index) }
    }

    fun updateDistanceKm(distanceKm: Float) {
        _draft.update { it.copy(distanceKm = distanceKm.coerceIn(0f, 10f)) }
    }

    fun toggleBulky() {
        _draft.update { it.copy(isBulky = !it.isBulky) }
    }

    fun updatePriority(priority: String) {
        _draft.update { it.copy(priority = priority) }
    }

    fun updateContactPhone(phone: String) {
        _draft.update { it.copy(contactPhone = phone) }
    }

    fun prefillContactPhoneIfBlank(phone: String) {
        if (phone.isBlank()) return
        _draft.update { draft ->
            if (draft.contactPhone.isBlank()) draft.copy(contactPhone = phone) else draft
        }
    }

    fun swapRouteLocations() {
        _draft.update {
            it.copy(
                pickupLocation = it.destination,
                destination = it.pickupLocation,
                pickupError = null,
                destinationError = null
            )
        }
    }

    fun setScheduledMode(isScheduled: Boolean) {
        _draft.update {
            it.copy(
                isScheduled = isScheduled,
                scheduledForMillis = if (isScheduled && it.scheduledForMillis == 0L) {
                    System.currentTimeMillis() + 3_600_000L
                } else {
                    it.scheduledForMillis
                }
            )
        }
    }

    fun updateScheduledDate(dateLabel: String, epochMillis: Long) {
        _draft.update {
            it.copy(
                isScheduled = true,
                scheduledDateLabel = dateLabel,
                scheduledForMillis = epochMillis
            )
        }
    }

    fun updateScheduledTimeWindow(timeWindow: String) {
        _draft.update {
            it.copy(
                isScheduled = true,
                scheduledTimeWindow = timeWindow
            )
        }
    }

    fun appendQuickNote(noteSnippet: String) {
        _draft.update { current ->
            val existing = current.itemDescription.trim()
            val updated = when {
                existing.isBlank() -> noteSnippet
                existing.contains(noteSnippet, ignoreCase = true) -> existing
                else -> "$existing · $noteSnippet"
            }
            current.copy(itemDescription = updated)
        }
    }

    fun setStatusFilter(status: String) {
        _statusFilter.value = status
    }

    fun setServiceTypeFilter(serviceType: String) {
        _serviceTypeFilter.value = serviceType
    }

    fun createTripRequest(
        addToCart: ((CartItem) -> Unit)? = null,
        onSaved: (() -> Unit)? = null
    ) {
        val current = _draft.value
        val cleanPickup = current.pickupLocation.trim()
        val cleanDestination = current.destination.trim()

        if (cleanPickup.isBlank() || cleanDestination.isBlank()) {
            _draft.update {
                it.copy(
                    pickupError = if (cleanPickup.isBlank()) "Enter a pickup location" else null,
                    destinationError = if (cleanDestination.isBlank()) "Enter a destination" else null
                )
            }
            return
        }

        val feeKsh = current.calculatedFeeKsh
        val cleanNotes = current.itemDescription.trim()
        val effectiveScheduleTime = if (current.isScheduled) current.scheduledTimeWindow else "ASAP (Now)"
        val effectiveScheduleDate = if (current.isScheduled) current.scheduledDateLabel else "Today"
        val effectiveScheduleMillis = if (current.isScheduled) {
            current.scheduledForMillis.takeIf { it > 0L } ?: (System.currentTimeMillis() + 3_600_000L)
        } else 0L

        val entity = TripRequestEntity(
            pickupLocation = cleanPickup,
            destination = cleanDestination,
            serviceType = current.serviceType,
            itemCategory = current.itemCategory,
            itemDescription = cleanNotes,
            notes = cleanNotes,
            isScheduled = current.isScheduled,
            scheduledDateLabel = effectiveScheduleDate,
            scheduledTimeWindow = effectiveScheduleTime,
            scheduledForMillis = effectiveScheduleMillis,
            pricingMode = current.pricingMode.name,
            zoneTitle = current.activeZoneTitle,
            distanceKm = if (current.pricingMode == PricingMode.NJORO_BEYOND) current.distanceKm else 0f,
            isBulky = current.isBulky,
            priority = current.priority,
            estimatedItemBudgetKsh = 0,
            deliveryFeeKsh = feeKsh,
            contactPhone = current.contactPhone.trim(),
            status = "pending"
        )

        viewModelScope.launch {
            _isSaving.value = true
            try {
                val createdId = repository.createTripRequest(entity)
                addToCart?.invoke(
                    CartItem(
                        id = "trip-$createdId-${System.currentTimeMillis()}",
                        name = "${current.serviceType} · ${current.itemCategory}",
                        priceKsh = feeKsh,
                        qty = 1,
                        type = "errand",
                        details = "$cleanPickup → $cleanDestination (${current.scheduleSummary})"
                    )
                )
                _draft.update {
                    it.copy(
                        pickupLocation = "",
                        destination = "",
                        itemDescription = "",
                        pickupError = null,
                        destinationError = null
                    )
                }
                val label = if (current.isScheduled) "Scheduled trip" else "Trip request"
                _toastMessages.tryEmit("$label TR-${createdId.toString().padStart(4, '0')} saved")
                onSaved?.invoke()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun createScoutTripRequest(
        shop: String,
        itemRequest: String,
        destination: String,
        budgetKsh: Int,
        notes: String,
        contactPhone: String = "",
        addToCart: ((CartItem) -> Unit)? = null
    ) {
        val cleanShop = shop.trim()
        val cleanRequest = itemRequest.trim()
        if (cleanShop.isBlank() || cleanRequest.isBlank()) return
        val cleanDest = destination.trim().ifBlank { "Campus delivery" }
        val feeKsh = PricingEngine.deliveryFeeForLocation(cleanDest)

        viewModelScope.launch {
            val createdId = repository.createTripRequest(
                TripRequestEntity(
                    pickupLocation = cleanShop,
                    destination = cleanDest,
                    serviceType = "Scout a Shop",
                    itemCategory = "Shopping",
                    itemDescription = listOf(cleanRequest, notes.trim()).filter { it.isNotBlank() }.joinToString(" — "),
                    pricingMode = PricingMode.CAMPUS_HOTSPOTS.name,
                    zoneTitle = cleanDest,
                    estimatedItemBudgetKsh = budgetKsh.coerceAtLeast(0),
                    deliveryFeeKsh = feeKsh,
                    contactPhone = contactPhone.trim(),
                    status = "pending"
                )
            )
            addToCart?.invoke(
                CartItem(
                    id = "scout-$createdId-${System.currentTimeMillis()}",
                    name = cleanRequest,
                    hotel = cleanShop,
                    priceKsh = budgetKsh.coerceAtLeast(0),
                    qty = 1,
                    type = "errand",
                    details = notes.trim().ifBlank { "Runner to confirm availability" }
                )
            )
            _toastMessages.tryEmit("Scout trip TR-${createdId.toString().padStart(4, '0')} saved")
        }
    }

    fun submitTripViaWhatsApp(
        customerName: String = "",
        addToCart: ((CartItem) -> Unit)? = null,
        onWhatsAppMessageReady: (String) -> Unit
    ) {
        val current = _draft.value
        val cleanPickup = current.pickupLocation.trim()
        val cleanDestination = current.destination.trim()

        if (cleanPickup.isBlank() || cleanDestination.isBlank()) {
            _draft.update {
                it.copy(
                    pickupError = if (cleanPickup.isBlank()) "Enter a pickup location" else null,
                    destinationError = if (cleanDestination.isBlank()) "Enter a destination" else null
                )
            }
            return
        }

        val feeKsh = current.calculatedFeeKsh
        val cleanNotes = current.itemDescription.trim()
        val effectiveScheduleTime = if (current.isScheduled) current.scheduledTimeWindow else "ASAP (Now)"
        val effectiveScheduleDate = if (current.isScheduled) current.scheduledDateLabel else "Today"
        val effectiveScheduleMillis = if (current.isScheduled) {
            current.scheduledForMillis.takeIf { it > 0L } ?: (System.currentTimeMillis() + 3_600_000L)
        } else 0L

        val entity = TripRequestEntity(
            pickupLocation = cleanPickup,
            destination = cleanDestination,
            serviceType = current.serviceType,
            itemCategory = current.itemCategory,
            itemDescription = cleanNotes,
            notes = cleanNotes,
            isScheduled = current.isScheduled,
            scheduledDateLabel = effectiveScheduleDate,
            scheduledTimeWindow = effectiveScheduleTime,
            scheduledForMillis = effectiveScheduleMillis,
            pricingMode = current.pricingMode.name,
            zoneTitle = current.activeZoneTitle,
            distanceKm = if (current.pricingMode == PricingMode.NJORO_BEYOND) current.distanceKm else 0f,
            isBulky = current.isBulky,
            priority = current.priority,
            estimatedItemBudgetKsh = 0,
            deliveryFeeKsh = feeKsh,
            contactPhone = current.contactPhone.trim(),
            status = "pending"
        )

        viewModelScope.launch {
            _isSaving.value = true
            try {
                val createdId = repository.createTripRequest(entity)
                addToCart?.invoke(
                    CartItem(
                        id = "trip-$createdId-${System.currentTimeMillis()}",
                        name = "${current.serviceType} · ${current.itemCategory}",
                        priceKsh = feeKsh,
                        qty = 1,
                        type = "errand",
                        details = "$cleanPickup → $cleanDestination (${current.scheduleSummary})"
                    )
                )
                val messageText = PricingEngine.buildWhatsAppTripSummary(
                    tripId = createdId,
                    customerName = customerName,
                    pickupLocation = cleanPickup,
                    destination = cleanDestination,
                    serviceType = current.serviceType,
                    itemCategory = current.itemCategory,
                    priority = current.priority,
                    isBulky = current.isBulky,
                    zoneTitle = current.activeZoneTitle,
                    itemDescription = cleanNotes,
                    notes = cleanNotes,
                    isScheduled = current.isScheduled,
                    scheduledDateLabel = effectiveScheduleDate,
                    scheduledTimeWindow = effectiveScheduleTime,
                    contactPhone = current.contactPhone,
                    deliveryFeeKsh = feeKsh
                )
                _draft.update {
                    it.copy(
                        pickupLocation = "",
                        destination = "",
                        itemDescription = "",
                        pickupError = null,
                        destinationError = null
                    )
                }
                val label = if (current.isScheduled) "Scheduled pass" else "Trip"
                _toastMessages.tryEmit("$label TR-${createdId.toString().padStart(4, '0')} saved! Opening WhatsApp.")
                onWhatsAppMessageReady(messageText)
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun buildWhatsAppMessageForTrip(
        trip: TripRequestEntity,
        customerName: String = ""
    ): String {
        return PricingEngine.buildWhatsAppTripSummary(
            tripId = trip.id,
            customerName = customerName,
            pickupLocation = trip.pickupLocation,
            destination = trip.destination,
            serviceType = trip.serviceType,
            itemCategory = trip.itemCategory,
            priority = trip.priority,
            isBulky = trip.isBulky,
            zoneTitle = trip.zoneTitle,
            itemDescription = trip.itemDescription,
            notes = trip.notes.ifBlank { trip.itemDescription },
            isScheduled = trip.isScheduled,
            scheduledDateLabel = trip.scheduledDateLabel,
            scheduledTimeWindow = trip.scheduledTimeWindow,
            contactPhone = trip.contactPhone,
            deliveryFeeKsh = trip.deliveryFeeKsh
        )
    }

    fun updateTripStatus(id: Long, status: String, runner: String? = null) {
        viewModelScope.launch {
            repository.updateStatus(id, status, runner)
            _toastMessages.tryEmit(
                "Trip TR-${id.toString().padStart(4, '0')} -> ${status.replace('_', ' ')}"
            )
        }
    }

    fun deleteTripRequest(id: Long) {
        viewModelScope.launch {
            repository.deleteTripRequest(id)
            _toastMessages.tryEmit("Trip request TR-${id.toString().padStart(4, '0')} deleted")
        }
    }
}
