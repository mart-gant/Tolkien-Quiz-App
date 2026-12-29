package com.example.tolkienquizapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tolkienquizapp.ads.AdManager
import com.example.tolkienquizapp.games.PlayGamesHelper
import com.example.tolkienquizapp.notification.DailyQuizWorker
import com.example.tolkienquizapp.ui.theme.TolkienQuizTheme
import com.example.tolkienquizapp.ui.menu.MenuScreen
import com.example.tolkienquizapp.ui.quiz.QuizScreen
import com.example.tolkienquizapp.navigation.Screen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        requestNotificationPermission()
        DailyQuizWorker.scheduleDailyNotification(this)
        PlayGamesHelper.initialize(this)
        AdManager.initialize(this)

        setContent {
            TolkienQuizTheme {
                TolkienQuizApp(
                    onShowLeaderboard = { PlayGamesHelper.showLeaderboard(this) },
                    onShowRewardedAd = { onRewardEarned ->
                        AdManager.showRewardedAd(this, onRewardEarned)
                    }
                )
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
fun TolkienQuizApp(
    onShowLeaderboard: () -> Unit = {},
    onShowRewardedAd: (onRewardEarned: () -> Unit) -> Unit = { it() }
) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Menu.route,
    ) {
        composable(Screen.Menu.route) {
            MenuScreen(
                onStartQuiz = { isSuddenDeath, timerSeconds, roundId -> 
                    navController.navigate(Screen.Quiz.createRoute(isSuddenDeath, timerSeconds, roundId)) 
                },
                onOpenCodex = { navController.navigate(Screen.Codex.route) },
                onShowLeaderboard = onShowLeaderboard
            )
        }
        composable(Screen.Codex.route) {
            com.example.tolkienquizapp.ui.codex.CodexScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Quiz.route,
            arguments = listOf(
                navArgument("isSuddenDeath") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("timerSeconds") {
                    type = NavType.IntType
                    defaultValue = 15
                },
                navArgument("roundId") {
                    type = NavType.IntType
                    defaultValue = 1
                }
            )
        ) {
            QuizScreen(
                onNavigateBack = { navController.popBackStack() },
                onShowRewardedAd = onShowRewardedAd
            )
        }
    }
}
