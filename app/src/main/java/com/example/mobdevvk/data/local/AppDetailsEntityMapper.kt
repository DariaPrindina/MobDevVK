package com.example.mobdevvk.data.local

import com.example.mobdevvk.domain.AppDetails
import com.example.mobdevvk.domain.Category
import javax.inject.Inject

class AppDetailsEntityMapper @Inject constructor() {

    fun toDomain(entity: AppDetailsEntity): AppDetails = AppDetails(
        id = entity.id,
        name = entity.name,
        developer = entity.developer,
        category = Category.entries.firstOrNull { it.name == entity.category } ?: Category.OTHER,
        ageRating = entity.ageRating,
        size = entity.size,
        iconUrl = entity.iconUrl,
        screenshotUrlList = entity.screenshotUrlList,
        description = entity.description,
        isInWishlist = entity.isInWishlist,
    )

    fun toEntity(details: AppDetails): AppDetailsEntity = AppDetailsEntity(
        id = details.id,
        name = details.name,
        developer = details.developer,
        category = details.category.name,
        ageRating = details.ageRating,
        size = details.size,
        iconUrl = details.iconUrl,
        screenshotUrlList = details.screenshotUrlList,
        description = details.description,
        isInWishlist = details.isInWishlist,
    )
}
