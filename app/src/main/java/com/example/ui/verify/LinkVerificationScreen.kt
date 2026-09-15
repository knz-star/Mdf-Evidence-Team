package com.example.ui.verify

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumIOSButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkVerificationScreen(
    onNavigateBack: () -> Unit,
    viewModel: LinkVerificationViewModel
) {
    val link by viewModel.link.collectAsState()
    val screenshots by viewModel.screenshots.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showWorkingForm by remember { mutableStateOf(false) }
    var showNotWorkingForm by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.addScreenshot(context, it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verify Evidence", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            link?.let { currentLink ->
                // Link Info Card
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    PremiumCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = currentLink.mdfId,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentLink.url,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            PremiumIOSButton(
                                text = "OPEN IN BROWSER",
                                icon = Icons.Default.OpenInNew,
                                onClick = { viewModel.openLink(context, currentLink.url) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (!showWorkingForm && !showNotWorkingForm) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Select Verification Result",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            VerificationModeButton(
                                text = "WORKING",
                                icon = Icons.Default.CheckCircle,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                                onClick = { showWorkingForm = true }
                            )
                            VerificationModeButton(
                                text = "FAILED",
                                icon = Icons.Default.Cancel,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                                onClick = { showNotWorkingForm = true }
                            )
                        }
                    }
                }

                if (showWorkingForm) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        WorkingForm(
                            screenshots = screenshots,
                            onAddScreenshot = { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            onComplete = { category, postUrl, notes ->
                                viewModel.markWorking(category, postUrl, notes)
                                onNavigateBack()
                            },
                            onCancel = { showWorkingForm = false }
                        )
                    }
                }

                if (showNotWorkingForm) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        NotWorkingForm(
                            screenshots = screenshots,
                            onAddScreenshot = { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            onComplete = { reason, notes ->
                                viewModel.markNotWorking(reason, notes)
                                onNavigateBack()
                            },
                            onCancel = { showNotWorkingForm = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VerificationModeButton(
    text: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    PremiumCard(
        modifier = modifier,
        containerColor = color.copy(alpha = 0.08f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun WorkingForm(
    screenshots: List<com.example.data.entity.Screenshot>,
    onAddScreenshot: () -> Unit,
    onComplete: (String, String?, String?) -> Unit,
    onCancel: () -> Unit
) {
    var category by remember { mutableStateOf("Category A") }
    var postUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(text = "Working Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            
            ScreenshotSection(screenshots, onAddScreenshot)

            // Category Selection (Premium Chips)
            Column {
                Text(text = "Verification Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PremiumChoiceChip(selected = category == "Category A", text = "Category A", onClick = { category = "Category A" })
                    PremiumChoiceChip(selected = category == "Category B", text = "Category B", onClick = { category = "Category B" })
                }
            }
            
            OutlinedTextField(
                value = postUrl,
                onValueChange = { postUrl = it },
                label = { Text("Post URL (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(16.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PremiumIOSButton(
                    text = "CANCEL",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PremiumIOSButton(
                    text = "COMPLETE",
                    icon = Icons.Default.Check,
                    onClick = { onComplete(category, postUrl, notes) },
                    modifier = Modifier.weight(1f),
                    enabled = screenshots.isNotEmpty()
                )
            }
            
            if (screenshots.isEmpty()) {
                Text(
                    text = "Please add at least one screenshot evidence",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun PremiumChoiceChip(selected: Boolean, text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .height(40.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = text,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun NotWorkingForm(
    screenshots: List<com.example.data.entity.Screenshot>,
    onAddScreenshot: () -> Unit,
    onComplete: (String, String?) -> Unit,
    onCancel: () -> Unit
) {
    var reason by remember { mutableStateOf("Removed") }
    var notes by remember { mutableStateOf("") }
    val reasons = listOf("Removed", "Deleted", "Suspended", "Not Available", "Other")
    var expanded by remember { mutableStateOf(false) }

    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(text = "Failed Verification", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            
            ScreenshotSection(screenshots, onAddScreenshot)

            Box {
                OutlinedTextField(
                    value = reason,
                    onValueChange = {},
                    label = { Text("Reason for Failure") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                )
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    reasons.forEach { r ->
                        DropdownMenuItem(
                            text = { Text(r) },
                            onClick = {
                                reason = r
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(16.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PremiumIOSButton(
                    text = "CANCEL",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PremiumIOSButton(
                    text = "COMPLETE",
                    icon = Icons.Default.Check,
                    onClick = { onComplete(reason, notes) },
                    modifier = Modifier.weight(1f),
                    enabled = screenshots.isNotEmpty()
                )
            }
            
            if (screenshots.isEmpty()) {
                Text(
                    text = "Please add at least one screenshot evidence",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun ScreenshotSection(
    screenshots: List<com.example.data.entity.Screenshot>,
    onAddScreenshot: () -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Evidence Gallery", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onAddScreenshot) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add", fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        if (screenshots.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(screenshots) { screenshot ->
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = File(screenshot.filePath),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "No Screenshots", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}
