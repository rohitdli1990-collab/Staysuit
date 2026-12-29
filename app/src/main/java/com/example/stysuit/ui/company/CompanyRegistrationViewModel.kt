package com.example.stysuit.ui.company

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staysuite.app.data.company.CompanyCreationResult
import com.staysuite.app.data.company.CompanyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class CompanyRegistrationUiState(
    val companyName: String = "",
    val contactName: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val result: CompanyCreationResult? = null
)

class CompanyRegistrationViewModel(
    private val repository: CompanyRepository = CompanyRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(CompanyRegistrationUiState())
    val state: StateFlow<CompanyRegistrationUiState> = _state.asStateFlow()

    fun onCompanyNameChange(value: String) {
        _state.update { it.copy(companyName = value, error = null) }
    }

    fun onContactNameChange(value: String) {
        _state.update { it.copy(contactName = value, error = null) }
    }

    fun onPhoneChange(value: String) {
        _state.update { it.copy(phone = value, error = null) }
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return

        val trimmedCompany = current.companyName.trim()
        val trimmedContact = current.contactName.trim()
        val trimmedPhone = current.phone.trim()

        if (trimmedCompany.isBlank() || trimmedContact.isBlank() || trimmedPhone.isBlank()) {
            _state.update {
                it.copy(error = "Please fill in company name, contact name, and phone number.")
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val created = repository.createCompany(
                    companyName = trimmedCompany,
                    contactName = trimmedContact,
                    phone = trimmedPhone
                )
                _state.update { it.copy(isLoading = false, result = created) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Company registration failed."
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
