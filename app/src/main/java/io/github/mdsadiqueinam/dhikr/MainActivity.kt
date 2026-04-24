package io.github.mdsadiqueinam.dhikr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import io.github.mdsadiqueinam.dhikr.ui.ViewModelFactory
import io.github.mdsadiqueinam.dhikr.ui.counter.CounterScreen
import io.github.mdsadiqueinam.dhikr.ui.counter.CounterViewModel
import io.github.mdsadiqueinam.dhikr.ui.dashboard.DashboardScreen
import io.github.mdsadiqueinam.dhikr.ui.dashboard.DashboardViewModel
import io.github.mdsadiqueinam.dhikr.ui.theme.DhikrTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = LocalContext.current.applicationContext as DhikrApplication
            val factory = ViewModelFactory(app.repository)

            DhikrTheme {
                MainScreen(factory)
            }
        }
    }
}

@Composable
fun MainScreen(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val items = listOf("counter", "dashboard")

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Add, contentDescription = "Counter") },
                    label = { Text("Counter") },
                    selected = currentDestination?.route == "counter",
                    onClick = {
                        navController.navigate("counter") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = currentDestination?.route == "dashboard",
                    onClick = {
                        navController.navigate("dashboard") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = "counter", Modifier.padding(innerPadding)) {
            composable("counter") {
                val viewModel: CounterViewModel = viewModel(factory = factory)
                CounterScreen(viewModel)
            }
            composable("dashboard") {
                val viewModel: DashboardViewModel = viewModel(factory = factory)
                DashboardScreen(viewModel)
            }
        }
    }
}
