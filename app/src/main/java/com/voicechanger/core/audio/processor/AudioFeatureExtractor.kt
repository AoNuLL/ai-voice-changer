package com.voicechanger.core.audio.processor

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@Singleton
class AudioFeatureExtractor @Inject constructor() {

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val N_FFT = 2048
        private const val N_MELS = 40
        private const val N_MFCC = 13
        private const val HOP_LENGTH = 512
    }

    data class AudioFeatures(
        val mfcc: Array<FloatArray>,
        val f0: FloatArray,
        val spectralCentroid: FloatArray
    )

    fun extractMFCC(audio: ShortArray): Array<FloatArray> {
        val nFrames = 1 + (audio.size - N_FFT) / HOP_LENGTH
        val mfcc = Array(nFrames) { FloatArray(N_MFCC) }

        val melBank = createMelFilterBank()
        val dctMatrix = createDCTMatrix(N_MFCC, N_MELS)

        for (frameIndex in 0 until nFrames) {
            val frameStart = frameIndex * HOP_LENGTH
            val frame = if (frameStart + N_FFT <= audio.size) {
                audio.copyOfRange(frameStart, frameStart + N_FFT)
            } else {
                ShortArray(N_FFT)
            }

            val windowed = applyHannWindow(frame)
            val spectrum = fft(windowed)
            val melSpectrum = applyMelFilterBank(spectrum, melBank)
            val logMel = melSpectrum.map { ln(it + 1e-10f) }.toFloatArray()

            for (i in 0 until N_MFCC) {
                var sum = 0f
                for (j in 0 until N_MELS) {
                    sum += dctMatrix[i][j] * logMel[j]
                }
                mfcc[frameIndex][i] = sum
            }
        }

        return mfcc
    }

    fun extractF0(audio: ShortArray): FloatArray {
        val nFrames = 1 + (audio.size - N_FFT) / HOP_LENGTH
        val f0 = FloatArray(nFrames)

        for (frameIndex in 0 until nFrames) {
            val frameStart = frameIndex * HOP_LENGTH
            val frame = if (frameStart + N_FFT <= audio.size) {
                audio.copyOfRange(frameStart, frameStart + N_FFT)
            } else {
                ShortArray(N_FFT)
            }

            f0[frameIndex] = autoCorrelate(frame)
        }

        return f0
    }

    private fun autoCorrelate(frame: ShortArray): Float {
        val n = frame.size
        val floatFrame = FloatArray(n) { frame[it].toFloat() }

        var energy = 0f
        for (sample in floatFrame) {
            energy += sample * sample
        }

        if (energy == 0f) return 0f

        val correlations = FloatArray(n / 2)
        for (lag in 0 until n / 2) {
            var sum = 0f
            for (i in 0 until n - lag) {
                sum += floatFrame[i] * floatFrame[i + lag]
            }
            correlations[lag] = sum / energy
        }

        var bestLag = 0
        var bestCorrelation = 0f
        val minLag = SAMPLE_RATE / 500
        val maxLag = SAMPLE_RATE / 50

        for (lag in minLag until minOf(maxLag, correlations.size)) {
            if (correlations[lag] > bestCorrelation) {
                bestCorrelation = correlations[lag]
                bestLag = lag
            }
        }

        return if (bestLag > 0 && bestCorrelation > 0.5f) {
            SAMPLE_RATE.toFloat() / bestLag
        } else {
            0f
        }
    }

    private fun createMelFilterBank(): Array<FloatArray> {
        val melMin = 2595f * ln(1f + 300f / 700f)
        val melMax = 2595f * ln(1f + 8000f / 700f)
        val melPoints = FloatArray(N_MELS + 2) { i ->
            melMin + (melMax - melMin) * i / (N_MELS + 1)
        }
        val freqPoints = melPoints.map { 700f * (exp(it / 2595f) - 1f) }.toFloatArray()
        val binPoints = freqPoints.map { ((N_FFT + 1) * it / SAMPLE_RATE).toInt() }.toIntArray()

        return Array(N_MELS) { i ->
            FloatArray(N_FFT / 2 + 1) { j ->
                val left = if (j >= binPoints[i] && j < binPoints[i + 1]) {
                    (j - binPoints[i]).toFloat() / (binPoints[i + 1] - binPoints[i])
                } else 0f
                val right = if (j >= binPoints[i + 1] && j < binPoints[i + 2]) {
                    (binPoints[i + 2] - j).toFloat() / (binPoints[i + 2] - binPoints[i + 1])
                } else 0f
                minOf(left, right).coerceAtLeast(0f)
            }
        }
    }

    private fun createDCTMatrix(nMfcc: Int, nMels: Int): Array<FloatArray> {
        return Array(nMfcc) { i ->
            FloatArray(nMels) { j ->
                val cos = cos(PI.toFloat() * i * (2 * j + 1) / (2 * nMels))
                cos * sqrt(2f / nMels)
            }
        }
    }

    private fun applyHannWindow(frame: ShortArray): FloatArray {
        return FloatArray(frame.size) { i ->
            val window = 0.5f * (1 - kotlin.math.cos(2f * Math.PI.toFloat() * i / (frame.size - 1)))
            frame[i].toFloat() * window
        }
    }

    private fun fft(input: FloatArray): FloatArray {
        val n = input.size
        if (n == 1) return floatArrayOf(input[0], 0f)

        val even = FloatArray(n / 2)
        val odd = FloatArray(n / 2)
        for (i in 0 until n / 2) {
            even[i] = input[2 * i]
            odd[i] = input[2 * i + 1]
        }

        val evenFFT = fft(even)
        val oddFFT = fft(odd)

        val result = FloatArray(n)
        for (k in 0 until n / 2) {
            val angle = (-2 * Math.PI * k / n).toFloat()
            val t = FloatArray(2) {
                oddFFT[k * 2 / (n / 2)]
            }
            t[0] = kotlin.math.cos(angle) * t[0] - kotlin.math.sin(angle) * t[1]
            t[1] = kotlin.math.sin(angle) * t[0] + kotlin.math.cos(angle) * t[1]

            result[k] = evenFFT[k] + t[0]
            result[k + n / 2] = evenFFT[k] - t[0]
        }

        return result
    }

    private fun applyMelFilterBank(spectrum: FloatArray, melBank: Array<FloatArray>): FloatArray {
        return FloatArray(melBank.size) { i ->
            var sum = 0f
            for (j in spectrum.indices) {
                sum += spectrum[j] * melBank[i][j]
            }
            sum
        }
    }
}
