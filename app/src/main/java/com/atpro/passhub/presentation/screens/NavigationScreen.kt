package com.atpro.passhub.presentation.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.atpro.passhub.R
import com.atpro.passhub.presentation.viewmodels.CheckupViewModel
import com.atpro.passhub.presentation.viewmodels.HomeViewModel
import com.atpro.passhub.presentation.viewmodels.SettingsViewModel
import com.atpro.passhub.ui.theme.*
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith


@Composable
fun NavigationScreen(
    homeViewModel: HomeViewModel,
    checkupViewModel: CheckupViewModel,
    settingsViewModel: SettingsViewModel,
    onAddPasswordClick: () -> Unit = {},
    onAccountClick: (String) -> Unit = {}
) {
    var selectedItem by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            PasshubBottomNavigationBar(
                selectedItem = selectedItem,
                onItemSelected = { selectedItem = it }
            )
        },
        containerColor = CoklatBackground
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedItem,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    initialOffsetX = { fullWidth -> direction * (fullWidth / 6) }
                ) + fadeIn(animationSpec = tween(240))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(200, easing = FastOutSlowInEasing),
                            targetOffsetX = { fullWidth -> -direction * (fullWidth / 6) }
                        ) + fadeOut(animationSpec = tween(200)))
            },
            label = "BottomTabTransition"
        ) { targetTab ->
            when (targetTab) {
                0 -> HomeScreen(
                    viewModel = homeViewModel,
                    onAddPasswordClick = onAddPasswordClick,
                    onAccountClick = onAccountClick
                )
                1 -> CheckupScreen(
                    viewModel = checkupViewModel,
                    onAccountClick = onAccountClick
                )
                2 -> SettingsScreen(
                    viewModel = settingsViewModel
                )
            }
        }
    }
}

@Composable
fun PasshubBottomNavigationBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit
) {
    val items = listOf("Accounts", "Checkup", "Settings")

    NavigationBar(
        containerColor = PutihPure,
        contentColor = CoklatGelap,
        tonalElevation = 8.dp
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(
                            id = when (index) {
                                0 -> R.drawable.ic_lock
                                1 -> R.drawable.ic_key
                                else -> R.drawable.ic_settings
                            }
                        ),
                        contentDescription = item,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    if (selectedItem == index) {
                        Text(text = item, color = CoklatLight)
                    }
                },
                selected = selectedItem == index,
                onClick = { onItemSelected(index) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CoklatLight,
                    unselectedIconColor = Color.Gray,
                    indicatorColor = PutihPure
                )
            )
        }
    }
}
