package com.spatial.photostudio.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.spatial.photostudio.ui.screens.EditorScreen
import com.spatial.photostudio.ui.screens.SettingsScreen
import com.spatial.photostudio.ui.state.EditorViewModel

object Routes {
    const val EDITOR = "editor"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavHost(
    viewModel: EditorViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.EDITOR
    ) {
        composable(Routes.EDITOR) {
            EditorScreen(
                viewModel = viewModel,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
