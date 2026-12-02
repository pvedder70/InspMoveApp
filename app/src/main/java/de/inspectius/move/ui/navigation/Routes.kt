package de.inspectius.move.ui.navigation

import kotlinx.serialization.Serializable

@Serializable data object LoginRoute

@Serializable data object ItemListRoute
@Serializable data class ItemDetailRoute(val id: Long, val cat: String)

@Serializable data object AreaSelectionRoute

@Serializable data object PermissionsRoute