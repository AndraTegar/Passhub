package com.atpro.passhub.presentation.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.atpro.passhub.presentation.viewmodels.AddPasswordViewModel
import com.atpro.passhub.security.crypto.PasswordGenerator
import com.atpro.passhub.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledApp(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap?
)

@Composable
fun AddPasswordScreen(
    viewModel: AddPasswordViewModel,
    onCloseClick: () -> Unit = {},
    onSaveClick: () -> Unit = {}
) {
    val context = LocalContext.current

    // State form
    var siteText by remember { mutableStateOf("") }
    var usernameText by remember { mutableStateOf("") }
    var passwordText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CoklatBackground)
            .systemBarsPadding()
    ) {
        // 1. App Bar Atas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = PutihPure,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onCloseClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Add password",
                color = PutihPure,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Save",
                color = PutihPure.copy(alpha = 0.9f),
                fontSize = 16.sp,
                modifier = Modifier.clickable {
                    viewModel.savePassword(
                        site = siteText.trim(),
                        username = usernameText.trim(),
                        password = passwordText,
                        note = noteText.trim(),
                        onSuccess = onSaveClick
                    )
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Site or app",
                    color = PutihPure.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                PasshubTextField(
                    value = siteText,
                    onValueChange = { siteText = it },
                    placeholder = "Site"
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Tombol Pill Select App
                PasshubActionPill(
                    text = "Select app",
                    icon = Icons.Outlined.AddCircleOutline,
                    onClick = { showAppPicker = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider(
                color = CoklatLight.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "Make sure you're saving the correct credentials",
                    color = PutihPure.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                PasshubTextField(
                    value = usernameText,
                    onValueChange = { usernameText = it },
                    placeholder = "Add username or email"
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Input Form Password
                PasshubTextField(
                    value = passwordText,
                    onValueChange = { passwordText = it },
                    placeholder = "Add password",
                    visualTransformation = if (isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (isPasswordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = if (isPasswordVisible) "Hide Password" else "Show Password",
                            tint = PutihPure,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { isPasswordVisible = !isPasswordVisible }
                        )
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))

                PasshubActionPill(
                    text = "Suggest strong password",
                    icon = Icons.Outlined.Key,
                    onClick = {
                        passwordText = PasswordGenerator.generate(length = 16)
                        isPasswordVisible = true
                        Toast.makeText(context, "Strong password generated", Toast.LENGTH_SHORT).show()
                    }
                )
                Spacer(modifier = Modifier.height(32.dp))

                PasshubTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = "Add note",
                    height = 100.dp,
                    singleLine = false
                )

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Dialog Pemilih Aplikasi Terpasang
    if (showAppPicker) {
        AppPickerDialog(
            onDismiss = { showAppPicker = false },
            onAppSelected = { app ->
                siteText = app.name.replace("/", "-")
                showAppPicker = false
            }
        )
    }
}

private suspend fun loadInstalledApps(context: Context): List<InstalledApp> =
    withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        resolveInfos
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val label = info.loadLabel(pm).toString()
                val pkg = info.activityInfo.packageName
                val iconBitmap = try {
                    info.loadIcon(pm).toBitmap(width = 96, height = 96).asImageBitmap()
                } catch (_: Exception) {
                    null
                }
                InstalledApp(name = label, packageName = pkg, icon = iconBitmap)
            }
            .sortedBy { it.name.lowercase() }
    }

@Composable
fun AppPickerDialog(
    onDismiss: () -> Unit,
    onAppSelected: (InstalledApp) -> Unit
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }

    // Memuat daftar aplikasi di background saat dialog dibuka
    LaunchedEffect(Unit) {
        installedApps = loadInstalledApps(context)
        isLoading = false
    }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) {
            installedApps
        } else {
            installedApps.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f),
            shape = RoundedCornerShape(24.dp),
            color = CoklatBackground
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Select app",
                        color = PutihPure,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = PutihPure,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onDismiss() }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pencarian Aplikasi di dalam Dialog
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search app...", color = PutihPure.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = PutihPure.copy(alpha = 0.8f)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CoklatGelap,
                        unfocusedContainerColor = CoklatGelap,
                        focusedTextColor = PutihPure,
                        unfocusedTextColor = PutihPure,
                        cursorColor = PutihPure,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Daftar Aplikasi
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PutihPure)
                    }
                } else if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "App not found",
                            color = PutihPure.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CoklatGelap, RoundedCornerShape(14.dp))
                                    .clickable { onAppSelected(app) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.name,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                }
                                Column {
                                    Text(
                                        text = app.name,
                                        color = PutihPure,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = PutihPure.copy(alpha = 0.55f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PasshubTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    height: Dp = 64.dp,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = PutihPure.copy(alpha = 0.7f)) },
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CoklatGelap,
            unfocusedContainerColor = CoklatGelap,
            focusedTextColor = PutihPure,
            unfocusedTextColor = PutihPure,
            cursorColor = PutihPure,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        visualTransformation = visualTransformation
    )
}

@Composable
fun PasshubActionPill(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = CoklatGelap
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PutihPure,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = PutihPure,
                fontSize = 14.sp
            )
        }
    }
}
