package com.atpro.passhub.presentation.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Shortcut
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atpro.passhub.presentation.components.SiteOrAppIcon
import com.atpro.passhub.presentation.viewmodels.AccountDetailViewModel
import com.atpro.passhub.ui.theme.*
import com.atpro.passhub.security.ClipboardHelper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun AccountDetailScreen(
    siteName: String = "",
    viewModel: AccountDetailViewModel,
    onBackClick: () -> Unit = {}
) {
    val accounts = viewModel.accounts.collectAsState().value
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CoklatBackground)
            .systemBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = PutihPure,
            modifier = Modifier
                .size(24.dp)
                .clickable { onBackClick() }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            SiteOrAppIcon(
                siteName = siteName,
                containerSize = 36.dp,
                iconSize = 22.dp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = siteName,
                color = PutihPure,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Subtitle
        Text(
            text = siteName,
            color = PutihPure.copy(alpha = 0.8f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 4. Looping Akun
        accounts.forEach { account ->
            key(account.id) {
                var isPasswordVisible by remember { mutableStateOf(false) }
                var isEditing by remember { mutableStateOf(false) }
                var showDeleteDialog by remember { mutableStateOf(false) }
                var showShareDialog by remember { mutableStateOf(false) }
                var editedUsername by remember(account) { mutableStateOf(account.username) }
                var editedPassword by remember(account) { mutableStateOf(account.plainPassword) }
                var editedNote by remember(account) { mutableStateOf(account.note) }
                AnimatedContent(
                    targetState = isEditing,
                    modifier = Modifier.animateContentSize(animationSpec = tween(250)),
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith
                                fadeOut(animationSpec = tween(180))
                    },
                    label = "EditModeTransition"
                ) { editing ->
                    Column {
                        if (editing) {
                            EditFieldInput(
                                value = editedUsername,
                                onValueChange = { editedUsername = it },
                                placeholder = "Username / Email"
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            EditFieldInput(
                                value = editedPassword,
                                onValueChange = { editedPassword = it },
                                placeholder = "Password"
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            EditFieldInput(
                                value = editedNote,
                                onValueChange = { editedNote = it },
                                placeholder = "Add note",
                                singleLine = false,
                                minHeight = 100.dp
                            )
                        } else {
                            DetailFieldCard(
                                text = account.username,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy Username",
                                        tint = PutihPure,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(account.username))
                                                Toast.makeText(context, "Username copied", Toast.LENGTH_SHORT).show()
                                            }
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            DetailFieldCard(
                                text = if (isPasswordVisible) account.plainPassword else "•".repeat(account.plainPassword.length),
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (isPasswordVisible) "Hide Password" else "Show Password",
                                            tint = PutihPure,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { isPasswordVisible = !isPasswordVisible }
                                        )
                                        Spacer(modifier = Modifier.width(20.dp))
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy Password",
                                            tint = PutihPure,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable {
                                                    ClipboardHelper.copyPassword(context, account.plainPassword)
                                                }
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (account.note.isNotBlank()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 100.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CoklatGelap)
                                ) {
                                    Box(modifier = Modifier.padding(16.dp)) {
                                        Text(text = account.note, color = PutihPure, fontSize = 16.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Tombol Aksi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Shortcut,
                        contentDescription = "Share",
                        tint = PutihPure,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { showShareDialog = true }
                    )

                    AnimatedContent(
                        targetState = isEditing,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith
                                    fadeOut(animationSpec = tween(150))
                        },
                        label = "ActionButtonTransition"
                    ) { editing ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (editing) {
                                ActionPillButton(
                                    text = "Cancel",
                                    onClick = {
                                        editedUsername = account.username
                                        editedPassword = account.plainPassword
                                        editedNote = account.note
                                        isEditing = false
                                    }
                                )
                                ActionPillButton(
                                    text = "Save",
                                    onClick = {
                                        viewModel.updatePassword(
                                            account = account,
                                            newUsername = editedUsername,
                                            newPassword = editedPassword,
                                            newNote = editedNote
                                        )
                                        isEditing = false
                                        Toast.makeText(context, "Data updated", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                ActionPillButton(
                                    text = "Edit",
                                    onClick = { isEditing = true }
                                )
                                ActionPillButton(
                                    text = "Delete",
                                    onClick = { showDeleteDialog = true }
                                )
                            }
                        }
                    }
                }

                // Konfirmasi Share
                if (showShareDialog) {
                    AlertDialog(
                        onDismissRequest = { showShareDialog = false },
                        containerColor = CoklatGelap,
                        titleContentColor = PutihPure,
                        textContentColor = PutihPure.copy(alpha = 0.85f),
                        title = { Text("Share Credentials?") },
                        text = {
                            Text("Username and password for \"$siteName\" will be shared in plain text. Make sure the recipient is trusted.")
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showShareDialog = false
                                    shareAccountCredentials(
                                        context = context,
                                        siteName = siteName,
                                        username = account.username,
                                        password = account.plainPassword,
                                        note = account.note
                                    )
                                }
                            ) {
                                Text("Share", color = PutihPure, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showShareDialog = false }) {
                                Text("Cancel", color = PutihPure.copy(alpha = 0.7f))
                            }
                        }
                    )
                }

                // Konfirmasi Hapus
                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        containerColor = CoklatGelap,
                        titleContentColor = PutihPure,
                        textContentColor = PutihPure.copy(alpha = 0.85f),
                        title = { Text("Delete Password?") },
                        text = { Text("Account \"${account.username}\" for $siteName will be permanently deleted.") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showDeleteDialog = false
                                    val isLastAccount = accounts.size <= 1
                                    viewModel.deletePassword(account) {
                                        Toast.makeText(context, "Account deleted", Toast.LENGTH_SHORT).show()
                                        if (isLastAccount) {
                                            onBackClick()
                                        }
                                    }
                                }
                            ) {
                                Text("Delete", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("Cancel", color = PutihPure)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = PutihPure.copy(alpha = 0.2f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Share ke Aplikasi lain
private fun shareAccountCredentials(
    context: Context,
    siteName: String,
    username: String,
    password: String,
    note: String
) {
    val shareText = buildString {
        appendLine("Site/App: $siteName")
        appendLine("Username: $username")
        append("Password: $password")
        if (note.isNotBlank()) {
            appendLine()
            append("Note: $note")
        }
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Credentials $siteName")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    val shareIntent = Intent.createChooser(sendIntent, "Share credentials via")
    context.startActivity(shareIntent)
}

@Composable
fun EditFieldInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minHeight: androidx.compose.ui.unit.Dp = 64.dp
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = PutihPure.copy(alpha = 0.6f)) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        shape = RoundedCornerShape(16.dp),
        singleLine = singleLine,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CoklatGelap,
            unfocusedContainerColor = CoklatGelap,
            focusedTextColor = PutihPure,
            unfocusedTextColor = PutihPure,
            cursorColor = PutihPure,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun DetailFieldCard(
    text: String,
    trailingIcon: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CoklatGelap)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                color = PutihPure,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            trailingIcon()
        }
    }
}

@Composable
fun ActionPillButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = CoklatLight),
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = PutihPure,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
