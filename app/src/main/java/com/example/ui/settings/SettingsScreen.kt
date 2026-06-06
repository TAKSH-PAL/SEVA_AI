package com.example.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppSettings
import com.example.ui.components.Quadruple
import com.example.ui.home.HomeViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsState by viewModel.settingsState.collectAsState()
    val testActive by viewModel.connectionTestActive.collectAsState()
    val testResult by viewModel.connectionTestResult.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Local input states initialized from persisted configurations
    var ipVal by remember(settingsState.laptopIp) { mutableStateOf(settingsState.laptopIp) }
    var portVal by remember(settingsState.laptopPort) { mutableStateOf(settingsState.laptopPort) }
    var mockEnabled by remember(settingsState.isMockMode) { mutableStateOf(settingsState.isMockMode) }
    var onDeviceParsing by remember(settingsState.isOnDeviceParsing) { mutableStateOf(settingsState.isOnDeviceParsing) }
    var ttsEnabled by remember(settingsState.isTtsEnabled) { mutableStateOf(settingsState.isTtsEnabled) }

    // Track if settings changed
    val hasChanges = (ipVal != settingsState.laptopIp || 
                      portVal != settingsState.laptopPort || 
                      mockEnabled != settingsState.isMockMode || 
                      onDeviceParsing != settingsState.isOnDeviceParsing || 
                      ttsEnabled != settingsState.isTtsEnabled)

    // Reset test results when IP/port changes
    LaunchedEffect(ipVal, portVal) {
        viewModel.resetConnectionTestResult()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "SEVA CONFIGURATION", 
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    ) 
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (hasChanges) {
                                viewModel.saveSettings(
                                    AppSettings(ipVal, portVal, mockEnabled, onDeviceParsing, ttsEnabled)
                                )
                            }
                            onBack()
                        },
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Save settings and return to conversation surface",
                            tint = ElectricOrange
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground,
        modifier = modifier.testTag("settings_screen_container")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // General Info Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Cross-Device Engine (SEVA)",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "The phone receives your voice command, locally extracts requests, and hooks into laptop processors for high-load multi-agent tasks.",
                            color = TextSecondaryDark,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Connection Settings Section
            SectionHeader(title = "CROSS-DEVICE NETWORKING", icon = Icons.Default.SettingsEthernet)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSurface),
                modifier = Modifier.fillMaxWidth().border(1.dp, BorderColorDark, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = ipVal,
                        onValueChange = { ipVal = it },
                        label = { Text("Laptop IP Address or Host") },
                        placeholder = { Text("e.g. 192.168.1.100") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("laptop_ip_input"),
                        leadingIcon = { Icon(Icons.Default.Dns, contentDescription = null, tint = ElectricOrange) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricOrange,
                            unfocusedBorderColor = BorderColorDark,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedLabelColor = ElectricOrange,
                            unfocusedLabelColor = TextSecondaryDark
                        )
                    )

                    OutlinedTextField(
                        value = portVal,
                        onValueChange = { portVal = it },
                        label = { Text("Connection Port") },
                        placeholder = { Text("e.g. 8000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("laptop_port_input"),
                        leadingIcon = { Icon(Icons.Default.CellTower, contentDescription = null, tint = ElectricOrange) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricOrange,
                            unfocusedBorderColor = BorderColorDark,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedLabelColor = ElectricOrange,
                            unfocusedLabelColor = TextSecondaryDark
                        )
                    )

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            // Save temporary settings first to allow testing current input
                            viewModel.saveSettings(
                                AppSettings(ipVal, portVal, mockEnabled, onDeviceParsing, ttsEnabled)
                            )
                            viewModel.testConnection()
                        },
                        enabled = !testActive && ipVal.isNotEmpty() && portVal.isNotEmpty(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricOrange,
                            disabledContainerColor = ElectricOrange.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_connection_button")
                    ) {
                        if (testActive) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TESTING...", fontWeight = FontWeight.Bold, color = Color.White)
                        } else {
                            Text("TEST CONNECTION (GET /health)", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Test result feedback animation
                    AnimatedVisibility(visible = testResult != null) {
                        testResult?.let { success ->
                            val (bg, txt, icon, msg) = if (success) {
                                Quadruple<Color, Color, androidx.compose.ui.graphics.vector.ImageVector, String>(
                                    Color(0xFF0F2618), 
                                    SuccessGreen, 
                                    Icons.Default.CloudQueue, 
                                    "Connected! Laptop REST API matches SEVA v1.0 standard."
                                )
                            } else {
                                Quadruple<Color, Color, androidx.compose.ui.graphics.vector.ImageVector, String>(
                                    Color(0xFF2E1210), 
                                    ErrorRed, 
                                    Icons.Default.CloudOff, 
                                    "Connection failed. Please verify local IP port configurations."
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(1.dp, txt.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = txt, modifier = Modifier.size(20.dp))
                                Text(msg, color = txt, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Demo & Assistant Settings Section
            SectionHeader(title = "HACKATHON DEMO MODES", icon = Icons.Default.Science)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSurface),
                modifier = Modifier.fillMaxWidth().border(1.dp, BorderColorDark, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 1. Mock Mode Toggle
                    ToggleRow(
                        title = "Simulated Mock Mode",
                        description = "Simulates agent streams, progress logs, and final response templates offline (Recommended for offline pitch).",
                        checked = mockEnabled,
                        onCheckedChange = { mockEnabled = it },
                        icon = Icons.Default.Analytics,
                        testTag = "mock_mode_toggle"
                    )

                    HorizontalDivider(color = BorderColorDark, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                    // 2. On-Device Parsing Toggle
                    ToggleRow(
                        title = "On-Device Intent Parsing",
                        description = "Uses quick local keywords to identify tasks instead of querying background engines (Ensures high speed & offline robustness).",
                        checked = onDeviceParsing,
                        onCheckedChange = { onDeviceParsing = it },
                        icon = Icons.Default.CompassCalibration,
                        testTag = "on_device_parsing_toggle"
                    )

                    HorizontalDivider(color = BorderColorDark, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                    // 3. TTS Auto-speech Toggle
                    ToggleRow(
                        title = "Instant Text-to-Speech",
                        description = "Speaks the generated solution automatically upon task completion.",
                        checked = ttsEnabled,
                        onCheckedChange = { ttsEnabled = it },
                        icon = Icons.Default.VolumeUp,
                        testTag = "tts_toggle"
                    )
                }
            }

            // Confirm Save Floating Block
            if (hasChanges) {
                Button(
                    onClick = {
                        keyboardController?.hide()
                        viewModel.saveSettings(
                            AppSettings(ipVal, portVal, mockEnabled, onDeviceParsing, ttsEnabled)
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_settings_button")
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SAVE CHANGES", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                }
            }

            // Back door version tags
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SEVA Phone v1.0 • iQOO Hackathon 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryDark.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = ElectricOrange, modifier = Modifier.size(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = ElectricOrange,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun ToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ElectricOrange.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = ElectricOrange, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = TextSecondaryDark,
                lineHeight = 14.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricOrange,
                uncheckedThumbColor = TextSecondaryDark,
                uncheckedTrackColor = BorderColorDark
            )
        )
    }
}
