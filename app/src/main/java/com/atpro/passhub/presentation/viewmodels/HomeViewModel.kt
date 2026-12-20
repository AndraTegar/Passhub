package com.atpro.passhub.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atpro.passhub.data.repository.PasswordModel
import com.atpro.passhub.data.repository.PasswordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SiteGroup(
    val siteName: String,
    val accountCount: Int,
    val passwords: List<PasswordModel>
)

class HomeViewModel(private val repository: PasswordRepository) : ViewModel() {

    // 1. State untuk menyimpan teks yang diketik di Search Bar
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 2. Fungsi untuk memperbarui teks pencarian dari UI
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    // 3. Gabungkan aliran data Room + teks pencarian secara real-time
    val groupedPasswords: StateFlow<List<SiteGroup>> = combine(
        repository.getAllDecryptedPasswords(),
        _searchQuery
    ) { passwordList, query ->
        val filteredList = if (query.isBlank()) {
            passwordList
        } else {
            passwordList.filter { item ->
                item.siteName.contains(query, ignoreCase = true) ||
                        item.username.contains(query, ignoreCase = true)
            }
        }

        // Kelompokkan hasil filter berdasarkan siteName
        filteredList.groupBy { it.siteName }.map { (site, list) ->
            SiteGroup(
                siteName = site,
                accountCount = list.size,
                passwords = list
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
