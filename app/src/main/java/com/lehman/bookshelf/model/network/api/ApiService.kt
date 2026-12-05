package com.lehman.bookshelf.model.network.api

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.lehman.bookshelf.model.network.dto.LookupResponseDto
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("search.json")
    suspend fun requestBooks(
        @Query("q") query: String,
        @Query("fields") fields: String,
        @Query("limit") limit: Int = 30,
        @Query("page") page: Int = 1
    ) : LookupResponseDto
    companion object {
        const val BASE_URL = "https://openlibrary.org/"

        private val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        fun clientApp(client: OkHttpClient = OkHttpClient()): ApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }
}