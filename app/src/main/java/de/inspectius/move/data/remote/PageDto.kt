package de.inspectius.move.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class PageDto<T>(val items: List<T>, val page: Int, val totalPages: Int)