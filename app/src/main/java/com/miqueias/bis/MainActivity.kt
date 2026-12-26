package com.miqueias.bis

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsRun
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.miqueias.bis.ui.screens.RunScreen
import com.miqueias.bis.ui.screens.VideoAnalysisScreen
import com.miqueias.bis.ui.screens.WorkoutScreen
import com.miqueias.bis.ui.theme.AnilhaTheme

class MainActivity : ComponentActivity() {

    /** Rota pedida por um widget da tela inicial (extra "anilha_route"). */
    private var requestedRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedRoute = intent?.getStringExtra(EXTRA_ROUTE)
        setContent { AnilhaApp(requestedRoute) { requestedRoute = null } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedRoute = intent.getStringExtra(EXTRA_ROUTE)
    }

    companion object {
        const val EXTRA_ROUTE = "anilha_route"
    }
}

private sealed class Tab(val route: String, val label: String, val icon: ImageVector) {
    data object Hoje : Tab("hoje", "Hoje", Icons.Filled.Home)
    data object Treino : Tab("treino", "Treino", Icons.Filled.FitnessCenter)
    data object Corrida : Tab("corrida", "Corrida", Icons.Filled.DirectionsRun)
    data object Progresso : Tab("progresso", "Progresso", Icons.Filled.TrendingUp)
    data object Plano : Tab("plano", "Plano", Icons.Filled.DateRange)
    data object Analise : Tab("analise", "Análise", Icons.Filled.Videocam)
}

@Composable
fun AnilhaApp(requestedRoute: String? = null, onRouteConsumed: () -> Unit = {}) {
    val vm: MainViewModel = viewModel()
    val themeMode by vm.themeMode.collectAsState()
    val navController = rememberNavController()
    val tabs = listOf(
        Tab.Hoje, Tab.Treino, Tab.Corrida, Tab.Progresso, Tab.Plano, Tab.Analise
    )

    LaunchedEffect(requestedRoute) {
        val route = requestedRoute ?: return@LaunchedEffect
        val valid = tabs.any { it.route == route } || route.startsWith("treino/")
        if (valid) {
            navController.navigate(route) { launchSingleTop = true }
        }
        onRouteConsumed()
    }

    AnilhaTheme(themeMode) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val backStack by navController.currentBackStackEntryAsState()
                    val current = backStack?.destination?.route
                    tabs.forEach { tab ->
                        val selected = current == tab.route ||
                            (tab == Tab.Treino && current?.startsWith("treino/") == true)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    launchSingleTop = true
                                    popUpTo(Tab.Hoje.route) { saveState = true }
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            alwaysShowLabel = false,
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
                startDestination = Tab.Hoje.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Tab.Hoje.route) {
                    HomeScreen(
                        vm = vm,
                        onOpenRoute = { route -> navController.navigate(route) { launchSingleTop = true } }
                    )
                }
                composable(Tab.Treino.route) {
                    ExercisesScreen(vm) { dayId -> navController.navigate("treino/$dayId") }
                }
                composable(Tab.Corrida.route) { RunScreen(vm) }
                composable(Tab.Progresso.route) { ProgressScreen(vm) }
                composable(Tab.Plano.route) { PlanScreen(vm) }
                composable(Tab.Analise.route) { VideoAnalysisScreen(vm) }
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
