package com.atpro.passhub.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atpro.passhub.R
import com.atpro.passhub.data.repository.PasswordModel
import com.atpro.passhub.presentation.components.SiteOrAppIcon
import com.atpro.passhub.presentation.viewmodels.CheckupViewModel
import com.atpro.passhub.ui.theme.*

@Composable
fun CheckupScreen(
    modifier: Modifier = Modifier,
    viewModel: CheckupViewModel,
    onAccountClick: (String) -> Unit = {}
) {
    val uiState = viewModel.uiState.collectAsState().value

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoklatBackground)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // 1. Header
        CheckupHeaderSection()

        Spacer(modifier = Modifier.height(36.dp))

        // 2. Hero Shield Checkmark
        Icon(
            imageVector = Icons.Outlined.VerifiedUser,
            contentDescription = "Checkup Status",
            tint = PutihColor,
            modifier = Modifier.size(96.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Teks Ringkasan Jumlah Situs & Aplikasi
        Text(
            text = "Passwords checked for ${uiState.totalSitesAndApps} sites and apps",
            color = PutihPure.copy(alpha = 0.85f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Kartu 1 (Merah): Compromised / Vulnerable Passwords
        CheckupCategoryCard(
            title = if (uiState.compromisedPasswords.isEmpty()) {
                "No compromised passwords"
            } else {
                "${uiState.compromisedPasswords.size} compromised passwords"
            },
            subtitle = if (uiState.compromisedPasswords.isEmpty()) {
                "None of your passwords are too common"
            } else {
                "Change these passwords immediately"
            },
            accounts = uiState.compromisedPasswords,
            outerBadgeColor = if (uiState.compromisedPasswords.isEmpty()) Color(0xFF1E5631) else Color(0xFF8C1D18),
            innerBadgeColor = if (uiState.compromisedPasswords.isEmpty()) Color(0xFF66BB6A) else Color(0xFFF28B82),
            isSafe = uiState.compromisedPasswords.isEmpty(),
            onAccountClick = onAccountClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Kartu 2 (Kuning): Reused Passwords
        CheckupCategoryCard(
            title = if (uiState.reusedPasswords.isEmpty()) {
                "No reused passwords"
            } else {
                "${uiState.reusedPasswords.size} reused passwords"
            },
            subtitle = if (uiState.reusedPasswords.isEmpty()) {
                "All your accounts use unique passwords"
            } else {
                "Create unique passwords"
            },
            accounts = uiState.reusedPasswords,
            outerBadgeColor = if (uiState.reusedPasswords.isEmpty()) Color(0xFF1E5631) else Color(0xFF6B4400),
            innerBadgeColor = if (uiState.reusedPasswords.isEmpty()) Color(0xFF66BB6A) else Color(0xFFF9AB00),
            isSafe = uiState.reusedPasswords.isEmpty(),
            onAccountClick = onAccountClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 6. Kartu 3 (Kuning): Weak Passwords
        CheckupCategoryCard(
            title = if (uiState.weakPasswords.isEmpty()) {
                "No weak passwords"
            } else {
                "${uiState.weakPasswords.size} weak passwords"
            },
            subtitle = if (uiState.weakPasswords.isEmpty()) {
                "Your passwords look strong"
            } else {
                "Use longer & stronger passwords"
            },
            accounts = uiState.weakPasswords,
            outerBadgeColor = if (uiState.weakPasswords.isEmpty()) Color(0xFF1E5631) else Color(0xFF6B4400),
            innerBadgeColor = if (uiState.weakPasswords.isEmpty()) Color(0xFF66BB6A) else Color(0xFFF9AB00),
            isSafe = uiState.weakPasswords.isEmpty(),
            onAccountClick = onAccountClick
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CheckupHeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
            text = "Password Checkup",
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
private fun CheckupCategoryCard(
    title: String,
    subtitle: String,
    accounts: List<PasswordModel>,
    outerBadgeColor: Color,
    innerBadgeColor: Color,
    isSafe: Boolean,
    onAccountClick: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = accounts.isNotEmpty()) {
                isExpanded = !isExpanded
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CoklatGelap)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Bagian Utama Kartu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ikon Bulat Ganda (! atau Centang)
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(outerBadgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(innerBadgeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSafe) Icons.Default.Check else Icons.Default.PriorityHigh,
                            contentDescription = null,
                            tint = PutihPure,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Judul & Subjudul
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = PutihPure,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = PutihPure.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }

                // Ikon Panah Dropdown
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = PutihPure.copy(alpha = if (accounts.isEmpty()) 0.3f else 0.9f),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Daftar Akun Bermasalah saat Kartu Expand
            AnimatedVisibility(visible = isExpanded && accounts.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(
                        color = PutihPure.copy(alpha = 0.15f),
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    accounts.forEach { account ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAccountClick(account.siteName) }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SiteOrAppIcon(
                                siteName = account.siteName,
                                containerSize = 34.dp,
                                iconSize = 20.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.siteName,
                                    color = PutihPure,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = account.username,
                                    color = PutihPure.copy(alpha = 0.65f),
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "Fix",
                                color = Color(0xFFF9AB00),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
