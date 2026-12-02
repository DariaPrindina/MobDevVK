package com.example.mobdevvk.domain

import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    suspend fun loadAppDetails(id: String)
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
}
