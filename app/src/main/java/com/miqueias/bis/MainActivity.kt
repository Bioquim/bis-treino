package com.miqueias.bis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.screens.ExercisesScreen
import com.miqueias.bis.ui.screens.HomeScreen
import com.miqueias.bis.ui.screens.PlanScreen
import com.miqueias.bis.ui.screens.ProgressScreen
import com.miqueias.bis.ui.screens.VideoAnalysisScreen
import com.miqueias.bis.ui.screens.WorkoutScreen
import com.miqueias.bis.ui.theme.BiSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BiSApp() }
    }
}

private sealed class Tab(val route: String, val label: String, val icon: ImageVector) {
    data object Inicio : Tab("inicio", "Início", Icons.Filled.Home)
    data object Exercicios : Tab("exercicios", "Exercícios", Icons.Filled.FitnessCenter)
    data object Analise : Tab("analise", "Análise", Icons.Filled.Videocam)
    data object Progresso : Tab("progresso", "Progresso", Icons.Filled.TrendingUp)
    data object Plano : Tab("plano", "Plano", Icons.Filled.DateRange)
}

@Composable
fun BiSApp() {
    val vm: MainViewModel = viewModel()
    val themeMode by vm.themeMode.collectAsState()
    val navController = rememberNavController()
    val tabs = listOf(Tab.Inicio, Tab.Exercicios, Tab.Analise, Tab.Progresso, Tab.Plano)
    BiSTheme(themeMode) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val backStack by navController.currentBackStackEntryAsState()
                    val current = backStack?.destination?.route
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = { navController.navigate(tab.route) { launchSingleTop = true } },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Tab.Inicio.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Tab.Inicio.route) {
                    HomeScreen(vm) { dayId -> navController.navigate("treino/$dayId") }
                }
                composable(Tab.Exercicios.route) { ExercisesScreen(vm) }
                composable(Tab.Analise.route) { VideoAnalysisScreen(vm) }
                composable(Tab.Progresso.route) { ProgressScreen(vm) }
                composable(Tab.Plano.route) { PlanScreen(vm) }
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
