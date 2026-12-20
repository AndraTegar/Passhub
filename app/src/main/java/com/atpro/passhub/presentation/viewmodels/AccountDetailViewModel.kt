package com.atpro.passhub.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atpro.passhub.data.repository.PasswordModel
import com.atpro.passhub.data.repository.PasswordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountDetailViewModel(
    private val repository: PasswordRepository,
    private val siteName: String
) : ViewModel() {
    val accounts: StateFlow<List<PasswordModel>> = repository.getDecryptedPasswordsBySiteName(siteName)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun updatePassword(
        account: PasswordModel,
        newUsername: String,
        newPassword: String,
        newNote: String
    ) {
        if (newPassword.isBlank()) return

        viewModelScope.launch {
            repository.updatePassword(
                account.copy(
                    username = newUsername,
                    plainPassword = newPassword,
                    note = newNote
                )
            )
        }
    }

    fun deletePassword(account: PasswordModel, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deletePassword(account)
            onComplete()
        }
    }
}