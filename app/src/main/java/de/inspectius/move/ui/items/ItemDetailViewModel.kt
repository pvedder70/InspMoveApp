package de.inspectius.move.ui.items

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import de.inspectius.move.data.AuthRepository
import de.inspectius.move.data.ItemRepository
import de.inspectius.move.data.toUserMessage
import de.inspectius.move.ui.navigation.ItemDetailRoute
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: ItemRepository,
    private val auth: AuthRepository,
) : ViewModel() {
    private val id = savedStateHandle.toRoute<ItemDetailRoute>().id
    private val loading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ItemDetailUiState> =
        combine(repo.observeItem(id), loading, error) { item, l, e ->
            ItemDetailUiState(item, l, e)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemDetailUiState())

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            repo.refreshItem(id).onFailure { error.value = it.toUserMessage() }
            loading.value = false
        }
    }


    fun logout() = viewModelScope.launch { auth.logout() }
}