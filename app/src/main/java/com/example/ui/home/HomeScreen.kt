package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.AccentBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreatePackage: () -> Unit,
    onNavigateToPackageWorkflow: (Long) -> Unit,
    onNavigateToAllPackages: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel
) {
    val packages by viewModel.packageSummaries.collectAsState()
    val globalStats by viewModel.globalStats.collectAsState()

    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkCharcoal,
                        Color(0xFF141416),
                        DarkCharcoal
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 56.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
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
                            color = PremiumWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Fast, clean evidence workflow",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMetallic.copy(alpha = 0.6f)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = PremiumWhite
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(Color(0xFF1C1C1E))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Settings & Storage", color = PremiumWhite) },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = PremiumWhite) },
                                onClick = {
                                    showMenu = false
                                    onNavigateToSettings()
                                }
                            )
                        }
                    }
                }
            }

            // Prominent "New Package" Primary Action Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onNavigateToCreatePackage),
                    color = AccentBlue.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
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
                            color = AccentBlue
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
                                color = PremiumWhite
                            )
                            Text(
                                text = "Create package & import links",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic.copy(alpha = 0.8f)
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Compact Analytics / Summary
            if (globalStats.totalLinks > 0) {
                item {
                    Column {
                        Text(
                            text = "OVERALL SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CompactMetricBox(
                                label = "Working",
                                count = globalStats.working,
                                color = Color(0xFF34C759),
                                icon = Icons.Default.CheckCircle,
                                modifier = Modifier.weight(1f)
                            )
                            CompactMetricBox(
                                label = "Failed",
                                count = globalStats.notWorking,
                                color = Color(0xFFFF3B30),
                                icon = Icons.Default.Cancel,
                                modifier = Modifier.weight(1f)
                            )
                            CompactMetricBox(
                                label = "Pending",
                                count = globalStats.pending,
                                color = Color(0xFFFF9500),
                                icon = Icons.Default.Schedule,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Recent Packages Section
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
                        color = SilverMetallic,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    if (packages.size > 3) {
                        TextButton(onClick = onNavigateToAllPackages) {
                            Text(
                                text = "VIEW ALL (${packages.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue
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
                                tint = SilverMetallic.copy(alpha = 0.4f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "No Packages Created Yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PremiumWhite
                            )
                            Text(
                                text = "Tap 'New Package' above to get started quickly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic.copy(alpha = 0.6f)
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
                com.example.ui.components.AlMudafioonBrand(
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
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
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
                    color = SilverMetallic.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumWhite
            )
        }
    }
}

@Composable
fun PackageDashboardCard(
    summary: PackageSummary,
    onClick: () -> Unit
) {
    val progress = if (summary.totalLinks > 0) {
        summary.completedCount.toFloat() / summary.totalLinks
    } else 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (summary.isCompleted) Color(0xFF34C759).copy(alpha = 0.2f) else AccentBlue.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (summary.isCompleted) Icons.Default.CheckCircle else Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = if (summary.isCompleted) Color(0xFF34C759) else AccentBlue,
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
                        color = PremiumWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "${summary.completedCount} / ${summary.totalLinks} completed (${summary.progressPercent}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = SilverMetallic.copy(alpha = 0.4f),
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
                color = if (summary.isCompleted) Color(0xFF34C759) else AccentBlue,
                trackColor = Color.White.copy(alpha = 0.08f)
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
                        color = Color(0xFF34C759),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Failed: ${summary.failedCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFF453A),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pending: ${summary.pendingCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverMetallic.copy(alpha = 0.6f),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (summary.isCompleted) {
                    Surface(
                        color = Color(0xFF34C759).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "COMPLETED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF34C759),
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
