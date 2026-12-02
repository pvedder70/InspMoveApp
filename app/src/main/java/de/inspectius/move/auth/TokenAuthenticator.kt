package de.inspectius.move.auth

import de.inspectius.move.data.local.TokenStore
import de.inspectius.move.data.remote.AuthApi
import de.inspectius.move.data.remote.RefreshRequest
import jakarta.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException

class TokenAuthenticator @Inject constructor(
    private val tokens: TokenStore,
    private val authApi: AuthApi, // eigener Client ohne Authenticator, sonst Endlosschleife
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null // schon einmal versucht

        synchronized(this) {
            val sent = response.request.header("Authorization")?.removePrefix("Bearer ")
            val current = runBlocking { tokens.accessToken.first() }
            // Ein paralleler Request hat bereits erneuert
            if (current != null && current != sent) {
                return response.request.newBuilder().header("Authorization", "Bearer $current").build()
            }

            val refresh = runBlocking { tokens.refreshToken() } ?: return null
            val fresh = try {
                runBlocking { authApi.refresh(RefreshRequest(refresh)) }
            } catch (e: HttpException) {
                // Refresh-Token wirklich ungültig → ausloggen
                if (e.code() == 400 || e.code() == 401) runBlocking { tokens.clear() }
                return null
            } catch (e: IOException) {
                return null // nur offline: NICHT ausloggen
            }
            runBlocking { tokens.save(fresh.accessToken, fresh.refreshToken) }
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${fresh.accessToken}").build()
        }
    }
}