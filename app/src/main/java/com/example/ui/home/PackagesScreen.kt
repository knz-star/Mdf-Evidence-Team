package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AlMudafioonBrand
import com.example.ui.components.GlassCard
import com.example.ui.theme.LinksTemplate
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.ThemePreferences

enum class PackageFilter {
    ALL,
    IN_PROGRESS,
    COMPLETED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackagesScreen(
    viewModel: HomeViewModel,
    onNavigateToPackageWorkflow: (Long) -> Unit,
    onNavigateToCreatePackage: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val allPackages by viewModel.packageSummaries.collectAsState()
    val linksTemplate by ThemePreferences.linksTemplateFlow.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(PackageFilter.ALL) }
    var showMenu by remember { mutableStateOf(false) }

    val filteredPackages = remember(allPackages, searchQuery, selectedFilter) {
        allPackages.filter { summary ->
            val matchesQuery = searchQuery.isBlank() || summary.task.taskName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                PackageFilter.ALL -> true
                PackageFilter.IN_PROGRESS -> summary.totalLinks > 0 && summary.completedCount < summary.totalLinks
                PackageFilter.COMPLETED -> summary.totalLinks > 0 && summary.completedCount >= summary.totalLinks
            }
            matchesQuery && matchesFilter
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Links & Packages",
                        style = MaterialTheme.typography.headlineLarge,
                        color = tokens.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${allPackages.size} packages in register",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateToCreatePackage,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(tokens.accent)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Package",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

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
                                contentDescription = "Menu",
                                tint = tokens.textPrimary
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(tokens.surface)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Settings & Storage", color = tokens.textPrimary) },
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

            Spacer(modifier = Modifier.height(16.dp))

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search packages...", color = tokens.textTertiary.copy(alpha = 0.5f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = tokens.textTertiary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = tokens.textTertiary
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = tokens.surfaceSecondary.copy(alpha = 0.5f),
                    unfocusedContainerColor = tokens.surfaceSecondary.copy(alpha = 0.3f),
                    focusedBorderColor = tokens.accent,
                    unfocusedBorderColor = tokens.glassCardBorder,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChipItem(
                        title = "All (${allPackages.size})",
                        selected = selectedFilter == PackageFilter.ALL,
                        onClick = { selectedFilter = PackageFilter.ALL }
                    )
                }
                item {
                    val inProgressCount = allPackages.count { it.totalLinks > 0 && it.completedCount < it.totalLinks }
                    FilterChipItem(
                        title = "In Progress ($inProgressCount)",
                        selected = selectedFilter == PackageFilter.IN_PROGRESS,
                        onClick = { selectedFilter = PackageFilter.IN_PROGRESS }
                    )
                }
                item {
                    val completedCount = allPackages.count { it.totalLinks > 0 && it.completedCount >= it.totalLinks }
                    FilterChipItem(
                        title = "Completed ($completedCount)",
                        selected = selectedFilter == PackageFilter.COMPLETED,
                        onClick = { selectedFilter = PackageFilter.COMPLETED }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Package List with Templates: A Focus Mode, B Compact List, C Multi-Card View
            if (filteredPackages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            tint = tokens.textTertiary.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No packages matching \"$searchQuery\"" else "No packages found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.textTertiary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(if (linksTemplate == LinksTemplate.COMPACT) 8.dp else 14.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    when (linksTemplate) {
                        LinksTemplate.FOCUS -> {
                            // A. Focus Mode: Full cards with progress and immediate Resume
                            items(filteredPackages, key = { it.task.id }) { summary ->
                                PackageDashboardCard(
                                    summary = summary,
                                    onClick = { onNavigateToPackageWorkflow(summary.task.id) }
                                )
                            }
                        }
                        LinksTemplate.COMPACT -> {
                            // B. Compact List: Dense rows for rapid scanning
                            items(filteredPackages, key = { it.task.id }) { summary ->
                                CompactPackageRow(
                                    summary = summary,
                                    onClick = { onNavigateToPackageWorkflow(summary.task.id) }
                                )
                            }
                        }
                        LinksTemplate.MULTI_CARD -> {
                            // C. Multi-Card View: Distinct visual cards with live badges
                            items(filteredPackages, key = { it.task.id }) { summary ->
                                MultiCardPackageItem(
                                    summary = summary,
                                    onClick = { onNavigateToPackageWorkflow(summary.task.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (selected) tokens.accent else tokens.surfaceSecondary.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (selected) tokens.accent else tokens.glassCardBorder)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else tokens.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun CompactPackageRow(
    summary: PackageSummary,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = tokens.glassCardFill,
        border = BorderStroke(0.5.dp, tokens.glassCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (summary.isCompleted) tokens.success else tokens.accent)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.task.taskName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${summary.completedCount}/${summary.totalLinks} links (${summary.progressPercent}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textTertiary,
                    fontSize = 11.sp
                )
            }
            Text(
                text = if (summary.isCompleted) "Done" else "${summary.pendingCount} left",
                style = MaterialTheme.typography.labelSmall,
                color = if (summary.isCompleted) tokens.success else tokens.warning,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = tokens.textTertiary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun MultiCardPackageItem(
    summary: PackageSummary,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = tokens.glassCardFill,
        border = BorderStroke(1.dp, tokens.glassCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.task.taskName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.textPrimary
                )
                Surface(
                    color = if (summary.isCompleted) tokens.success.copy(alpha = 0.2f) else tokens.accentSecondary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (summary.isCompleted) "VERIFIED" else "${summary.progressPercent}%",
                        color = if (summary.isCompleted) tokens.success else tokens.accent,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val progress = if (summary.totalLinks > 0) summary.completedCount.toFloat() / summary.totalLinks else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = if (summary.isCompleted) tokens.success else tokens.accent,
                trackColor = tokens.surfaceSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "✓ ${summary.workingCount} Working • ✕ ${summary.failedCount} Failed",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${summary.pendingCount} Pending",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.warning,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
