package com.morningvoca.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.morningvoca.app.AppViewModel

private data class NavItem(val route: String, val icon: String, val label: String)

private val navItems = listOf(
    NavItem("home", "🏠", "홈"),
    NavItem("learn", "📚", "학습"),
    NavItem("test", "✏️", "테스트"),
    NavItem("alarms", "🔔", "알람"),
    NavItem("settings", "⚙️", "설정"),
)

@Composable
fun MorningVocaNavHost(viewModel: AppViewModel) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = currentBackStackEntry?.destination
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(item.icon) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("home") { HomeScreen(viewModel) }
            composable("learn") { LearnScreen(viewModel) }
            composable("test") { TestScreen(viewModel) }
            composable("alarms") { AlarmListScreen(viewModel) }
            composable("settings") { SettingsScreen(viewModel) }
        }
    }
}
