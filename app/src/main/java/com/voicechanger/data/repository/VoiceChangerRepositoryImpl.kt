package com.voicechanger.data.repository

import com.voicechanger.data.local.SettingsDao
import com.voicechanger.data.local.SettingsEntity
import com.voicechanger.data.local.VoicePresetDao
import com.voicechanger.data.local.VoicePresetEntity
import com.voicechanger.domain.model.AppSettings
import com.voicechanger.domain.model.PresetType
import com.voicechanger.domain.model.VoicePreset
import com.voicechanger.domain.repository.VoiceChangerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceChangerRepositoryImpl @Inject constructor(
    private val voicePresetDao: VoicePresetDao,
    private val settingsDao: SettingsDao
) : VoiceChangerRepository {

    override fun getPresets(): Flow<List<VoicePreset>> {
        return voicePresetDao.getAllPresets().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveCustomPreset(preset: VoicePreset) {
        voicePresetDao.insertPreset(preset.toEntity())
    }

    override suspend fun deletePreset(presetId: String) {
        voicePresetDao.deletePreset(presetId)
    }

    override suspend fun updateSettings(settings: AppSettings) {
        settingsDao.setSetting(SettingsEntity("currentPresetId", settings.currentPresetId))
        settingsDao.setSetting(SettingsEntity("isFloatingWindowEnabled", settings.isFloatingWindowEnabled.toString()))
        settingsDao.setSetting(SettingsEntity("isDarkTheme", settings.isDarkTheme.toString()))
        settingsDao.setSetting(SettingsEntity("pitch", settings.pitch.toString()))
        settingsDao.setSetting(SettingsEntity("speed", settings.speed.toString()))
        settingsDao.setSetting(SettingsEntity("volume", settings.volume.toString()))
        settingsDao.setSetting(SettingsEntity("intensity", settings.intensity.toString()))
    }

    override fun getSettings(): Flow<AppSettings> {
        return settingsDao.getAllSettings().map { settings ->
            val map = settings.associate { it.key to it.value }
            AppSettings(
                currentPresetId = map["currentPresetId"] ?: "loli",
                isFloatingWindowEnabled = map["isFloatingWindowEnabled"]?.toBoolean() ?: false,
                isDarkTheme = map["isDarkTheme"]?.toBoolean() ?: false,
                pitch = map["pitch"]?.toFloatOrNull() ?: 0f,
                speed = map["speed"]?.toFloatOrNull() ?: 1f,
                volume = map["volume"]?.toFloatOrNull() ?: 1f,
                intensity = map["intensity"]?.toFloatOrNull() ?: 1f
            )
        }
    }

    override suspend fun setCurrentPreset(presetId: String) {
        settingsDao.setSetting(SettingsEntity("currentPresetId", presetId))
    }

    private fun VoicePresetEntity.toDomain(): VoicePreset {
        return VoicePreset(
            id = id,
            name = name,
            type = try { PresetType.valueOf(type) } catch (e: Exception) { PresetType.CUSTOM },
            pitch = pitch,
            speed = speed,
            formant = formant,
            modelPath = modelPath,
            isBuiltIn = isBuiltIn,
            iconRes = 0
        )
    }

    private fun VoicePreset.toEntity(): VoicePresetEntity {
        return VoicePresetEntity(
            id = id,
            name = name,
            type = type.name,
            pitch = pitch,
            speed = speed,
            formant = formant,
            modelPath = modelPath,
            isBuiltIn = isBuiltIn,
            iconName = name.lowercase()
        )
    }
}
