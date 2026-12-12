package com.yigitokero.derstakip.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yigitokero.derstakip.ui.screens.settings.SettingsScreen
import com.yigitokero.derstakip.ui.screens.stats.StatsScreen
import com.yigitokero.derstakip.ui.screens.taskedit.TaskEditScreen
import com.yigitokero.derstakip.ui.screens.tasks.TasksScreen
import com.yigitokero.derstakip.ui.screens.today.TodayScreen

object Routes {
    const val TODAY = "today"
    const val TASKS = "tasks"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val TASK_EDIT = "taskEdit?taskId={taskId}"

    fun taskEdit(taskId: Long = 0L) = "taskEdit?taskId=$taskId"
}

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val bottomItems = listOf(
    BottomItem(Routes.TODAY, "Bugün", Icons.Outlined.Home),
    BottomItem(Routes.TASKS, "Görevler", Icons.Outlined.CheckCircle),
    BottomItem(Routes.STATS, "İstatistik", Icons.Outlined.BarChart),
)

@Composable
fun DersTakipNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSettings() {
        navController.navigate(Routes.SETTINGS)
    }

    fun openTaskEdit(taskId: Long = 0L) {
        navController.navigate(Routes.taskEdit(taskId))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                androidx.compose.foundation.layout.Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        tonalElevation = 0.dp,
                    ) {
                        bottomItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTab(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .then(if (showBottomBar) Modifier else Modifier.navigationBarsPadding()),
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    onSettings = ::openSettings,
                    onAddTask = { openTaskEdit() },
                    onEditTask = { id -> openTaskEdit(id) },
                )
            }
            composable(Routes.TASKS) {
                TasksScreen(
                    onSettings = ::openSettings,
                    onAddTask = { openTaskEdit() },
                    onEditTask = { id -> openTaskEdit(id) },
                )
            }
            composable(Routes.STATS) {
                StatsScreen(onSettings = ::openSettings)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.TASK_EDIT,
                arguments = listOf(
                    navArgument("taskId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    }
                ),
            ) { entry ->
                TaskEditScreen(
                    taskId = entry.arguments?.getLong("taskId") ?: 0L,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
