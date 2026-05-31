package com.voicechanger.domain.model

data class AIModelConfig(
    val id: String,
    val name: String,
    val type: PresetType,
    val modelPath: String,
    val description: String,
    val isDownloaded: Boolean = false,
    val fileSize: Long = 0
)

data class ModelDownloadProgress(
    val modelId: String,
    val progress: Float,
    val isComplete: Boolean,
    val error: String? = null
)
