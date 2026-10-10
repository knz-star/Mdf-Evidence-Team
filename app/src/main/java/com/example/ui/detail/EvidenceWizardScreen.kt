package com.example.ui.detail

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.entity.Link
import com.example.data.entity.Screenshot
import com.example.data.entity.Task
import com.example.ui.components.AlMudafioonBrand
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.EvidenceTemplate
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.ThemePreferences
import java.io.File

/**
 * Full-screen, mobile-first 4-step Evidence Wizard for MF Links Panel.
 *
 * User Journey:
 * CURRENT LINK
 *   ↓
 * STEP 1 — SELECT RESULT (WORKING / FAILED)
 *   ↓
 * STEP 2 — EXPLAIN RESULT (Quick Chips + Textarea)
 *   ↓
 * STEP 3 — ADD EVIDENCE (Screenshots + Evidence Links + Region)
 *   ↓
 * STEP 4 — REVIEW SUBMISSION (Summary + Edit Buttons + Complete & Next)
 *   ↓
 * COMPLETE & NEXT → NEXT PENDING LINK
 */
@Composable
fun EvidenceWizardScreen(
    link: Link,
    task: Task?,
    currentIndex: Int,
    totalLinks: Int,
    screenshots: List<Screenshot>,
    isProcessingScreenshots: Boolean,
    initialDraft: PackageWorkflowViewModel.LinkWizardDraft?,
    initialSelectedResult: String? = null,
    onSaveDraft: (PackageWorkflowViewModel.LinkWizardDraft) -> Unit,
    onAddScreenshots: (List<android.net.Uri>) -> Unit,
    onDeleteScreenshot: (Screenshot) -> Unit,
    onCompleteAndNext: (result: String, selectedReason: String, customExplanation: String, evidenceUrls: List<String>, region: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // Current Wizard Step: 1 = Select Result, 2 = Explain, 3 = Evidence, 4 = Review
    val startStep = remember(link.id) {
        if (initialDraft != null && initialDraft.result != null) {
            initialDraft.step.coerceIn(1, 4)
        } else if (initialSelectedResult != null) {
            2 // Jump straight to step 2 if user already clicked WORKING / FAILED card
        } else {
            1
        }
    }
    var currentStep by remember(link.id) { mutableIntStateOf(startStep) }

    // State preserved across steps and auto-saved to draft
    var selectedResult by remember(link.id) {
        mutableStateOf(initialDraft?.result ?: initialSelectedResult ?: link.status.takeIf { it == "WORKING" || it == "NOT_WORKING" } ?: "WORKING")
    }

    var selectedReasonChip by remember(link.id) {
        mutableStateOf(
            initialDraft?.selectedReason?.takeIf { it.isNotBlank() }
                ?: if (selectedResult == "WORKING") "Link is working properly and opens successfully." else "Link is not opening"
        )
    }

    var explanationText by remember(link.id) {
        mutableStateOf(
            initialDraft?.customExplanation?.takeIf { it.isNotBlank() }
                ?: if (selectedResult == "WORKING") (link.workingReason ?: link.notes ?: "") else (link.notWorkingReason ?: "")
        )
    }

    val existingLinks = remember(link.id) {
        if (initialDraft != null && initialDraft.evidenceUrls.isNotEmpty()) {
            initialDraft.evidenceUrls
        } else {
            link.postUrl?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        }
    }
    val evidenceLinks = remember(link.id) { mutableStateListOf<String>().apply { addAll(existingLinks) } }

    var selectedRegion by remember(link.id) {
        mutableStateOf(initialDraft?.region)
    }

    var stepValidationError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val tokens = LocalGlassTokens.current

    // Auto-save draft on state change
    LaunchedEffect(currentStep, selectedResult, selectedReasonChip, explanationText, evidenceLinks.toList(), selectedRegion) {
        onSaveDraft(
            PackageWorkflowViewModel.LinkWizardDraft(
                result = selectedResult,
                selectedReason = selectedReasonChip,
                customExplanation = explanationText,
                evidenceUrls = evidenceLinks.toList(),
                region = selectedRegion,
                step = currentStep
            )
        )
    }

    // Photo picker for step 3
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddScreenshots(uris)
        }
    }

    // Intercept back navigation
    BackHandler {
        if (currentStep > 1) {
            currentStep -= 1
            stepValidationError = null
        } else {
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ================= STICKY TOP WIZARD HEADER =================
            Surface(
                color = tokens.glassChromeFill,
                border = BorderStroke(0.5.dp, tokens.glassChromeBorder),
                shadowElevation = if (tokens.isDark) 6.dp else 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Back / Close action
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (currentStep > 1) {
                                        currentStep -= 1
                                        stepValidationError = null
                                    } else {
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                            ) {
                                Icon(
                                    imageVector = if (currentStep > 1) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Close,
                                    contentDescription = if (currentStep > 1) "Back" else "Close",
                                    tint = SilverMetallic,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = when (currentStep) {
                                        1 -> "Select Result"
                                        2 -> "Explain Result"
                                        3 -> "Add Evidence"
                                        4 -> "Review Submission"
                                        else -> "Evidence Wizard"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PremiumWhite
                                )
                                Text(
                                    text = "Link ${currentIndex + 1} of $totalLinks • Auto-saved",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SilverMetallic.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Top-Right Step Badge
                        Surface(
                            color = when (selectedResult) {
                                "WORKING" -> Color(0xFF34C759).copy(alpha = 0.18f)
                                else -> Color(0xFFFF3B30).copy(alpha = 0.18f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                when (selectedResult) {
                                    "WORKING" -> Color(0xFF34C759).copy(alpha = 0.4f)
                                    else -> Color(0xFFFF3B30).copy(alpha = 0.4f)
                                }
                            )
                        ) {
                            Text(
                                text = "STEP $currentStep OF 4",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = when (selectedResult) {
                                    "WORKING" -> Color(0xFF34C759)
                                    else -> Color(0xFFFF3B30)
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4-Step Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 1..4) {
                            val isActive = i <= currentStep
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (isActive) {
                                            if (selectedResult == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30)
                                        } else {
                                            Color.White.copy(alpha = 0.12f)
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            // ================= SCROLLABLE STEP BODY =================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Validation error banner if any
                if (stepValidationError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0x33FF3B30),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFFF3B30).copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFFF3B30), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stepValidationError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF453A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Step routing
                when (currentStep) {
                    1 -> Step1SelectResult(
                        link = link,
                        task = task,
                        currentIndex = currentIndex,
                        totalLinks = totalLinks,
                        selectedResult = selectedResult,
                        onSelectResult = { res ->
                            selectedResult = res
                            if (res == "WORKING") {
                                if (selectedReasonChip == "Link is not opening" || selectedReasonChip.isBlank()) {
                                    selectedReasonChip = "Link is working properly and opens successfully."
                                }
                            } else {
                                if (selectedReasonChip == "Link is working properly and opens successfully." || selectedReasonChip.isBlank()) {
                                    selectedReasonChip = "Link is not opening"
                                }
                            }
                            stepValidationError = null
                            currentStep = 2
                        }
                    )
                    2 -> Step2ExplainResult(
                        selectedResult = selectedResult,
                        selectedReasonChip = selectedReasonChip,
                        onSelectReasonChip = { chip ->
                            selectedReasonChip = chip
                            if (explanationText.isBlank()) {
                                explanationText = chip
                            }
                            stepValidationError = null
                        },
                        explanationText = explanationText,
                        onExplanationChange = {
                            explanationText = it
                            stepValidationError = null
                        }
                    )
                    3 -> Step3AddEvidence(
                        screenshots = screenshots,
                        isProcessingScreenshots = isProcessingScreenshots,
                        evidenceLinks = evidenceLinks,
                        selectedRegion = selectedRegion,
                        onAddScreenshotClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onDeleteScreenshot = onDeleteScreenshot,
                        onRegionSelect = { selectedRegion = it }
                    )
                    4 -> Step4ReviewSubmission(
                        link = link,
                        selectedResult = selectedResult,
                        selectedReason = selectedReasonChip,
                        explanation = explanationText,
                        screenshots = screenshots,
                        evidenceLinks = evidenceLinks,
                        region = selectedRegion,
                        onEditStep = { stepToEdit ->
                            currentStep = stepToEdit
                            stepValidationError = null
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Subtle watermark inside content
                AlMudafioonBrand(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    alpha = 0.35f,
                    showPrefix = true
                )
            }

            // ================= STICKY BOTTOM NAVIGATION BAR =================
            Surface(
                color = tokens.glassChromeFill,
                border = BorderStroke(0.5.dp, tokens.glassChromeBorder),
                shadowElevation = if (tokens.isDark) 8.dp else 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = {
                                currentStep -= 1
                                stepValidationError = null
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SilverMetallic),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SilverMetallic),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Primary Forward Button
                    when (currentStep) {
                        1 -> {
                            Button(
                                onClick = {
                                    currentStep = 2
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedResult == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Text("Continue", fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                        2 -> {
                            Button(
                                onClick = {
                                    val trimmed = explanationText.trim().ifEmpty { selectedReasonChip.trim() }
                                    if (trimmed.isEmpty()) {
                                        stepValidationError = "Please provide an explanation or select a reason."
                                    } else {
                                        stepValidationError = null
                                        currentStep = 3
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedResult == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Text("Continue to Evidence", fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                        3 -> {
                            Button(
                                onClick = {
                                    stepValidationError = null
                                    currentStep = 4
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedResult == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Text("Review Submission", fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                        4 -> {
                            Button(
                                onClick = {
                                    if (isSubmitting) return@Button
                                    val finalReason = selectedReasonChip.trim().ifEmpty { "Verified" }
                                    val finalExplanation = explanationText.trim().ifEmpty { finalReason }
                                    isSubmitting = true
                                    onCompleteAndNext(
                                        selectedResult,
                                        finalReason,
                                        finalExplanation,
                                        evidenceLinks.toList(),
                                        selectedRegion
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedResult == "WORKING") Color(0xFF34C759) else Color(0xFFFF3B30),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("✓ Complete & Next", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= STEP 1: SELECT RESULT =================
@Composable
private fun Step1SelectResult(
    link: Link,
    task: Task?,
    currentIndex: Int,
    totalLinks: Int,
    selectedResult: String,
    onSelectResult: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Current Link Info Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LINK VERIFICATION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentBlue,
                        letterSpacing = 1.sp
                    )

                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Link ${currentIndex + 1} of $totalLinks",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SilverMetallic,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = link.url,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = PremiumWhite,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!link.category.isNullOrBlank()) {
                        Surface(
                            color = AccentBlue.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = link.category ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (task != null) {
                        Text(
                            text = "Batch: ${task.taskName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SilverMetallic.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Text(
            text = "Select link status:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = PremiumWhite
        )

        // WORKING CARD
        val isWorkingSelected = selectedResult == "WORKING"
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable { onSelectResult("WORKING") },
            color = if (isWorkingSelected) Color(0xFF34C759).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
            border = BorderStroke(
                if (isWorkingSelected) 2.dp else 0.5.dp,
                if (isWorkingSelected) Color(0xFF34C759) else Color.White.copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = Color(0xFF34C759).copy(alpha = 0.25f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF34C759),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WORKING",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF34C759)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The link opens successfully and works as expected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.8f),
                        lineHeight = 18.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = if (isWorkingSelected) Color(0xFF34C759) else SilverMetallic.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // FAILED CARD
        val isFailedSelected = selectedResult == "FAILED"
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable { onSelectResult("FAILED") },
            color = if (isFailedSelected) Color(0xFFFF3B30).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
            border = BorderStroke(
                if (isFailedSelected) 2.dp else 0.5.dp,
                if (isFailedSelected) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = Color(0xFFFF3B30).copy(alpha = 0.25f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            tint = Color(0xFFFF3B30),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FAILED",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF3B30)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The link does not work or has an issue that needs to be reported.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.8f),
                        lineHeight = 18.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = if (isFailedSelected) Color(0xFFFF3B30) else SilverMetallic.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ================= STEP 2: EXPLAIN RESULT =================
@Composable
private fun Step2ExplainResult(
    selectedResult: String,
    selectedReasonChip: String,
    onSelectReasonChip: (String) -> Unit,
    explanationText: String,
    onExplanationChange: (String) -> Unit
) {
    val isWorking = selectedResult == "WORKING"

    val chips = if (isWorking) {
        listOf(
            "Link is working properly and opens successfully.",
            "Page is active and verified.",
            "Content is accessible and valid evidence found.",
            "Account active and post accessible."
        )
    } else {
        listOf(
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
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Status indicator
        Surface(
            color = if (isWorking) Color(0xFF34C759).copy(alpha = 0.15f) else Color(0xFFFF3B30).copy(alpha = 0.15f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (isWorking) Color(0xFF34C759).copy(alpha = 0.3f) else Color(0xFFFF3B30).copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isWorking) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (isWorking) Color(0xFF34C759) else Color(0xFFFF3B30),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isWorking) "Result: WORKING" else "Result: FAILED",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isWorking) Color(0xFF34C759) else Color(0xFFFF3B30)
                )
            }
        }

        // Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (isWorking) "Why is this link working?" else "Why did this link fail?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumWhite
            )
            Text(
                text = if (isWorking) "Choose a reason or explain it in your own words." else "Choose the closest reason or explain the issue.",
                style = MaterialTheme.typography.bodySmall,
                color = SilverMetallic.copy(alpha = 0.7f)
            )
        }

        // Predefined suggested reasons
        Text(
            text = "Select reason:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = SilverMetallic
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(chips) { chip ->
                val isSelected = selectedReasonChip == chip
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectReasonChip(chip) },
                    color = if (isSelected) {
                        if (isWorking) Color(0xFF34C759).copy(alpha = 0.25f) else Color(0xFFFF3B30).copy(alpha = 0.25f)
                    } else {
                        Color.White.copy(alpha = 0.05f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) {
                            if (isWorking) Color(0xFF34C759) else Color(0xFFFF3B30)
                        } else {
                            Color.White.copy(alpha = 0.12f)
                        }
                    )
                ) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) PremiumWhite else SilverMetallic,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Your Explanation Textarea
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Your Explanation",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PremiumWhite
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "*", color = Color(0xFFFF3B30), fontWeight = FontWeight.Bold)
            }

            OutlinedTextField(
                value = explanationText,
                onValueChange = onExplanationChange,
                placeholder = {
                    Text(
                        if (isWorking) "Explain why this link is working..." else "Explain why this link failed...",
                        color = SilverMetallic.copy(alpha = 0.4f),
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isWorking) Color(0xFF34C759) else Color(0xFFFF3B30),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedTextColor = PremiumWhite,
                    unfocusedTextColor = PremiumWhite,
                    cursorColor = if (isWorking) Color(0xFF34C759) else Color(0xFFFF3B30)
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp)
            )
        }
    }
}

// ================= STEP 3: ADD EVIDENCE =================
@Composable
private fun Step3AddEvidence(
    screenshots: List<Screenshot>,
    isProcessingScreenshots: Boolean,
    evidenceLinks: androidx.compose.runtime.snapshots.SnapshotStateList<String>,
    selectedRegion: String?,
    onAddScreenshotClick: () -> Unit,
    onDeleteScreenshot: (Screenshot) -> Unit,
    onRegionSelect: (String?) -> Unit
) {
    var pasteLinkInput by remember { mutableStateOf("") }
    val regions = listOf("Pakistan", "Global", "US", "UK", "India", "Other")

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Description
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Add Evidence",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumWhite
            )
            Text(
                text = "Add supporting information for this specific link (screenshots, URLs, region).",
                style = MaterialTheme.typography.bodySmall,
                color = SilverMetallic.copy(alpha = 0.7f)
            )
        }

        // SECTION A: SCREENSHOTS
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White.copy(alpha = 0.04f),
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Screenshots (${screenshots.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PremiumWhite
                        )
                        Text(
                            text = "Attach visual proof if needed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMetallic.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = onAddScreenshotClick,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Add Screenshot", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (isProcessingScreenshots) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AccentBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Processing screenshot...", style = MaterialTheme.typography.bodySmall, color = SilverMetallic)
                    }
                }

                if (screenshots.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(screenshots) { sc ->
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.4f))
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(File(sc.filePath))
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Screenshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                IconButton(
                                    onClick = { onDeleteScreenshot(sc) },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .align(Alignment.TopEnd)
                                        .background(Color.Black.copy(alpha = 0.75f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION B: EVIDENCE LINKS
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White.copy(alpha = 0.04f),
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "Evidence Links (${evidenceLinks.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PremiumWhite
                    )
                    Text(
                        text = "Add supporting URLs related to this link.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pasteLinkInput,
                        onValueChange = { pasteLinkInput = it },
                        placeholder = { Text("Paste evidence link...", color = SilverMetallic.copy(alpha = 0.4f), fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedTextColor = PremiumWhite,
                            unfocusedTextColor = PremiumWhite
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (pasteLinkInput.isNotBlank()) {
                                val splitUrls = pasteLinkInput.split(Regex("[\\r\\n\\s]+")).map { it.trim() }.filter { it.isNotBlank() }
                                splitUrls.forEach { u ->
                                    val formatted = if (!u.startsWith("http://") && !u.startsWith("https://")) "https://$u" else u
                                    if (!evidenceLinks.contains(formatted)) {
                                        evidenceLinks.add(formatted)
                                    }
                                }
                                pasteLinkInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("+ Add", fontWeight = FontWeight.Bold)
                    }
                }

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
                                    Icon(Icons.Default.Link, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = url,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PremiumWhite,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(
                                        onClick = { evidenceLinks.remove(url) },
                                        modifier = Modifier.size(24.dp)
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

        // SECTION C: REGION SELECTION
        Surface(
            shape = RoundedCornerShape(18.dp),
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
                        text = "Region (Optional)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PremiumWhite
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(regions) { reg ->
                        val isSelected = selectedRegion == reg
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onRegionSelect(if (isSelected) null else reg)
                                },
                            color = if (isSelected) AccentBlue.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) AccentBlue else Color.White.copy(alpha = 0.12f)
                            )
                        ) {
                            Text(
                                text = reg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) PremiumWhite else SilverMetallic,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================= STEP 4: REVIEW SUBMISSION =================
@Composable
private fun Step4ReviewSubmission(
    link: Link,
    selectedResult: String,
    selectedReason: String,
    explanation: String,
    screenshots: List<Screenshot>,
    evidenceLinks: List<String>,
    region: String?,
    onEditStep: (Int) -> Unit
) {
    val isWorking = selectedResult == "WORKING"

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Heading
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Review Your Submission",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumWhite
            )
            Text(
                text = "Check your information before completing this link.",
                style = MaterialTheme.typography.bodySmall,
                color = SilverMetallic.copy(alpha = 0.7f)
            )
        }

        // Summary Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Section 1: Link & Result
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TARGET LINK", style = MaterialTheme.typography.labelSmall, color = SilverMetallic, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(link.url, style = MaterialTheme.typography.bodyMedium, color = PremiumWhite, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    TextButton(onClick = { onEditStep(1) }) {
                        Text("Edit", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Section 2: Selected Result
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Result", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                    Surface(
                        color = if (isWorking) Color(0xFF34C759).copy(alpha = 0.2f) else Color(0xFFFF3B30).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isWorking) "WORKING" else "FAILED",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isWorking) Color(0xFF34C759) else Color(0xFFFF3B30),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Section 3: Reason & Explanation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reason", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text(
                            text = selectedReason.ifBlank { "N/A" },
                            style = MaterialTheme.typography.bodySmall,
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("Explanation", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text(
                            text = explanation.ifBlank { selectedReason },
                            style = MaterialTheme.typography.bodySmall,
                            color = PremiumWhite,
                            lineHeight = 18.sp
                        )
                    }

                    TextButton(onClick = { onEditStep(2) }) {
                        Text("Edit", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Section 4: Evidence Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Screenshots", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text("${screenshots.size} attached", style = MaterialTheme.typography.bodySmall, color = PremiumWhite, fontWeight = FontWeight.SemiBold)

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("Evidence Links", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                        Text("${evidenceLinks.size} links", style = MaterialTheme.typography.bodySmall, color = PremiumWhite, fontWeight = FontWeight.SemiBold)

                        if (!region.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Region", style = MaterialTheme.typography.bodyMedium, color = SilverMetallic)
                            Text(region, style = MaterialTheme.typography.bodySmall, color = PremiumWhite, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    TextButton(onClick = { onEditStep(3) }) {
                        Text("Edit", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
