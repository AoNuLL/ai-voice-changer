package com.voicechanger.core.engine

import com.voicechanger.domain.model.PresetType
import com.voicechanger.domain.model.VoiceParams
import com.voicechanger.domain.model.VoicePreset
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

@Singleton
class AIVoiceChangerEngine @Inject constructor(
    private val aiModelManager: AIVoiceModelManager
) {

    private var currentParams = VoiceParams()
    private var currentPreset: VoicePreset? = null
    private var isProcessing = false
    private var useAIMode = false
    private var currentAIModel: String? = null

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val TARGET_SAMPLE_RATE = 16000

        private val PRESET_TO_MODEL = mapOf(
            PresetType.LOLI to "models/loli_voice.tflite",
            PresetType.YUJIE to "models/yujie_voice.tflite",
            PresetType.QINGSHU to "models/qingshu_voice.tflite",
            PresetType.DASHU to "models/dashu_voice.tflite",
            PresetType.ROBOT to "models/robot_voice.tflite",
            PresetType.CARTOON to "models/cartoon_voice.tflite",
            PresetType.MONSTER to "models/monster_voice.tflite",
            PresetType.BABY to "models/baby_voice.tflite"
        )
    }

    fun loadPreset(preset: VoicePreset) {
        currentPreset = preset
        currentParams = VoiceParams(
            pitch = preset.pitch,
            speed = preset.speed,
            volume = 1f,
            intensity = 1f
        )

        val modelPath = if (preset.isBuiltIn) PRESET_TO_MODEL[preset.type] else preset.modelPath

        if (modelPath != null && useAIMode) {
            loadAIModel(modelPath)
        }
    }

    private fun loadAIModel(modelPath: String) {
        val result = kotlinx.coroutines.runBlocking {
            aiModelManager.loadModel(modelPath)
        }

        when (result) {
            is AIVoiceModelManager.ModelLoadResult.Success -> {
                currentAIModel = modelPath
            }
            is AIVoiceModelManager.ModelLoadResult.Error -> {
                useAIMode = false
            }
        }
    }

    fun setParameters(params: VoiceParams) {
        currentParams = params
    }

    fun setAIMode(enabled: Boolean) {
        if (enabled && currentPreset != null) {
            val modelPath = PRESET_TO_MODEL[currentPreset?.type]
            if (modelPath != null) {
                loadAIModel(modelPath)
            }
        }
        useAIMode = enabled

        if (!enabled) {
            aiModelManager.unloadModel()
            currentAIModel = null
        }
    }

    fun isAIMode(): Boolean = useAIMode

    fun process(audioData: ShortArray): ShortArray {
        if (!isProcessing) return audioData

        val resampledAudio = resample(audioData, SAMPLE_RATE, TARGET_SAMPLE_RATE)

        val processedAudio = if (useAIMode && aiModelManager.isLoaded()) {
            processWithAI(resampledAudio)
        } else {
            processWithDSP(resampledAudio)
        }

        return resample(processedAudio, TARGET_SAMPLE_RATE, SAMPLE_RATE)
    }

    private fun processWithAI(audio: ShortArray): ShortArray {
        return when (val result = aiModelManager.processAudio(audio)) {
            is AIVoiceModelManager.ProcessResult.Success -> result.output
            is AIVoiceModelManager.ProcessResult.Error -> processWithDSP(audio)
        }
    }

    private fun processWithDSP(audioData: ShortArray): ShortArray {
        var processed = audioData

        if (currentParams.pitch != 0f) {
            processed = pitchShift(processed, currentParams.pitch)
        }

        if (currentParams.speed != 1f) {
            processed = timeStretch(processed, currentParams.speed)
        }

        if (currentParams.intensity != 1f) {
            processed = applyIntensity(processed, currentParams.intensity)
        }

        if (currentParams.volume != 1f) {
            processed = applyVolume(processed, currentParams.volume)
        }

        return processed
    }

    private fun resample(audio: ShortArray, fromRate: Int, toRate: Int): ShortArray {
        if (fromRate == toRate) return audio

        val ratio = toRate.toFloat() / fromRate
        val newLength = (audio.size * ratio).toInt()
        val result = ShortArray(newLength.coerceAtLeast(1))

        for (i in 0 until newLength) {
            val srcIndex = (i / ratio).toInt().coerceIn(0, audio.lastIndex)
            result[i] = audio[srcIndex]
        }

        return result
    }

    private fun pitchShift(audioData: ShortArray, semitones: Float): ShortArray {
        if (semitones == 0f) return audioData

        val pitchFactor = 2.0.pow(semitones / 12.0)
        val newLength = (audioData.size / pitchFactor).toInt()

        val result = ShortArray(newLength.coerceAtLeast(1))
        for (i in 0 until newLength) {
            val srcIndex = (i * pitchFactor).toInt().coerceIn(0, audioData.lastIndex)
            result[i] = audioData[srcIndex]
        }

        return result
    }

    private fun timeStretch(audioData: ShortArray, speed: Float): ShortArray {
        if (speed == 1f) return audioData

        val newLength = (audioData.size / speed).toInt()
        val result = ShortArray(newLength.coerceAtLeast(1))

        for (i in 0 until newLength) {
            val srcIndex = (i * speed).toInt().coerceIn(0, audioData.lastIndex)
            result[i] = audioData[srcIndex]
        }

        return result
    }

    private fun applyIntensity(audioData: ShortArray, intensity: Float): ShortArray {
        if (intensity == 1f) return audioData

        return audioData.map { sample ->
            (sample * intensity).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }.toShortArray()
    }

    private fun applyVolume(audioData: ShortArray, volume: Float): ShortArray {
        if (volume == 1f) return audioData

        return audioData.map { sample ->
            (sample * volume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }.toShortArray()
    }

    fun startProcessing() {
        isProcessing = true
    }

    fun stopProcessing() {
        isProcessing = false
    }

    fun isProcessing(): Boolean = isProcessing

    fun getLatency(): Long {
        return if (useAIMode && aiModelManager.isLoaded()) {
            aiModelManager.getModelLatency()
        } else {
            50
        }
    }

    fun getAvailableModels(): List<String> {
        return PRESET_TO_MODEL.values.toList()
    }

    fun getCurrentModel(): String? = currentAIModel
}
