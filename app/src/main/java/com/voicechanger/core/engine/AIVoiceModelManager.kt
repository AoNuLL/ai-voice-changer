package com.voicechanger.core.engine

import android.content.Context
import android.content.res.AssetFileDescriptor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.io.IOException
import java.nio.MappedByteBuffer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AIVoiceModelManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var interpreter: Interpreter? = null
    private var currentModelPath: String? = null
    private var isModelLoaded = false

    companion object {
        private const val SAMPLE_RATE = 16000
        private const val INPUT_LENGTH = 256
        private const val OUTPUT_LENGTH = 256
    }

    sealed class ModelLoadResult {
        object Success : ModelLoadResult()
        data class Error(val message: String) : ModelLoadResult()
    }

    sealed class ProcessResult {
        data class Success(val output: ShortArray) : ProcessResult()
        data class Error(val message: String) : ProcessResult()
    }

    suspend fun loadModel(modelPath: String): ModelLoadResult = withContext(Dispatchers.IO) {
        try {
            if (currentModelPath == modelPath && isModelLoaded) {
                return@withContext ModelLoadResult.Success
            }

            unloadModel()

            val modelBuffer = loadModelFile(modelPath)
            if (modelBuffer == null) {
                return@withContext ModelLoadResult.Error("Failed to load model file: $modelPath")
            }

            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }

            interpreter = Interpreter(modelBuffer, options)

            currentModelPath = modelPath
            isModelLoaded = true
            ModelLoadResult.Success
        } catch (e: Exception) {
            ModelLoadResult.Error("Failed to load model: ${e.message}")
        }
    }

    private fun loadModelFile(modelPath: String): MappedByteBuffer? {
        return try {
            FileUtil.loadMappedFile(context, modelPath)
        } catch (e: IOException) {
            null
        }
    }

    fun processAudio(inputAudio: ShortArray): ProcessResult {
        if (!isModelLoaded || interpreter == null) {
            return ProcessResult.Error("Model not loaded")
        }

        return try {
            val inputBuffer = convertToModelInput(inputAudio)
            val outputBuffer = Array(1) { FloatArray(OUTPUT_LENGTH) }

            interpreter?.run(inputBuffer, outputBuffer)

            val outputAudio = convertFromModelOutput(outputBuffer[0])
            ProcessResult.Success(outputAudio)
        } catch (e: Exception) {
            ProcessResult.Error("Processing error: ${e.message}")
        }
    }

    private fun convertToModelInput(audio: ShortArray): Array<FloatArray> {
        val input = Array(1) { FloatArray(INPUT_LENGTH) }

        for (i in 0 until minOf(audio.size, INPUT_LENGTH)) {
            input[0][i] = audio[i].toFloat() / 32768f
        }

        return input
    }

    private fun convertFromModelOutput(output: FloatArray): ShortArray {
        return ShortArray(output.size) { i ->
            (output[i] * 32768f).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    fun unloadModel() {
        try {
            interpreter?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            interpreter = null
            currentModelPath = null
            isModelLoaded = false
        }
    }

    fun isLoaded(): Boolean = isModelLoaded

    fun getModelLatency(): Long {
        return if (isModelLoaded) 50 else 0
    }
}
