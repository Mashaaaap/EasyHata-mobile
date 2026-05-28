package com.example.easyhata.data.api

object TokenStorage {
    private var token: String? = null
    fun saveToken(value: String) { token = value }
    fun getToken(): String? = token
    fun clear() { token = null }
    fun hasToken(): Boolean = token != null
}