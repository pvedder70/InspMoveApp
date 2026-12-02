package de.inspectius.move.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.inspectius.move.data.AuthRepository
import de.inspectius.move.data.toUserMessage
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@HiltViewModel
class LoginViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    fun login(username: String, password: String, companyId: Int) {
        viewModelScope.launch {
            _state.value = LoginUiState(isLoading = true)
            auth.login(username.trim(), password, companyId)
                .onSuccess { _state.value = LoginUiState() } // Navigation übernimmt AppNavHost
                .onFailure { _state.value = LoginUiState(error = it.toUserMessage()) }
       }

       // val longTxt = "lorem ipsum"
       // val result = GlobalScope.async(Dispatchers.IO) {
       //     delay(5000)
       //     longTxt.toSet().count()
       // }

       // runBlocking {
       //         val ret = result.await()
       //     println(ret.toString())
          //  Log.d("klein", ret.toString() )
        //}
        //Log.d("klein", "Bla Bla" )
        println("Bla Bla")
    }
}