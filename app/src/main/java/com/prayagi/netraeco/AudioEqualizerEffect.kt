package com.prayagi.netraplayer

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AudioEqualizerEffect {
    data class State(
        val supported: Boolean = false,
        val enabled: Boolean = false,
        val currentPreset: Short = 0,
        val presetNames: List<String> = emptyList(),
        val bassBoostSupported: Boolean = false,
        val bassBoostEnabled: Boolean = false,
        val bassBoostStrength: Short = 0,
        val reverbSupported: Boolean = false,
        val reverbPreset: Short = 0,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var reverb: PresetReverb? = null
    private var attachedSessionId: Int = 0

    @Synchronized
    fun attach(context: Context, audioSessionId: Int) {
        if (audioSessionId == 0) return
        try {
            release()
            val eq = Equalizer(0, audioSessionId)
            val presets = mutableListOf<String>()
            for (i in 0 until eq.numberOfPresets) {
                presets.add(eq.getPresetName(i.toShort()) ?: "Preset $i")
            }
            equalizer = eq
            eq.enabled = false

            val bb = try { BassBoost(0, audioSessionId).also { if (it.strengthSupported) it.enabled = false } } catch (_: Exception) { null }
            bassBoost = bb

            val pr = try { PresetReverb(0, audioSessionId).also { it.enabled = false } } catch (_: Exception) { null }
            reverb = pr

            attachedSessionId = audioSessionId
            _state.value = State(
                supported = true,
                enabled = false,
                currentPreset = 0,
                presetNames = presets,
                bassBoostSupported = bb != null,
                bassBoostEnabled = false,
                bassBoostStrength = 0,
                reverbSupported = pr != null,
                reverbPreset = 0,
            )
        } catch (e: Exception) {
            Log.w("AudioEqualizerEffect", "Equalizer not supported", e)
            release()
        }
    }

    @Synchronized
    fun setEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
            _state.value = _state.value.copy(enabled = enabled)
        } catch (_: Exception) {}
    }

    @Synchronized
    fun setPreset(preset: Short) {
        try {
            equalizer?.usePreset(preset)
            _state.value = _state.value.copy(currentPreset = preset, enabled = true)
        } catch (_: Exception) {}
    }

    @Synchronized
    fun setBassBoost(enabled: Boolean, strength: Short = 500) {
        try {
            bassBoost?.enabled = enabled
            if (enabled && bassBoost?.strengthSupported == true) {
                bassBoost?.setStrength(strength)
            }
            _state.value = _state.value.copy(bassBoostEnabled = enabled, bassBoostStrength = strength)
        } catch (_: Exception) {}
    }

    @Synchronized
    fun setReverb(preset: Short) {
        try {
            reverb?.preset = preset
            reverb?.enabled = preset > 0
            _state.value = _state.value.copy(reverbPreset = preset)
        } catch (_: Exception) {}
    }

    @Synchronized
    fun release() {
        try { equalizer?.release() } catch (_: Exception) {}
        try { bassBoost?.release() } catch (_: Exception) {}
        try { reverb?.release() } catch (_: Exception) {}
        equalizer = null
        bassBoost = null
        reverb = null
        attachedSessionId = 0
        _state.value = State()
    }
}
