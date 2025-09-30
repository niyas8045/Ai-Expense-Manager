package com.ponzylab.aiexpensemanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ponzylab.aiexpensemanager.ui.chatScreen.ChatScreen
import com.ponzylab.aiexpensemanager.ui.expenseList.ExpenseListScreen

@Composable
fun MainNavigation() {

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = ChatScreen) {
        composable<ChatScreen> { ChatScreen(gotoExpenseList = {
            navController.navigate(ExpenseListScreen)
        }) }
        composable<ExpenseListScreen> { ExpenseListScreen { navController.navigateUp() } }
    }
}