package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.create.CreateTaskScreen
import com.example.ui.create.CreateTaskViewModel
import com.example.ui.create.CreateTaskViewModelFactory
import com.example.ui.detail.TaskDetailScreen
import com.example.ui.detail.TaskDetailViewModel
import com.example.ui.detail.TaskDetailViewModelFactory
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.home.HomeViewModelFactory
import com.example.ui.home.TasksListScreen
import com.example.ui.home.GlobalLinksScreen
import com.example.ui.home.EvidenceGalleryScreen
import com.example.ui.navigation.Screen
import com.example.ui.storage.StorageManagementScreen
import com.example.ui.storage.StorageViewModel
import com.example.ui.storage.StorageViewModelFactory
import com.example.ui.theme.GlassDark
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.MDFLinksTheme
import com.example.ui.verify.LinkVerificationScreen
import com.example.ui.verify.LinkVerificationViewModel
import com.example.ui.verify.LinkVerificationViewModelFactory
import com.example.worker.ZipWorker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    androidx.compose.material3.TopAppBar(
        title = title,
        navigationIcon = navigationIcon,
        actions = actions
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val database = remember { AppDatabase.getDatabase(context) }
            val repository = remember { AppRepository(database.appDao()) }
            
            val prefs = remember { context.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE) }
            var isFirstRun by remember { mutableStateOf(prefs.getBoolean("is_first_run", true)) }

            MDFLinksTheme {
                if (isFirstRun) {
                    com.example.ui.onboarding.WelcomeScreen(
                        onContinue = {
                            prefs.edit().putBoolean("is_first_run", false).apply()
                            isFirstRun = false
                        }
                    )
                } else {
                    MainScreen(repository)
                }
            }
        }
    }
}

@Composable
fun MainScreen(repository: AppRepository) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val tabs = listOf(
        TabItem("Home", Icons.Default.Home, Screen.Home),
        TabItem("Tasks", Icons.Default.Inventory2, Screen.Tasks),
        TabItem("Links", Icons.Default.Link, Screen.Links),
        TabItem("Evidence", Icons.Default.PhotoLibrary, Screen.Evidence),
        TabItem("Settings", Icons.Default.Settings, Screen.Settings)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val showBottomBar = tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }
            if (showBottomBar) {
                PremiumBottomBar(
                    tabs = tabs,
                    currentDestination = currentDestination,
                    onTabClick = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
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
                    onNavigateToCreateTask = { navController.navigate(Screen.CreateTask) },
                    onNavigateToTaskDetail = { taskId -> navController.navigate(Screen.TaskDetail(taskId)) },
                    onNavigateToCompletedTasks = { navController.navigate(Screen.Tasks) },
                    onNavigateToStorageManagement = { navController.navigate(Screen.Settings) },
                    viewModel = viewModel
                )
            }
            composable<Screen.Tasks> {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
                // Reuse or create a dedicated tasks list screen
                TasksListScreen(
                    viewModel = viewModel,
                    onNavigateToTaskDetail = { taskId -> navController.navigate(Screen.TaskDetail(taskId)) },
                    onNavigateToCreate = { navController.navigate(Screen.CreateTask) }
                )
            }
            composable<Screen.Links> {
                // Placeholder for global links list
                GlobalLinksScreen(
                    repository = repository,
                    onNavigateToVerification = { linkId -> navController.navigate(Screen.LinkVerification(linkId)) }
                )
            }
            composable<Screen.Evidence> {
                // Placeholder for evidence gallery
                EvidenceGalleryScreen(repository = repository)
            }
            composable<Screen.Settings> {
                val viewModel: StorageViewModel = viewModel(factory = StorageViewModelFactory(repository))
                StorageManagementScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
            composable<Screen.CreateTask> {
                val viewModel: CreateTaskViewModel = viewModel(factory = CreateTaskViewModelFactory(repository))
                CreateTaskScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onTaskCreated = { taskId ->
                        navController.popBackStack()
                        navController.navigate(Screen.TaskDetail(taskId))
                    },
                    viewModel = viewModel
                )
            }
            composable<Screen.TaskDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<Screen.TaskDetail>()
                val viewModel: TaskDetailViewModel = viewModel(
                    factory = TaskDetailViewModelFactory(repository, route.taskId)
                )
                TaskDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToVerification = { linkId -> navController.navigate(Screen.LinkVerification(linkId)) },
                    onGenerateZip = { taskId ->
                        val workRequest = OneTimeWorkRequestBuilder<ZipWorker>()
                            .setInputData(androidx.work.Data.Builder().putLong("taskId", taskId).build())
                            .build()
                        WorkManager.getInstance(context).enqueue(workRequest)
                    },
                    viewModel = viewModel
                )
            }
            composable<Screen.LinkVerification> { backStackEntry ->
                val route = backStackEntry.toRoute<Screen.LinkVerification>()
                val viewModel: LinkVerificationViewModel = viewModel(
                    factory = LinkVerificationViewModelFactory(repository, route.linkId)
                )
                LinkVerificationScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
        }
    }
}

data class TabItem(val label: String, val icon: ImageVector, val route: Screen)

@Composable
fun PremiumBottomBar(
    tabs: List<TabItem>,
    currentDestination: androidx.navigation.NavDestination?,
    onTabClick: (Screen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1C1C1E).copy(alpha = 0.9f),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
            shadowElevation = 8.dp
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
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            ) { onTabClick(tab.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
