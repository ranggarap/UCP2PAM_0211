package com.example.ternakkuucp2.uicontroller.route

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakkuucp2.uicontroller.view.HalamanDetail
import com.example.ternakkuucp2.uicontroller.view.HalamanEntry
import com.example.ternakkuucp2.uicontroller.view.HalamanHome
import com.example.ternakkuucp2.uicontroller.view.HalamanLogin
import com.example.ternakkuucp2.uicontroller.view.HalamanRegister
import com.example.ternakkuucp2.uicontroller.view.HalamanSplash
import com.example.ternakkuucp2.uicontroller.viewmodel.MainViewModel

/** Kunci pesan yang dikirim balik dari layar registrasi ke layar login. */
private const val KEY_INFO_MESSAGE = "info_message"

@Composable
fun NavigasiApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    if (mainState.isLoading) {
        HalamanSplash()
        return
    }

    NavHost(
        navController = navController,
        startDestination = mainState.startDestination,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it / 4 }) + fadeIn()
        },
        exitTransition = {
            fadeOut()
        },
        popEnterTransition = {
            fadeIn()
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it / 4 }) + fadeOut()
        }
    ) {
        composable(DestinasiLogin.route) { entry ->
            HalamanLogin(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                },
                infoMessage = entry.savedStateHandle.get<String>(KEY_INFO_MESSAGE),
                onInfoConsumed = {
                    entry.savedStateHandle.remove<String>(KEY_INFO_MESSAGE)
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegistered = { message ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KEY_INFO_MESSAGE, message)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                onAddHewan = {
                    navController.navigate(DestinasiEntry.createRoute())
                },
                onOpenDetail = { id ->
                    navController.navigate(DestinasiDetail.createRoute(id))
                },
                onLogout = {
                    mainViewModel.logout {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(
            route = DestinasiDetail.route,
            arguments = listOf(
                navArgument(DestinasiDetail.ARG_ID) { type = NavType.IntType }
            )
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiDetail.ARG_ID) ?: 0
            HalamanDetail(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onEdit = { hewanId ->
                    navController.navigate(DestinasiEntry.createRoute(hewanId))
                }
            )
        }

        composable(
            route = DestinasiEntry.route,
            arguments = listOf(
                navArgument(DestinasiEntry.ARG_ID) {
                    type = NavType.IntType
                    defaultValue = DestinasiEntry.ID_TAMBAH
                }
            )
        ) { entry ->
            val hewanId = entry.arguments
                ?.getInt(DestinasiEntry.ARG_ID)
                ?.takeIf { it > 0 }
            HalamanEntry(
                hewanId = hewanId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
