package de.inspectius.move.di

import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.inspectius.move.data.remote.ItemApi
import jakarta.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import dagger.Module
import dagger.Provides
import de.inspectius.move.BuildConfig
import de.inspectius.move.auth.AuthInterceptor
import de.inspectius.move.auth.TokenAuthenticator
import de.inspectius.move.data.remote.AuthApi
import jakarta.inject.Named

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun json() = Json { ignoreUnknownKeys = true }

    @Provides @Singleton
    fun okHttp(auth: AuthInterceptor, authenticator: TokenAuthenticator): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(auth)
            .authenticator(authenticator)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                        redactHeader("Authorization")
                    })
                }
            }
            .build()

    @Provides @Singleton
    fun retrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides @Singleton
    fun itemApi(retrofit: Retrofit): ItemApi = retrofit.create()

    @Provides @Singleton @Named("plain")
    fun plainClient(): OkHttpClient = OkHttpClient.Builder().build()

    @Provides @Singleton
    fun authApi(@Named("plain") client: OkHttpClient, json: Json): AuthApi =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create()
}