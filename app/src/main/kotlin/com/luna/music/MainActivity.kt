/*
 * Luna - Unified Music Application (GPL-3.0)
 * Application entry Activity. Hosts the Compose navigation graph and the
 * persistent mini-player overlay.
 */
package com.luna.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.luna.music.ui.screens.HomeScreen
import com.luna.music.ui.screens.LibraryScreen
import com.luna.music.ui.screens.PlayerScreen
import com.luna.music.ui.screens.SearchScreen
import com.luna.music.ui.screens.SettingsScreen
import com.luna.music.ui.navigation.BottomNavBar
import com.luna.music.ui.navigation.MiniPlayer
import com.luna.music.ui.theme.LunaTheme
import com.luna.music.ui.viewmodel.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LunaTheme {
                LunaApp()
            }
        }
    }
}

@Composable
fun LunaApp() {
    val navController = rememberNavController()
    val playerVm: PlayerViewModel = hiltViewModel()
    AppNavigation(navController = navController, playerVm = playerVm)
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    playerVm: PlayerViewModel,
) {
    Scaffold(
        bottomBar = {
            androidx.compose.foundation.layout.Column {
                MiniPlayer(navController, playerVm)
                BottomNavBar(navController)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier =
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            composable("home") { HomeScreen(navController, playerVm) }
            composable("search") { SearchScreen(navController, playerVm) }
            composable("library") { LibraryScreen(navController, playerVm) }
            composable("settings") { SettingsScreen(navController) }
            composable("player") { PlayerScreen(navController, playerVm) }
            composable("audiolab") { com.luna.music.ui.screens.AudioLabScreen(navController, playerVm) }
        }
    }
}
