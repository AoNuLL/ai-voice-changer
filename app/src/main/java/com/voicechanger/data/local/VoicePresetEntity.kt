package com.voicechanger.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voice_presets")
data class VoicePresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val pitch: Float,
    val speed: Float,
    val formant: Float,
    val modelPath: String?,
    val isBuiltIn: Boolean,
    val iconName: String
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)
