package com.example.ui.detail

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.entity.Link
import com.example.data.entity.Screenshot
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageWorkflowScreen(
    onNavigateBack: () -> Unit,
    viewModel: PackageWorkflowViewModel
) {
    val context = LocalContext.current
    val task by viewModel.task.collectAsState()
    val links by viewModel.links.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val currentLink by viewModel.currentLink.collectAsState()
    val currentScreenshots by viewModel.currentScreenshots.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val isSavedVisible by viewModel.isSavedNotificationVisible.collectAsState()
    val isProcessingScreenshots by viewModel.isProcessingScreenshots.collectAsState()
    val exportState by viewModel.exportState.collectAsState()

    var showWorkingSheet by remember { mutableStateOf(false) }
    var showFailedSheet by remember { mutableStateOf(false) }
    var showJumpSheet by remember { mutableStateOf(false) }
    var showPreExportConfirm by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addScreenshots(context, uris)
        }
    }

    BackHandler {
        if (showWorkingSheet) {
            showWorkingSheet = false
        } else if (showFailedSheet) {
            showFailedSheet = false
        } else if (showJumpSheet) {
            showJumpSheet = false
        } else {
            onNavigateBack()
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
            Spacer(modifier = Modifier.height(48.dp))

            // 1. Top Header Row: Back Button, Title, Jump Pill, Export, Saved Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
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

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = task?.taskName ?: "Evidence Package",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = PremiumWhite,
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Focused Link Verification",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic.copy(alpha = 0.6f)
                            )

                            // Subtle Saved ✓ Indicator
                            AnimatedVisibility(
                                visible = isSavedVisible,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF34C759),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Saved ✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF34C759),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Jump to Link Button
                    IconButton(
                        onClick = { showJumpSheet = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatListNumbered,
                            contentDescription = "Jump to link",
                            tint = SilverMetallic,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Export ZIP Button (enabled when completed > 0)
                    if (stats.completed > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { showPreExportConfirm = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AccentBlue.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = "Export ZIP",
                                tint = AccentBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Progress Indicator Section
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PACKAGE PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SilverMetallic
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stats.completed} / ${stats.total} Completed",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PremiumWhite
                            )
                        }

                        Surface(
                            color = if (stats.progressPercent == 100) Color(0xFF34C759).copy(alpha = 0.2f) else AccentBlue.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${stats.progressPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (stats.progressPercent == 100) Color(0xFF34C759) else AccentBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { if (stats.total > 0) stats.completed.toFloat() / stats.total else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (stats.progressPercent == 100) Color(0xFF34C759) else AccentBlue,
                        trackColor = Color.White.copy(alpha = 0.08f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Working: ${stats.working}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF34C759),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Failed: ${stats.failed}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF453A),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pending: ${stats.pending}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SilverMetallic.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. ONE LINK CARD ONLY (CRITICAL UX REQUIREMENT)
            if (links.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No links in this package.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SilverMetallic
                    )
                }
            } else {
                currentLink?.let { link ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Current Link Container
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                // Link Index and Status
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "LINK ${currentIndex + 1} OF ${links.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SilverMetallic
                                        )
                                        Text(
                                            text = link.mdfId,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PremiumWhite
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (link.platform.isNotBlank() && link.platform != "Other") {
                                            Surface(
                                                color = Color.White.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = link.platform,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SilverMetallic,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        WorkflowStatusBadge(status = link.status)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // URL Box (Tap to copy)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Link URL", link.url))
                                            Toast.makeText(context, "URL copied to clipboard", Toast.LENGTH_SHORT).show()
                                        },
                                    color = Color.Black.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Link,
                                            contentDescription = null,
                                            tint = AccentBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = link.url,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PremiumWhite,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy URL",
                                            tint = SilverMetallic.copy(alpha = 0.5f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // If previously saved details exist, show compact summary
                                if (link.status == "WORKING" || link.status == "NOT_WORKING") {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Surface(
                                        color = Color.White.copy(alpha = 0.03f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (link.status == "WORKING") {
                                                Text("✓ Verified Working", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34C759), fontWeight = FontWeight.Bold)
                                                if (!link.postUrl.isNullOrBlank()) {
                                                    val evidenceCount = link.postUrl.split("\n").filter { it.isNotBlank() }.size
                                                    Text("• Evidence links attached: $evidenceCount", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                                                }
                                            } else {
                                                Text("✕ Verified Failed", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF3B30), fontWeight = FontWeight.Bold)
                                                if (!link.notWorkingReason.isNullOrBlank()) {
                                                    Text("• Reason: ${link.notWorkingReason}", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                                                }
                                            }
                                            if (currentScreenshots.isNotEmpty()) {
                                                Text("• Screenshots attached: ${currentScreenshots.size}", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. ACTION BUTTONS (FIRST STATE: OPEN vs AFTER OPENING: REOPEN, WORKING, FAILED)
                        if (link.status == "PENDING") {
                            // FIRST STATE — OPEN ONLY
                            Button(
                                onClick = { viewModel.openLink(context, link.url) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "OPEN",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                )
                            }
                        } else {
                            // AFTER OPENING THE LINK — EXACTLY 3 PRIMARY ACTIONS: REOPEN, WORKING, FAILED
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // WORKING & FAILED as Large Obvious Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // WORKING BUTTON
                                    Button(
                                        onClick = { showWorkingSheet = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF34C759),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "WORKING",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                    }

                                    // FAILED BUTTON
                                    Button(
                                        onClick = { showFailedSheet = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFF3B30),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "FAILED",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }

                                // REOPEN BUTTON
                                OutlinedButton(
                                    onClick = { viewModel.openLink(context, link.url) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = PremiumWhite
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "REOPEN",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // 5. PREVIOUS LINK NAVIGATION (NO PERMANENT NEXT BUTTON)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentIndex > 0) {
                                TextButton(
                                    onClick = { viewModel.goToPreviousLink() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = SilverMetallic)
                                ) {
                                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Previous Link", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }

                            if (currentIndex < links.size - 1 && (link.status == "WORKING" || link.status == "NOT_WORKING")) {
                                TextButton(
                                    onClick = { viewModel.jumpToLinkIndex(currentIndex + 1) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = SilverMetallic)
                                ) {
                                    Text("Skip to Next", fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }

        // ================= BOTTOM SHEET 1: WORKING FLOW =================
        if (showWorkingSheet && currentLink != null) {
            WorkingEvidenceBottomSheet(
                link = currentLink!!,
                screenshots = currentScreenshots,
                isProcessingScreenshots = isProcessingScreenshots,
                onAddScreenshot = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
                onCompleteAndNext = { evidenceUrls ->
                    showWorkingSheet = false
                    viewModel.markWorkingAndNext(evidenceUrls, currentLink?.category)
                },
                onDismiss = { showWorkingSheet = false }
            )
        }

        // ================= BOTTOM SHEET 2: FAILED FLOW =================
        if (showFailedSheet && currentLink != null) {
            FailedEvidenceBottomSheet(
                link = currentLink!!,
                screenshots = currentScreenshots,
                isProcessingScreenshots = isProcessingScreenshots,
                onAddScreenshot = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
                onCompleteAndNext = { reason, region, otherDetails ->
                    showFailedSheet = false
                    viewModel.markFailedAndNext(reason, region, otherDetails)
                },
                onDismiss = { showFailedSheet = false }
            )
        }

        // ================= BOTTOM SHEET 3: JUMP TO LINK =================
        if (showJumpSheet) {
            JumpToLinkBottomSheet(
                links = links,
                currentIndex = currentIndex,
                onSelectLink = { index ->
                    viewModel.jumpToLinkIndex(index)
                    showJumpSheet = false
                },
                onDismiss = { showJumpSheet = false }
            )
        }

        // ================= EXPORT CONFIRMATION DIALOG =================
        if (showPreExportConfirm) {
            AlertDialog(
                onDismissRequest = { showPreExportConfirm = false },
                containerColor = Color(0xFF1C1C1E),
                titleContentColor = PremiumWhite,
                textContentColor = SilverMetallic,
                title = {
                    Text(text = "Export Evidence Archive", fontWeight = FontWeight.ExtraBold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Create a verified ZIP archive with ${stats.completed} completed links and associated evidence.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMetallic
                        )
                        if (stats.pending > 0) {
                            Text(
                                text = "Note: Remaining ${stats.pending} pending links will remain safely in the package.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF34C759)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showPreExportConfirm = false
                            viewModel.startExport(context)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Start Export", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPreExportConfirm = false }) {
                        Text("Cancel", color = SilverMetallic)
                    }
                }
            )
        }

        // ================= EXPORT PROGRESS OVERLAY =================
        if (exportState.isExporting) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black.copy(alpha = 0.8f)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(24.dp)) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = null,
                                tint = AccentBlue,
                                modifier = Modifier.size(44.dp)
                            )

                            Text(
                                text = "Exporting Archive",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = PremiumWhite
                            )

                            Text(
                                text = "${exportState.progressPercent}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PremiumWhite
                            )

                            LinearProgressIndicator(
                                progress = { exportState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = AccentBlue,
                                trackColor = Color.White.copy(alpha = 0.1f)
                            )

                            Text(
                                text = exportState.statusMessage.ifBlank { "Packing evidence and report files..." },
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedButton(
                                onClick = { viewModel.cancelExport(context) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.3f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumWhite)
                            ) {
                                Text("Cancel Export", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // ================= EXPORT SUCCESS DIALOG =================
        if (exportState.isSuccess) {
            AlertDialog(
                onDismissRequest = { /* Require choice */ },
                containerColor = Color(0xFF1C1C1E),
                titleContentColor = PremiumWhite,
                textContentColor = SilverMetallic,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF34C759), modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Export Completed", fontWeight = FontWeight.ExtraBold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("• ${exportState.linksExported} links exported", style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                                Text("• ${exportState.screenshotsExported} screenshots archived", style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                                if (exportState.zipSizeFormatted.isNotBlank()) {
                                    Text("• Archive Size: ${exportState.zipSizeFormatted}", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                                }
                            }
                        }

                        Text(
                            text = "Archive created successfully. Would you like to clear exported items from this package?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMetallic
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.removeExportedLinks(exportState.exportedLinkIds) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30), contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Export & Remove", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { viewModel.keepExportedData() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f), contentColor = PremiumWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Keep Data", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // ================= EXPORT FAILURE DIALOG =================
        if (exportState.isFailure) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissExportDialog() },
                containerColor = Color(0xFF1C1C1E),
                titleContentColor = Color(0xFFFF3B30),
                textContentColor = SilverMetallic,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFFF3B30))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Export Failed", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text(
                        text = exportState.errorMessage ?: "Failed to generate ZIP archive.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dismissExportDialog()
                            viewModel.startExport(context)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White)
                    ) {
                        Text("Retry", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissExportDialog() }) {
                        Text("Dismiss", color = SilverMetallic)
                    }
                }
            )
        }
    }
}

// ================= WORKING EVIDENCE MODAL (BOTTOM SHEET) =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkingEvidenceBottomSheet(
    link: Link,
    screenshots: List<Screenshot>,
    isProcessingScreenshots: Boolean,
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: (Screenshot) -> Unit,
    onCompleteAndNext: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val existingLinks = remember(link) {
        link.postUrl?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
    }
    val evidenceLinks = remember { mutableStateListOf<String>().apply { addAll(existingLinks) } }
    var pasteLinkInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SilverMetallic.copy(alpha = 0.4f)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Working Evidence",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF34C759)
                    )
                    Text(
                        text = "Attach screenshot and evidence link",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SilverMetallic)
                }
            }

            // Screenshots Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCREENSHOTS (${screenshots.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverMetallic
                    )

                    Button(
                        onClick = onAddScreenshot,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.1f),
                            contentColor = PremiumWhite
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Add Screenshot", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                if (isProcessingScreenshots) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = PremiumWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saving screenshot...", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                    }
                }

                if (screenshots.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(screenshots, key = { it.id }) { item ->
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                            ) {
                                AsyncImage(
                                    model = File(item.filePath),
                                    contentDescription = "Screenshot",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { onDeleteScreenshot(item) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clickable(onClick = onAddScreenshot),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = SilverMetallic.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tap to add evidence screenshot", style = MaterialTheme.typography.bodySmall, color = SilverMetallic.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            // Evidence Links Section (Allows 1 or multiple, paste multi-links with automatic split)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "EVIDENCE LINKS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = SilverMetallic
                )

                // Input Box for adding links (single or multiple lines)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pasteLinkInput,
                        onValueChange = { pasteLinkInput = it },
                        placeholder = { Text("Paste evidence link(s)...", color = SilverMetallic.copy(alpha = 0.4f), fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                            focusedBorderColor = Color(0xFF34C759),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                            focusedTextColor = PremiumWhite,
                            unfocusedTextColor = PremiumWhite
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (pasteLinkInput.isNotBlank()) {
                                val splitUrls = pasteLinkInput
                                    .split(Regex("[\\r\\n\\s]+"))
                                    .map { it.trim().removeSuffix(",").removeSuffix(";") }
                                    .filter { it.isNotBlank() }

                                splitUrls.forEach { u ->
                                    val formatted = if (!u.startsWith("http://") && !u.startsWith("https://")) "https://$u" else u
                                    if (!evidenceLinks.contains(formatted)) {
                                        evidenceLinks.add(formatted)
                                    }
                                }
                                pasteLinkInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34C759), contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text("+ Add", fontWeight = FontWeight.Bold)
                    }
                }

                // List of added evidence links
                if (evidenceLinks.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        evidenceLinks.forEach { url ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Link, contentDescription = null, tint = Color(0xFF34C759), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = url,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PremiumWhite,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    IconButton(
                                        onClick = { evidenceLinks.remove(url) },
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = SilverMetallic.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Complete & Next Button
            Button(
                onClick = {
                    if (pasteLinkInput.isNotBlank()) {
                        val splitUrls = pasteLinkInput.split(Regex("[\\r\\n\\s]+")).map { it.trim() }.filter { it.isNotBlank() }
                        splitUrls.forEach { u ->
                            val formatted = if (!u.startsWith("http://") && !u.startsWith("https://")) "https://$u" else u
                            if (!evidenceLinks.contains(formatted)) evidenceLinks.add(formatted)
                        }
                    }
                    onCompleteAndNext(evidenceLinks.toList())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF34C759),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Complete & Next",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ================= FAILED EVIDENCE MODAL (BOTTOM SHEET) =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FailedEvidenceBottomSheet(
    link: Link,
    screenshots: List<Screenshot>,
    isProcessingScreenshots: Boolean,
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: (Screenshot) -> Unit,
    onCompleteAndNext: (reason: String, region: String?, otherDetails: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedReason by remember { mutableStateOf("PTA Blocked") }
    var selectedRegion by remember { mutableStateOf<String?>(null) }
    var otherDetails by remember { mutableStateOf("") }

    val failureReasons = listOf(
        "PTA Blocked",
        "Platform Blocked",
        "Low Profile",
        "Blasphemy",
        "No Evidence",
        "Other"
    )

    val regions = listOf(
        "Pakistan",
        "Global",
        "US",
        "UK",
        "India",
        "Other"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SilverMetallic.copy(alpha = 0.4f)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Why Failed?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF3B30)
                    )
                    Text(
                        text = "Select failure reason and optional region",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SilverMetallic)
                }
            }

            // Reason Chips
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SELECT REASON",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = SilverMetallic
                )

                // 2-column or wrapping chip grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    failureReasons.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { reason ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedReason = reason },
                                    color = if (selectedReason == reason) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, if (selectedReason == reason) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.08f))
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = reason,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selectedReason == reason) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (selectedReason == reason) Color.White else SilverMetallic,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // If "Other" selected, show optional text field
            if (selectedReason == "Other") {
                OutlinedTextField(
                    value = otherDetails,
                    onValueChange = { otherDetails = it },
                    placeholder = { Text("Specify failure reason...", color = SilverMetallic.copy(alpha = 0.4f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        focusedBorderColor = Color(0xFFFF3B30),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = PremiumWhite,
                        unfocusedTextColor = PremiumWhite
                    )
                )
            }

            // Region Chips (OPTIONAL)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "REGION (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = SilverMetallic
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(regions) { reg ->
                        val isSelected = selectedRegion == reg
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedRegion = if (isSelected) null else reg
                                },
                            color = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, if (isSelected) AccentBlue else Color.White.copy(alpha = 0.08f))
                        ) {
                            Text(
                                text = reg,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else SilverMetallic,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Screenshot Section (OPTIONAL)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCREENSHOT (OPTIONAL)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverMetallic
                    )

                    Button(
                        onClick = onAddScreenshot,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.1f),
                            contentColor = PremiumWhite
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Add Screenshot", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                if (screenshots.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(screenshots, key = { it.id }) { item ->
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            ) {
                                AsyncImage(
                                    model = File(item.filePath),
                                    contentDescription = "Screenshot",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { onDeleteScreenshot(item) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Complete & Next Button
            Button(
                onClick = {
                    onCompleteAndNext(selectedReason, selectedRegion, otherDetails)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF3B30),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Complete & Next",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ================= JUMP TO LINK MODAL (BOTTOM SHEET) =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JumpToLinkBottomSheet(
    links: List<Link>,
    currentIndex: Int,
    onSelectLink: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SilverMetallic.copy(alpha = 0.4f)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jump to Link (${links.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = PremiumWhite
                )

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SilverMetallic)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(links, key = { _, item -> item.id }) { index, item ->
                    val isCurrent = index == currentIndex
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectLink(index) },
                        color = if (isCurrent) AccentBlue.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, if (isCurrent) AccentBlue else Color.White.copy(alpha = 0.06f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCurrent) AccentBlue else SilverMetallic,
                                modifier = Modifier.width(36.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.mdfId,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PremiumWhite
                                )
                                Text(
                                    text = item.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMetallic.copy(alpha = 0.6f),
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            WorkflowStatusBadge(status = item.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkflowStatusBadge(status: String) {
    val (color, label) = when (status) {
        "WORKING" -> Color(0xFF34C759) to "WORKING"
        "NOT_WORKING" -> Color(0xFFFF3B30) to "FAILED"
        "OPENED" -> AccentBlue to "OPENED"
        else -> SilverMetallic.copy(alpha = 0.5f) to "PENDING"
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.sp
        )
    }
}
