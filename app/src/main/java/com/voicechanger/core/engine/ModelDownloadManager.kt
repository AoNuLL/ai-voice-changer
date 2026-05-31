package com.voicechanger.core.engine

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelDownloadManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _downloadProgress = MutableStateFlow<Map<String, ModelDownloadProgress>>(emptyMap())
    val downloadProgress: Flow<Map<String, ModelDownloadProgress>> = _downloadProgress.asStateFlow()

    private val modelsDir: File by lazy {
        File(context.filesDir, "models").also { it.mkdirs() }
    }

    companion object {
        private val MODEL_URLS = mapOf(
            "loli_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/loli_voice.tflite",
            "yujie_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/yujie_voice.tflite",
            "qingshu_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/qingshu_voice.tflite",
            "dashu_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/dashu_voice.tflite",
            "robot_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/robot_voice.tflite",
            "cartoon_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/cartoon_voice.tflite",
            "monster_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/monster_voice.tflite",
            "baby_voice" to "https://github.com/remshon/voice-models/releases/download/v1.0/baby_voice.tflite"
        )
    }

    sealed class DownloadResult {
        data class Success(val filePath: String) : DownloadResult()
        data class Error(val message: String) : DownloadResult()
    }

    suspend fun downloadModel(modelId: String): DownloadResult = withContext(Dispatchers.IO) {
        val url = MODEL_URLS[modelId] ?: return@withContext DownloadResult.Error("Unknown model: $modelId")
        val outputFile = File(modelsDir, "${modelId}.tflite")

        if (outputFile.exists()) {
            return@withContext DownloadResult.Success(outputFile.absolutePath)
        }

        updateProgress(modelId, 0f, false)

        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connect()

            val fileLength = connection.contentLength
            var downloadedLength = 0L

            connection.inputStream.use { input ->
                FileOutputStream(outputFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int

                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        downloadedLength += bytesRead

                        if (fileLength > 0) {
                            val progress = downloadedLength.toFloat() / fileLength
                            updateProgress(modelId, progress, false)
                        }
                    }
                }
            }

            updateProgress(modelId, 1f, true)
            DownloadResult.Success(outputFile.absolutePath)
        } catch (e: Exception) {
            outputFile.delete()
            updateProgress(modelId, 0f, true, e.message)
            DownloadResult.Error(e.message ?: "Download failed")
        }
    }

    private fun updateProgress(modelId: String, progress: Float, isComplete: Boolean, error: String? = null) {
        val current = _downloadProgress.value.toMutableMap()
        current[modelId] = ModelDownloadProgress(modelId, progress, isComplete, error)
        _downloadProgress.value = current
    }

    fun isModelDownloaded(modelId: String): Boolean {
        return File(modelsDir, "${modelId}.tflite").exists()
    }

    fun getModelPath(modelId: String): String? {
        val file = File(modelsDir, "${modelId}.tflite")
        return if (file.exists()) file.absolutePath else null
    }

    fun getDownloadedModels(): List<String> {
        return modelsDir.listFiles()
            ?.filter { it.extension == "tflite" }
            ?.map { it.nameWithoutExtension }
            ?: emptyList()
    }

    fun deleteModel(modelId: String): Boolean {
        return File(modelsDir, "${modelId}.tflite").delete()
    }

    fun getModelsDir(): String = modelsDir.absolutePath
}

data class ModelDownloadProgress(
    val modelId: String,
    val progress: Float,
    val isComplete: Boolean,
    val error: String? = null
)
