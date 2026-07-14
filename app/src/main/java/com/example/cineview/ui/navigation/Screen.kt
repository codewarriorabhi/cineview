package com.example.cineview.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object VideoList : Screen("video_list")
    object Player : Screen("player/{videoId}") {
        fun createRoute(videoId: Long) = "player/$videoId"
    }
    object Settings : Screen("settings")
    object Favorites : Screen("favorites")
    object History : Screen("history")
    object About : Screen("about")
    object FolderDetail : Screen("folder_detail/{folderId}/{folderName}") {
        fun createRoute(folderId: String, folderName: String) = "folder_detail/$folderId/$folderName"
    }
}
