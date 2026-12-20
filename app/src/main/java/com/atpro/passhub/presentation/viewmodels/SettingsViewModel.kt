package com.atpro.passhub.presentation.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atpro.passhub.data.repository.PasswordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val autoSignIn: Boolean = true,
    val offerSavePassword: Boolean = true,
    val biometricUnlock: Boolean = false,
    val autoClearClipboard: Boolean = true
)

class SettingsViewModel(
    private val repository: PasswordRepository,
    context: Context
) : ViewModel() {

    private val prefs = context.applicationContext
        .getSharedPreferences("passhub_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            autoSignIn = prefs.getBoolean("auto_sign_in", true),
            offerSavePassword = prefs.getBoolean("offer_save_password", true),
            biometricUnlock = prefs.getBoolean("biometric_unlock", false),
            autoClearClipboard = prefs.getBoolean("auto_clear_clipboard", true)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun toggleAutoSignIn(enabled: Boolean) {
        prefs.edit().putBoolean("auto_sign_in", enabled).apply()
        _uiState.update { it.copy(autoSignIn = enabled) }
    }

    fun toggleOfferSavePassword(enabled: Boolean) {
        prefs.edit().putBoolean("offer_save_password", enabled).apply()
        _uiState.update { it.copy(offerSavePassword = enabled) }
    }

    fun toggleBiometricUnlock(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_unlock", enabled).apply()
        _uiState.update { it.copy(biometricUnlock = enabled) }
    }

    fun toggleAutoClearClipboard(enabled: Boolean) {
        prefs.edit().putBoolean("auto_clear_clipboard", enabled).apply()
        _uiState.update { it.copy(autoClearClipboard = enabled) }
    }

    // Export semua data password ke file CSV
    fun exportPasswordsToCsv(
        context: Context,
        uri: Uri,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val passwords = repository.getAllDecryptedPasswordsOnce()
                if (passwords.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        onResult("No passwords to export")
                    }
                    return@launch
                }

                val csvContent = buildString {
                    appendLine("siteName,username,password,note")
                    passwords.forEach { item ->
                        appendLine(
                            listOf(
                                escapeCsv(item.siteName),
                                escapeCsv(item.username),
                                escapeCsv(item.plainPassword),
                                escapeCsv(item.note)
                            ).joinToString(",")
                        )
                    }
                }

                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(csvContent.toByteArray(Charsets.UTF_8))
                }

                withContext(Dispatchers.Main) {
                    onResult("${passwords.size} passwords successfully exported")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult("Failed to export: ${e.localizedMessage}")
                }
            }
        }
    }

    // Import data password dari file CSV (format: siteName,username,password,note)
    fun importPasswordsFromCsv(
        context: Context,
        uri: Uri,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var importedCount = 0
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                    val lines = reader.readLines()
                    lines.drop(1).forEach { line -> // Lewati baris header
                        if (line.isBlank()) return@forEach
                        val cols = parseCsvLine(line)
                        if (cols.size >= 3) {
                            val site = cols[0].trim().replace("/", "-")
                            val username = cols[1].trim()
                            val password = cols[2]
                            val note = cols.getOrNull(3)?.trim().orEmpty()

                            if (site.isNotBlank() && password.isNotBlank()) {
                                repository.importPassword(site, username, password, note)
                                importedCount++
                            }
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    onResult("$importedCount passwords successfully imported")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult("Failed to import: ${e.localizedMessage}")
                }
            }
        }
    }

    // Hapus seluruh password di database
    fun deleteAllPasswords(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAllPasswords()
            onComplete()
        }
    }

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
