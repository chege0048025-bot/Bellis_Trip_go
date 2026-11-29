package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object FoodDirectoryRoute

@Serializable
data class HotelDetailRoute(val hotelId: Long)

@Serializable
data object MarketRoute

@Serializable
data object MoveRoute

@Serializable
data object CartRoute

@Serializable
data object ProfileRoute

@Serializable
data object OrderHistoryRoute

@Serializable
data object AuthRoute

@Serializable
data object AdminRoute
