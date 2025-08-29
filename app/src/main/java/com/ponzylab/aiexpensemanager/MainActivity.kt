package com.ponzylab.aiexpensemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ponzylab.aiexpensemanager.ui.navigation.MainNavigation
import com.ponzylab.aiexpensemanager.ui.theme.AiExpenseManagerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiExpenseManagerTheme {
                MainNavigation()
            }
        }
    }
}