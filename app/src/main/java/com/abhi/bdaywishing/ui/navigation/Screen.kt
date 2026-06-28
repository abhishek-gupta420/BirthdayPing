package com.abhi.bdaywishing.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object PersonList : Screen("person_list")
    object AddEditPerson : Screen("add_edit_person/{personId}") {
        fun createRoute(personId: Int? = null) = "add_edit_person/${personId ?: -1}"
    }
    object GreetingList : Screen("greeting_list")
    object AddEditGreeting : Screen("add_edit_greeting/{messageId}") {
        fun createRoute(messageId: Int? = null) = "add_edit_greeting/${messageId ?: -1}"
    }
    object SignatureList : Screen("signature_list")
    object AddEditSignature : Screen("add_edit_signature/{signatureId}") {
        fun createRoute(signatureId: Int? = null) = "add_edit_signature/${signatureId ?: -1}"
    }
    object Settings : Screen("settings")
    object History : Screen("history")
    object Schedule : Screen("schedule")
}
