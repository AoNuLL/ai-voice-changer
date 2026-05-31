package com.voicechanger.domain.model

data class AppSettings(
    val currentPresetId: String = "loli",
    val isFloatingWindowEnabled: Boolean = false,
    val isDarkTheme: Boolean = false,
    val pitch: Float = 0f,
    val speed: Float = 1f,
    val volume: Float = 1f,
    val intensity: Float = 1f
)
