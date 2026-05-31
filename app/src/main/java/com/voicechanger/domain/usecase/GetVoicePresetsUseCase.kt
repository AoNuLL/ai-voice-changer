package com.voicechanger.domain.usecase

import com.voicechanger.domain.model.VoicePreset
import com.voicechanger.domain.repository.VoiceChangerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVoicePresetsUseCase @Inject constructor(
    private val repository: VoiceChangerRepository
) {
    operator fun invoke(): Flow<List<VoicePreset>> = repository.getPresets()
}
