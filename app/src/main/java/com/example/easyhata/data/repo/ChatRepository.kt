package com.example.easyhata.data.repo

import com.example.easyhata.data.api.ApiService
import com.example.easyhata.data.model.ChatTokenResponse
import javax.inject.Inject

class ChatRepository @Inject constructor(
    private val api: ApiService
) {
    suspend fun getChatToken(): Result<ChatTokenResponse> {
        return try {
            Result.success(api.getChatToken())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createChannel(targetUserId: Int, propertyId: Int?): Result<Unit> {
        return try {
            api.createChannel(ApiService.CreateChannelRequest(targetUserId, propertyId))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}