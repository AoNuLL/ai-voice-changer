package com.voicechanger.domain.repository

import com.voicechanger.domain.model.AppSettings
import com.voicechanger.domain.model.VoicePreset
import kotlinx.coroutines.flow.Flow

interface VoiceChangerRepository {
    fun getPresets(): Flow<List<VoicePreset>>
    suspend fun saveCustomPreset(preset: VoicePreset)
    suspend fun deletePreset(presetId: String)
    suspend fun updateSettings(settings: AppSettings)
    fun getSettings(): Flow<AppSettings>
    suspend fun setCurrentPreset(presetId: String)
}
