package com.example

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

@Composable
fun PremiumBottomBar(
    onAddClick: () -> Unit,
    onTasksClick: () -> Unit,
    onStorageClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onTasksClick) {
                Icon(Icons.Default.Dashboard, contentDescription = "Dashboard", tint = MaterialTheme.colorScheme.primary)
            }
            
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onAddClick),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                }
            }
            
            IconButton(onClick = onStorageClick) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(repository: AppRepository) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentDestination?.hasRoute<Screen.Home>() == true) {
                PremiumBottomBar(
                    onAddClick = { navController.navigate(Screen.CreateTask) },
                    onStorageClick = { navController.navigate(Screen.StorageManagement) },
                    onTasksClick = { /* Already here */ }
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
                    onNavigateToCompletedTasks = { navController.navigate(Screen.CompletedTasks) },
                    onNavigateToStorageManagement = { navController.navigate(Screen.StorageManagement) },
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
            composable<Screen.StorageManagement> {
                val viewModel: StorageViewModel = viewModel(factory = StorageViewModelFactory(repository))
                StorageManagementScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
            composable<Screen.CompletedTasks> {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
                val allTasks by viewModel.allTasks.collectAsState()
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Exported Packages", fontWeight = FontWeight.ExtraBold) },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                        )
                    }
                ) { p ->
                    LazyColumn(
                        modifier = Modifier.padding(p).fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(allTasks.filter { it.zipStatus == "COMPLETED" }) { task ->
                            com.example.ui.home.PremiumTaskItem(task = task, onClick = { navController.navigate(Screen.TaskDetail(task.id)) })
                        }
                    }
                }
            }
        }
    }
}
