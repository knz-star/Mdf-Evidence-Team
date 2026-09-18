package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.Task
import com.example.ui.components.GlassCard
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic

@Composable
fun TasksListScreen(
    viewModel: HomeViewModel,
    onNavigateToTaskDetail: (Long) -> Unit,
    onNavigateToCreate: () -> Unit
) {
    val allTasks by viewModel.allTasks.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkCharcoal, Color(0xFF1C1C1E), DarkCharcoal)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(64.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Evidence Packages",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PremiumWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                
                IconButton(
                    onClick = onNavigateToCreate,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PremiumWhite.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Task", tint = PremiumWhite)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (allTasks.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = SilverMetallic.copy(alpha = 0.2f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No packages yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SilverMetallic.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(allTasks, key = { it.id }) { task ->
                        PremiumTaskItem(task = task, onClick = { onNavigateToTaskDetail(task.id) })
                    }
                }
            }
        }
    }
}
