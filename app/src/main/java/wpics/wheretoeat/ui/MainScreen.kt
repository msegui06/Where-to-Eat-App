package wpics.wheretoeat.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import wpics.wheretoeat.viewmodel.LocationViewModel
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import wpics.wheretoeat.viewmodel.HistoryViewModel
import wpics.wheretoeat.viewmodel.SettingsViewModel
import wpics.wheretoeat.viewmodel.ShakeViewModel

@Composable
fun MainScreen(
    locViewModel: LocationViewModel,
    shakeViewModel: ShakeViewModel,
    historyViewModel: HistoryViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    val schedule by settingsViewModel.mealSchedule.collectAsStateWithLifecycle()
    val items = listOf(
        NavigationItem.Dashboard,
        NavigationItem.Context,
        NavigationItem.Privacy,
        NavigationItem.Settings
    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Where to Eat?", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            val entry by navController.currentBackStackEntryAsState()
            val current = entry?.destination

            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, item.title) },
                        label = { Text(item.title) },
                        selected = current?.hierarchy?.any {
                            it.route == item.route
                        } == true,
                        onClick = {
                            navController.navigate(item.route) {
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavigationItem.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        )  {
            composable(NavigationItem.Dashboard.route) {
                DashboardScreen(
                    locViewModel = locViewModel,
                    shakeViewModel = shakeViewModel
                )
            }
            composable(NavigationItem.Context.route) {
                ContextScreen(
                    historyViewModel = historyViewModel,
                    schedule = schedule
                )
            }
            composable(NavigationItem.Privacy.route) {
                PrivacyScreen()
            }
            composable(NavigationItem.Settings.route) {
                SettingsScreen(settingsViewModel = settingsViewModel)
            }
        }
    }
}