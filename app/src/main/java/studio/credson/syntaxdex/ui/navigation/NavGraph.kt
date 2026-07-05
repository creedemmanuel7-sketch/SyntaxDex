package studio.credson.syntaxdex.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import studio.credson.syntaxdex.ui.screens.auth.LoginScreen
import studio.credson.syntaxdex.ui.screens.auth.RegisterScreen
import studio.credson.syntaxdex.ui.screens.dex.CreatureDetailScreen
import studio.credson.syntaxdex.ui.screens.dex.GalleryScreen
import studio.credson.syntaxdex.ui.screens.duel.DuelLobbyScreen
import studio.credson.syntaxdex.ui.screens.duel.DuelResultScreen
import studio.credson.syntaxdex.ui.screens.duel.DuelSessionScreen
import studio.credson.syntaxdex.ui.screens.home.HomeScreen
import studio.credson.syntaxdex.ui.screens.leaderboard.LeaderboardScreen
import studio.credson.syntaxdex.ui.screens.onboarding.OnboardingScreen
import studio.credson.syntaxdex.ui.screens.profile.ProfileScreen
import studio.credson.syntaxdex.ui.screens.session.CaptureScreen
import studio.credson.syntaxdex.ui.screens.session.SessionScreen
import studio.credson.syntaxdex.ui.screens.settings.SettingsScreen
import studio.credson.syntaxdex.ui.screens.splash.SplashScreen
import studio.credson.syntaxdex.ui.screens.worldmap.WorldMapScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    val enterTransition = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) +
            fadeIn(animationSpec = tween(300))
    val exitTransition = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(300)) +
            fadeOut(animationSpec = tween(300))
    val popEnterTransition = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(300)) +
            fadeIn(animationSpec = tween(300))
    val popExitTransition = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300)) +
            fadeOut(animationSpec = tween(300))

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = { enterTransition },
        exitTransition = { exitTransition },
        popEnterTransition = { popEnterTransition },
        popExitTransition = { popExitTransition }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(navController)
        }
        composable(Routes.LOGIN) {
            LoginScreen(navController)
        }
        composable(Routes.REGISTER) {
            RegisterScreen(navController)
        }
        composable(Routes.HOME) {
            HomeScreen(navController)
        }
        composable(Routes.WORLDMAP) {
            WorldMapScreen(navController)
        }
        composable(Routes.SESSION) {
            SessionScreen(navController)
        }
        composable(Routes.DEX) {
            GalleryScreen(navController)
        }
        composable(
            route = "creature/{creatureId}",
            arguments = listOf(navArgument("creatureId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("creatureId") ?: ""
            CreatureDetailScreen(navController, id)
        }
        composable(Routes.PROFILE) {
            ProfileScreen(navController)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(navController)
        }

        composable(Routes.DUEL_LOBBY) {
            DuelLobbyScreen(navController)
        }
        composable(Routes.DUEL_SESSION) {
            DuelSessionScreen(navController)
        }
        composable(Routes.DUEL_RESULT) {
            DuelResultScreen(navController)
        }
        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(navController)
        }
    }
}
