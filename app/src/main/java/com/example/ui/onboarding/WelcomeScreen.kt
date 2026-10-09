package com.example.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PremiumIOSButton
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SilverMetallic

@Composable
fun WelcomeScreen(
    onContinue: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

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
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (step) {
                0 -> WelcomeContent(onNext = { step = 1 })
                1 -> PermissionsContent(onFinished = onContinue)
            }
        }
    }
}

@Composable
fun WelcomeContent(onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(120.dp),
            shape = RoundedCornerShape(32.dp),
            color = SilverMetallic.copy(alpha = 0.1f),
            border = androidx.compose.foundation.BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.2f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Link,
                    contentDescription = null,
                    tint = PremiumWhite,
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Welcome to",
            style = MaterialTheme.typography.titleLarge,
            color = SilverMetallic.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "MDF Links Manager",
            style = MaterialTheme.typography.displaySmall,
            color = PremiumWhite,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Manage links, collect evidence,\nand organize reports easily.",
            style = MaterialTheme.typography.bodyLarge,
            color = SilverMetallic.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            lineHeight = 28.sp
        )

        Spacer(modifier = Modifier.height(64.dp))

        PremiumIOSButton(
            text = "Continue",
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            containerColor = PremiumWhite,
            contentColor = DarkCharcoal
        )

        Spacer(modifier = Modifier.height(24.dp))

        com.example.ui.components.AlMudafioonBrand(
            modifier = Modifier.fillMaxWidth(),
            alpha = 0.55f,
            showPrefix = true
        )
    }
}

@Composable
fun PermissionsContent(onFinished: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // We'll proceed regardless of choice for now to not block user, but explain it's needed
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Permissions Required",
            style = MaterialTheme.typography.headlineMedium,
            color = PremiumWhite,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "To provide a premium experience, we need access to the following features:",
            style = MaterialTheme.typography.bodyMedium,
            color = SilverMetallic.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        PermissionItem(
            icon = Icons.Default.SdStorage,
            title = "Storage / File Access",
            description = "Save screenshots and evidence ZIP files directly to your device."
        )

        Spacer(modifier = Modifier.height(24.dp))

        PermissionItem(
            icon = Icons.Default.Notifications,
            title = "Notifications",
            description = "Track ZIP generation progress and get notified when reports are ready."
        )

        Spacer(modifier = Modifier.height(64.dp))

        PremiumIOSButton(
            text = "Grant Access",
            onClick = {
                val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                } else {
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                }
                storagePermissionLauncher.launch(permissions)
                onFinished()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            containerColor = PremiumWhite,
            contentColor = DarkCharcoal
        )
        
        TextButton(onClick = onFinished, modifier = Modifier.padding(top = 16.dp)) {
            Text("Maybe Later", color = SilverMetallic.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun PermissionItem(icon: ImageVector, title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = SilverMetallic.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = PremiumWhite, modifier = Modifier.size(24.dp))
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = PremiumWhite, fontWeight = FontWeight.Bold)
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = SilverMetallic.copy(alpha = 0.5f))
        }
    }
}
