package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MDFLinksTheme
import com.example.ui.theme.ThemePreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemePreferences.init(applicationContext)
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
    val tokens = LocalGlassTokens.current

    // Floating glass tab bar: Home · My Links · Settings
    val tabs = listOf(
        BottomBarTab("Home", Icons.Default.Home, Screen.Home),
        BottomBarTab("My Links", Icons.Default.Folder, Screen.Packages),
        BottomBarTab("Settings", Icons.Default.Settings, Screen.Settings)
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background),
        containerColor = tokens.background,
        bottomBar = {
            val showBottomBar = tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }
            if (showBottomBar) {
                FloatingGlassTabBar(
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
fun FloatingGlassTabBar(
    tabs: List<BottomBarTab>,
    currentDestination: androidx.navigation.NavDestination?,
    onTabClick: (Screen) -> Unit
) {
    val tokens = LocalGlassTokens.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp, start = 24.dp, end = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(33.dp),
            color = tokens.glassChromeFill,
            border = BorderStroke(0.75.dp, tokens.glassChromeBorder),
            shadowElevation = if (tokens.isDark) 12.dp else 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = currentDestination?.hasRoute(tab.route::class) == true

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onTabClick(tab.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(tokens.accentSecondary)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) tokens.accent else tokens.textTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) tokens.accent else tokens.textTertiary,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
