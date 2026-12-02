package de.inspectius.move.data.remote

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface ItemApi {
    @Headers("Content-Type: application/json")
    @GET("items")
    suspend fun getItems(@Header("Accept-Language") language: String): List<ItemDto>

    @Headers("Content-Type: application/json")
    @GET("items/page")
    suspend fun getPageItems(@Query("page") page: Int, @Query("pageSize", ) pageSize: Int, @Header("Accept-Language") language: String): PageDto<ItemDto>

    @Headers("Content-Type: application/json")
    @GET("items/{id}")
    suspend fun getItem(@Path("id" ) id: Long, @Header("Accept-Language") language: String): ItemDto
}