package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.create.CreateTaskScreen
import com.example.ui.create.CreateTaskViewModel
import com.example.ui.create.CreateTaskViewModelFactory
import com.example.ui.detail.PackageWorkflowScreen
import com.example.ui.detail.PackageWorkflowViewModel
import com.example.ui.detail.PackageWorkflowViewModelFactory
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.home.HomeViewModelFactory
import com.example.ui.home.PackagesScreen
import com.example.ui.navigation.Screen
import com.example.ui.storage.StorageManagementScreen
import com.example.ui.storage.StorageViewModel
import com.example.ui.storage.StorageViewModelFactory
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.MDFLinksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val database = remember { AppDatabase.getDatabase(context) }
            val repository = remember { AppRepository(database.appDao()) }

            MDFLinksTheme {
                MainScreen(repository)
            }
        }
    }
}

data class BottomBarTab(
    val label: String,
    val icon: ImageVector,
    val route: Screen
)

@Composable
fun MainScreen(repository: AppRepository) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // ONLY TWO bottom navigation items as required: Home and Packages
    val tabs = listOf(
        BottomBarTab("Home", Icons.Default.Home, Screen.Home),
        BottomBarTab("Packages", Icons.Default.Folder, Screen.Packages)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val showBottomBar = tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }
            if (showBottomBar) {
                SimplifiedBottomBar(
                    tabs = tabs,
                    currentDestination = currentDestination,
                    onTabClick = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Screen.Home> {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
                HomeScreen(
                    onNavigateToCreatePackage = { navController.navigate(Screen.CreatePackage) },
                    onNavigateToPackageWorkflow = { taskId ->
                        navController.navigate(Screen.PackageWorkflow(taskId))
                    },
                    onNavigateToAllPackages = { navController.navigate(Screen.Packages) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings) },
                    viewModel = viewModel
                )
            }

            composable<Screen.Packages> {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
                PackagesScreen(
                    viewModel = viewModel,
                    onNavigateToPackageWorkflow = { taskId ->
                        navController.navigate(Screen.PackageWorkflow(taskId))
                    },
                    onNavigateToCreatePackage = { navController.navigate(Screen.CreatePackage) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings) }
                )
            }

            composable<Screen.CreatePackage> {
                val viewModel: CreateTaskViewModel = viewModel(factory = CreateTaskViewModelFactory(repository))
                CreateTaskScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onTaskCreated = { taskId ->
                        navController.popBackStack()
                        navController.navigate(Screen.PackageWorkflow(taskId))
                    },
                    viewModel = viewModel
                )
            }

            composable<Screen.PackageWorkflow> { backStackEntry ->
                val route = backStackEntry.toRoute<Screen.PackageWorkflow>()
                val viewModel: PackageWorkflowViewModel = viewModel(
                    factory = PackageWorkflowViewModelFactory(repository, route.taskId, route.initialIndex)
                )
                PackageWorkflowScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable<Screen.Settings> {
                val viewModel: StorageViewModel = viewModel(factory = StorageViewModelFactory(repository))
                StorageManagementScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun SimplifiedBottomBar(
    tabs: List<BottomBarTab>,
    currentDestination: androidx.navigation.NavDestination?,
    onTabClick: (Screen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp, start = 32.dp, end = 32.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1C1C1E).copy(alpha = 0.95f),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = currentDestination?.hasRoute(tab.route::class) == true

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onTabClick(tab.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.45f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
