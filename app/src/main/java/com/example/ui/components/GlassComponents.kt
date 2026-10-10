package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ButtonStyleOption
import com.example.ui.theme.LocalButtonStyle
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.roundToInt

@Composable
fun getDynamicButtonShape(style: ButtonStyleOption = LocalButtonStyle.current): Shape {
    return when (style) {
        ButtonStyleOption.PILL -> CircleShape
        ButtonStyleOption.ROUNDED -> RoundedCornerShape(16.dp)
        ButtonStyleOption.SQUARE -> RoundedCornerShape(8.dp)
        ButtonStyleOption.GLASS -> RoundedCornerShape(20.dp)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    Surface(
        modifier = modifier.clip(shape),
        color = tokens.glassCardFill,
        tonalElevation = 0.dp,
        shadowElevation = if (tokens.isDark) 8.dp else 4.dp,
        border = BorderStroke(0.5.dp, tokens.glassCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    isDestructive: Boolean = false
) {
    val tokens = LocalGlassTokens.current
    val buttonStyle = LocalButtonStyle.current
    val shape = getDynamicButtonShape(buttonStyle)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.96f else 1f, label = "buttonScale")

    val baseFill = if (isDestructive) {
        tokens.danger.copy(alpha = if (tokens.isDark) 0.25f else 0.15f)
    } else {
        tokens.glassChromeFill
    }
    val contentColor = if (isDestructive) tokens.danger else tokens.textPrimary
    val borderColor = if (isDestructive) tokens.danger.copy(alpha = 0.4f) else tokens.glassChromeBorder

    Surface(
        modifier = modifier
            .scale(scale)
            .height(54.dp)
            .clip(shape)
            .clickable(interactionSource = interactionSource, indication = null, enabled = enabled, onClick = onClick),
        color = baseFill,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
fun PremiumIOSButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
    enabled: Boolean = true,
    isDestructive: Boolean = false
) {
    val tokens = LocalGlassTokens.current
    val buttonStyle = LocalButtonStyle.current
    val shape = getDynamicButtonShape(buttonStyle)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.96f else 1f, label = "pressScale")

    val effectiveBg = containerColor ?: if (isDestructive) tokens.danger else tokens.accent
    val effectiveText = contentColor ?: if (isDestructive) Color.White else Color.White

    Button(
        onClick = onClick,
        modifier = modifier
            .scale(scale)
            .height(56.dp),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = effectiveBg,
            contentColor = effectiveText,
            disabledContainerColor = effectiveBg.copy(alpha = 0.4f),
            disabledContentColor = effectiveText.copy(alpha = 0.5f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (tokens.isDark) 3.dp else 2.dp,
            pressedElevation = 0.dp
        ),
        interactionSource = interactionSource
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun SwipeToConfirmButton(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val buttonWidth = 280.dp
    val thumbSize = 56.dp
    val padding = 4.dp
    val maxOffset = with(LocalDensity.current) { (buttonWidth - thumbSize - padding * 2).toPx() }

    var offsetX by remember { mutableStateOf(0f) }
    val swipeProgress = offsetX / maxOffset

    Box(
        modifier = modifier
            .width(buttonWidth)
            .height(64.dp)
            .clip(CircleShape)
            .background(tokens.glassChromeFill),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer(alpha = 1f - (swipeProgress * 2f).coerceIn(0f, 1f)),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            color = tokens.textPrimary,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .padding(padding)
                .size(thumbSize)
                .clip(CircleShape)
                .background(tokens.accent)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX > maxOffset * 0.7f) {
                                offsetX = maxOffset
                                onConfirm()
                            } else {
                                offsetX = 0f
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount).coerceIn(0f, maxOffset)
                        }
                    )
                }
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val cardFill = containerColor ?: tokens.glassCardFill

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        color = cardFill,
        tonalElevation = 0.dp,
        shadowElevation = if (tokens.isDark) 4.dp else 2.dp,
        border = BorderStroke(0.5.dp, tokens.glassCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun PremiumStatCard(
    label: String,
    value: String,
    subValue: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    containerColor: Color? = null
) {
    val tokens = LocalGlassTokens.current
    PremiumCard(
        modifier = modifier,
        containerColor = containerColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.textTertiary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.displayMedium,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (subValue != null) {
                    Text(
                        text = subValue,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tokens.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun AlMudafioonBrand(
    modifier: Modifier = Modifier,
    alpha: Float = 0.5f,
    showPrefix: Boolean = true
) {
    val tokens = LocalGlassTokens.current
    Row(
        modifier = modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = tokens.accent.copy(alpha = alpha),
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = if (showPrefix) "Affiliated with Al Mudafioon" else "Al Mudafioon",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = tokens.textTertiary.copy(alpha = alpha),
            letterSpacing = 0.3.sp
        )
    }
}
