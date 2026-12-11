package com.example.mobdevvk.domain

import javax.inject.Inject

class GetRelatedAppsUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(id: String): RelatedApps = RelatedApps(
        similarApps = repository.getApps().filter { it.id != id },
        showcaseApps = repository.getShowcaseApps(),
    )
}
