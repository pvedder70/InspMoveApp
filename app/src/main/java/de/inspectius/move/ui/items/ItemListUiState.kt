package de.inspectius.move.ui.items

import de.inspectius.move.data.local.ItemEntity

data class ItemListUiState(
    val items: List<ItemEntity> = emptyList(),
    val isRefreshing: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
)