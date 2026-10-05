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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic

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
    val allPackages by viewModel.packageSummaries.collectAsState()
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
                        text = "Packages",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PremiumWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${allPackages.size} packages in register",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateToCreatePackage,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AccentBlue)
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
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menu",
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

            Spacer(modifier = Modifier.height(16.dp))

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search packages...", color = SilverMetallic.copy(alpha = 0.4f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = SilverMetallic.copy(alpha = 0.5f)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = SilverMetallic
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.05f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                    focusedBorderColor = AccentBlue.copy(alpha = 0.5f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips (All / In Progress / Completed)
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

            // Package List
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
                            tint = SilverMetallic.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No packages matching \"$searchQuery\"" else "No packages found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SilverMetallic.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(filteredPackages, key = { it.task.id }) { summary ->
                        PackageDashboardCard(
                            summary = summary,
                            onClick = { onNavigateToPackageWorkflow(summary.task.id) }
                        )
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
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (selected) AccentBlue else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (selected) AccentBlue else Color.White.copy(alpha = 0.08f))
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else SilverMetallic.copy(alpha = 0.8f),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
