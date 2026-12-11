package com.example.mobile_project

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Today : Screen("today", "Today", Icons.Outlined.Home)
    object AddTask : Screen("add_task", "Add Task", Icons.Outlined.AddCircleOutline)
    object Schedule : Screen("schedule", "Schedule", Icons.Outlined.CalendarMonth)
    object Expenses : Screen("expenses", "Expenses", Icons.Outlined.AccountBalanceWallet)
}

private val bottomItems = listOf(Screen.Today, Screen.AddTask, Screen.Schedule, Screen.Expenses)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val vm: PlannerViewModel = viewModel()
    val tasks by vm.tasks.collectAsState()
    val expenses by vm.expenses.collectAsState()

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomItems.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Today.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Today.route) {
                TodayScreen(
                    tasks = tasks,
                    onAddTask = {
                        navController.navigate(Screen.AddTask.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onToggle = { vm.toggleCompleted(it) },
                    onDelete = { vm.deleteTask(it) }
                )
            }
            composable(Screen.AddTask.route) {
                AddTaskScreen(onSave = { task ->
                    vm.addTask(task)
                    navController.navigate(Screen.Today.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                })
            }
            composable(Screen.Schedule.route) {
                ScheduleScreen(tasks = tasks)
            }
            composable(Screen.Expenses.route) {
                ExpensesScreen(
                    expenses = expenses,
                    onAdd = { vm.addExpense(it) },
                    onDelete = { vm.deleteExpense(it) }
                )
            }
        }
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(name)
    }
}