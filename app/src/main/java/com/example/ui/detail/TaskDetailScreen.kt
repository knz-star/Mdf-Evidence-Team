package com.example.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.components.SwipeToConfirmButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.PremiumWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToVerification: (Long) -> Unit,
    onGenerateZip: (Long) -> Unit,
    viewModel: TaskDetailViewModel
) {
    val task by viewModel.task.collectAsState()
    val linksWithStats by viewModel.linksWithStats.collectAsState()
    val stats by viewModel.stats.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(colors = listOf(DarkCharcoal, Color(0xFF1E1E1E), DarkCharcoal))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { 
                        Column {
                            Text(task?.taskName ?: "Evidence Package", fontWeight = FontWeight.ExtraBold, color = PremiumWhite)
                            Text("Premium Verification Suite", style = MaterialTheme.typography.labelSmall, color = PremiumWhite.copy(alpha = 0.5f))
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PremiumWhite)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    // Header Glass Card with Progress
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("BATCH PROGRESS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SilverMetallic)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("${stats.completed} / ${stats.total}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = PremiumWhite)
                                    }
                                    val progressPercent = if (stats.total > 0) (stats.completed.toFloat() / stats.total * 100).toInt() else 0
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .background(PremiumWhite.copy(alpha = 0.1f), RoundedCornerShape(18.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${progressPercent}%", color = PremiumWhite, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                LinearProgressIndicator(
                                    progress = { if (stats.total > 0) stats.completed.toFloat() / stats.total else 0f },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                                    color = PremiumWhite,
                                    trackColor = PremiumWhite.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }

                    if (task?.zipStatus == "COMPLETED") {
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            CleanupPrompt(
                                completedCount = stats.completed,
                                totalCount = stats.total,
                                onRemove = { viewModel.removeCompletedLinks() },
                                onKeep = { viewModel.keepCompletedLinks() }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text(
                                "EVIDENCE REGISTER", 
                                style = MaterialTheme.typography.labelSmall, 
                                fontWeight = FontWeight.ExtraBold, 
                                color = SilverMetallic,
                                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                            )
                        }
                        
                        items(linksWithStats) { stat ->
                            PremiumLinkItem(linkWithStats = stat, onClick = { onNavigateToVerification(stat.link.id) })
                        }
                        
                        item { Spacer(modifier = Modifier.height(120.dp)) }
                    }
                }

                // Swipe Button at the bottom
                if (stats.completed > 0 && task?.zipStatus == "NONE") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp)
                    ) {
                        SwipeToConfirmButton(
                            text = "SWIPE TO EXPORT ZIP",
                            onConfirm = { onGenerateZip(task?.id ?: 0) }
                        )
                    }
                }
                
                if (task?.zipStatus == "PROCESSING") {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Black.copy(alpha = 0.6f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            GlassCard(modifier = Modifier.width(260.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 12.dp)) {
                                    CircularProgressIndicator(color = PremiumWhite, strokeWidth = 3.dp)
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Text("ENCAPSULATING", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = PremiumWhite)
                                    Text("Creating Secure Evidence ZIP", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CleanupPrompt(
    completedCount: Int,
    totalCount: Int,
    onRemove: () -> Unit,
    onKeep: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DoneAll, contentDescription = null, tint = PremiumWhite)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Export Finished",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = PremiumWhite
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Successfully archived $completedCount evidences. Would you like to clear these from the register?",
                style = MaterialTheme.typography.bodyMedium,
                color = SilverMetallic
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PremiumIOSButton(
                    text = "CLEAR ALL",
                    onClick = onRemove,
                    modifier = Modifier.weight(1f),
                    containerColor = PremiumWhite,
                    contentColor = DarkCharcoal
                )
                PremiumIOSButton(
                    text = "KEEP",
                    onClick = onKeep,
                    modifier = Modifier.weight(1f),
                    containerColor = PremiumWhite.copy(alpha = 0.1f),
                    contentColor = PremiumWhite
                )
            }
        }
    }
}

@Composable
fun PremiumLinkItem(linkWithStats: TaskDetailViewModel.LinkWithStats, onClick: () -> Unit) {
    val link = linkWithStats.link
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
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = link.mdfId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumWhite
                    )
                    if (link.category != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(SilverMetallic.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(link.category, style = MaterialTheme.typography.labelSmall, color = SilverMetallic, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = SilverMetallic.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${linkWithStats.screenshotCount} Evidence",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverMetallic.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = link.url,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        color = PremiumWhite.copy(alpha = 0.2f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            StatusBadge(status = link.status)
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                Icons.Default.ChevronRight, 
                contentDescription = null, 
                tint = SilverMetallic.copy(alpha = 0.3f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color: Color
    val label: String
    
    when (status) {
        "WORKING" -> {
            color = Color(0xFF34C759)
            label = "WORKING"
        }
        "NOT_WORKING" -> {
            color = Color(0xFFFF3B30)
            label = "FAILED"
        }
        "OPENED" -> {
            color = Color(0xFF007AFF)
            label = "OPENED"
        }
        else -> {
            color = SilverMetallic.copy(alpha = 0.5f)
            label = "PENDING"
        }
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
