package com.example.ui.home

import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val connectionState by viewModel.connectionState.collectAsState(ConnectionState.DISCONNECTED)
    val settingsState by viewModel.settingsState.collectAsState()
    val phase by viewModel.phase.collectAsState()
    val agents by viewModel.agents.collectAsState()
    val partialExplanation by viewModel.partialExplanation.collectAsState()
    val resultCard by viewModel.resultCard.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val typedQuery by viewModel.typedQuery.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val speechPartial by viewModel.speechPartial.collectAsState()
    val speechError by viewModel.speechError.collectAsState()

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // Setup TTS engine with safe lifecycle release
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ttsEngine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsEngine?.language = Locale.getDefault()
                isTtsReady = true
            }
        }
    }

    // Trigger TTS automatic speech when final output arrives (if enabled in settings)
    LaunchedEffect(resultCard) {
        val card = resultCard
        if (card != null && settingsState.isTtsEnabled && isTtsReady) {
            ttsEngine?.speak(
                card.explanation, 
                TextToSpeech.QUEUE_FLUSH, 
                null, 
                "seva_speech_utterance"
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
        }
    }

    // AutoScroll to bottom when stream or results update
    LaunchedEffect(partialExplanation, resultCard, agents.size, phase) {
        coroutineScope.launch {
            if (scrollState.maxValue > 0) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "S", 
                                    color = Color.White, 
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                            Column {
                                Text(
                                    "SEVA", 
                                    fontWeight = FontWeight.Black, 
                                    fontSize = 15.sp, 
                                    color = TextPrimaryDark,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    "iQOO OS COMPANION",
                                    fontSize = 9.sp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        ConnectionPill(
                            state = connectionState,
                            onClick = onNavigateSettings
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateSettings,
                        modifier = Modifier
                            .testTag("navigate_settings_button")
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Navigate to configure SEVA networking rules",
                            tint = TextSecondaryDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground,
        modifier = modifier.testTag("home_screen_container")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // CENTRAL STREAM WORKSPACE
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (phase) {
                    AssistPhase.IDLE -> {
                        IdleGreetingState(
                            isMock = settingsState.isMockMode,
                            onSuggestClick = { prompt ->
                                viewModel.updateTypedQuery(prompt)
                                viewModel.executeCommand(prompt)
                            }
                        )
                    }

                    AssistPhase.LISTENING -> {
                        ListeningOverlay(
                            speechPartial = speechPartial,
                            speechError = speechError ?: speechError,
                            onCancel = { viewModel.cancelListening() }
                        )
                    }

                    AssistPhase.PARSING -> {
                        TransitionIndicator(
                            title = "SEMANTIC ANALYSIS",
                            desc = "Local compiler partitioning task intents...",
                            icon = Icons.Default.CompassCalibration,
                            color = CyberCyan
                        )
                    }

                    AssistPhase.SENDING -> {
                        TransitionIndicator(
                            title = "SYNCHRONIZING WITH LAPTOP",
                            desc = "Transporting query payloads over cross-device connections...",
                            icon = Icons.Default.CloudSync,
                            color = ElectricOrange
                        )
                    }

                    AssistPhase.STREAMING -> {
                        // Live pipelines
                        if (agents.isNotEmpty()) {
                            AgentChipsRow(agents = agents)
                        }

                        // Typewriter Cognition summarizer
                        if (partialExplanation.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = DeepSurface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderColorDark, RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    ExplanationBlock(text = partialExplanation)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = ElectricOrange,
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            "Streaming response chunks...",
                                            fontSize = 11.sp,
                                            color = TextSecondaryDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AssistPhase.DONE -> {
                        // Agent outcomes
                        if (agents.isNotEmpty()) {
                            AgentChipsRow(agents = agents)
                        }

                        // Compiled Card outcome
                        resultCard?.let { card ->
                            ResultCardView(
                                card = card,
                                onReminderClicked = {
                                    viewModel.triggerManualReminder(
                                        card.reminder?.at ?: "22:00", 
                                        card.reminder?.label ?: "Task alarm"
                                    )
                                }
                            )
                        } ?: Text(
                            "Result parsed, but could not read payload.",
                            color = ErrorRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(32.dp)
                        )

                        // Clear context action to start new task
                        Button(
                            onClick = { viewModel.resetToIdle() },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepSurface),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .border(1.dp, BorderColorDark, RoundedCornerShape(8.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = ElectricOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("START NEW ASSIGNMENT", color = TextPrimaryDark, fontWeight = FontWeight.Bold)
                        }
                    }

                    AssistPhase.ERROR -> {
                        ErrorStateView(
                            errorMessage = errorMessage,
                            onRetry = {
                                viewModel.executeCommand(typedQuery)
                            },
                            onReset = {
                                viewModel.resetToIdle()
                            }
                        )
                    }
                }
            }

            // BOTTOM CONTROLS (VOICE ORB AND FALLBACK INPUT BAR)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .background(DeepSurface)
                    .padding(WindowInsets.navigationBars.asPaddingValues())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Show text fallback field if not listening
                if (phase != AssistPhase.LISTENING) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(DarkBackground)
                            .border(1.dp, BorderColorDark, RoundedCornerShape(24.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value = typedQuery,
                            onValueChange = { viewModel.updateTypedQuery(it) },
                            placeholder = { 
                                Text(
                                    "Type command (e.g. explain Semaphore)...", 
                                    color = TextSecondaryDark,
                                    fontSize = 13.sp
                                ) 
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                errorContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                focusedTextColor = TextPrimaryDark,
                                unfocusedTextColor = TextPrimaryDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("query_text_input")
                        )

                        if (typedQuery.trim().isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    keyboardController?.hide()
                                    viewModel.executeCommand(typedQuery)
                                },
                                modifier = Modifier
                                    .testTag("submit_query_button")
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricOrange)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send, 
                                    contentDescription = "Submit query payload",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Voice integration activator (mic button)
                VoiceOrb(
                    isListening = phase == AssistPhase.LISTENING,
                    onClick = { viewModel.toggleVoiceListening() }
                )

                Text(
                    text = if (phase == AssistPhase.LISTENING) "TAP TO SUBMIT VOICE COMMAND" else "HOLD OR TAP TO COMMUNICATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (phase == AssistPhase.LISTENING) ElectricOrange else TextSecondaryDark.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

/**
 * Empty launch welcome screen with Suggestion Prompts.
 */
@Composable
fun IdleGreetingState(
    isMock: Boolean,
    onSuggestClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Animated Ambient Core
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ElectricOrange.copy(alpha = 0.12f))
                .border(1.dp, ElectricOrange.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.OfflineBolt, 
                contentDescription = null, 
                tint = ElectricOrange,
                modifier = Modifier.size(32.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Welcome to SEVA",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimaryDark
            )
            Text(
                text = "Cooperative multi-agent smartphone interface.",
                color = TextSecondaryDark,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        if (isMock) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2C1E14))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "🔧 RUNNING IN MOCK SIMULATION MODE (OFFLINE)",
                    color = ElectricOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interconnected dynamic suggestions
        Text(
            text = "CHOOSE A DEMO ASSIGNMENT TASK",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryDark,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        val prompts = listOf(
            "Explain semaphore, code python at 10 PM",
            "What is a deadlock and implement in cpp",
            "Code thread lock, sources, remind at 09:00"
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            prompts.forEachIndexed { idx, p ->
                Card(
                    shape = RoundedCornerShape(24.dp), // Sleek Rounded Corners
                    colors = CardDefaults.cardColors(containerColor = DeepSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suggestion_prompt_$idx")
                        .border(1.dp, BorderColorDark, RoundedCornerShape(24.dp))
                        .clickable { onSuggestClick(p) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(ActiveYellow.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Quickreply, contentDescription = null, tint = ActiveYellow, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = p,
                            color = TextPrimaryDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondaryDark, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

/**
 * Vocal recording visual status block.
 */
@Composable
fun ListeningOverlay(
    speechPartial: String,
    speechError: String?,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Glowing Pulse Core
        Text(
            text = "LISTEN MODE ON",
            style = MaterialTheme.typography.labelSmall,
            color = ElectricOrange,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp
        )

        // Wave lines
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { i ->
                val infinite = rememberInfiniteTransition(label = "wave")
                val height by infinite.animateFloat(
                    initialValue = 10f,
                    targetValue = 40f + (i * 5),
                    animationSpec = infiniteRepeatable(
                        animation = tween(400 + (i * 80), easing = EaseInOutBack),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "waveHeight"
                )
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = height.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ElectricOrange)
                )
            }
        }

        // Live recognized texts
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard) // pastel blue-slate panel background
                .border(1.dp, BorderColorDark, RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = speechPartial.ifEmpty { "Say your command clear..." },
                color = if (speechPartial.isEmpty()) TextSecondaryDark else TextPrimaryDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }

        if (speechError != null) {
            Text(
                text = "⚠️ $speechError",
                color = ErrorRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = onCancel,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C1010)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .border(1.dp, ErrorRed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .height(44.dp)
        ) {
            Text("CANCEL RECORDING", color = ErrorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

/**
 * Mid-process transition status layouts.
 */
@Composable
fun TransitionIndicator(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = EaseInOutBack),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = desc,
                color = TextSecondaryDark,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        LinearProgressIndicator(
            modifier = Modifier
                .width(160.dp)
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp)),
            color = color,
            trackColor = BorderColorDark
        )
    }
}

/**
 * Error boundary rendering layout.
 */
@Composable
fun ErrorStateView(
    errorMessage: String,
    onRetry: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2E1210))
            .border(1.dp, ErrorRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(24.dp))
            Text(
                text = "SEVA COMMAND FAILURE",
                fontWeight = FontWeight.ExtraBold,
                color = ErrorRed,
                fontSize = 14.sp
            )
        }

        Text(
            text = errorMessage.ifEmpty { "Connection exception. Cross-device streaming channel could not resolve current laptop host port." },
            color = TextPrimaryDark,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onReset,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, BorderColorDark, RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("RESET SYSTEM", color = TextPrimaryDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("RETRY TRANSMISSION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
