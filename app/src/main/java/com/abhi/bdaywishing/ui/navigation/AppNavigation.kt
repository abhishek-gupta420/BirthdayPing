package com.abhi.bdaywishing.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abhi.bdaywishing.ui.screens.splash.SplashScreen
import com.abhi.bdaywishing.ui.screens.login.LoginScreen
import com.abhi.bdaywishing.ui.screens.home.HomeScreen
import com.abhi.bdaywishing.ui.screens.home.SentGreetingScreen
import com.abhi.bdaywishing.ui.screens.person.PersonListScreen
import com.abhi.bdaywishing.ui.screens.person.AddEditPersonScreen
import com.abhi.bdaywishing.ui.screens.greeting.GreetingListScreen
import com.abhi.bdaywishing.ui.screens.greeting.AddEditGreetingScreen
import com.abhi.bdaywishing.ui.screens.signature.SignatureListScreen
import com.abhi.bdaywishing.ui.screens.signature.AddEditSignatureScreen
import com.abhi.bdaywishing.ui.screens.settings.SettingsScreen
import com.abhi.bdaywishing.ui.screens.settings.ScheduleScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.History.route) {
            SentGreetingScreen(navController = navController)
        }
        composable(Screen.PersonList.route) {
            PersonListScreen(navController = navController)
        }
        composable(
            route = Screen.AddEditPerson.route,
            arguments = listOf(navArgument("personId") { type = NavType.IntType })
        ) { backStackEntry ->
            val personId = backStackEntry.arguments?.getInt("personId")?.takeIf { it != -1 }
            AddEditPersonScreen(navController = navController, personId = personId)
        }
        composable(Screen.GreetingList.route) {
            GreetingListScreen(navController = navController)
        }
        composable(
            route = Screen.AddEditGreeting.route,
            arguments = listOf(navArgument("messageId") { type = NavType.IntType })
        ) { backStackEntry ->
            val messageId = backStackEntry.arguments?.getInt("messageId")?.takeIf { it != -1 }
            AddEditGreetingScreen(navController = navController, messageId = messageId)
        }
        composable(Screen.SignatureList.route) {
            SignatureListScreen(navController = navController)
        }
        composable(
            route = Screen.AddEditSignature.route,
            arguments = listOf(navArgument("signatureId") { type = NavType.IntType })
        ) { backStackEntry ->
            val signatureId = backStackEntry.arguments?.getInt("signatureId")?.takeIf { it != -1 }
            AddEditSignatureScreen(navController = navController, signatureId = signatureId)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Schedule.route) {
            ScheduleScreen(navController = navController)
        }
    }
}
