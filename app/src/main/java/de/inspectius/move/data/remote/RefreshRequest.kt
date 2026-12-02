package de.inspectius.move.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class RefreshRequest(val refreshToken: String)