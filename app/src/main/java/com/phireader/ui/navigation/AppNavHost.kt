package com.phireader.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import com.phireader.domain.repository.ReadingRepository
import com.phireader.ui.screens.config.ConfigScreen
import com.phireader.ui.screens.library.LibraryScreen
import com.phireader.ui.screens.login.LoginScreen
import com.phireader.ui.screens.reader.ReaderScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Library : Screen("library")
    object Config : Screen("config")
    object Reader : Screen("reader")
}

@Composable
fun AppNavHost(repository: ReadingRepository) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Library.route) {
        composable(Screen.Login.route) {
            LoginScreen(
                repository = repository,
                onSuccess = { navController.navigate(Screen.Library.route) { popUpTo(Screen.Login.route) { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Library.route) {
            LibraryScreen(
                repository = repository,
                onLogin = { navController.navigate(Screen.Login.route) },
                onOpenConfig = { bookId -> navController.navigate("${Screen.Config.route}/$bookId") }
            )
        }
        composable(
            route = "${Screen.Config.route}/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            ConfigScreen(
                repository = repository,
                bookId = bookId,
                onStartReading = { startPage, wpm ->
                    navController.navigate("${Screen.Reader.route}/$bookId/$startPage/$wpm")
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "${Screen.Reader.route}/{bookId}/{startPage}/{wpm}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.StringType },
                navArgument("startPage") { type = NavType.IntType },
                navArgument("wpm") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            val startPage = backStackEntry.arguments?.getInt("startPage") ?: -1
            val wpm = backStackEntry.arguments?.getInt("wpm") ?: 300
            ReaderScreen(
                repository = repository,
                bookId = bookId,
                startPage = startPage,
                initialWpm = wpm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
