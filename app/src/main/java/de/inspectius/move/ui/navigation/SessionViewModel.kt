package de.inspectius.move.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.inspectius.move.data.local.TokenStore
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SessionViewModel @Inject constructor(tokens: TokenStore) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean?> = tokens.accessToken
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}