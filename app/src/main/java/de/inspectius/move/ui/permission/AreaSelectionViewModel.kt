package de.inspectius.move.ui.permission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.inspectius.move.data.AuthRepository
import jakarta.inject.Inject
import kotlinx.coroutines.launch

/**
 * Paging 3: Room ist die Single Source of Truth, der ItemRemoteMediator holt Seiten vom Server.
 * Nachladen, Refresh, Fehler- und Ladezustände kommen aus LazyPagingItems/LoadState im Screen,
 * deshalb braucht das ViewModel kein eigenes UiState-Objekt mehr.
 */
@HiltViewModel
class AreaSelectionViewModel @Inject constructor(
    private val auth: AuthRepository,
) : ViewModel() {


    /**
     * Navigation zum Login übernimmt der AppNavHost über den Auth-Zustand.
     * AuthRepository.logout() ist NonCancellable, der Abbruch des Scopes durch die
     * Navigation stoppt das Aufräumen also nicht.
     */
    fun logout() {
        viewModelScope.launch { auth.logout() }
    }
}
