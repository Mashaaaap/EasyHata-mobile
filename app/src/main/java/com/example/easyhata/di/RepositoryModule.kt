package com.example.easyhata.di

import com.example.easyhata.data.api.ApiService
import com.example.easyhata.data.repo.AuthRepository
import com.example.easyhata.data.repo.ChatRepository
import com.example.easyhata.data.repo.ListingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideListingRepository(api: ApiService): ListingRepository {
        return ListingRepository(api)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(api: ApiService): AuthRepository {
        return AuthRepository(api)
    }

    @Provides
    @Singleton
    fun provideChatRepository(api: ApiService): ChatRepository {
        return ChatRepository(api)
    }
}
