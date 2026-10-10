package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AlMudafioonBrand
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.HomeTemplate
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.ThemePreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreatePackage: () -> Unit,
    onNavigateToPackageWorkflow: (Long) -> Unit,
    onNavigateToAllPackages: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel
) {
    val tokens = LocalGlassTokens.current
    val packages by viewModel.packageSummaries.collectAsState()
    val globalStats by viewModel.globalStats.collectAsState()
    val homeTemplate by ThemePreferences.homeTemplateFlow.collectAsState()

    var showMenu by remember { mutableStateOf(false) }

    // Active in-progress package for Focus Dashboard
    val activePackage = remember(packages) {
        packages.firstOrNull { it.totalLinks > 0 && it.completedCount < it.totalLinks }
            ?: packages.firstOrNull()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 56.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Row with Title and Settings Menu
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Evidence Hub",
                            style = MaterialTheme.typography.headlineLarge,
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(tokens.success)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "100% Offline • Local SQLite Vault",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textTertiary
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(tokens.glassChromeFill)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = tokens.textPrimary
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(tokens.surface)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Appearance & Settings", color = tokens.textPrimary) },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = tokens.textPrimary) },
                                onClick = {
                                    showMenu = false
                                    onNavigateToSettings()
                                }
                            )
                        }
                    }
                }
            }

            // TEMPLATE BRANCHING: A Classic, B Focus, C Compact
            when (homeTemplate) {
                HomeTemplate.CLASSIC -> {
                    // A. CLASSIC DASHBOARD (Full Overview with Primary Action and All Metrics)
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(onClick = onNavigateToCreatePackage),
                            color = tokens.accentSecondary,
                            border = BorderStroke(1.dp, tokens.accent.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(20.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = tokens.accent
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "New Package",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.textPrimary
                                    )
                                    Text(
                                        text = "Create package & import links",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = tokens.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    if (globalStats.totalLinks > 0) {
                        item {
                            Column {
                                Text(
                                    text = "OVERALL SUMMARY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = tokens.textTertiary,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CompactMetricBox(
                                        label = "Working",
                                        count = globalStats.working,
                                        color = tokens.success,
                                        icon = Icons.Default.CheckCircle,
                                        modifier = Modifier.weight(1f)
                                    )
                                    CompactMetricBox(
                                        label = "Failed",
                                        count = globalStats.notWorking,
                                        color = tokens.danger,
                                        icon = Icons.Default.Cancel,
                                        modifier = Modifier.weight(1f)
                                    )
                                    CompactMetricBox(
                                        label = "Pending",
                                        count = globalStats.pending,
                                        color = tokens.warning,
                                        icon = Icons.Default.Schedule,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                HomeTemplate.FOCUS -> {
                    // B. FOCUS DASHBOARD (Direct Resume Hero Action with Minimal Distraction)
                    if (activePackage != null) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp)),
                                color = tokens.glassCardFill,
                                border = BorderStroke(1.dp, tokens.accent.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = tokens.accentSecondary,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "ACTIVE SESSION",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = tokens.accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                fontSize = 10.sp
                                            )
                                        }

                                        Text(
                                            text = "${activePackage.progressPercent}% DONE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.textTertiary
                                        )
                                    }

                                    Text(
                                        text = activePackage.task.taskName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tokens.textPrimary
                                    )

                                    val progress = if (activePackage.totalLinks > 0) activePackage.completedCount.toFloat() / activePackage.totalLinks else 0f
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = tokens.accent,
                                        trackColor = tokens.surfaceSecondary
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${activePackage.completedCount} of ${activePackage.totalLinks} links inspected",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.textSecondary
                                        )
                                        Text(
                                            text = "${activePackage.pendingCount} pending",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.warning,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    PremiumIOSButton(
                                        text = if (activePackage.completedCount == 0) "START WORKING" else "RESUME WORK",
                                        icon = Icons.Default.PlayArrow,
                                        onClick = { onNavigateToPackageWorkflow(activePackage.task.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = onNavigateToCreatePackage,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, tokens.glassCardBorder)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Another Package", color = tokens.textPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HomeTemplate.COMPACT -> {
                    // C. COMPACT DASHBOARD (Dense Metric Row with Fast Triage Controls)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToCreatePackage,
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.accent)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Package", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            if (activePackage != null) {
                                Button(
                                    onClick = { onNavigateToPackageWorkflow(activePackage.task.id) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = tokens.surfaceSecondary)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = tokens.textPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Resume", color = tokens.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    if (globalStats.totalLinks > 0) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                                color = tokens.glassCardFill,
                                border = BorderStroke(0.5.dp, tokens.glassCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${globalStats.totalLinks} Links Total",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.textPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("${globalStats.working} Working", color = tokens.success, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                        Text("${globalStats.notWorking} Failed", color = tokens.danger, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                        Text("${globalStats.pending} Pending", color = tokens.warning, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Packages Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT PACKAGES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.textTertiary,
                        modifier = Modifier.padding(start = 4.dp),
                        letterSpacing = 0.8.sp
                    )

                    if (packages.size > 3) {
                        TextButton(onClick = onNavigateToAllPackages) {
                            Text(
                                text = "VIEW ALL (${packages.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accent
                            )
                        }
                    }
                }
            }

            if (packages.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = tokens.textTertiary.copy(alpha = 0.4f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "No Packages Created Yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary
                            )
                            Text(
                                text = "Tap 'New Package' above to import or enter links.",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textTertiary
                            )
                        }
                    }
                }
            } else {
                items(packages.take(4), key = { it.task.id }) { summary ->
                    PackageDashboardCard(
                        summary = summary,
                        onClick = { onNavigateToPackageWorkflow(summary.task.id) }
                    )
                }
            }

            // Al Mudafioon Organization Identity Footer
            item {
                Spacer(modifier = Modifier.height(8.dp))
                AlMudafioonBrand(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    alpha = 0.5f,
                    showPrefix = true
                )
            }
        }
    }
}

@Composable
fun CompactMetricBox(
    label: String,
    count: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)),
        color = tokens.glassCardFill,
        border = BorderStroke(0.5.dp, tokens.glassCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textTertiary,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.textPrimary
            )
        }
    }
}

@Composable
fun PackageDashboardCard(
    summary: PackageSummary,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val progress = if (summary.totalLinks > 0) {
        summary.completedCount.toFloat() / summary.totalLinks
    } else 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        color = tokens.glassCardFill,
        border = BorderStroke(0.5.dp, tokens.glassCardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (summary.isCompleted) tokens.success.copy(alpha = 0.2f) else tokens.accentSecondary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (summary.isCompleted) Icons.Default.CheckCircle else Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = if (summary.isCompleted) tokens.success else tokens.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.task.taskName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = tokens.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${summary.completedCount} / ${summary.totalLinks} completed (${summary.progressPercent}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = tokens.textTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (summary.isCompleted) tokens.success else tokens.accent,
                trackColor = tokens.surfaceSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Breakdown Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Working: ${summary.workingCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.success,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Failed: ${summary.failedCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.danger,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pending: ${summary.pendingCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textTertiary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (summary.isCompleted) {
                    Surface(
                        color = tokens.success.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "COMPLETED",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.success,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
