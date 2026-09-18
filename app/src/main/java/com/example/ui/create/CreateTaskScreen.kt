package com.example.ui.create

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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

import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.AccentBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    onNavigateBack: () -> Unit,
    onTaskCreated: (Long) -> Unit,
    viewModel: CreateTaskViewModel
) {
    var taskName by remember { mutableStateOf("") }
    var pasteContent by remember { mutableStateOf("") }
    val urls = remember { mutableStateListOf<String>() }
    var selectedCategory by remember { mutableStateOf("Category A") }
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val stats = viewModel.importFromUri(context, it)
            val newUrls = stats.links.filter { !urls.contains(it) }
            urls.addAll(newUrls)
            
            val message = "Detected: ${stats.detectedCount} Links\nDuplicates Removed: ${stats.duplicatesRemoved}"
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is CreateTaskUiState.Success) {
            onTaskCreated((uiState as CreateTaskUiState.Success).taskId)
        }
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
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PremiumWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Import Evidence",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PremiumWhite,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Category Selection
                item {
                    Column {
                        Text(
                            text = "CATEGORY FOCUS", 
                            style = MaterialTheme.typography.labelSmall, 
                            fontWeight = FontWeight.ExtraBold, 
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PremiumCategoryChip("Category A", selectedCategory == "Category A", Modifier.weight(1f)) { selectedCategory = "Category A" }
                            PremiumCategoryChip("Category B", selectedCategory == "Category B", Modifier.weight(1f)) { selectedCategory = "Category B" }
                        }
                    }
                }

                // Project Info
                item {
                    Column {
                        Text(
                            text = "OPERATION NAME", 
                            style = MaterialTheme.typography.labelSmall, 
                            fontWeight = FontWeight.ExtraBold, 
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = taskName,
                            onValueChange = { taskName = it },
                            placeholder = { Text("e.g., MDF Verification Batch 1", color = SilverMetallic.copy(alpha = 0.3f)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.05f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedBorderColor = SilverMetallic,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = PremiumWhite,
                                unfocusedTextColor = PremiumWhite
                            )
                        )
                    }
                }

                // Import Options
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "BULK IMPORT", 
                                    style = MaterialTheme.typography.labelSmall, 
                                    fontWeight = FontWeight.ExtraBold, 
                                    color = PremiumWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                IconButton(onClick = { filePickerLauncher.launch("*/*") }) {
                                    Icon(Icons.Default.FileUpload, contentDescription = "Upload File", tint = AccentBlue)
                                }
                            }
                            
                            OutlinedTextField(
                                value = pasteContent,
                                onValueChange = { pasteContent = it },
                                placeholder = { Text("Paste text containing URLs here...", color = SilverMetallic.copy(alpha = 0.3f)) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 200.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                                    focusedBorderColor = Color.White.copy(alpha = 0.1f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                                    focusedTextColor = PremiumWhite,
                                    unfocusedTextColor = PremiumWhite
                                )
                            )

                            if (pasteContent.isNotBlank()) {
                                PremiumIOSButton(
                                    text = "EXTRACT URLS",
                                    icon = Icons.Default.AutoFixHigh,
                                    onClick = { 
                                        val extracted = viewModel.extractUrls(pasteContent)
                                        val initialCount = extracted.size
                                        val newOnes = extracted.distinct().filter { !urls.contains(it) }
                                        urls.addAll(newOnes)
                                        val dupes = initialCount - newOnes.size
                                        Toast.makeText(context, "Detected: $initialCount, Added: ${newOnes.size}, Duplicates: $dupes", Toast.LENGTH_SHORT).show()
                                        pasteContent = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = SilverMetallic,
                                    contentColor = DarkCharcoal
                                )
                            }
                        }
                    }
                }

                // Preview Section
                if (urls.isNotEmpty()) {
                    item {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = "READY FOR INITIALIZATION (${urls.size})", 
                                    style = MaterialTheme.typography.labelSmall, 
                                    fontWeight = FontWeight.ExtraBold, 
                                    color = SilverMetallic,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { urls.clear() }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear All", tint = Color(0xFFFF453A))
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    items(urls.asReversed().take(50), key = { it }) { url ->
                        PreviewLinkItem(url = url) { urls.remove(url) }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    if (urls.size > 50) {
                        item {
                            Text(
                                text = "And ${urls.size - 50} more links...",
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverMetallic.copy(alpha = 0.4f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (uiState is CreateTaskUiState.Error) {
                Text(
                    text = (uiState as CreateTaskUiState.Error).message,
                    color = Color(0xFFFF453A),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)
                )
            }

            PremiumIOSButton(
                text = "INITIALIZE PACKAGE",
                icon = Icons.Default.Shield,
                onClick = { viewModel.createTask(taskName, urls, selectedCategory) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                enabled = taskName.isNotBlank() && urls.isNotEmpty() && uiState !is CreateTaskUiState.Loading
            )
        }
    }
}

@Composable
fun PreviewLinkItem(url: String, onRemove: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp), tint = SilverMetallic.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = url,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                color = PremiumWhite.copy(alpha = 0.8f)
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = SilverMetallic.copy(alpha = 0.2f), modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun PremiumCategoryChip(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) SilverMetallic else Color.White.copy(alpha = 0.05f),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (isSelected) DarkCharcoal else SilverMetallic.copy(alpha = 0.5f),
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
