package com.moodcolor.app.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Drawing : Screen("drawing")
    object Result : Screen("result")
    object Profile : Screen("profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    
    // Ranglar state - DrawingScreen dan ResultScreen ga utkazish uchun
    var selectedColors by remember { mutableStateOf(mapOf<String, Triple<Int, Int, Int>>()) }

    Scaffold(
        bottomBar = {
            if (currentScreen != Screen.Drawing) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Bosh sahifa") },
                        label = { Text("Bosh sahifa") },
                        selected = currentScreen == Screen.Home,
                        onClick = { currentScreen = Screen.Home }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Tarix") },
                        label = { Text("Tarix") },
                        selected = false,
                        onClick = { /* TODO: Tarix sahifasi */ }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                        label = { Text("Profil") },
                        selected = currentScreen == Screen.Profile,
                        onClick = { currentScreen = Screen.Profile }
                    )
                }
            }
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier.padding(paddingValues)
        ) {
            when (currentScreen) {
                Screen.Home -> HomeScreen(
                    onStartClick = { 
                        selectedColors = emptyMap() // Yangi boshlash
                        currentScreen = Screen.Drawing 
                    }
                )
                Screen.Drawing -> DrawingScreen(
                    onFinish = { colors ->
                        selectedColors = colors
                        currentScreen = Screen.Result
                    },
                    onBack = { currentScreen = Screen.Home }
                )
                Screen.Result -> ResultScreen(
                    colors = selectedColors,
                    onRestart = { currentScreen = Screen.Drawing },
                    onHome = { 
                        selectedColors = emptyMap()
                        currentScreen = Screen.Home 
                    }
                )
                Screen.Profile -> ProfileScreen()
            }
        }
    }
}
