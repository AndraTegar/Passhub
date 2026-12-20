package com.atpro.passhub.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atpro.passhub.data.repository.PasswordRepository
import kotlinx.coroutines.launch

class AddPasswordViewModel(
    private val repository: PasswordRepository
) : ViewModel() {

    fun savePassword(
        site: String,
        username: String,
        password: String,
        note: String,
        onSuccess: () -> Unit
    ) {
        // Mencegah penyimpanan jika data penting kosong
        if (site.isBlank() || password.isBlank()) return
        viewModelScope.launch {
            repository.insertPassword(
                siteName = site,
                username = username,
                plainPassword = password,
                note = note
            )
            onSuccess()
        }
    }
}