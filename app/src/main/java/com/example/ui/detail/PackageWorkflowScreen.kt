package com.example.ui.detail

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
import com.example.data.entity.Task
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
    var showReportPreview by remember { mutableStateOf(false) }

    // Dedicated 4-Step Evidence Wizard State
    var showEvidenceWizard by remember { mutableStateOf(false) }
    var wizardInitialResult by remember { mutableStateOf<String?>("WORKING") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addScreenshots(context, uris)
        }
    }

    BackHandler {
        if (showEvidenceWizard) {
            showEvidenceWizard = false
        } else if (showWorkingSheet) {
            showWorkingSheet = false
        } else if (showFailedSheet) {
            showFailedSheet = false
        } else if (showJumpSheet) {
            showJumpSheet = false
        } else if (showReportPreview) {
            showReportPreview = false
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
                            onClick = { showReportPreview = true },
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
                                                if (!link.displayReason.isNullOrBlank()) {
                                                    Text("• Reason: ${link.displayReason}", style = MaterialTheme.typography.bodySmall, color = PremiumWhite, fontWeight = FontWeight.Medium)
                                                }
                                                if (!link.postUrl.isNullOrBlank()) {
                                                    val evidenceCount = link.postUrl.split("\n").filter { it.isNotBlank() }.size
                                                    Text("• Evidence links attached: $evidenceCount", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                                                }
                                            } else {
                                                Text("✕ Verified Failed", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF3B30), fontWeight = FontWeight.Bold)
                                                if (!link.displayReason.isNullOrBlank()) {
                                                    Text("• Reason: ${link.displayReason}", style = MaterialTheme.typography.bodySmall, color = PremiumWhite, fontWeight = FontWeight.Medium)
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
                                        onClick = {
                                            wizardInitialResult = "WORKING"
                                            showEvidenceWizard = true
                                        },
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
                                        onClick = {
                                            wizardInitialResult = "FAILED"
                                            showEvidenceWizard = true
                                        },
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

        // ================= FULL-SCREEN 4-STEP EVIDENCE WIZARD =================
        if (showEvidenceWizard && currentLink != null) {
            EvidenceWizardScreen(
                link = currentLink!!,
                task = task,
                currentIndex = currentIndex,
                totalLinks = links.size,
                screenshots = currentScreenshots,
                isProcessingScreenshots = isProcessingScreenshots,
                initialDraft = viewModel.getWizardDraft(currentLink!!.id),
                initialSelectedResult = wizardInitialResult,
                onSaveDraft = { draft ->
                    viewModel.saveWizardDraft(currentLink!!.id, draft)
                },
                onAddScreenshots = { uris ->
                    viewModel.addScreenshots(context, uris)
                },
                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
                onCompleteAndNext = { result, selectedReason, customExplanation, evidenceUrls, region ->
                    showEvidenceWizard = false
                    viewModel.completeAndNext(
                        result = result,
                        selectedReason = selectedReason,
                        customExplanation = customExplanation,
                        evidenceUrls = evidenceUrls,
                        region = region
                    )
                },
                onDismiss = { showEvidenceWizard = false }
            )
        }

        // ================= BOTTOM SHEET 1: WORKING FLOW =================
        if (showWorkingSheet && currentLink != null) {
            WorkingEvidenceBottomSheet(
                link = currentLink!!,
                screenshots = currentScreenshots,
                isProcessingScreenshots = isProcessingScreenshots,
                initialDraft = viewModel.getWorkingDraft(currentLink!!.id),
                onSaveDraft = { reason, urls ->
                    viewModel.saveWorkingDraft(currentLink!!.id, reason, urls)
                },
                onAddScreenshot = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
                onCompleteAndNext = { workingReason, evidenceUrls ->
                    showWorkingSheet = false
                    viewModel.markWorkingAndNext(workingReason, evidenceUrls, currentLink?.category)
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
                initialDraft = viewModel.getFailedDraft(currentLink!!.id),
                onSaveDraft = { chip, text, reg ->
                    viewModel.saveFailedDraft(currentLink!!.id, chip, text, reg)
                },
                onAddScreenshot = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                onDeleteScreenshot = { viewModel.deleteScreenshot(it) },
                onCompleteAndNext = { reason, region, customExplanation ->
                    showFailedSheet = false
                    viewModel.markFailedAndNext(reason, region, customExplanation)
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

        // ================= BOTTOM SHEET 4: REPORT PREVIEW BEFORE EXPORT =================
        if (showReportPreview && task != null) {
            ReportPreviewBottomSheet(
                task = task!!,
                allLinks = links,
                onExportZip = { customUserName ->
                    showReportPreview = false
                    viewModel.startExport(context, customUserName)
                },
                onDismiss = { showReportPreview = false }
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
                                text = exportState.statusMessage.ifBlank { "Packing evidence and report.pdf..." },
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

        // ================= EXPORT COMPLETE POPUP (Requirement 9) =================
        if (exportState.isSuccess) {
            ExportCompletePopup(
                exportState = exportState,
                task = task,
                onLocateZip = { openZipFile(context, exportState.zipPath) },
                onShareZip = { shareZipFile(context, exportState.zipPath) },
                onKeepData = { viewModel.keepExportedData() },
                onRemoveData = { viewModel.removeExportedLinks(exportState.exportedLinkIds) }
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
    initialDraft: PackageWorkflowViewModel.WorkingDraft? = null,
    onSaveDraft: (reason: String, urls: List<String>) -> Unit = { _, _ -> },
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: (Screenshot) -> Unit,
    onCompleteAndNext: (workingReason: String, evidenceUrls: List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val existingLinks = remember(link) {
        if (initialDraft != null && initialDraft.links.isNotEmpty()) {
            initialDraft.links
        } else {
            link.postUrl?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        }
    }
    val evidenceLinks = remember { mutableStateListOf<String>().apply { addAll(existingLinks) } }
    var pasteLinkInput by remember { mutableStateOf("") }

    var workingReason by remember(link) {
        mutableStateOf(initialDraft?.reason?.takeIf { it.isNotBlank() } ?: link.workingReason ?: link.notes ?: "")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Auto-save draft on every change
    LaunchedEffect(workingReason, evidenceLinks.toList()) {
        onSaveDraft(workingReason, evidenceLinks.toList())
    }

    val quickReasonChips = listOf(
        "Link is working properly and opens successfully.",
        "Page is active and verified.",
        "Content is accessible and valid evidence found.",
        "Account active and post accessible."
    )

    fun executeSubmit() {
        val trimmed = workingReason.trim()
        if (trimmed.isEmpty()) {
            validationError = "Please provide a reason before saving this result."
            return
        }
        if (pasteLinkInput.isNotBlank()) {
            val splitUrls = pasteLinkInput.split(Regex("[\\r\\n\\s]+")).map { it.trim() }.filter { it.isNotBlank() }
            splitUrls.forEach { u ->
                val formatted = if (!u.startsWith("http://") && !u.startsWith("https://")) "https://$u" else u
                if (!evidenceLinks.contains(formatted)) evidenceLinks.add(formatted)
            }
        }
        onCompleteAndNext(trimmed, evidenceLinks.toList())
    }

    ModalBottomSheet(
        onDismissRequest = {
            onSaveDraft(workingReason, evidenceLinks.toList())
            onDismiss()
        },
        containerColor = Color(0xF0181A20),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SilverMetallic.copy(alpha = 0.45f)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // ================= STICKY TOP LIQUID GLASS HEADER =================
            Surface(
                color = Color(0xCC1A1C24),
                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Close button + Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                onSaveDraft(workingReason, evidenceLinks.toList())
                                onDismiss()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = SilverMetallic, modifier = Modifier.size(18.dp))
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF34C759), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Working Evidence",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF34C759)
                                )
                            }
                            Text(
                                text = "Auto-saved draft",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverMetallic.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // MANDATORY: Complete & Next Button moved to TOP-RIGHT
                    Button(
                        onClick = { executeSubmit() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF34C759),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = "Complete & Next",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // ================= SCROLLABLE CONTENT AREA =================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Validation Error Banner (if any)
                if (validationError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0x33FF3B30),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFF3B30).copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFFF3B30), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = validationError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF453A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1. REASON BOX (MANDATORY REQUIREMENT: "Why did you select WORKING?")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Why did you select WORKING?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PremiumWhite
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*",
                                color = Color(0xFFFF3B30),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = "A reason is required before saving this result.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMetallic.copy(alpha = 0.65f),
                            fontSize = 12.sp
                        )

                        // Quick suggestions chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickReasonChips) { chip ->
                                val isSelected = workingReason == chip
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            workingReason = chip
                                            validationError = null
                                        },
                                    color = if (isSelected) Color(0xFF34C759).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF34C759) else Color.White.copy(alpha = 0.12f))
                                ) {
                                    Text(
                                        text = chip,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF34C759) else SilverMetallic,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // Text input / textarea
                        OutlinedTextField(
                            value = workingReason,
                            onValueChange = {
                                workingReason = it
                                if (it.trim().isNotBlank()) {
                                    validationError = null
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "e.g. Link is working properly and opens successfully.",
                                    color = SilverMetallic.copy(alpha = 0.4f),
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 90.dp),
                            shape = RoundedCornerShape(14.dp),
                            isError = validationError != null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Black.copy(alpha = 0.35f),
                                unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
                                focusedBorderColor = Color(0xFF34C759),
                                unfocusedBorderColor = if (validationError != null) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.12f),
                                focusedTextColor = PremiumWhite,
                                unfocusedTextColor = PremiumWhite
                            )
                        )
                    }
                }

                // 2. Screenshots Section
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                                    containerColor = Color.White.copy(alpha = 0.12f),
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
                                modifier = Modifier.padding(vertical = 4.dp)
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
                                            .size(90.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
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
                                                .background(Color.Black.copy(alpha = 0.75f), CircleShape)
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
                                    .height(64.dp)
                                    .clickable(onClick = onAddScreenshot),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.03f),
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
                }

                // 3. Evidence Links Section
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                                    focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                                    focusedBorderColor = Color(0xFF34C759),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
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
                                modifier = Modifier.height(52.dp)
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
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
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
                }

                Spacer(modifier = Modifier.height(12.dp))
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
    initialDraft: PackageWorkflowViewModel.FailedDraft? = null,
    onSaveDraft: (mainChip: String, customText: String, region: String?) -> Unit = { _, _, _ -> },
    onAddScreenshot: () -> Unit,
    onDeleteScreenshot: (Screenshot) -> Unit,
    onCompleteAndNext: (reason: String, region: String?, customExplanation: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedReasonChip by remember(link) {
        mutableStateOf(initialDraft?.mainChip ?: "Link is not opening")
    }
    var failureReasonText by remember(link) {
        mutableStateOf(initialDraft?.customText?.takeIf { it.isNotBlank() } ?: link.notWorkingReason ?: "Link is not opening")
    }
    var selectedRegion by remember(link) {
        mutableStateOf(initialDraft?.region)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Auto-save draft on changes
    LaunchedEffect(selectedReasonChip, failureReasonText, selectedRegion) {
        onSaveDraft(selectedReasonChip, failureReasonText, selectedRegion)
    }

    val failureReasons = listOf(
        "Link is not opening",
        "Page unavailable",
        "Invalid URL",
        "Account not found",
        "Access blocked",
        "PTA Blocked",
        "Platform Blocked",
        "Low Profile",
        "Blasphemy",
        "No Evidence",
        "Other reason"
    )

    val regions = listOf(
        "Pakistan",
        "Global",
        "US",
        "UK",
        "India",
        "Other"
    )

    fun executeSubmit() {
        val trimmed = failureReasonText.trim()
        if (trimmed.isEmpty()) {
            validationError = "Please provide a reason before saving this result."
            return
        }
        onCompleteAndNext(selectedReasonChip, selectedRegion, trimmed)
    }

    ModalBottomSheet(
        onDismissRequest = {
            onSaveDraft(selectedReasonChip, failureReasonText, selectedRegion)
            onDismiss()
        },
        containerColor = Color(0xF0181A20),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SilverMetallic.copy(alpha = 0.45f)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // ================= STICKY TOP LIQUID GLASS HEADER =================
            Surface(
                color = Color(0xCC1A1C24),
                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Close button + Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                onSaveDraft(selectedReasonChip, failureReasonText, selectedRegion)
                                onDismiss()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = SilverMetallic, modifier = Modifier.size(18.dp))
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFFFF3B30), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Why Failed?",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFF3B30)
                                )
                            }
                            Text(
                                text = "Auto-saved draft",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverMetallic.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // MANDATORY: Complete & Next Button moved to TOP-RIGHT
                    Button(
                        onClick = { executeSubmit() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF3B30),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = "Complete & Next",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // ================= SCROLLABLE CONTENT AREA =================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Validation Error Banner (if any)
                if (validationError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0x33FF3B30),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFF3B30).copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFFF3B30), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = validationError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF453A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1. REASON BOX (MANDATORY REQUIREMENT: "Why did you select FAILED?")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Why did you select FAILED?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PremiumWhite
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*",
                                color = Color(0xFFFF3B30),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = "A reason is required before saving this result.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMetallic.copy(alpha = 0.65f),
                            fontSize = 12.sp
                        )

                        // Reason Selection Chips
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            failureReasons.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowItems.forEach { reason ->
                                        val isSelected = selectedReasonChip == reason
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    selectedReasonChip = reason
                                                    failureReasonText = reason
                                                    validationError = null
                                                },
                                            color = if (isSelected) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(1.dp, if (isSelected) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.1f))
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = reason,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = if (isSelected) Color.White else SilverMetallic,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    if (rowItems.size < 3) {
                                        Spacer(modifier = Modifier.weight((3 - rowItems.size).toFloat()))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Textarea for failure explanation
                        OutlinedTextField(
                            value = failureReasonText,
                            onValueChange = {
                                failureReasonText = it
                                if (it.trim().isNotBlank()) {
                                    validationError = null
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "Enter failure reason (e.g. Link is not opening, PTA Blocked, etc.)",
                                    color = SilverMetallic.copy(alpha = 0.4f),
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 90.dp),
                            shape = RoundedCornerShape(14.dp),
                            isError = validationError != null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Black.copy(alpha = 0.35f),
                                unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
                                focusedBorderColor = Color(0xFFFF3B30),
                                unfocusedBorderColor = if (validationError != null) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.12f),
                                focusedTextColor = PremiumWhite,
                                unfocusedTextColor = PremiumWhite
                            )
                        )
                    }
                }

                // 2. Region Chips (OPTIONAL)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                                    color = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, if (isSelected) AccentBlue else Color.White.copy(alpha = 0.1f))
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
                }

                // 3. Screenshot Section (OPTIONAL)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                                    containerColor = Color.White.copy(alpha = 0.12f),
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
                                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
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
                                                .background(Color.Black.copy(alpha = 0.75f), CircleShape)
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
                }

                Spacer(modifier = Modifier.height(12.dp))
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
                                if (!item.displayReason.isNullOrBlank()) {
                                    Text(
                                        text = "Reason: ${item.displayReason}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item.status == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30),
                                        maxLines = 1,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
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

// ================= BOTTOM SHEET 4: REPORT PREVIEW BEFORE EXPORT (Requirement 8) =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPreviewBottomSheet(
    task: Task,
    allLinks: List<Link>,
    onExportZip: (customUserName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE) }
    var userNameInput by remember {
        mutableStateOf(prefs.getString("operator_name", "Analyst 01") ?: "Analyst 01")
    }
    val completedLinks = remember(allLinks) {
        allLinks.filter { it.status == "WORKING" || it.status == "NOT_WORKING" }
    }
    val workingCount = completedLinks.count { it.status == "WORKING" }
    val failedCount = completedLinks.count { it.status == "NOT_WORKING" }
    val pendingCount = allLinks.count { it.status == "PENDING" || it.status == "OPENED" }
    val totalCount = allLinks.size
    val successRate = if (completedLinks.isNotEmpty()) (workingCount * 100) / completedLinks.size else 0

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val exportDateStr = remember { dateFormat.format(Date()) }

    val platforms = remember(allLinks) {
        allLinks.map { it.platform }.distinct().filter { it.isNotBlank() }
    }
    val platformText = if (platforms.isEmpty()) "Multi-Platform" else platforms.joinToString(", ")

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Report Preview",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumWhite
                    )
                    Text(
                        text = "Review report.pdf and package export data",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SilverMetallic)
                }
            }

            // PDF Included Notice Badge
            Surface(
                color = AccentBlue.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "report.pdf Included in Archive",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PremiumWhite
                        )
                        Text(
                            text = "Generated from final verified data and placed at the root of the ZIP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMetallic
                        )
                    }
                }
            }

            // User & Batch Information Card
            Surface(
                color = Color.White.copy(alpha = 0.04f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "REPORT METADATA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverMetallic
                    )

                    // User name field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("User / Analyst:", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        OutlinedTextField(
                            value = userNameInput,
                            onValueChange = {
                                userNameInput = it
                                prefs.edit().putString("operator_name", it).apply()
                            },
                            singleLine = true,
                            modifier = Modifier.width(170.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PremiumWhite,
                                unfocusedTextColor = PremiumWhite,
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                            ),
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Batch Name:", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text(task.taskName, style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Platform(s):", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text(platformText, style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Export Date:", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text(exportDateStr, style = MaterialTheme.typography.bodyMedium, color = PremiumWhite)
                    }
                }
            }

            // Summary Statistics Grid
            Surface(
                color = Color.White.copy(alpha = 0.04f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "EXPORT SUMMARY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverMetallic
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ReportSummaryItem(label = "Total", value = "$totalCount", color = PremiumWhite)
                        ReportSummaryItem(label = "To Export", value = "${completedLinks.size}", color = AccentBlue)
                        ReportSummaryItem(label = "Working", value = "$workingCount", color = Color(0xFF34C759))
                        ReportSummaryItem(label = "Failed", value = "$failedCount", color = Color(0xFFFF3B30))
                        ReportSummaryItem(label = "Success Rate", value = "$successRate%", color = Color(0xFF34C759))
                    }
                }
            }

            // Detailed Links List Preview with Status and Reasons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "LINKS TO BE EXPORTED (${completedLinks.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = SilverMetallic
                )

                if (completedLinks.isEmpty()) {
                    Text(
                        text = "No completed links yet. Mark links as WORKING or FAILED to export.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(completedLinks, key = { it.id }) { link ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.03f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${link.mdfId} • ${link.platform}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PremiumWhite
                                        )
                                        WorkflowStatusBadge(status = link.status)
                                    }

                                    Text(
                                        text = link.url,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverMetallic.copy(alpha = 0.7f),
                                        maxLines = 1
                                    )

                                    if (!link.displayReason.isNullOrBlank()) {
                                        Text(
                                            text = "Reason: ${link.displayReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (link.status == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Action Buttons: Close & Export ZIP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onExportZip(userNameInput) },
                    enabled = completedLinks.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        contentColor = Color.White,
                        disabledContainerColor = Color.White.copy(alpha = 0.08f),
                        disabledContentColor = SilverMetallic.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(56.dp)
                ) {
                    Icon(Icons.Default.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export ZIP", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun ReportSummaryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SilverMetallic, fontSize = 10.sp)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
    }
}

// ================= EXPORT COMPLETE POPUP (Requirement 9) =================
@Composable
fun ExportCompletePopup(
    exportState: ExportUiState,
    task: Task?,
    onLocateZip: () -> Unit,
    onShareZip: () -> Unit,
    onKeepData: () -> Unit,
    onRemoveData: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onKeepData,
        containerColor = Color(0xFF1C1C1E),
        titleContentColor = PremiumWhite,
        textContentColor = SilverMetallic,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF34C759),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Export Complete ✓",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Your ZIP file has been successfully created.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverMetallic
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // ZIP File Name
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderZip, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = exportState.zipFileName.ifBlank { "MF_Evidence_${task?.taskName ?: "export"}.zip" },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = PremiumWhite
                            )
                        }

                        // File Size
                        if (exportState.zipSizeFormatted.isNotBlank()) {
                            Text(
                                text = "• File Size: ${exportState.zipSizeFormatted}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMetallic
                            )
                        }

                        Text(
                            text = "• ${exportState.linksExported} links & ${exportState.screenshotsExported} screenshots archived",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMetallic
                        )

                        // Report Included Confirmation Badge
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF34C759).copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Color(0xFF34C759).copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF34C759), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "report.pdf included in ZIP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF34C759)
                                )
                            }
                        }
                    }
                }

                // Locate ZIP / Open / Share Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLocateZip,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Locate ZIP", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onShareZip,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumWhite),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share ZIP", fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Would you like to clear exported items from this package?",
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverMetallic.copy(alpha = 0.7f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onRemoveData,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30), contentColor = Color.White),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Export & Remove", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onKeepData,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = PremiumWhite),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Keep Data", fontWeight = FontWeight.Bold)
            }
        }
    )
}

// Helper methods for opening & sharing exported ZIP
private fun openZipFile(context: Context, zipPath: String) {
    if (zipPath.isBlank()) {
        Toast.makeText(context, "Archive saved in storage folder", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val uri = if (zipPath.startsWith("content://")) {
            Uri.parse(zipPath)
        } else {
            val file = File(zipPath)
            FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/zip")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open ZIP Archive"))
    } catch (e: Exception) {
        val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clip.setPrimaryClip(ClipData.newPlainText("ZIP Path", zipPath))
        Toast.makeText(context, "ZIP location copied to clipboard", Toast.LENGTH_LONG).show()
    }
}

private fun shareZipFile(context: Context, zipPath: String) {
    if (zipPath.isBlank()) return
    try {
        val uri = if (zipPath.startsWith("content://")) {
            Uri.parse(zipPath)
        } else {
            val file = File(zipPath)
            FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Evidence ZIP"))
    } catch (e: Exception) {
        Toast.makeText(context, "ZIP saved at: $zipPath", Toast.LENGTH_LONG).show()
    }
}
