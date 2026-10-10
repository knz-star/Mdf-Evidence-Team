package com.example.ui.storage

import android.content.Context
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AlMudafioonBrand
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: StorageViewModel
) {
    val context = LocalContext.current
    val tokens = LocalGlassTokens.current
    val stats by viewModel.stats.collectAsState()
    val scrollState = rememberScrollState()

    val appearanceMode by ThemePreferences.appearanceFlow.collectAsState()
    val accentTheme by ThemePreferences.themeFlow.collectAsState()
    val buttonStyle by ThemePreferences.buttonStyleFlow.collectAsState()
    val homeTemplate by ThemePreferences.homeTemplateFlow.collectAsState()
    val linksTemplate by ThemePreferences.linksTemplateFlow.collectAsState()
    val evidenceTemplate by ThemePreferences.evidenceTemplateFlow.collectAsState()
    val reduceTransparency by ThemePreferences.reduceTransparencyFlow.collectAsState()
    val zipActions by ThemePreferences.zipActionsFlow.collectAsState()

    var showResetDialog by remember { mutableStateOf(false) }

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
            .background(tokens.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(tokens.glassChromeFill)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = tokens.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Appearance, Templates & Storage",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textTertiary
                        )
                    }
                }

                TextButton(
                    onClick = { showResetDialog = true }
                ) {
                    Text("Reset UI", color = tokens.danger, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 1. APPEARANCE: SYSTEM / LIGHT / DARK
            SettingsSectionHeader(title = "APPEARANCE MODE")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Theme mode updates immediately across all screens and sheets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppearanceMode.values().forEach { mode ->
                            val isSelected = appearanceMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { ThemePreferences.setAppearanceMode(context, mode) },
                                color = if (isSelected) tokens.accent else tokens.surfaceSecondary,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) tokens.accent else tokens.glassCardBorder
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (mode) {
                                            AppearanceMode.SYSTEM -> "System"
                                            AppearanceMode.LIGHT -> "Light"
                                            AppearanceMode.DARK -> "Dark"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else tokens.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. FIVE ACCENT THEMES
            SettingsSectionHeader(title = "ACCENT THEME (5 DISTINCT PALETTES)")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentTheme.values().forEach { theme ->
                        val isSelected = accentTheme == theme
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { ThemePreferences.setAccentTheme(context, theme) },
                            color = if (isSelected) tokens.accentSecondary else tokens.surfaceSecondary.copy(alpha = 0.5f),
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 0.5.dp,
                                if (isSelected) tokens.accent else tokens.glassCardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val dotColor = when (theme) {
                                    AccentTheme.MIDNIGHT -> Color(0xFF0A84FF)
                                    AccentTheme.LIGHT_PRO -> Color(0xFF388AF6)
                                    AccentTheme.EMERALD -> Color(0xFF30D158)
                                    AccentTheme.GLASS -> Color(0xFFD1D1D6)
                                    AccentTheme.AURORA -> Color(0xFFAF52DE)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = theme.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.textPrimary
                                    )
                                    Text(
                                        text = theme.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textTertiary,
                                        fontSize = 11.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = tokens.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. BUTTON STYLE PICKER
            SettingsSectionHeader(title = "BUTTON STYLE (GLOBAL TOKENS)")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Affects all primary, secondary and action controls throughout the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ButtonStyleOption.values().forEach { style ->
                            val isSelected = buttonStyle == style
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { ThemePreferences.setButtonStyle(context, style) },
                                color = if (isSelected) tokens.accent else tokens.surfaceSecondary,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) tokens.accent else tokens.glassCardBorder
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (style) {
                                            ButtonStyleOption.PILL -> "Pill"
                                            ButtonStyleOption.ROUNDED -> "Rounded"
                                            ButtonStyleOption.SQUARE -> "Squircle"
                                            ButtonStyleOption.GLASS -> "Glass"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else tokens.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. TEMPLATE SELECTION: HOME, LINKS, EVIDENCE
            SettingsSectionHeader(title = "HOME DASHBOARD TEMPLATE")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeTemplate.values().forEach { tmpl ->
                        val isSelected = homeTemplate == tmpl
                        TemplateSelectionRow(
                            title = tmpl.label,
                            subtitle = tmpl.subtitle,
                            isSelected = isSelected,
                            onSelect = { ThemePreferences.setHomeTemplate(context, tmpl) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SettingsSectionHeader(title = "MY LINKS / REGISTER TEMPLATE")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinksTemplate.values().forEach { tmpl ->
                        val isSelected = linksTemplate == tmpl
                        TemplateSelectionRow(
                            title = tmpl.label,
                            subtitle = tmpl.subtitle,
                            isSelected = isSelected,
                            onSelect = { ThemePreferences.setLinksTemplate(context, tmpl) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SettingsSectionHeader(title = "EVIDENCE WORKFLOW TEMPLATE")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Shared layout for both WORKING and FAILED outcomes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )
                    EvidenceTemplate.values().forEach { tmpl ->
                        val isSelected = evidenceTemplate == tmpl
                        TemplateSelectionRow(
                            title = tmpl.label,
                            subtitle = tmpl.subtitle,
                            isSelected = isSelected,
                            onSelect = { ThemePreferences.setEvidenceTemplate(context, tmpl) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. ACCESSIBILITY & PERFORMANCE
            SettingsSectionHeader(title = "PERFORMANCE & ACCESSIBILITY")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reduce Transparency",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = "Use solid translucent surfaces for high contrast & optimal frame rates",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textTertiary
                        )
                    }
                    Switch(
                        checked = reduceTransparency,
                        onCheckedChange = { ThemePreferences.setReduceTransparency(context, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = tokens.accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. ZIP & DOWNLOAD ACTIONS (ON/OFF TOGGLES)
            SettingsSectionHeader(title = "ZIP & DOWNLOAD ACTIONS")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ZipToggleRow(
                        title = "Keep Archive in Storage",
                        subtitle = "Retain a local copy in internal documents directory",
                        checked = zipActions.keepArchive,
                        onCheckedChange = { checked ->
                            if (!checked && !zipActions.shareArchive && !zipActions.locateArchive) {
                                Toast.makeText(context, "At least one action must remain active", Toast.LENGTH_SHORT).show()
                            } else {
                                ThemePreferences.setZipActions(context, zipActions.copy(keepArchive = checked))
                            }
                        }
                    )
                    HorizontalDivider(color = tokens.glassCardBorder)
                    ZipToggleRow(
                        title = "Show Share Sheet",
                        subtitle = "Open Android system share dialog upon export completion",
                        checked = zipActions.shareArchive,
                        onCheckedChange = { checked ->
                            if (!checked && !zipActions.keepArchive && !zipActions.locateArchive) {
                                Toast.makeText(context, "At least one action must remain active", Toast.LENGTH_SHORT).show()
                            } else {
                                ThemePreferences.setZipActions(context, zipActions.copy(shareArchive = checked))
                            }
                        }
                    )
                    HorizontalDivider(color = tokens.glassCardBorder)
                    ZipToggleRow(
                        title = "Locate in File Manager",
                        subtitle = "Trigger system view intent to show downloaded file",
                        checked = zipActions.locateArchive,
                        onCheckedChange = { checked ->
                            if (!checked && !zipActions.keepArchive && !zipActions.shareArchive) {
                                Toast.makeText(context, "At least one action must remain active", Toast.LENGTH_SHORT).show()
                            } else {
                                ThemePreferences.setZipActions(context, zipActions.copy(locateArchive = checked))
                            }
                        }
                    )
                    HorizontalDivider(color = tokens.glassCardBorder)
                    ZipToggleRow(
                        title = "Export & Remove Original",
                        subtitle = "Safe cleanup: purges cached source screenshots only after verified export",
                        checked = zipActions.exportAndRemove,
                        onCheckedChange = { checked ->
                            ThemePreferences.setZipActions(context, zipActions.copy(exportAndRemove = checked))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 7. STORAGE UTILIZATION
            SettingsSectionHeader(title = "LOCAL STORAGE UTILIZATION")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    StorageInfoRow("Evidence Database (Room SQLite)", Formatter.formatFileSize(context, stats.databaseSize))
                    StorageInfoRow("Screenshots Vault (App Storage)", Formatter.formatFileSize(context, stats.screenshotsSize))
                    StorageInfoRow("Cached ZIP Archives", Formatter.formatFileSize(context, stats.zipsSize), isLast = true)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 8. EXPORT CONFIGURATION & FOLDER SELECTION
            SettingsSectionHeader(title = "EXPORT FOLDER DESTINATION")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = tokens.accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Custom Destination (SAF)",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stats.exportFolderUri?.let { "External Folder Selected" } ?: "Default Internal Documents Storage",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textTertiary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumIOSButton(
                            text = "CHANGE FOLDER",
                            onClick = { folderPickerLauncher.launch(null) },
                            modifier = Modifier.weight(1f)
                        )
                        if (stats.exportFolderUri != null) {
                            OutlinedButton(
                                onClick = { viewModel.clearExportFolder(context) },
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, tokens.glassCardBorder)
                            ) {
                                Text("RESET", color = tokens.textPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 9. MAINTENANCE & PURGE
            SettingsSectionHeader(title = "MAINTENANCE")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Clearing temporary files removes generated ZIP archives from internal storage cache. Your SQLite database, links and original screenshots remain untouched.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )

                    PremiumIOSButton(
                        text = "PURGE TEMP ARCHIVES",
                        icon = Icons.Default.DeleteSweep,
                        onClick = {
                            viewModel.clearTempFiles(context)
                            Toast.makeText(context, "Temporary archives purged", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = tokens.danger.copy(alpha = 0.15f),
                        contentColor = tokens.danger
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Organization Identity & App Version
            val formattedVersion = if (com.example.BuildConfig.VERSION_NAME.startsWith("v", ignoreCase = true)) {
                com.example.BuildConfig.VERSION_NAME
            } else {
                "v${com.example.BuildConfig.VERSION_NAME}"
            }
            Text(
                text = "MF Links Panel $formattedVersion",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textTertiary.copy(alpha = 0.4f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(10.dp))

            AlMudafioonBrand(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                alpha = 0.5f,
                showPrefix = true
            )

            Spacer(modifier = Modifier.height(120.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset UI to Defaults?", color = tokens.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This only resets your visual presentation settings (Appearance mode, theme, templates). All verification records, evidence, screenshots and links will remain strictly intact.",
                    color = tokens.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        ThemePreferences.resetToDefaults(context)
                        showResetDialog = false
                        Toast.makeText(context, "UI restored to defaults", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Reset UI", color = tokens.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = tokens.textPrimary)
                }
            },
            containerColor = tokens.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    val tokens = LocalGlassTokens.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.ExtraBold,
        color = tokens.textTertiary,
        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        letterSpacing = 0.8.sp
    )
}

@Composable
fun TemplateSelectionRow(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect),
        color = if (isSelected) tokens.accentSecondary else tokens.surfaceSecondary.copy(alpha = 0.4f),
        border = BorderStroke(
            if (isSelected) 1.5.dp else 0.5.dp,
            if (isSelected) tokens.accent else tokens.glassCardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textTertiary,
                    fontSize = 11.sp
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = tokens.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ZipToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tokens.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textTertiary,
                fontSize = 11.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = tokens.accent
            )
        )
    }
}

@Composable
fun StorageInfoRow(label: String, value: String, isLast: Boolean = false) {
    val tokens = LocalGlassTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = tokens.textPrimary)
    }
    if (!isLast) {
        HorizontalDivider(color = tokens.glassCardBorder)
    }
}
