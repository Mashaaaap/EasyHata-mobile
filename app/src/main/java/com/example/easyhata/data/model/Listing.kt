package com.example.easyhata.data.model

data class Listing(
    val id: String,
    val title: String,
    val description: String,
    val type: String?,
    val price: Double,
    val currency: String?,
    val periodOfPrice: String?,
    val countOfBedrooms: Int?,
    val countOfBathrooms: Int?,
    val floor: Int?,
    val unitNumber: String?,
    val areaSize: Double,
    val status: String?,
    val city: String?,
    val district: String?,
    val street: String?,
    val houseNumber: String?,
    val latitude: Double?,
    val longitude: Double?,
    val images: List<String>?,
    val owner: OwnerInfo?,
    val isFavorite: Boolean = false
)

data class OwnerInfo(
    val id: Int,
    val firstName: String?,
    val lastName: String?
)

data class ListingsResponse(
    val data: List<Listing>,
    val total: Int
)

data class FavouritePropertyWrapper(
    val id: Int,
    val userId: Int,
    val propertyId: Int,
    val property: Listing,
    val createdAt: String
)