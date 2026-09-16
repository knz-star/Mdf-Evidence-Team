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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.SilverMetallic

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MDF Import Center", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Category Selection (Silver/Dark/White Style)
            Column {
                Text(
                    text = "CATEGORY FOCUS", 
                    style = MaterialTheme.typography.labelSmall, 
                    fontWeight = FontWeight.Bold, 
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumCategoryChip("Category A", selectedCategory == "Category A", Modifier.weight(1f)) { selectedCategory = "Category A" }
                    PremiumCategoryChip("Category B", selectedCategory == "Category B", Modifier.weight(1f)) { selectedCategory = "Category B" }
                }
            }

            // Project Info
            Column {
                Text(
                    text = "PROJECT IDENTIFIER", 
                    style = MaterialTheme.typography.labelSmall, 
                    fontWeight = FontWeight.Bold, 
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    placeholder = { Text("e.g., MDF Verification Batch 1") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                )
            }

            // Glass Import Options
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "IMPORT SOURCES", 
                            style = MaterialTheme.typography.labelSmall, 
                            fontWeight = FontWeight.Bold, 
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        if (pasteContent.isNotBlank()) {
                            TextButton(onClick = { 
                                val extracted = viewModel.extractUrls(pasteContent)
                                val initialCount = extracted.size
                                val newOnes = extracted.distinct().filter { !urls.contains(it) }
                                urls.addAll(newOnes)
                                val dupes = initialCount - newOnes.size
                                Toast.makeText(context, "Detected: $initialCount, Added: ${newOnes.size}, Duplicates: $dupes", Toast.LENGTH_SHORT).show()
                                pasteContent = ""
                            }) {
                                Text("Process Paste", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { filePickerLauncher.launch("text/plain") },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SilverMetallic.copy(alpha = 0.2f), 
                                contentColor = DarkCharcoal
                            )
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Upload TXT", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    OutlinedTextField(
                        value = pasteContent,
                        onValueChange = { pasteContent = it },
                        placeholder = { Text("Paste bulk links or text with URLs...") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 150.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            // Preview Section
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = "DETECTED LINKS (${urls.size})", 
                        style = MaterialTheme.typography.labelSmall, 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    if (urls.isNotEmpty()) {
                        IconButton(onClick = { urls.clear() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear All", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(urls.asReversed().take(100)) { url ->
                        PreviewLinkItem(url = url) { urls.remove(url) }
                    }
                    if (urls.size > 100) {
                        item {
                            Text(
                                text = "And ${urls.size - 100} more links...",
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (uiState is CreateTaskUiState.Error) {
                Text(
                    text = (uiState as CreateTaskUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            PremiumIOSButton(
                text = "INITIALIZE ${urls.size} LINKS",
                icon = Icons.Default.RocketLaunch,
                onClick = { viewModel.createTask(taskName, urls, selectedCategory) },
                modifier = Modifier.fillMaxWidth(),
                enabled = taskName.isNotBlank() && urls.isNotEmpty()
            )
        }
    }
}

@Composable
fun PreviewLinkItem(url: String, onRemove: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = url,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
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
        color = if (isSelected) DarkCharcoal else MaterialTheme.colorScheme.surface,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (isSelected) Color.White else DarkCharcoal,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
