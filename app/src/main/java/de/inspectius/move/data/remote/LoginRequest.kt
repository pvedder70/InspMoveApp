package de.inspectius.move.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val username: String, val password: String, val companyId: Int)