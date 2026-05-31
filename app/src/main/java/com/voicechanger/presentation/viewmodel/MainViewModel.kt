package com.voicechanger.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voicechanger.core.audio.capture.AudioCaptureManager
import com.voicechanger.core.audio.player.AudioPlayerManager
import com.voicechanger.core.engine.AIVoiceChangerEngine
import com.voicechanger.core.engine.ModelDownloadManager
import com.voicechanger.domain.model.AppSettings
import com.voicechanger.domain.model.VoicePreset
import com.voicechanger.domain.model.VoiceParams
import com.voicechanger.domain.usecase.GetSettingsUseCase
import com.voicechanger.domain.usecase.GetVoicePresetsUseCase
import com.voicechanger.domain.usecase.UpdateSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val presets: List<VoicePreset> = emptyList(),
    val selectedPreset: VoicePreset? = null,
    val settings: AppSettings = AppSettings(),
    val isVoiceChangerActive: Boolean = false,
    val isRecording: Boolean = false,
    val hasRecordPermission: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val isAIMode: Boolean = false,
    val isModelLoaded: Boolean = false,
    val modelDownloadProgress: Map<String, Float> = emptyMap()
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getVoicePresetsUseCase: GetVoicePresetsUseCase,
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val audioCaptureManager: AudioCaptureManager,
    private val audioPlayerManager: AudioPlayerManager,
    private val aiVoiceChangerEngine: AIVoiceChangerEngine,
    private val modelDownloadManager: ModelDownloadManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadPresets()
        loadSettings()
        observeDownloadProgress()
    }

    private fun observeDownloadProgress() {
        viewModelScope.launch {
            modelDownloadManager.downloadProgress.collect { progressMap ->
                val progress = progressMap.mapValues { it.value.progress }
                _uiState.value = _uiState.value.copy(modelDownloadProgress = progress)
            }
        }
    }

    private fun loadPresets() {
        viewModelScope.launch {
            getVoicePresetsUseCase().collect { presets ->
                if (presets.isEmpty()) {
                    initializeDefaultPresets()
                } else {
                    _uiState.value = _uiState.value.copy(
                        presets = presets,
                        selectedPreset = presets.find { it.id == _uiState.value.settings.currentPresetId }
                            ?: presets.firstOrNull()
                    )
                }
            }
        }
    }

    private fun loadSettings() {
        viewModelScope.launch {
            getSettingsUseCase().collect { settings ->
                _uiState.value = _uiState.value.copy(settings = settings)
            }
        }
    }

    private fun initializeDefaultPresets() {
        val defaultPresets = listOf(
            VoicePreset("loli", "萌妹音", com.voicechanger.domain.model.PresetType.LOLI, 6f, 1.1f, 1f, null, true, 0),
            VoicePreset("yujie", "御姐音", com.voicechanger.domain.model.PresetType.YUJIE, 3f, 1f, 1f, null, true, 0),
            VoicePreset("qingshu", "青叔音", com.voicechanger.domain.model.PresetType.QINGSHU, -3f, 0.95f, 1f, null, true, 0),
            VoicePreset("dashu", "大叔音", com.voicechanger.domain.model.PresetType.DASHU, -6f, 0.9f, 1f, null, true, 0),
            VoicePreset("robot", "机器人", com.voicechanger.domain.model.PresetType.ROBOT, 0f, 1f, 0.5f, null, true, 0),
            VoicePreset("cartoon", "卡通音", com.voicechanger.domain.model.PresetType.CARTOON, 8f, 1.2f, 1f, null, true, 0),
            VoicePreset("monster", "怪物音", com.voicechanger.domain.model.PresetType.MONSTER, -8f, 0.85f, 0.8f, null, true, 0),
            VoicePreset("baby", "婴儿音", com.voicechanger.domain.model.PresetType.BABY, 10f, 1.3f, 1f, null, true, 0)
        )
        _uiState.value = _uiState.value.copy(
            presets = defaultPresets,
            selectedPreset = defaultPresets.firstOrNull()
        )
    }

    fun selectPreset(preset: VoicePreset) {
        _uiState.value = _uiState.value.copy(selectedPreset = preset)
        aiVoiceChangerEngine.loadPreset(preset)

        if (_uiState.value.isAIMode) {
            downloadModelForPreset(preset)
        }

        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(currentPresetId = preset.id))
        }
    }

    private fun downloadModelForPreset(preset: VoicePreset) {
        viewModelScope.launch {
            val modelId = "${preset.type.name.lowercase()}_voice"
            if (!modelDownloadManager.isModelDownloaded(modelId)) {
                modelDownloadManager.downloadModel(modelId)
            }
        }
    }

    fun toggleAIMode() {
        val newMode = !_uiState.value.isAIMode
        aiVoiceChangerEngine.setAIMode(newMode)
        _uiState.value = _uiState.value.copy(isAIMode = newMode, isModelLoaded = aiVoiceChangerEngine.isAIMode())
    }

    fun toggleVoiceChanger() {
        val isActive = _uiState.value.isVoiceChangerActive
        if (isActive) {
            stopVoiceChanger()
        } else {
            startVoiceChanger()
        }
    }

    private fun startVoiceChanger() {
        if (!audioCaptureManager.hasPermission()) {
            return
        }

        aiVoiceChangerEngine.startProcessing()
        _uiState.value = _uiState.value.copy(isVoiceChangerActive = true)

        viewModelScope.launch {
            audioCaptureManager.startCapture()
            audioPlayerManager.startPlayer()

            audioCaptureManager.audioFlow.collect { audioData ->
                val processed = aiVoiceChangerEngine.process(audioData)
                audioPlayerManager.playAudio(processed)
            }
        }
    }

    private fun stopVoiceChanger() {
        audioCaptureManager.stopCapture()
        audioPlayerManager.stopPlayer()
        aiVoiceChangerEngine.stopProcessing()
        _uiState.value = _uiState.value.copy(isVoiceChangerActive = false)
    }

    fun updatePitch(pitch: Float) {
        val newParams = VoiceParams(pitch = pitch, speed = _uiState.value.settings.speed)
        aiVoiceChangerEngine.setParameters(newParams)
        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(pitch = pitch))
        }
    }

    fun updateSpeed(speed: Float) {
        val newParams = VoiceParams(pitch = _uiState.value.settings.pitch, speed = speed)
        aiVoiceChangerEngine.setParameters(newParams)
        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(speed = speed))
        }
    }

    fun updateVolume(volume: Float) {
        audioPlayerManager.setVolume(volume)
        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(volume = volume))
        }
    }

    fun updateIntensity(intensity: Float) {
        val newParams = VoiceParams(
            pitch = _uiState.value.settings.pitch,
            speed = _uiState.value.settings.speed,
            intensity = intensity
        )
        aiVoiceChangerEngine.setParameters(newParams)
        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(intensity = intensity))
        }
    }

    fun setRecordPermission(granted: Boolean) {
        _uiState.value = _uiState.value.copy(hasRecordPermission = granted)
    }

    fun setOverlayPermission(granted: Boolean) {
        _uiState.value = _uiState.value.copy(hasOverlayPermission = granted)
    }

    fun toggleFloatingWindow() {
        val newValue = !_uiState.value.settings.isFloatingWindowEnabled
        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(isFloatingWindowEnabled = newValue))
        }
    }

    fun toggleDarkTheme() {
        val newValue = !_uiState.value.settings.isDarkTheme
        viewModelScope.launch {
            updateSettingsUseCase(_uiState.value.settings.copy(isDarkTheme = newValue))
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopVoiceChanger()
    }
}
