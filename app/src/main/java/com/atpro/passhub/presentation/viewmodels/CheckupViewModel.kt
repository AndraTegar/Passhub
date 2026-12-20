package com.atpro.passhub.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atpro.passhub.data.repository.PasswordModel
import com.atpro.passhub.data.repository.PasswordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CheckupUiState(
    val totalSitesAndApps: Int = 0,
    val compromisedPasswords: List<PasswordModel> = emptyList(),
    val reusedPasswords: List<PasswordModel> = emptyList(),
    val weakPasswords: List<PasswordModel> = emptyList()
)

class CheckupViewModel(private val repository: PasswordRepository) : ViewModel() {
    private val commonPasswords = setOf(
        "123456", "12345678", "123456789", "password", "qwerty",
        "admin", "admin123", "111111", "000000", "abc123", "iloveyou", "passhub"
    )

    val uiState: StateFlow<CheckupUiState> = repository.getAllDecryptedPasswords()
        .map { passwords ->
            // 1. Hitung jumlah situs/aplikasi unik yang diperiksa
            val totalSites = passwords.map { it.siteName.trim().lowercase() }.distinct().size

            // 2. Password sangat rentan / umum
            val compromised = passwords.filter { item ->
                val pwd = item.plainPassword
                pwd.length < 6 || commonPasswords.contains(pwd.lowercase())
            }

            // 3. Password yang dipakai berulang di lebih dari 1 akun
            val reused = passwords
                .groupBy { it.plainPassword }
                .filter { (pwd, list) -> pwd.isNotBlank() && list.size > 1 }
                .values
                .flatten()

            // 4. Password lemah
            val weak = passwords.filter { item ->
                isWeakPassword(item.plainPassword)
            }

            CheckupUiState(
                totalSitesAndApps = totalSites,
                compromisedPasswords = compromised,
                reusedPasswords = reused,
                weakPasswords = weak
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CheckupUiState()
        )

    private fun isWeakPassword(password: String): Boolean {
        if (password.length < 8) return true
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }
        val score = listOf(hasUpper, hasLower, hasDigit, hasSymbol).count { it }
        return score < 3
    }
}
