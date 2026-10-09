package com.example.ui.storage

import android.content.Context
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.AccentBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: StorageViewModel
) {
    val stats by viewModel.stats.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { viewModel.saveExportFolder(context, it) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadStats(context)
    }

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
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PremiumWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PremiumWhite,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Storage Section
            Column {
                Text(
                    text = "STORAGE UTILIZATION", 
                    style = MaterialTheme.typography.labelSmall, 
                    fontWeight = FontWeight.ExtraBold, 
                    color = SilverMetallic,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                )
                
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        StorageInfoRow("Evidence Database", Formatter.formatFileSize(context, stats.databaseSize))
                        StorageInfoRow("Screenshots Vault", Formatter.formatFileSize(context, stats.screenshotsSize))
                        StorageInfoRow("Cached ZIP Archives", Formatter.formatFileSize(context, stats.zipsSize), isLast = true)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Export Settings
            Column {
                Text(
                    text = "EXPORT CONFIGURATION", 
                    style = MaterialTheme.typography.labelSmall, 
                    fontWeight = FontWeight.ExtraBold, 
                    color = SilverMetallic,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                )
                
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = AccentBlue)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Export Destination", style = MaterialTheme.typography.titleSmall, color = PremiumWhite, fontWeight = FontWeight.Bold)
                                Text(
                                    text = stats.exportFolderUri?.let { "External Folder Selected" } ?: "Default Internal Storage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMetallic.copy(alpha = 0.5f)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PremiumIOSButton(
                                text = "CHANGE",
                                onClick = { folderPickerLauncher.launch(null) },
                                modifier = Modifier.weight(1f),
                                containerColor = SilverMetallic,
                                contentColor = DarkCharcoal
                            )
                            if (stats.exportFolderUri != null) {
                                PremiumIOSButton(
                                    text = "RESET",
                                    onClick = { viewModel.clearExportFolder(context) },
                                    modifier = Modifier.weight(1f),
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    contentColor = PremiumWhite
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Maintenance
            Column {
                Text(
                    text = "MAINTENANCE", 
                    style = MaterialTheme.typography.labelSmall, 
                    fontWeight = FontWeight.ExtraBold, 
                    color = SilverMetallic,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                )
                
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Clearing temporary files will remove all generated ZIP archives from internal storage. Your database and original screenshots will remain untouched.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMetallic.copy(alpha = 0.6f)
                        )

                        PremiumIOSButton(
                            text = "PURGE TEMP ARCHIVES",
                            icon = Icons.Default.DeleteSweep,
                            onClick = { viewModel.clearTempFiles(context) },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = Color(0xFFFF453A).copy(alpha = 0.1f),
                            contentColor = Color(0xFFFF453A)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            val formattedVersion = if (com.example.BuildConfig.VERSION_NAME.startsWith("v", ignoreCase = true)) {
                com.example.BuildConfig.VERSION_NAME
            } else {
                "v${com.example.BuildConfig.VERSION_NAME}"
            }
            Text(
                text = "MF Links Panel $formattedVersion",
                style = MaterialTheme.typography.labelSmall,
                color = SilverMetallic.copy(alpha = 0.3f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(10.dp))

            com.example.ui.components.AlMudafioonBrand(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                alpha = 0.4f,
                showPrefix = true
            )
            
            Spacer(modifier = Modifier.height(120.dp))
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
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = PremiumWhite)
    }
    if (!isLast) {
        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
    }
}
