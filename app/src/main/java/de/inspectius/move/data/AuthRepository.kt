package de.inspectius.move.data

import de.inspectius.move.data.local.AppDatabase
import de.inspectius.move.data.local.TokenStore
import de.inspectius.move.data.remote.AuthApi
import de.inspectius.move.data.remote.LoginRequest
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val tokens: TokenStore,
    private val db: AppDatabase,
) {
    suspend fun login(username: String, password: String, companyId: Int): Result<Unit> = suspendRunCatching {
        val t = api.login(LoginRequest(username, password, companyId))
        tokens.save(t.accessToken, t.refreshToken)
    }

    suspend fun logout() {
        tokens.clear()
        withContext(Dispatchers.IO) { db.clearAllTables() } // gecachte Nutzerdaten entfernen
    }
}