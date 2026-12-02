package com.example.mobdevvk.di

import com.example.mobdevvk.data.AppDetailsRepositoryImpl
import com.example.mobdevvk.data.AppRepositoryImpl
import com.example.mobdevvk.data.FakeRatingApi
import com.example.mobdevvk.data.RatingApi
import com.example.mobdevvk.domain.AppDetailsRepository
import com.example.mobdevvk.domain.AppRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    @Singleton
    fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    @Binds
    @Singleton
    fun bindAppDetailsRepository(impl: AppDetailsRepositoryImpl): AppDetailsRepository

    @Binds
    @Singleton
    fun bindRatingApi(impl: FakeRatingApi): RatingApi
}
