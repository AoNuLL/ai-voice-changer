package com.voicechanger.presentation.ui.main

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.voicechanger.domain.model.PresetType
import com.voicechanger.domain.model.VoicePreset
import com.voicechanger.presentation.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val micPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO) { granted ->
        viewModel.setRecordPermission(granted)
    }

    LaunchedEffect(Unit) {
        viewModel.setRecordPermission(micPermissionState.status.isGranted)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "AI Voice Changer",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Free Forever",
                            fontSize = 10.sp,
                            color = Color(0xFF4CAF50)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Navigate to settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AIModeToggle(
                isAIMode = uiState.isAIMode,
                onToggle = { viewModel.toggleAIMode() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select Voice Preset",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            PresetSelector(
                presets = uiState.presets,
                selectedPreset = uiState.selectedPreset,
                onPresetSelected = { viewModel.selectPreset(it) }
            )

            Spacer(modifier = Modifier.height(32.dp))

            VoiceChangerButton(
                isActive = uiState.isVoiceChangerActive,
                hasPermission = micPermissionState.status.isGranted,
                onClick = {
                    if (micPermissionState.status.isGranted) {
                        viewModel.toggleVoiceChanger()
                    } else {
                        micPermissionState.launchPermissionRequest()
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (!micPermissionState.status.isGranted) {
                Text(
                    text = "Microphone permission is required to use voice changer",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            RecordButton(
                isRecording = uiState.isRecording,
                hasPermission = micPermissionState.status.isGranted,
                onClick = { /* TODO: Implement recording */ }
            )
        }
    }
}

@Composable
fun PresetSelector(
    presets: List<VoicePreset>,
    selectedPreset: VoicePreset?,
    onPresetSelected: (VoicePreset) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(presets) { preset ->
            PresetCard(
                preset = preset,
                isSelected = preset.id == selectedPreset?.id,
                onClick = { onPresetSelected(preset) }
            )
        }
    }
}

@Composable
fun PresetCard(
    preset: VoicePreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when (preset.type) {
        PresetType.LOLI -> Color(0xFFFFB6C1)
        PresetType.YUJIE -> Color(0xFFDEB887)
        PresetType.QINGSHU -> Color(0xFF87CEEB)
        PresetType.DASHU -> Color(0xFFA9A9A9)
        PresetType.ROBOT -> Color(0xFF708090)
        PresetType.CARTOON -> Color(0xFFFFD700)
        PresetType.MONSTER -> Color(0xFF32CD32)
        PresetType.BABY -> Color(0xFFFFE4E1)
        PresetType.CUSTOM -> Color(0xFFADD8E6)
    }

    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) backgroundColor else backgroundColor.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset.name.first().toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = backgroundColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = preset.name,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun VoiceChangerButton(
    isActive: Boolean,
    hasPermission: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isActive) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
        ),
        shape = RoundedCornerShape(28.dp)
    ) {
        Icon(
            imageVector = if (isActive) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isActive) "Stop Voice Changer" else "Start Voice Changer",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RecordButton(
    isRecording: Boolean,
    hasPermission: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isRecording) Color(0xFFF44336) else MaterialTheme.colorScheme.secondary
        ),
        enabled = hasPermission,
        shape = RoundedCornerShape(24.dp)
    ) {
        Text(
            text = if (isRecording) "Stop Recording" else "Start Recording",
            fontSize = 14.sp
        )
    }
}

@Composable
fun AIModeToggle(
    isAIMode: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAIMode) Color(0xFF2196F3).copy(alpha = 0.1f) 
                           else Color(0xFF9E9E9E).copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isAIMode) "AI Mode" else "DSP Mode",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAIMode) "AI-powered voice conversion" else "Fast & offline processing",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isAIMode) Color(0xFF2196F3) else Color(0xFF9E9E9E)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isAIMode) "AI" else "DSP",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
