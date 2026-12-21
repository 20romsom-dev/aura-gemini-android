package com.auragemini.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.auragemini.app.ui.screens.ChatScreen
import com.auragemini.app.ui.screens.SettingsScreen
import com.auragemini.app.ui.screens.SplashPreloadScreen
import com.auragemini.app.ui.theme.AuraGeminiTheme
import com.auragemini.app.viewmodel.AuraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AuraViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            val navController = rememberNavController()

            AuraGeminiTheme(themeMode = settings.themeMode) {
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    enterTransition = {
                        fadeIn(tween(320)) + slideInHorizontally(tween(320)) { it / 6 }
                    },
                    exitTransition = {
                        fadeOut(tween(260)) + slideOutHorizontally(tween(260)) { -it / 6 }
                    },
                    popEnterTransition = {
                        fadeIn(tween(320)) + slideInHorizontally(tween(320)) { -it / 6 }
                    },
                    popExitTransition = {
                        fadeOut(tween(260)) + slideOutHorizontally(tween(260)) { it / 6 }
                    }
                ) {
                    composable("splash") {
                        SplashPreloadScreen(
                            onFinished = {
                                navController.navigate("chat") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("chat") {
                        ChatScreen(
                            viewModel = viewModel,
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
