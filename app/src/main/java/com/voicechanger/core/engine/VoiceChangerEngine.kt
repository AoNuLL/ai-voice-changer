package com.voicechanger.core.engine

import com.voicechanger.domain.model.VoiceParams
import com.voicechanger.domain.model.VoicePreset
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

@Singleton
class VoiceChangerEngine @Inject constructor() {

    private var currentParams = VoiceParams()
    private var currentPreset: VoicePreset? = null
    private var isProcessing = false

    companion object {
        private const val SAMPLE_RATE = 44100
    }

    fun loadPreset(preset: VoicePreset) {
        currentPreset = preset
        currentParams = VoiceParams(
            pitch = preset.pitch,
            speed = preset.speed,
            volume = 1f,
            intensity = 1f
        )
    }

    fun setParameters(params: VoiceParams) {
        currentParams = params
    }

    fun process(audioData: ShortArray): ShortArray {
        if (!isProcessing) return audioData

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

    fun getLatency(): Long = 50
}
