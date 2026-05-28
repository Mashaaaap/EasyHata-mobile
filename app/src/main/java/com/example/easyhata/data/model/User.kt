package com.example.easyhata.data.model
data class User(
    val id: Int,
    val email: String,
    val role: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val imageUrl: String? = null
)