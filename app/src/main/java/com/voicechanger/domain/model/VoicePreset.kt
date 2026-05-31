package com.voicechanger.domain.model

data class VoicePreset(
    val id: String,
    val name: String,
    val type: PresetType,
    val pitch: Float,
    val speed: Float,
    val formant: Float,
    val modelPath: String?,
    val isBuiltIn: Boolean,
    val iconRes: Int
)
