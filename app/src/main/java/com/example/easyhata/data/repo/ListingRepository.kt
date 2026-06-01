package com.example.easyhata.data.repo

import com.example.easyhata.data.api.ApiService
import com.example.easyhata.data.model.Listing
import com.example.easyhata.data.model.ListingsResponse
import javax.inject.Inject

class ListingRepository @Inject constructor(
    private val api: ApiService
) {
    suspend fun getFilteredProperties(
        city: String? = null,
        type: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        bedrooms: Int? = null
    ): Result<ListingsResponse> {
        return try {
            Result.success(api.getFilteredProperties(city, type, minPrice, maxPrice, bedrooms))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPropertyById(id: String): Result<Listing> {
        return try {
            Result.success(api.getPropertyById(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCities(): Result<List<String>> {
        return try {
            Result.success(api.getCities())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFavorites(): Result<List<Listing>> {
        return try {
            val response = api.getFavorites()
            val listings = response.map { wrapper ->
                wrapper.property.copy(isFavorite = true)
            }
            Result.success(listings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addFavorite(id: String): Result<okhttp3.ResponseBody> {
        return try {
            Result.success(api.addFavorite(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(id: String): Result<okhttp3.ResponseBody> {
        return try {
            Result.success(api.removeFavorite(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}