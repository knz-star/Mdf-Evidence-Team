package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.entity.Task
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.PremiumWhite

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

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(
            colors = listOf(DarkCharcoal, Color(0xFF1A1A1A), DarkCharcoal)
        )
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                ) {
                    Text(
                        text = "MDF Links",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumWhite
                    )
                    Text(
                        text = "High-Fidelity Verification Console",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Glass Statistics Card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("SYSTEM ARCHIVE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SilverMetallic)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${allTasks.size} Packages", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = PremiumWhite)
                            }
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(PremiumWhite.copy(alpha = 0.05f), RoundedCornerShape(18.dp))
                                    .border(1.dp, PremiumWhite.copy(alpha = 0.1f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Inventory2, contentDescription = null, tint = PremiumWhite, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }

                // Active Task Glass Card
                if (lastTask != null) {
                    item {
                        Column {
                            Text(
                                text = "ACTIVE OPERATIONS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SilverMetallic,
                                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                            )
                            PremiumWelcomeBackCard(
                                task = lastTask!!,
                                stats = lastTaskStats,
                                onContinue = { onNavigateToTaskDetail(lastTask!!.id) }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "REPOSITORY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        TextButton(onClick = onNavigateToCompletedTasks) {
                            Text("VIEW ALL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = SilverMetallic.copy(alpha = 0.7f))
                        }
                    }
                }

                items(allTasks.take(5)) { task ->
                    PremiumTaskItem(task = task, onClick = { onNavigateToTaskDetail(task.id) })
                }
                
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
fun PremiumWelcomeBackCard(
    task: Task,
    stats: HomeViewModel.TaskStats?,
    onContinue: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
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
                        color = SilverMetallic.copy(alpha = 0.5f)
                    )
                }
                Icon(
                    Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = SilverMetallic,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            if (stats != null) {
                Spacer(modifier = Modifier.height(28.dp))
                val progress = if (stats.total > 0) stats.completed.toFloat() / stats.total else 0f
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text(
                            text = "VERIFICATION STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SilverMetallic
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${(progress * 100).toInt()}% Sync",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = PremiumWhite
                        )
                    }
                    Text(
                        text = "${stats.completed} of ${stats.total}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PremiumWhite.copy(alpha = 0.8f)
                    )
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = PremiumWhite,
                    trackColor = PremiumWhite.copy(alpha = 0.1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            PremiumIOSButton(
                text = "CONTINUE VERIFICATION",
                icon = Icons.Default.Bolt,
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                containerColor = PremiumWhite,
                contentColor = DarkCharcoal
            )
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
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = task.taskName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = PremiumWhite)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(task.dateCreated)),
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverMetallic.copy(alpha = 0.4f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = SilverMetallic.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
