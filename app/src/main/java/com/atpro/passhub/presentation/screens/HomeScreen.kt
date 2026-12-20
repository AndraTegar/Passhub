package com.atpro.passhub.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.atpro.passhub.ui.theme.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import com.atpro.passhub.presentation.viewmodels.HomeViewModel
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.atpro.passhub.presentation.components.SiteOrAppIcon
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    onAddPasswordClick: () -> Unit = {},
    onAccountClick: (String) -> Unit = {}
) {
    val groupedPasswords = viewModel.groupedPasswords.collectAsState().value
    val searchQuery = viewModel.searchQuery.collectAsState().value // Ambil state pencarian

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoklatBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // 1. Header dengan Search Bar aktif
        HeaderSection(
            searchQuery = searchQuery,
            onSearchQueryChange = { viewModel.onSearchQueryChange(it) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Daftar List Password
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                AddPasswordCard(onClick = onAddPasswordClick)
            }

            // Pesan jika pencarian tidak menemukan hasil
            if (groupedPasswords.isEmpty() && searchQuery.isNotBlank()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Account \"$searchQuery\" not found",
                            color = PutihPure.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(
                    items = groupedPasswords,
                    key = { it.siteName }
                ) { group ->
                    AccountCard(
                        title = group.siteName,
                        subtitle = if (group.accountCount == 1) "1 account" else "${group.accountCount} accounts",
                        onClick = { onAccountClick(group.siteName) },
                        modifier = Modifier.animateItem()
                    )
                }

            }
        }
    }
}

@Composable
fun HeaderSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_app_logo),
            contentDescription = "Security Status",
            tint = Color.Unspecified,
            modifier = Modifier.size(45.dp)
        )

        // Kotak Pencarian
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .height(48.dp)
                .background(PutihColor, shape = CircleShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = CoklatGelap
            )
            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                // Placeholder saat teks masih kosong
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search",
                        color = CoklatGelap.copy(alpha = 0.6f),
                        fontSize = 16.sp
                    )
                }

                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = CoklatGelap,
                        fontSize = 16.sp
                    ),
                    cursorBrush = SolidColor(CoklatGelap),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear Search",
                    tint = CoklatGelap,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onSearchQueryChange("") }
                )
            }
        }

        // Avatar Profil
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
fun AddPasswordCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CoklatGelap)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ikon Plus
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(CoklatLight, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = PutihPure
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Add password",
                color = PutihPure,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AccountCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CoklatGelap)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SiteOrAppIcon(
                siteName = title,
                containerSize = 40.dp,
                iconSize = 26.dp
            )

            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = PutihPure,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = subtitle,
                color = PutihPure.copy(alpha = 0.7f),
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

