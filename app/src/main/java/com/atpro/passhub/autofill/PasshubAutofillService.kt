package com.atpro.passhub.autofill

import android.app.assist.AssistStructure
import android.content.Context
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveInfo
import android.service.autofill.SaveRequest
import android.text.InputType
import android.view.View
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import com.atpro.passhub.R
import com.atpro.passhub.data.local.AppDatabase
import com.atpro.passhub.data.repository.PasswordModel
import com.atpro.passhub.data.repository.PasswordRepository
import com.atpro.passhub.security.crypto.CryptoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class PasshubAutofillService : AutofillService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private data class ParsedLoginForm(
        var usernameId: AutofillId? = null,
        var passwordId: AutofillId? = null,
        var usernameValue: String = "",
        var passwordValue: String = "",
        var webDomain: String? = null,
        var packageName: String? = null
    )

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback
    ) {
        val prefs = applicationContext.getSharedPreferences("passhub_settings", Context.MODE_PRIVATE)
        val isAutoSignInEnabled = prefs.getBoolean("auto_sign_in", true)
        val isOfferSaveEnabled = prefs.getBoolean("offer_save_password", true)

        if (!isAutoSignInEnabled && !isOfferSaveEnabled) {
            callback.onSuccess(null)
            return
        }

        val structure = request.fillContexts.lastOrNull()?.structure
        if (structure == null) {
            callback.onSuccess(null)
            return
        }

        val targetPackage = structure.activityComponent?.packageName
        if (targetPackage == packageName) {
            callback.onSuccess(null)
            return
        }

        val form = parseStructure(structure)
        if (form.usernameId == null && form.passwordId == null) {
            callback.onSuccess(null)
            return
        }

        val job = serviceScope.launch {
            try {
                val database = AppDatabase.getDatabase(applicationContext)
                val repository = PasswordRepository(database.passwordDao(), CryptoManager())
                val allAccounts = repository.getAllDecryptedPasswordsOnce()

                val appLabel = getAppLabel(form.packageName)
                val matchedAccounts = if (isAutoSignInEnabled) {
                    findMatchingAccounts(allAccounts, form.webDomain, form.packageName, appLabel)
                } else {
                    emptyList()
                }

                val responseBuilder = FillResponse.Builder()
                var hasResponseContent = false

                // 1. Tambahkan daftar saran akun jika ada yang cocok
                matchedAccounts.forEach { account ->
                    val presentation = RemoteViews(packageName, R.layout.item_autofill_suggestion).apply {
                        setTextViewText(R.id.tv_autofill_username, account.username.ifBlank { account.siteName })
                        setTextViewText(R.id.tv_autofill_site, "${account.siteName} • Passhub")
                    }

                    @Suppress("DEPRECATION")
                    val datasetBuilder = Dataset.Builder(presentation)
                    var hasField = false

                    form.usernameId?.let { id ->
                        datasetBuilder.setValue(id, AutofillValue.forText(account.username))
                        hasField = true
                    }
                    form.passwordId?.let { id ->
                        datasetBuilder.setValue(id, AutofillValue.forText(account.plainPassword))
                        hasField = true
                    }

                    if (hasField) {
                        responseBuilder.addDataset(datasetBuilder.build())
                        hasResponseContent = true
                    }
                }

                // 2. Daftarkan SaveInfo agar Android menawarkan simpan password baru setelah login
                if (isOfferSaveEnabled && form.passwordId != null) {
                    val requiredIds = listOfNotNull(form.usernameId, form.passwordId).toTypedArray()
                    val saveType = if (form.usernameId != null) {
                        SaveInfo.SAVE_DATA_TYPE_USERNAME or SaveInfo.SAVE_DATA_TYPE_PASSWORD
                    } else {
                        SaveInfo.SAVE_DATA_TYPE_PASSWORD
                    }

                    val saveInfo = SaveInfo.Builder(saveType, requiredIds)
                        .setFlags(SaveInfo.FLAG_SAVE_ON_ALL_VIEWS_INVISIBLE)
                        .build()

                    responseBuilder.setSaveInfo(saveInfo)
                    hasResponseContent = true
                }

                if (hasResponseContent) {
                    callback.onSuccess(responseBuilder.build())
                } else {
                    callback.onSuccess(null)
                }
            } catch (e: Exception) {
                callback.onFailure(e.localizedMessage ?: "Failed to load Passhub data")
            }
        }

        cancellationSignal.setOnCancelListener { job.cancel() }
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        val prefs = applicationContext.getSharedPreferences("passhub_settings", Context.MODE_PRIVATE)
        val isOfferSaveEnabled = prefs.getBoolean("offer_save_password", true)

        if (!isOfferSaveEnabled) {
            callback.onSuccess()
            return
        }

        val structure = request.fillContexts.lastOrNull()?.structure
        if (structure == null) {
            callback.onSuccess()
            return
        }

        val form = parseStructure(structure)
        val password = form.passwordValue
        if (password.isBlank()) {
            callback.onSuccess()
            return
        }

        val appLabel = getAppLabel(form.packageName)
        val rawSiteName = form.webDomain
            ?: appLabel
            ?: form.packageName
            ?: "Unknown App"
        val cleanSiteName = rawSiteName.trim().replace("/", "-")

        serviceScope.launch {
            try {
                val database = AppDatabase.getDatabase(applicationContext)
                val repository = PasswordRepository(database.passwordDao(), CryptoManager())

                // Cek agar tidak menyimpan duplikat persis
                val existing = repository.getAllDecryptedPasswordsOnce()
                val alreadyExists = existing.any {
                    it.siteName.equals(cleanSiteName, ignoreCase = true) &&
                            it.username.equals(form.usernameValue.trim(), ignoreCase = true) &&
                            it.plainPassword == password
                }

                if (!alreadyExists) {
                    repository.importPassword(
                        site = cleanSiteName,
                        username = form.usernameValue.trim(),
                        plainPassword = password,
                        note = "Automatically saved by Passhub Autofill"
                    )
                }
                callback.onSuccess()
            } catch (e: Exception) {
                callback.onFailure(e.localizedMessage ?: "Failed to save password")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
    
    private fun parseStructure(structure: AssistStructure): ParsedLoginForm {
        val form = ParsedLoginForm(
            packageName = structure.activityComponent?.packageName
        )
        for (i in 0 until structure.windowNodeCount) {
            val rootNode = structure.getWindowNodeAt(i).rootViewNode ?: continue
            traverseNode(rootNode, form)
        }
        return form
    }

    private fun traverseNode(node: AssistStructure.ViewNode, form: ParsedLoginForm) {
        if (!node.webDomain.isNullOrBlank() && form.webDomain == null) {
            form.webDomain = node.webDomain
        }

        val autofillId = node.autofillId
        if (autofillId != null && node.autofillType == View.AUTOFILL_TYPE_TEXT) {
            when {
                isPasswordNode(node) && form.passwordId == null -> {
                    form.passwordId = autofillId
                    form.passwordValue = node.autofillValue?.textValue?.toString().orEmpty()
                }
                isUsernameNode(node) && form.usernameId == null -> {
                    form.usernameId = autofillId
                    form.usernameValue = node.autofillValue?.textValue?.toString().orEmpty()
                }
            }
        }

        for (i in 0 until node.childCount) {
            traverseNode(node.getChildAt(i), form)
        }
    }

    private fun isPasswordNode(node: AssistStructure.ViewNode): Boolean {
        val hints = node.autofillHints.orEmpty().map { it.lowercase() }
        if (hints.any { it.contains("password") }) return true

        val htmlType = node.htmlInfo?.attributes
            ?.firstOrNull { it.first.equals("type", ignoreCase = true) }
            ?.second
            ?.lowercase()
        if (htmlType == "password") return true

        val variation = node.inputType and InputType.TYPE_MASK_VARIATION
        val inputClass = node.inputType and InputType.TYPE_MASK_CLASS
        val isPasswordInputType =
            (inputClass == InputType.TYPE_CLASS_TEXT && (
                    variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    )) ||
                    (inputClass == InputType.TYPE_CLASS_NUMBER &&
                            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        if (isPasswordInputType) return true

        val idOrHint = listOfNotNull(node.idEntry, node.hint).joinToString(" ").lowercase()
        return idOrHint.contains("password") || idOrHint.contains("pass") || idOrHint.contains("sandi")
    }

    private fun isUsernameNode(node: AssistStructure.ViewNode): Boolean {
        val hints = node.autofillHints.orEmpty().map { it.lowercase() }
        if (hints.any {
                it.contains("username") || it.contains("email") || it.contains("phone")
            }
        ) return true

        val htmlType = node.htmlInfo?.attributes
            ?.firstOrNull { it.first.equals("type", ignoreCase = true) }
            ?.second
            ?.lowercase()
        if (htmlType == "email") return true

        val variation = node.inputType and InputType.TYPE_MASK_VARIATION
        if (variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
        ) return true

        val idOrHint = listOfNotNull(node.idEntry, node.hint).joinToString(" ").lowercase()
        return idOrHint.contains("user") ||
                idOrHint.contains("email") ||
                idOrHint.contains("mail") ||
                idOrHint.contains("login") ||
                idOrHint.contains("account") ||
                idOrHint.contains("akun")
    }

    private fun findMatchingAccounts(
        accounts: List<PasswordModel>,
        webDomain: String?,
        packageName: String?,
        appLabel: String?
    ): List<PasswordModel> {
        val domainClean = webDomain?.lowercase()?.removePrefix("www.")?.trim()
        val pkgClean = packageName?.lowercase()?.trim()
        val labelClean = appLabel?.lowercase()?.trim()

        return accounts.filter { account ->
            val savedSite = account.siteName
                .lowercase()
                .removePrefix("https://")
                .removePrefix("http://")
                .removePrefix("www.")
                .substringBefore("/")
                .trim()

            if (savedSite.length < 2) return@filter false

            val matchesDomain = !domainClean.isNullOrBlank() &&
                    (domainClean.contains(savedSite) || savedSite.contains(domainClean))
            val matchesLabel = !labelClean.isNullOrBlank() &&
                    (labelClean.contains(savedSite) || savedSite.contains(labelClean))
            val matchesPkg = !pkgClean.isNullOrBlank() &&
                    pkgClean.contains(savedSite.substringBefore("."))

            matchesDomain || matchesLabel || matchesPkg
        }
    }

    private fun getAppLabel(pkgName: String?): String? {
        if (pkgName.isNullOrBlank()) return null
        return try {
            val appInfo = packageManager.getApplicationInfo(pkgName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            null
        }
    }
}
