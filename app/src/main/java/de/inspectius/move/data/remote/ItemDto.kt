package de.inspectius.move.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ItemDto(val id: Long, val title: String, val description: String = "")

