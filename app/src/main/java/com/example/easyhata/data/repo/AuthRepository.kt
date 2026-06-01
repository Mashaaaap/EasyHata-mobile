package com.example.easyhata.data.repo

import com.example.easyhata.data.api.ApiService
import com.example.easyhata.data.api.ApiService.LoginRequest
import com.example.easyhata.data.api.ApiService.MessageResponse
import com.example.easyhata.data.api.ApiService.RegisterRequest
import com.example.easyhata.data.model.User
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val api: ApiService
) {
    suspend fun login(email: String, password: String): Result<MessageResponse> {
        return try {
            Result.success(api.login(LoginRequest(email, password)))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String,
        dateOfBirth: String
    ): Result<User> {
        return try {
            Result.success(api.register(RegisterRequest(
                email = email,
                password = password,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                dateOfBirth = dateOfBirth
            )))
        } catch (e: Exception) {
            android.util.Log.e("AUTH", "Register error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getMe(): Result<User> {
        return try {
            Result.success(api.getMe())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<MessageResponse> {
        return try {
            Result.success(api.logout())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}