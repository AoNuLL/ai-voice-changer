package com.voicechanger.domain.usecase

import com.voicechanger.domain.model.VoicePreset
import com.voicechanger.domain.repository.VoiceChangerRepository
import javax.inject.Inject

class SaveCustomPresetUseCase @Inject constructor(
    private val repository: VoiceChangerRepository
) {
    suspend operator fun invoke(preset: VoicePreset) {
        repository.saveCustomPreset(preset)
    }
}

class DeletePresetUseCase @Inject constructor(
    private val repository: VoiceChangerRepository
) {
    suspend operator fun invoke(presetId: String) {
        repository.deletePreset(presetId)
    }
}
