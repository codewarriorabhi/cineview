package com.example.cineview.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.media3.common.util.UnstableApi
import com.example.cineview.ui.screens.about.AboutScreen
import com.example.cineview.ui.screens.home.HomeScreen
import com.example.cineview.ui.screens.library.FavoritesScreen
import com.example.cineview.ui.screens.library.FolderDetailScreen
import com.example.cineview.ui.screens.library.HistoryScreen
import com.example.cineview.ui.screens.player.PlayerScreen
import com.example.cineview.ui.screens.settings.SettingsScreen
import com.example.cineview.ui.screens.splash.SplashScreen

@OptIn(UnstableApi::class)
@Composable
fun CineviewNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNextScreen = {
                    navController.navigate(Screen.VideoList.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.VideoList.route) {
            HomeScreen(
                onVideoClick = { video ->
                    navController.navigate(Screen.Player.createRoute(video.id))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                onFavoritesClick = {
                    navController.navigate(Screen.Favorites.route)
                },
                onHistoryClick = {
                    navController.navigate(Screen.History.route)
                },
                onFolderClick = { folder ->
                    navController.navigate(Screen.FolderDetail.createRoute(folder.id, folder.name))
                }
            )
        }
        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType }
            )
        ) {
            PlayerScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onAboutClick = { navController.navigate(Screen.About.route) }
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onVideoClick = { video ->
                    navController.navigate(Screen.Player.createRoute(video.id))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.History.route) {
            HistoryScreen(
                onVideoClick = { video ->
                    navController.navigate(Screen.Player.createRoute(video.id))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.About.route) {
            AboutScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.FolderDetail.route,
            arguments = listOf(
                navArgument("folderId") { type = NavType.StringType },
                navArgument("folderName") { type = NavType.StringType }
            )
        ) {
            FolderDetailScreen(
                onVideoClick = { video ->
                    navController.navigate(Screen.Player.createRoute(video.id))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
