package com.voicechanger.domain.usecase

import com.voicechanger.domain.model.AppSettings
import com.voicechanger.domain.repository.VoiceChangerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ApplyVoicePresetUseCase @Inject constructor(
    private val repository: VoiceChangerRepository
) {
    suspend operator fun invoke(presetId: String) {
        repository.setCurrentPreset(presetId)
    }
}

class GetSettingsUseCase @Inject constructor(
    private val repository: VoiceChangerRepository
) {
    operator fun invoke(): Flow<AppSettings> = repository.getSettings()
}

class UpdateSettingsUseCase @Inject constructor(
    private val repository: VoiceChangerRepository
) {
    suspend operator fun invoke(settings: AppSettings) {
        repository.updateSettings(settings)
    }
}
