package de.inspectius.move.ui.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import de.inspectius.move.data.AuthRepository
import de.inspectius.move.data.ItemRepository
import de.inspectius.move.data.local.ItemEntity
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Paging 3: Room ist die Single Source of Truth, der ItemRemoteMediator holt Seiten vom Server.
 * Nachladen, Refresh, Fehler- und Ladezustände kommen aus LazyPagingItems/LoadState im Screen,
 * deshalb braucht das ViewModel kein eigenes UiState-Objekt mehr.
 */
@HiltViewModel
class ItemListViewModel @Inject constructor(
    repo: ItemRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    /** cachedIn: überlebt Konfigurationsänderungen, ohne neu zu laden. */
    val items: Flow<PagingData<ItemEntity>> = repo.items().cachedIn(viewModelScope)

    /**
     * Navigation zum Login übernimmt der AppNavHost über den Auth-Zustand.
     * AuthRepository.logout() ist NonCancellable, der Abbruch des Scopes durch die
     * Navigation stoppt das Aufräumen also nicht.
     */
    fun logout() {
        viewModelScope.launch { auth.logout() }
    }
}
