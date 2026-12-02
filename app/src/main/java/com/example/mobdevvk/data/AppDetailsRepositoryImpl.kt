package com.example.mobdevvk.data

import com.example.mobdevvk.data.local.AppDetailsDao
import com.example.mobdevvk.data.local.AppDetailsEntityMapper
import com.example.mobdevvk.domain.AppDetails
import com.example.mobdevvk.domain.AppDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppDetailsRepositoryImpl @Inject constructor(
    private val api: AppApi,
    private val appDetailsDao: AppDetailsDao,
    private val mapper: AppMapper,
    private val entityMapper: AppDetailsEntityMapper,
) : AppDetailsRepository {

    override suspend fun loadAppDetails(id: String) {
        val details = mapper.toDomain(api.getAppDetails(id))
        val isInWishlist = appDetailsDao.getAppDetails(id).first()?.isInWishlist ?: false
        appDetailsDao.insertAppDetails(entityMapper.toEntity(details.copy(isInWishlist = isInWishlist)))
    }

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { entityMapper.toDomain(it) }
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }
}
