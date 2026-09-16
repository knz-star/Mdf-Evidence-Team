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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Task
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.components.PremiumStatCard
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.AccentBlue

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
    val globalStats by viewModel.globalStats.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkCharcoal, Color(0xFF1C1C1E), DarkCharcoal)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 64.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PremiumWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Your evidence register is active",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverMetallic.copy(alpha = 0.5f)
                    )
                }
            }

            // Last Task Glass Card
            if (lastTask != null) {
                item {
                    Column {
                        Text(
                            text = "LATEST OPERATION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                        )
                        ActiveTaskCard(
                            task = lastTask!!,
                            stats = lastTaskStats,
                            onClick = { onNavigateToTaskDetail(lastTask!!.id) }
                        )
                    }
                }
            } else {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Start Your First Operation",
                                style = MaterialTheme.typography.titleMedium,
                                color = PremiumWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PremiumIOSButton(
                                text = "New Evidence Package",
                                icon = Icons.Default.Add,
                                onClick = onNavigateToCreateTask,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Statistics Grid
            item {
                Column {
                    Text(
                        text = "STATISTICS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverMetallic,
                        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        PremiumStatCard(
                            label = "Working",
                            value = globalStats.working.toString(),
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f),
                            containerColor = Color(0xFF30D158).copy(alpha = 0.1f)
                        )
                        PremiumStatCard(
                            label = "Failed",
                            value = globalStats.notWorking.toString(),
                            icon = Icons.Default.Error,
                            modifier = Modifier.weight(1f),
                            containerColor = Color(0xFFFF453A).copy(alpha = 0.1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        PremiumStatCard(
                            label = "Pending",
                            value = globalStats.pending.toString(),
                            icon = Icons.Default.HourglassEmpty,
                            modifier = Modifier.weight(1f),
                            containerColor = SilverMetallic.copy(alpha = 0.1f)
                        )
                        PremiumStatCard(
                            label = "Evidence",
                            value = globalStats.screenshots.toString(),
                            icon = Icons.Default.PhotoLibrary,
                            modifier = Modifier.weight(1f),
                            containerColor = AccentBlue.copy(alpha = 0.1f)
                        )
                    }
                }
            }

            // Recent Tasks
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT OPERATIONS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverMetallic,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    TextButton(onClick = onNavigateToCompletedTasks) {
                        Text("VIEW ALL", style = MaterialTheme.typography.labelSmall, color = AccentBlue)
                    }
                }
            }

            items(allTasks.take(5)) { task ->
                PremiumTaskItem(task = task, onClick = { onNavigateToTaskDetail(task.id) })
            }
        }
    }
}

@Composable
fun ActiveTaskCard(
    task: Task,
    stats: HomeViewModel.TaskStats?,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.clickable(onClick = onClick)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.taskName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumWhite
                    )
                    Text(
                        text = "Deployment: ${java.text.DateFormat.getDateInstance().format(java.util.Date(task.dateCreated))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.4f)
                    )
                }
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = SilverMetallic.copy(alpha = 0.3f)
                )
            }
            
            if (stats != null) {
                Spacer(modifier = Modifier.height(24.dp))
                val progress = if (stats.total > 0) stats.completed.toFloat() / stats.total else 0f
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "COMPLETION STATUS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SilverMetallic
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumWhite
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = PremiumWhite,
                    trackColor = PremiumWhite.copy(alpha = 0.1f)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    Text(
                        text = "${stats.completed} Verified",
                        style = MaterialTheme.typography.bodySmall,
                        color = PremiumWhite.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "  •  ",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "${stats.total - stats.completed} Remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumTaskItem(task: Task, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = Color.White.copy(alpha = 0.05f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(10.dp),
                color = SilverMetallic.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = PremiumWhite, modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.taskName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PremiumWhite
                )
                Text(
                    text = java.text.DateFormat.getDateInstance().format(java.util.Date(task.dateCreated)),
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverMetallic.copy(alpha = 0.4f)
                )
            }
            
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = SilverMetallic.copy(alpha = 0.3f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
