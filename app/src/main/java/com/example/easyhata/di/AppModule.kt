package com.example.easyhata.di

import com.example.easyhata.data.api.ApiService
import com.example.easyhata.data.api.TokenStorage
import com.example.easyhata.util.SessionManager
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.Interceptor
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCookieJar(sessionManager: SessionManager): CookieJar {
        return object : CookieJar {
            private val cookieStore = mutableMapOf<String, Cookie>()

            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                cookies.forEach { cookieStore[it.name] = it }
                android.util.Log.d("COOKIES", "Saved cookies: ${cookies.map { "${it.name}=${it.value.take(20)}" }}")

                cookies.find { it.name == "access_token" }?.let {
                    TokenStorage.saveToken(it.value)
                    sessionManager.saveToken(it.value)
                    android.util.Log.d("COOKIES", "Token saved!")
                }
            }

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                val cookies = cookieStore.values.toList()
                android.util.Log.d("COOKIES", "Loading for $url: ${cookies.map { it.name }}")
                return cookies
            }
        }
    }

    @Provides
    @Singleton
    fun provideOkHttp(cookieJar: CookieJar, sessionManager: SessionManager): OkHttpClient {
        val logging = HttpLoggingInterceptor { message ->
            android.util.Log.d("OKHTTP", message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            val response = chain.proceed(request)

            // якщо це логін або реєстрація — шукаємо токен в заголовках
            if (request.url.encodedPath.contains("loginUser") ||
                request.url.encodedPath.contains("registerUser")) {
                response.headers("set-cookie").forEach { cookieHeader ->
                    android.util.Log.d("COOKIES", "Raw cookie: $cookieHeader")
                    if (cookieHeader.contains("access_token=")) {
                        val token = cookieHeader
                            .split(";")
                            .firstOrNull { it.trim().startsWith("access_token=") }
                            ?.substringAfter("access_token=")
                            ?.trim()
                        if (!token.isNullOrEmpty()) {
                            TokenStorage.saveToken(token)
                            sessionManager.saveToken(token)
                            android.util.Log.d("COOKIES", "Token extracted: ${token.take(20)}...")
                        }
                    }
                }
            }

            // додаємо токен до всіх запитів
            val token = sessionManager.getToken()
            if (token != null && !request.url.encodedPath.contains("loginUser")) {
                val newRequest = request.newBuilder()
                    .addHeader("Cookie", "access_token=$token")
                    .build()
                response.close()
                return@Interceptor chain.proceed(newRequest)
            }

            response
        }

        return OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttp: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://easyhata-gyjyu.ondigitalocean.app/backend/")
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)

}