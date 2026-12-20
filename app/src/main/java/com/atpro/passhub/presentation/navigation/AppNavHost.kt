package com.atpro.passhub.presentation.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atpro.passhub.data.local.AppDatabase
import com.atpro.passhub.data.repository.PasswordRepository
import com.atpro.passhub.presentation.screens.AccountDetailScreen
import com.atpro.passhub.presentation.screens.AddPasswordScreen
import com.atpro.passhub.presentation.screens.NavigationScreen
import com.atpro.passhub.presentation.screens.WelcomeScreen
import com.atpro.passhub.presentation.viewmodels.AccountDetailViewModel
import com.atpro.passhub.presentation.viewmodels.AddPasswordViewModel
import com.atpro.passhub.presentation.viewmodels.CheckupViewModel
import com.atpro.passhub.presentation.viewmodels.HomeViewModel
import com.atpro.passhub.presentation.viewmodels.SettingsViewModel
import com.atpro.passhub.security.crypto.CryptoManager
import android.content.Context


@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val repository = remember(context) {
        val database = AppDatabase.getDatabase(context.applicationContext)
        PasswordRepository(database.passwordDao(), CryptoManager())
    }

    // 1. Cek apakah pengguna sudah pernah melewati WelcomeScreen
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences("passhub_settings", Context.MODE_PRIVATE)
    }
    val startDestination = remember {
        val hasSeenWelcome = prefs.getBoolean("has_seen_welcome", false)
        if (hasSeenWelcome) Screen.Home.route else Screen.Welcome.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination, // 2. Gunakan startDestination dinamis
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            if (targetState.destination.route == Screen.AddPassword.route) {
                fadeOut(animationSpec = tween(250))
            } else {
                slideOutHorizontally(
                    targetOffsetX = { -it / 4 },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(250))
            }
        },
        popEnterTransition = {
            if (initialState.destination.route == Screen.AddPassword.route) {
                fadeIn(animationSpec = tween(250))
            } else {
                slideInHorizontally(
                    initialOffsetX = { -it / 4 },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300))
            }
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(250))
        }
    ) {
        // 1. WelcomeScreen
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onContinueClick = {
                    // 3. Tandai sudah pernah dibuka agar tidak muncul lagi
                    prefs.edit().putBoolean("has_seen_welcome", true).apply()

                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. Navbar + HomeScreen
        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return HomeViewModel(repository) as T
                    }
                }
            )

            val checkupViewModel: CheckupViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return CheckupViewModel(repository) as T
                    }
                }
            )

            val settingsViewModel: SettingsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return SettingsViewModel(repository, context) as T
                    }
                }
            )

            NavigationScreen(
                homeViewModel = homeViewModel,
                checkupViewModel = checkupViewModel,
                settingsViewModel = settingsViewModel,
                onAddPasswordClick = {
                    navController.navigate(Screen.AddPassword.route)
                },
                onAccountClick = { siteName ->
                    navController.navigate(Screen.AccountDetail.createRoute(siteName))
                }
            )
        }

        // 3. Add Password
        composable(
            route = Screen.AddPassword.route,
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(250))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(220))
            }
        ) {
            val viewModel: AddPasswordViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return AddPasswordViewModel(repository) as T
                    }
                }
            )

            AddPasswordScreen(
                viewModel = viewModel,
                onCloseClick = { navController.popBackStack() },
                onSaveClick = { navController.popBackStack() }
            )
        }

        // 4. Detail / Edit Password
        composable(
            route = Screen.AccountDetail.route,
            arguments = listOf(navArgument("siteName") { type = NavType.StringType })
        ) { backStackEntry ->
            val siteName = backStackEntry.arguments?.getString("siteName") ?: "Unknown"

            val viewModel: AccountDetailViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return AccountDetailViewModel(repository, siteName) as T
                    }
                }
            )

            AccountDetailScreen(
                siteName = siteName,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
