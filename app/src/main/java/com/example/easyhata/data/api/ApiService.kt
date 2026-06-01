package com.example.easyhata.data.api

import com.example.easyhata.data.model.ChatTokenResponse
import com.example.easyhata.data.model.Listing
import com.example.easyhata.data.model.ListingsResponse
import com.example.easyhata.data.model.User
import com.example.easyhata.data.model.FavouritePropertyWrapper
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    @GET("properties/filtered")
    suspend fun getFilteredProperties(
        @Query("city") city: String? = null,
        @Query("type") type: String? = null,
        @Query("minPrice") minPrice: Double? = null,
        @Query("maxPrice") maxPrice: Double? = null,
        @Query("countOfBedrooms") bedrooms: Int? = null,
        @Query("status") status: String? = null
    ): ListingsResponse

    @GET("properties/propertyDetails/{id}")
    suspend fun getPropertyById(@Path("id") id: String): Listing

    @GET("properties/cities")
    suspend fun getCities(): List<String>

    @GET("properties/typesOfDeals")
    suspend fun getTypesOfDeals(): List<String>

    @GET("properties/propertyTypes")
    suspend fun getPropertyTypes(): List<String>

    @Multipart
    @POST("properties")
    suspend fun createProperty(
        @Part("title") title: RequestBody,
        @Part("price") price: RequestBody,
        @Part("areaSize") areaSize: RequestBody,
        @Part images: List<MultipartBody.Part>?
    ): Listing

    @POST("auth/registerUser")
    suspend fun register(@Body body: RegisterRequest): User

    @POST("auth/loginUser")
    suspend fun login(@Body body: LoginRequest): MessageResponse

    @GET("auth/me")
    suspend fun getMe(): User

    @POST("auth/logout")
    suspend fun logout(): MessageResponse

    @GET("favourite-properties")
    suspend fun getFavorites(): List<FavouritePropertyWrapper>

    @POST("favourite-properties/{id}")
    suspend fun addFavorite(@Path("id") id: String): okhttp3.ResponseBody

    @DELETE("favourite-properties/{id}")
    suspend fun removeFavorite(@Path("id") id: String): okhttp3.ResponseBody

    @GET("chat/token")
    suspend fun getChatToken(): ChatTokenResponse

    @POST("chat/channel")
    suspend fun createChannel(@Body body: CreateChannelRequest): okhttp3.ResponseBody
    data class CreateChannelRequest(val targetUserId: Int, val propertyId: Int?)
    data class LoginRequest(val email: String, val password: String)
    data class RegisterRequest(
        val email: String,
        val password: String,
        val firstName: String,
        val lastName: String,
        val phone: String,
        val dateOfBirth: String,
        val role: String = "customer"
    )
    data class MessageResponse(val message: String)
}