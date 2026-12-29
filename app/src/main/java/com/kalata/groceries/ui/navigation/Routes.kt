package com.kalata.groceries.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ProductListRoute

@Serializable
data class ProductDetailsRoute(val productId: String)
