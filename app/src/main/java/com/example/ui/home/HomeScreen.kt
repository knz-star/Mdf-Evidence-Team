package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.entity.Task
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumStatCard
import com.example.ui.components.PremiumIOSButton

@Composable
fun HomeScreen(
    onNavigateToCreateTask: () -> Unit,
    onNavigateToTaskDetail: (Long) -> Unit,
    onNavigateToCompletedTasks: () -> Unit,
    onNavigateToStorageManagement: () -> Unit,
    viewModel: HomeViewModel
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val lastTask by viewModel.lastTask.collectAsState()
    val lastTaskStats by viewModel.lastTaskStats.collectAsState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Manage your verification tasks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Stats / Welcome Back
            if (lastTask != null) {
                item {
                    Text(
                        text = "Active Task",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PremiumWelcomeBackCard(
                        task = lastTask!!,
                        stats = lastTaskStats,
                        onContinue = { onNavigateToTaskDetail(lastTask!!.id) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Tasks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onNavigateToCompletedTasks) {
                        Text("See All", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            items(allTasks.take(8)) { task ->
                PremiumTaskItem(task = task, onClick = { onNavigateToTaskDetail(task.id) })
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun PremiumWelcomeBackCard(
    task: Task,
    stats: HomeViewModel.TaskStats?,
    onContinue: () -> Unit
) {
    PremiumCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = task.taskName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Updated ${java.text.DateFormat.getDateInstance().format(java.util.Date(task.dateCreated))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (stats != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val progress = if (stats.total > 0) stats.completed.toFloat() / stats.total else 0f
                    
                    Box(modifier = Modifier.weight(1f)) {
                        StatColumn("Progress", "${(progress * 100).toInt()}%", MaterialTheme.colorScheme.primary)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StatColumn("Completed", stats.completed.toString(), MaterialTheme.colorScheme.onSurface)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StatColumn("Total", stats.total.toString(), MaterialTheme.colorScheme.onSurface)
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                LinearProgressIndicator(
                    progress = { if (stats.total > 0) stats.completed.toFloat() / stats.total else 0f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            PremiumIOSButton(
                text = "CONTINUE VERIFICATION",
                icon = Icons.Default.PlayArrow,
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StatColumn(label: String, value: String, valueColor: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun PremiumTaskItem(task: Task, onClick: () -> Unit) {
    PremiumCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = task.taskName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${java.text.DateFormat.getDateInstance().format(java.util.Date(task.dateCreated))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
        }
    }
}
