package com.atpro.passhub.presentation.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atpro.passhub.R
import com.atpro.passhub.presentation.viewmodels.SettingsViewModel
import com.atpro.passhub.ui.theme.*
import com.atpro.passhub.security.biometric.BiometricHelper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.autofill.AutofillManager



private val SettingsAccentTan = Color(0xFFC48B5B)

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel
) {
    val uiState = viewModel.uiState.collectAsState().value
    val context = LocalContext.current

    var showExportDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    // File picker
    val importGetContentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importPasswordsFromCsv(context, uri) { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val importOpenDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importPasswordsFromCsv(context, uri) { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }


    // File creator
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportPasswordsToCsv(context, uri) { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val requestSystemAutofillIfNeeded = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val autofillManager = context.getSystemService(AutofillManager::class.java)
            if (autofillManager != null && !autofillManager.hasEnabledAutofillServices()) {
                try {
                    val intent = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        "Enable Passhub in Phone Settings > Autofill Service",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoklatBackground)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // 1. Header
        SettingsHeaderSection(
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // 2. Bagian Toggle Switches
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            SettingsToggleItem(
                title = "Auto sign-in",
                subtitle = "Fill saved credentials automatically",
                checked = uiState.autoSignIn,
                onCheckedChange = { isEnabled ->
                    viewModel.toggleAutoSignIn(isEnabled)
                    if (isEnabled) requestSystemAutofillIfNeeded()
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            SettingsToggleItem(
                title = "Offer to save passwords",
                subtitle = "Prompt to save new logins",
                checked = uiState.offerSavePassword,
                onCheckedChange = { isEnabled ->
                    viewModel.toggleOfferSavePassword(isEnabled)
                    if (isEnabled) requestSystemAutofillIfNeeded()
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            SettingsToggleItem(
                title = "Biometric unlock",
                subtitle = "Use fingerprint or screen lock",
                checked = uiState.biometricUnlock,
                onCheckedChange = { isEnabled ->
                    if (isEnabled && !BiometricHelper.canAuthenticate(context)) {
                        Toast.makeText(
                            context,
                            "Please enable fingerprint or screen lock in Phone Settings first",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        viewModel.toggleBiometricUnlock(isEnabled)
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            SettingsToggleItem(
                title = "Auto-clear clipboard",
                subtitle = "Clear copied passwords automatically",
                checked = uiState.autoClearClipboard,
                onCheckedChange = { viewModel.toggleAutoClearClipboard(it) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Garis Pemisah Penuh
        HorizontalDivider(
            color = SettingsAccentTan.copy(alpha = 0.85f),
            thickness = 1.5.dp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Bagian Aksi Data
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            SettingsActionItem(
                icon = Icons.Outlined.FileDownload,
                title = "Import",
                subtitle = "Import passwords from CSV file",
                onClick = {
                    try {
                        importGetContentLauncher.launch("*/*")
                    } catch (_: Exception) {
                        try {
                            importOpenDocLauncher.launch(arrayOf("*/*"))
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Failed to open file picker: ${e.javaClass.simpleName}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            SettingsActionItem(
                icon = Icons.Outlined.FileUpload,
                title = "Export",
                subtitle = "Export passwords to CSV file",
                onClick = { showExportDialog = true }
            )

            Spacer(modifier = Modifier.height(24.dp))

            SettingsActionItem(
                icon = Icons.Outlined.DeleteOutline,
                title = "Delete",
                subtitle = "Delete all saved passwords",
                onClick = { showDeleteAllDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Dialog Konfirmasi Export
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = CoklatGelap,
            titleContentColor = PutihPure,
            textContentColor = PutihPure.copy(alpha = 0.85f),
            title = { Text("Export Passwords?") },
            text = {
                Text("The exported CSV file contains passwords in plain text (unencrypted). Store this file in a secure location.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExportDialog = false
                        exportLauncher.launch("passhub_passwords.csv")
                    }
                ) {
                    Text("Export", color = SettingsAccentTan, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancel", color = PutihPure)
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Semua Password
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            containerColor = CoklatGelap,
            titleContentColor = PutihPure,
            textContentColor = PutihPure.copy(alpha = 0.85f),
            title = { Text("Delete All Passwords?") },
            text = {
                Text("All accounts and passwords stored in Passhub will be permanently deleted and cannot be recovered.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllDialog = false
                        viewModel.deleteAllPasswords {
                            Toast.makeText(context, "All passwords have been deleted", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Delete All", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel", color = PutihPure)
                }
            }
        )
    }
}

@Composable
private fun SettingsHeaderSection(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_app_logo),
            contentDescription = "App Logo",
            tint = Color.Unspecified,
            modifier = Modifier.size(45.dp)
        )

        Text(
            text = "Settings",
            color = PutihPure,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Image(
            painter = painterResource(id = R.drawable.avatar_fox),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CoklatGelap)
        )
    }
}

@Composable
private fun SettingsToggleItem(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                color = PutihPure,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = PutihPure.copy(alpha = 0.72f),
                    fontSize = 13.sp
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CoklatGelap,
                checkedTrackColor = SettingsAccentTan,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = CoklatGelap.copy(alpha = 0.85f),
                uncheckedTrackColor = SettingsAccentTan.copy(alpha = 0.45f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SettingsActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = SettingsAccentTan,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(24.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
        Column {
            Text(
                text = title,
                color = PutihPure,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = PutihPure.copy(alpha = 0.72f),
                fontSize = 13.sp
            )
        }
    }
}
