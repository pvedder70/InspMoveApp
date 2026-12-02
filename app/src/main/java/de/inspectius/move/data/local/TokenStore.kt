package de.inspectius.move.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authStore by preferencesDataStore("auth")

@Singleton
class TokenStore @Inject constructor(@ApplicationContext private val ctx: Context) {
    private val ACCESS = stringPreferencesKey("access")
    private val REFRESH = stringPreferencesKey("refresh")

    val accessToken: Flow<String?> = ctx.authStore.data.map { it[ACCESS] }.distinctUntilChanged()

    suspend fun refreshToken(): String? = ctx.authStore.data.first()[REFRESH]

    suspend fun save(access: String, refresh: String) {
        ctx.authStore.edit { it[ACCESS] = access; it[REFRESH] = refresh }
    }

    suspend fun clear() { ctx.authStore.edit { it.clear() } }
}