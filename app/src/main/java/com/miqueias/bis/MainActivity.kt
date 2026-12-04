package com.miqueias.bis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.screens.PlanScreen
import com.miqueias.bis.ui.screens.ProgressScreen
import com.miqueias.bis.ui.screens.SettingsScreen
import com.miqueias.bis.ui.screens.TodayScreen
import com.miqueias.bis.ui.screens.WorkoutScreen
import com.miqueias.bis.ui.theme.BiSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BiSApp() }
    }
}

private sealed class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Hoje : Tab("hoje", "Hoje", Icons.Filled.Home)
    data object Plano : Tab("plano", "Plano", Icons.Filled.DateRange)
    data object Progresso : Tab("progresso", "Progresso", Icons.Filled.TrendingUp)
    data object Ajustes : Tab("ajustes", "Ajustes", Icons.Filled.Settings)
}

@Composable
fun BiSApp() {
    val vm: MainViewModel = viewModel()
    val navController = rememberNavController()
    val tabs = listOf(Tab.Hoje, Tab.Plano, Tab.Progresso, Tab.Ajustes)
    BiSTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val backStack by navController.currentBackStackEntryAsState()
                    val current = backStack?.destination?.route
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = { navController.navigate(tab.route) { launchSingleTop = true } },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Tab.Hoje.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Tab.Hoje.route) {
                    TodayScreen(vm) { dayId -> navController.navigate("treino/$dayId") }
                }
                composable(Tab.Plano.route) { PlanScreen(vm) }
                composable(Tab.Progresso.route) { ProgressScreen(vm) }
                composable(Tab.Ajustes.route) { SettingsScreen(vm) }
                composable(
                    route = "treino/{dayId}",
                    arguments = listOf(navArgument("dayId") { type = NavType.StringType })
                ) { backStack ->
                    val dayId = backStack.arguments?.getString("dayId") ?: ""
                    WorkoutScreen(vm, dayId) { navController.popBackStack() }
                }
            }
        }
    }
}
