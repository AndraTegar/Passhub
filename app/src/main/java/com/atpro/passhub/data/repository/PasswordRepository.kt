package com.atpro.passhub.data.repository

import com.atpro.passhub.data.local.dao.PasswordDao
import com.atpro.passhub.data.local.entity.PasswordEntity
import com.atpro.passhub.security.crypto.CryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

data class PasswordModel(
    val id: Int,
    val siteName: String,
    val username: String,
    val plainPassword: String,
    val note: String
)
class PasswordRepository(
    private val passwordDao: PasswordDao,
    private val cryptoManager: CryptoManager
) {
    suspend fun insertPassword(siteName: String, username: String, plainPassword: String, note: String) {
        // Enkripsi password murni menjadi ciphertext sebelum menyentuh database
        val encryptedPassword = cryptoManager.encrypt(plainPassword)

        val passwordEntity = PasswordEntity(
            siteName = siteName,
            username = username,
            encryptedPassword = encryptedPassword,
            note = note
        )

        passwordDao.insertPassword(passwordEntity)
    }
    fun getAllDecryptedPasswords(): Flow<List<PasswordModel>> {
        return passwordDao.getAllPasswords().map { entities ->
            entities.map { entity ->
                val decrypted = try {
                    cryptoManager.decrypt(entity.encryptedPassword)
                } catch (_: Exception) {
                    ""
                }
                PasswordModel(
                    id = entity.id,
                    siteName = entity.siteName,
                    username = entity.username,
                    plainPassword = decrypted,
                    note = entity.note
                )
            }
        }
    }

    fun getDecryptedPasswordsBySiteName(siteName: String): Flow<List<PasswordModel>> {
        return passwordDao.getPasswordsBySiteName(siteName).map { entities ->
            entities.map { entity ->
                PasswordModel(
                    id = entity.id,
                    siteName = entity.siteName,
                    username = entity.username,
                    // Mendekripsi password
                    plainPassword = cryptoManager.decrypt(entity.encryptedPassword),
                    note = entity.note
                )
            }
        }
    }
    // Mengubah data password
    suspend fun updatePassword(account: PasswordModel) {
        val encryptedPassword = cryptoManager.encrypt(account.plainPassword)
        val entity = PasswordEntity(
            id = account.id,
            siteName = account.siteName,
            username = account.username,
            encryptedPassword = encryptedPassword,
            note = account.note
        )
        passwordDao.updatePassword(entity)
    }

    // Menghapus data password berdasarkan ID
    suspend fun deletePassword(account: PasswordModel) {
        val entity = PasswordEntity(
            id = account.id,
            siteName = account.siteName,
            username = account.username,
            encryptedPassword = "",
            note = account.note
        )
        passwordDao.deletePassword(entity)
    }
    // Mengambil seluruh password terdekripsi
    suspend fun getAllDecryptedPasswordsOnce(): List<PasswordModel> {
        return getAllDecryptedPasswords().first()
    }

    // Menyimpan banyak data sekaligus
    suspend fun importPassword(site: String, username: String, plainPassword: String, note: String) {
        val encrypted = cryptoManager.encrypt(plainPassword)
        val entity = PasswordEntity(
            siteName = site,
            username = username,
            encryptedPassword = encrypted,
            note = note
        )
        passwordDao.insertPassword(entity)
    }

    // Menghapus seluruh isi tabel password
    suspend fun deleteAllPasswords() {
        passwordDao.deleteAllPasswords()
    }
}