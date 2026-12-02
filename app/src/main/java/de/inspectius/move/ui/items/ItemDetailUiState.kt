package de.inspectius.move.ui.items

import de.inspectius.move.data.local.ItemEntity

data class ItemDetailUiState(
    val item: ItemEntity? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)