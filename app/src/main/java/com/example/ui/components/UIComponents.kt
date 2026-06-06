package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.*
import com.example.ui.theme.*

/**
 * 1. ConnectionPill - Displays server live hook status.
 */
@Composable
fun ConnectionPill(
    state: ConnectionState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val (bg, text, dotColor, label) = when (state) {
        ConnectionState.CONNECTED -> Quadruple(
            CanvasSoft,
            SemanticSuccess,
            SemanticSuccess,
            "LAPTOP LINKED"
        )
        ConnectionState.CONNECTING -> Quadruple(
            CanvasSoft,
            TextMuted,
            Ink,
            "CONNECTING..."
        )
        ConnectionState.DISCONNECTED -> Quadruple(
            CanvasSoft,
            SemanticError,
            SemanticError,
            "LAPTOP OFFLINE"
        )
    }

    Row(
        modifier = modifier
            .testTag("connection_pill")
            .clip(RoundedPill)
            .background(bg)
            .border(1.dp, Hairline, RoundedPill)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    if (state == ConnectionState.CONNECTING) dotColor.copy(alpha = alpha) 
                    else dotColor
                )
        )
        Text(
            text = label,
            color = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * 2. VoiceOrb - Highly reactive listening mic bubble with surrounding pulsing sound ripples.
 */
@Composable
fun VoiceOrb(
    isListening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orbPulse")
    
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ripple1"
    )

    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = EaseOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ripple2"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(140.dp)
    ) {
        if (isListening) {
            // Ripple background 2
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(scale2)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(GradientSky.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
            )
            // Ripple background 1
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(scale1)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(GradientSky.copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
            )
        }

        // Central Orb Button
        Card(
            onClick = onClick,
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = if (isListening) GradientSky else SurfaceCard
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .size(72.dp)
                .testTag("voice_orb_button")
                .border(
                    width = 1.dp,
                    color = HairlineStrong,
                    shape = CircleShape
                )
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isListening) "Stop voice command input" else "Initiate vocal assistant request",
                    tint = if (isListening) Ink else TextBody,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

/**
 * 3. AgentChipsRow - Renders linear lifecycle progress of cooperating bots.
 */
@Composable
fun AgentChipsRow(
    agents: List<AgentStatus>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COOPERATING OS AGENTS",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            val completedCount = agents.count { it.state == AgentState.DONE }
            Text(
                text = "$completedCount / ${agents.size} DONE",
                style = MaterialTheme.typography.labelSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(agents) { agent ->
                AgentChip(agent = agent)
            }
        }
    }
}

@Composable
fun AgentChip(
    agent: AgentStatus,
    modifier: Modifier = Modifier
) {
    val (color, icon, bg) = when (agent.state) {
        AgentState.PENDING -> Triple(TextMuted, Icons.Default.HourglassEmpty, SurfaceCard)
        AgentState.RUNNING -> Triple(InkPrimary, Icons.Default.Sync, SurfaceStrong)
        AgentState.DONE -> Triple(SemanticSuccess, Icons.Default.CheckCircle, SurfaceCard)
        AgentState.ERROR -> Triple(SemanticError, Icons.Default.Warning, SurfaceCard)
    }

    val rotation = remember { Animatable(0f) }
    LaunchedEffect(agent.state) {
        if (agent.state == AgentState.RUNNING) {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            rotation.snapTo(0f)
        }
    }

    Card(
        shape = RoundedXl,
        colors = CardDefaults.cardColors(containerColor = bg),
        modifier = modifier
            .width(135.dp)
            .border(
                1.dp, 
                if (agent.state == AgentState.RUNNING) InkPrimary else Hairline, 
                RoundedXl
            )
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = agent.state.name,
                    tint = color,
                    modifier = Modifier
                        .size(14.dp)
                        .scale(if (agent.state == AgentState.RUNNING) 1.1f else 1.0f)
                )
                Text(
                    text = agent.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = color,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = agent.message,
                color = if (agent.state == AgentState.PENDING) TextMutedSoft else TextMuted,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(24.dp)
            )
        }
    }
}

/**
 * 4. ExplanationBlock - Displays standard detailed explanation.
 */
@Composable
fun ExplanationBlock(
    text: String,
    modifier: Modifier = Modifier
) {
    if (text.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "AGENT COGNITION SUMMARY",
            style = MaterialTheme.typography.labelSmall,
            color = InkPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextBody,
            lineHeight = 20.sp
        )
    }
}

/**
 * 5. CodeBlock - Renders codes with quick copy functions.
 */
@Composable
fun CodeBlock(
    code: String,
    language: String,
    modifier: Modifier = Modifier
) {
    if (code.isEmpty()) return
    val context = LocalContext.current
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedXl)
            .background(SurfaceCard) // Editorial light background
            .border(1.dp, HairlineStrong, RoundedXl)
    ) {
        // Code toolbar header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceStrong) // Light header
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = language.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted // Muted text
            )
            IconButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("SEVA Code", code)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Code copied into clipboard!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(32.dp)
                    .testTag("copy_code_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy code block content",
                    tint = TextMuted, // slate-400
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        
        // Code text content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = code,
                color = TextBodyStrong, // Dark slate
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                overflow = TextOverflow.Clip,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * 6. ReminderBadge - Displays notification reminder controls.
 */
@Composable
fun ReminderBadge(
    reminder: Reminder,
    onTriggerSchedule: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedXl,
        colors = CardDefaults.cardColors(containerColor = SurfaceStrong), // Editorial surface
        modifier = modifier
            .testTag("reminder_badge_item")
            .fillMaxWidth()
            .border(1.dp, Hairline, RoundedXl) // subtle border
            .clickable { onTriggerSchedule() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CanvasSoft), // off-white
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Reminder configured indicator",
                    tint = Ink, // Ink icon
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LATE REMINDER SCHEDULED",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary, // Ink
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = reminder.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBody, // Body text
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = reminder.at,
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Re-trigger standard reminder notify",
                tint = InkPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * 7. SourceList - Renders list references.
 */
@Composable
fun SourceList(
    sources: List<String>,
    modifier: Modifier = Modifier
) {
    if (sources.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "VERIFIED SOURCES Found (${sources.size})",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        sources.forEach { source ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedLg)
                    .background(SurfaceCard) // Editorial card
                    .border(1.dp, Hairline, RoundedLg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = "Hyperlink resource icon",
                    tint = TextMutedSoft, // Muted icon
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = source,
                    color = Ink, // Ink text
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 8. ResultCard - Primary consolidated result view enclosing card layouts.
 */
@Composable
fun ResultCardView(
    card: ResultCard,
    onReminderClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enterTransition = remember {
        fadeIn(animationSpec = tween(500)) + expandVertically(animationSpec = tween(500))
    }

    AnimatedVisibility(
        visible = true,
        enter = enterTransition,
        modifier = modifier
    ) {
        Card(
            shape = RoundedXxl, // Soft orb card border radius
            colors = CardDefaults.cardColors(containerColor = CanvasSoft),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("result_card_container")
                .border(1.dp, Hairline, RoundedXxl)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with review tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SemanticSuccess)
                        )
                        Text(
                            text = "SEVA SOLVED",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (card.review.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedXs)
                                .background(SemanticSuccess.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "VERIFIED",
                                style = MaterialTheme.typography.labelSmall,
                                color = SemanticSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Cognition summary
                ExplanationBlock(text = card.explanation)

                // Optional code execution
                if (card.code.isNotEmpty()) {
                    CodeBlock(code = card.code, language = card.language)
                }

                // Optional alarm notification badge
                if (card.reminder != null && card.reminder.set) {
                    ReminderBadge(
                        reminder = card.reminder,
                        onTriggerSchedule = onReminderClicked
                    )
                }

                // Research documents
                if (card.sources.isNotEmpty()) {
                    SourceList(sources = card.sources)
                }

                // Review banner if set
                if (card.review.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedMd)
                            .background(Canvas)
                            .border(1.dp, Hairline, RoundedMd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Security check lock verification banner",
                            tint = SemanticSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = card.review,
                            color = SemanticSuccess,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
