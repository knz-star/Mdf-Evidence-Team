package com.example.ui.create

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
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
            Toast.makeText(
                context,
                "Imported ${newUrls.size} links (${stats.duplicatesRemoved} duplicates ignored)",
                Toast.LENGTH_SHORT
            ).show()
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

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PremiumWhite
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "New Package",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PremiumWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Single-step creation",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 1. Package Name
                item {
                    Column {
                        Text(
                            text = "PACKAGE NAME",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = taskName,
                            onValueChange = { taskName = it },
                            placeholder = { Text("e.g. Facebook Evidence Package", color = SilverMetallic.copy(alpha = 0.4f)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.05f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                                focusedTextColor = PremiumWhite,
                                unfocusedTextColor = PremiumWhite
                            )
                        )
                    }
                }

                // 2. Category
                item {
                    Column {
                        Text(
                            text = "CATEGORY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SilverMetallic,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CategorySelectChip(
                                label = "Category A",
                                isSelected = selectedCategory == "Category A",
                                modifier = Modifier.weight(1f),
                                onClick = { selectedCategory = "Category A" }
                            )
                            CategorySelectChip(
                                label = "Category B",
                                isSelected = selectedCategory == "Category B",
                                modifier = Modifier.weight(1f),
                                onClick = { selectedCategory = "Category B" }
                            )
                            CategorySelectChip(
                                label = "General",
                                isSelected = selectedCategory == "General",
                                modifier = Modifier.weight(1f),
                                onClick = { selectedCategory = "General" }
                            )
                        }
                    }
                }

                // 3. Add Links & Files
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ADD LINKS / FILES",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PremiumWhite
                                )

                                Button(
                                    onClick = { filePickerLauncher.launch("*/*") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.1f),
                                        contentColor = PremiumWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add File", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedTextField(
                                value = pasteContent,
                                onValueChange = { pasteContent = it },
                                placeholder = {
                                    Text(
                                        "Paste links here (single or multiple lines/separated links)...",
                                        color = SilverMetallic.copy(alpha = 0.4f),
                                        fontSize = 13.sp
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 100.dp, max = 160.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    focusedBorderColor = AccentBlue.copy(alpha = 0.5f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                                    focusedTextColor = PremiumWhite,
                                    unfocusedTextColor = PremiumWhite
                                )
                            )

                            if (pasteContent.isNotBlank()) {
                                Button(
                                    onClick = {
                                        val extracted = viewModel.extractUrls(pasteContent)
                                        val initialCount = extracted.size
                                        val newOnes = extracted.distinct().filter { !urls.contains(it) }
                                        urls.addAll(newOnes)
                                        pasteContent = ""
                                        Toast.makeText(
                                            context,
                                            "Added ${newOnes.size} links ($initialCount detected)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add Pasted Links", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 4. Added Links Summary / List
                if (urls.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "READY TO IMPORT (${urls.size} LINKS)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SilverMetallic,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            TextButton(onClick = { urls.clear() }) {
                                Text("Clear All", color = Color(0xFFFF453A), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    items(urls.asReversed().take(20), key = { it }) { url ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = AccentBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = url,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PremiumWhite,
                                    maxLines = 1
                                )
                                IconButton(
                                    onClick = { urls.remove(url) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = SilverMetallic.copy(alpha = 0.4f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (urls.size > 20) {
                        item {
                            Text(
                                text = "+ ${urls.size - 20} more links included",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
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
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Create Package Button
            PremiumIOSButton(
                text = if (uiState is CreateTaskUiState.Loading) "CREATING PACKAGE..." else "CREATE PACKAGE (${urls.size} LINKS)",
                icon = Icons.Default.Check,
                onClick = {
                    val finalName = if (taskName.isBlank()) "Evidence Package ${System.currentTimeMillis() % 1000}" else taskName
                    // If user has text in pasteContent, extract that too
                    if (pasteContent.isNotBlank()) {
                        val extracted = viewModel.extractUrls(pasteContent)
                        val newOnes = extracted.distinct().filter { !urls.contains(it) }
                        urls.addAll(newOnes)
                    }
                    viewModel.createTask(finalName, urls, selectedCategory)
                },
                enabled = urls.isNotEmpty() && uiState !is CreateTaskUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                containerColor = AccentBlue,
                contentColor = Color.White
            )
        }
    }
}

@Composable
fun CategorySelectChip(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (isSelected) AccentBlue else Color.White.copy(alpha = 0.08f))
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else SilverMetallic.copy(alpha = 0.7f)
            )
        }
    }
}
