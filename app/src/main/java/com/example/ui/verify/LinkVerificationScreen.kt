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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.GlassCard
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.PremiumWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkVerificationScreen(
    onNavigateBack: () -> Unit,
    viewModel: LinkVerificationViewModel
) {
    val link by viewModel.link.collectAsState()
    val screenshots by viewModel.screenshots.collectAsState()
    val isProcessingScreenshots by viewModel.isProcessingScreenshots.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showWorkingForm by remember { mutableStateOf(false) }
    var showNotWorkingForm by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addScreenshots(context, uris)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(colors = listOf(DarkCharcoal, Color(0xFF1E1E1E), DarkCharcoal))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Evidence Verification", fontWeight = FontWeight.ExtraBold, color = PremiumWhite) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PremiumWhite)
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
                    .verticalScroll(scrollState)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                link?.let { currentLink ->
                    // Link Info Glass Card
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(PremiumWhite.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Link, contentDescription = null, tint = PremiumWhite)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        text = currentLink.mdfId,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PremiumWhite
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Surface(
                                    color = PremiumWhite.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, PremiumWhite.copy(alpha = 0.1f))
                                ) {
                                    Text(
                                        text = currentLink.url,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp),
                                        color = SilverMetallic
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(28.dp))
                                
                                PremiumIOSButton(
                                    text = "OPEN BROWSER",
                                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                                    onClick = { viewModel.openLink(context, currentLink.url) },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = PremiumWhite,
                                    contentColor = DarkCharcoal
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
                                text = "VERIFICATION RESULT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SilverMetallic,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                VerificationModeButton(
                                    text = "WORKING",
                                    icon = Icons.Default.CheckCircle,
                                    color = Color(0xFF34C759),
                                    modifier = Modifier.weight(1f),
                                    onClick = { showWorkingForm = true }
                                )
                                VerificationModeButton(
                                    text = "FAILED",
                                    icon = Icons.Default.Cancel,
                                    color = Color(0xFFFF3B30),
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
                                isProcessingScreenshots = isProcessingScreenshots,
                                onAddScreenshot = { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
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
                                isProcessingScreenshots = isProcessingScreenshots,
                                onAddScreenshot = { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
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
}

@Composable
fun VerificationModeButton(
    text: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun WorkingForm(
    screenshots: List<com.example.data.entity.Screenshot>,
    isProcessingScreenshots: Boolean,
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: (com.example.data.entity.Screenshot) -> Unit,
    onComplete: (String, String?, String?) -> Unit,
    onCancel: () -> Unit
) {
    var category by remember { mutableStateOf("Category A") }
    var postUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(text = "VALIDATION SUCCESS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = Color(0xFF34C759))
            
            ScreenshotSection(
                screenshots = screenshots,
                isProcessing = isProcessingScreenshots,
                onAddScreenshot = onAddScreenshot,
                onDeleteScreenshot = onDeleteScreenshot
            )

            // Category Selection (Premium iOS Chips)
            Column {
                Text(text = "CLASSIFICATION", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SilverMetallic)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PremiumChoiceChip(selected = category == "Category A", text = "Category A", onClick = { category = "Category A" }, modifier = Modifier.weight(1f))
                    PremiumChoiceChip(selected = category == "Category B", text = "Category B", onClick = { category = "Category B" }, modifier = Modifier.weight(1f))
                }
            }
            
            OutlinedTextField(
                value = postUrl,
                onValueChange = { postUrl = it },
                label = { Text("Evidence Post URL") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite,
                    focusedBorderColor = PremiumWhite,
                    unfocusedBorderColor = SilverMetallic.copy(alpha = 0.3f)
                )
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes & Observations") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite,
                    focusedBorderColor = PremiumWhite,
                    unfocusedBorderColor = SilverMetallic.copy(alpha = 0.3f)
                )
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PremiumIOSButton(
                    text = "BACK",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    containerColor = PremiumWhite.copy(alpha = 0.1f),
                    contentColor = PremiumWhite
                )
                PremiumIOSButton(
                    text = "SUBMIT",
                    icon = Icons.Default.Check,
                    onClick = { onComplete(category, postUrl, notes) },
                    modifier = Modifier.weight(1f),
                    enabled = screenshots.isNotEmpty(),
                    containerColor = Color(0xFF34C759),
                    contentColor = Color.White
                )
            }
            
            if (screenshots.isEmpty()) {
                Text(
                    text = "Evidence screenshot is mandatory",
                    color = Color(0xFFFF3B30),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun PremiumChoiceChip(selected: Boolean, text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .height(50.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) PremiumWhite else PremiumWhite.copy(alpha = 0.05f),
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = if (selected) DarkCharcoal else SilverMetallic,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun NotWorkingForm(
    screenshots: List<com.example.data.entity.Screenshot>,
    isProcessingScreenshots: Boolean,
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: (com.example.data.entity.Screenshot) -> Unit,
    onComplete: (String, String?) -> Unit,
    onCancel: () -> Unit
) {
    var reason by remember { mutableStateOf("Removed") }
    var notes by remember { mutableStateOf("") }
    val reasons = listOf("Removed", "Deleted", "Suspended", "Not Available", "Other")
    var expanded by remember { mutableStateOf(false) }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(text = "FAILURE REPORT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFF3B30))
            
            ScreenshotSection(
                screenshots = screenshots,
                isProcessing = isProcessingScreenshots,
                onAddScreenshot = onAddScreenshot,
                onDeleteScreenshot = onDeleteScreenshot
            )

            Box {
                OutlinedTextField(
                    value = reason,
                    onValueChange = {},
                    label = { Text("Reason Code") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = PremiumWhite)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PremiumWhite,
                        unfocusedTextColor = PremiumWhite,
                        focusedBorderColor = PremiumWhite,
                        unfocusedBorderColor = SilverMetallic.copy(alpha = 0.3f)
                    )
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
                label = { Text("Incident Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite,
                    focusedBorderColor = PremiumWhite,
                    unfocusedBorderColor = SilverMetallic.copy(alpha = 0.3f)
                )
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PremiumIOSButton(
                    text = "BACK",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    containerColor = PremiumWhite.copy(alpha = 0.1f),
                    contentColor = PremiumWhite
                )
                PremiumIOSButton(
                    text = "SUBMIT",
                    icon = Icons.Default.Check,
                    onClick = { onComplete(reason, notes) },
                    modifier = Modifier.weight(1f),
                    enabled = screenshots.isNotEmpty(),
                    containerColor = Color(0xFFFF3B30),
                    contentColor = Color.White
                )
            }
            
            if (screenshots.isEmpty()) {
                Text(
                    text = "Failure evidence screenshot required",
                    color = Color(0xFFFF3B30),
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
    isProcessing: Boolean,
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: ((com.example.data.entity.Screenshot) -> Unit)? = null
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "EVIDENCE GALLERY (${screenshots.size})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SilverMetallic)
            Spacer(modifier = Modifier.weight(1f))
            if (isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = PremiumWhite,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Saving...", style = MaterialTheme.typography.labelSmall, color = SilverMetallic)
                Spacer(modifier = Modifier.width(10.dp))
            }
            TextButton(onClick = onAddScreenshot) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp), tint = PremiumWhite)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ADD", fontWeight = FontWeight.ExtraBold, color = PremiumWhite)
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        if (screenshots.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(screenshots, key = { it.id }) { screenshot ->
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, PremiumWhite.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
                    ) {
                        AsyncImage(
                            model = File(screenshot.filePath),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        if (onDeleteScreenshot != null) {
                            IconButton(
                                onClick = { onDeleteScreenshot(screenshot) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(26.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Delete screenshot",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(18.dp),
                color = PremiumWhite.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumWhite.copy(alpha = 0.1f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = SilverMetallic.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "No evidence captured", style = MaterialTheme.typography.labelSmall, color = SilverMetallic.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}
