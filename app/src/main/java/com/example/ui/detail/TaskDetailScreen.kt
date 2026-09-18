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
import androidx.compose.ui.platform.LocalContext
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
    val exportState by viewModel.exportState.collectAsState()
    val context = LocalContext.current

    var showPreExportConfirm by remember { mutableStateOf(false) }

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

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "header_text") {
                            Text(
                                "EVIDENCE REGISTER (${linksWithStats.size} LINKS)", 
                                style = MaterialTheme.typography.labelSmall, 
                                fontWeight = FontWeight.ExtraBold, 
                                color = SilverMetallic,
                                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                            )
                        }
                        
                        items(linksWithStats, key = { it.link.id }) { stat ->
                            PremiumLinkItem(linkWithStats = stat, onClick = { onNavigateToVerification(stat.link.id) })
                        }
                        
                        item(key = "footer_spacer") { Spacer(modifier = Modifier.height(130.dp)) }
                    }
                }

                // Export Button at the bottom
                if (stats.completed > 0 && !exportState.isExporting) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
                    ) {
                        PremiumIOSButton(
                            text = "EXPORT ZIP (${stats.completed} VERIFIED)",
                            icon = Icons.Default.Archive,
                            onClick = { showPreExportConfirm = true },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = PremiumWhite,
                            contentColor = DarkCharcoal
                        )
                    }
                }
            }
        }

        // 1. Pre-Export Confirmation Dialog
        if (showPreExportConfirm) {
            AlertDialog(
                onDismissRequest = { showPreExportConfirm = false },
                containerColor = Color(0xFF1C1C1E),
                titleContentColor = PremiumWhite,
                textContentColor = SilverMetallic,
                title = {
                    Text(text = "Export Evidence Archive", fontWeight = FontWeight.ExtraBold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ready to create a secure ZIP archive containing ${stats.completed} verified links and screenshots.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMetallic
                        )
                        if (stats.total > stats.completed) {
                            Text(
                                text = "Note: Remaining ${stats.total - stats.completed} pending links will stay safely inside this task.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF34C759)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showPreExportConfirm = false
                            viewModel.startExport(context)
                        }
                    ) {
                        Text("START EXPORT", fontWeight = FontWeight.Bold, color = PremiumWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPreExportConfirm = false }) {
                        Text("CANCEL", color = SilverMetallic)
                    }
                }
            )
        }

        // 2. Export Progress Modal
        if (exportState.isExporting) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black.copy(alpha = 0.75f)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(24.dp)) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = null,
                                tint = PremiumWhite,
                                modifier = Modifier.size(40.dp)
                            )
                            
                            Text(
                                text = "Exporting Data",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = PremiumWhite
                            )

                            Text(
                                text = "${exportState.progressPercent}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PremiumWhite
                            )

                            LinearProgressIndicator(
                                progress = { exportState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = PremiumWhite,
                                trackColor = PremiumWhite.copy(alpha = 0.15f)
                            )

                            if (exportState.totalItems > 0) {
                                Text(
                                    text = "${exportState.currentItem} / ${exportState.totalItems} items processed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = SilverMetallic
                                )
                            }

                            Text(
                                text = exportState.statusMessage.ifBlank { "Creating evidence ZIP archive..." },
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { viewModel.cancelExport(context) },
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumWhite)
                            ) {
                                Text("Cancel Export", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Export Success Modal
        if (exportState.isSuccess) {
            AlertDialog(
                onDismissRequest = { /* Force explicit decision */ },
                containerColor = Color(0xFF1C1C1E),
                titleContentColor = PremiumWhite,
                textContentColor = SilverMetallic,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF34C759), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Export Completed", fontWeight = FontWeight.ExtraBold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("• ${exportState.linksExported} links exported", style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                                Text("• ${exportState.screenshotsExported} screenshots archived", style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                                if (exportState.zipSizeFormatted.isNotBlank()) {
                                    Text("• Archive Size: ${exportState.zipSizeFormatted}", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                                }
                            }
                        }

                        Text(
                            text = "Your data was exported successfully into the ZIP package.\n\nDo you want to remove the exported data from the application?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMetallic
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.removeExportedLinks(exportState.exportedLinkIds) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30), contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Exported & Remove", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { viewModel.keepExportedData() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f), contentColor = PremiumWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Keep Data", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // 4. Export Failure Modal
        if (exportState.isFailure) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissExportDialog() },
                containerColor = Color(0xFF1C1C1E),
                titleContentColor = Color(0xFFFF3B30),
                textContentColor = SilverMetallic,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFFF3B30))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Export Failed", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text(
                        text = exportState.errorMessage ?: "Failed to generate ZIP export. No data was deleted.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dismissExportDialog()
                            viewModel.startExport(context)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumWhite, contentColor = DarkCharcoal)
                    ) {
                        Text("Retry Export", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissExportDialog() }) {
                        Text("Dismiss", color = SilverMetallic)
                    }
                }
            )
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
