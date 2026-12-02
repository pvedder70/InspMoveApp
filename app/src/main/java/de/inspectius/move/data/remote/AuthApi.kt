package de.inspectius.move.data.remote

import de.inspectius.move.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

//private const val BASE_URL = "http://192.168.178.22:8080/simxity/api/inspectius/"
/**
 * Use the Retrofit builder to build a retrofit object using a kotlinx.serialization converter
 */
private val retrofit = Retrofit.Builder()
    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(BuildConfig.BASE_URL)
    .build()

interface AuthApi {
    @POST("login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenResponse
}

/**
 * A public Api object that exposes the lazy-initialized Retrofit service
 */
object Api {
    val authService: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }
}