package com.example.ui.storage

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumIOSButton

import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.PremiumWhite
import com.example.ui.components.GlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: StorageViewModel
) {
    val stats by viewModel.stats.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadStats(context)
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(
            colors = listOf(DarkCharcoal, Color(0xFF1E1E1E), DarkCharcoal)
        )
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("App Settings", fontWeight = FontWeight.ExtraBold, color = PremiumWhite) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PremiumWhite)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column {
                    Text(text = "STORAGE UTILIZATION", style = MaterialTheme.typography.labelMedium, color = SilverMetallic, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            StorageInfoRow("Screenshots", Formatter.formatFileSize(context, stats.screenshotsSize))
                            StorageInfoRow("Database", Formatter.formatFileSize(context, stats.databaseSize))
                            StorageInfoRow("ZIP Archives", Formatter.formatFileSize(context, stats.zipsSize), isLast = true)
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(PremiumWhite.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SdCard, contentDescription = null, tint = PremiumWhite)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Total App Footprint", style = MaterialTheme.typography.labelSmall, color = PremiumWhite.copy(alpha = 0.5f))
                            val totalSize = stats.screenshotsSize + stats.databaseSize + stats.zipsSize
                            Text(Formatter.formatFileSize(context, totalSize), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = PremiumWhite)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "SYSTEM MAINTENANCE",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFF3B30),
                            fontWeight = FontWeight.Bold
                        )
                        
                        Text(
                            text = "Cleaning temporary files will remove all generated ZIP archives. Your evidence data will remain secure.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PremiumWhite.copy(alpha = 0.6f)
                        )

                        PremiumIOSButton(
                            text = "PURGE TEMP ARCHIVES",
                            icon = Icons.Default.DeleteSweep,
                            onClick = { viewModel.clearTempFiles(context) },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = Color(0xFFFF3B30),
                            contentColor = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StorageInfoRow(label: String, value: String, isLast: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = PremiumWhite.copy(alpha = 0.7f))
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = PremiumWhite)
    }
    if (!isLast) {
        HorizontalDivider(color = PremiumWhite.copy(alpha = 0.05f))
    }
}
