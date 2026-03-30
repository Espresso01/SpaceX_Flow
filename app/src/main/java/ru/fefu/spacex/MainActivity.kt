package ru.fefu.spacex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ru.fefu.spacex.ui.detail.LaunchDetailScreen
import ru.fefu.spacex.ui.favorite.FavoriteLaunchesScreen
import ru.fefu.spacex.ui.list.LaunchListScreen
import ru.fefu.spacex.ui.theme.SpaceXTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpaceXTheme {
                SpaceXNavHost()
            }
        }
    }
}

@Composable
fun SpaceXNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            LaunchListScreen(navController = navController)
        }

        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id").orEmpty()
            LaunchDetailScreen(id = id)
        }

        composable("favorites") {
            FavoriteLaunchesScreen(
                onLaunchClick = { launchId ->
                    navController.navigate("detail/$launchId")
                }
            )
        }
    }
}