
package com.example.stysuit.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staysuite.app.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _state = MutableStateFlow(
        AuthState(
            isLoggedIn = repository.currentUser != null
        )
    )

    val state: StateFlow<AuthState> = _state

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthState(
                error = "Please enter email and password."
            )
            return
        }

        authenticate {
            repository.login(email, password)
        }
    }

    fun register(email: String, password: String) {
        if (email.isBlank() || (password.length < 6)) {
            _state.value = AuthState(
                error = "Enter a valid email and password (minimum 6 characters)."
            )
            return
        }

        authenticate {
            repository.register(email, password)
        }
    }

    private fun authenticate(action: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthState(isLoading = true)

            try {
                action()
                _state.value = AuthState(isLoggedIn = true)
            } catch (e: Exception) {
                _state.value = AuthState(
                    error = e.localizedMessage ?: "Authentication failed."
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _state.value = AuthState()
    }
}
