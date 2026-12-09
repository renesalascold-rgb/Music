package com.rene.musicpp.playback

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.Equalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Ecualizador del sistema conectado al reproductor. Guarda tus ajustes entre sesiones. */
object EqualizerManager {

    data class Band(val index: Int, val centerHz: Int, val level: Int)

    data class State(
        val available: Boolean = false,
        val enabled: Boolean = false,
        val bands: List<Band> = emptyList(),
        val minLevel: Int = -1500,
        val maxLevel: Int = 1500,
        val presets: List<String> = emptyList(),
        val preset: Int = -1,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private var eq: Equalizer? = null
    private var sessionId = 0
    private var prefs: SharedPreferences? = null

    fun attach(context: Context, audioSessionId: Int) {
        if (audioSessionId <= 0) return
        if (audioSessionId == sessionId && eq != null) return
        releaseEq()
        val p = context.applicationContext.getSharedPreferences("equalizer", Context.MODE_PRIVATE)
        prefs = p
        try {
            val e = Equalizer(0, audioSessionId)
            eq = e
            sessionId = audioSessionId
            val preset = p.getInt("preset", -1)
            if (preset >= 0 && preset < e.numberOfPresets.toInt()) {
                e.usePreset(preset.toShort())
            } else {
                for (i in 0 until e.numberOfBands.toInt()) {
                    if (p.contains("band_$i")) e.setBandLevel(i.toShort(), p.getInt("band_$i", 0).toShort())
                }
            }
            e.setEnabled(p.getBoolean("enabled", false))
            publish(preset)
        } catch (t: Throwable) {
            releaseEq()
            _state.value = State()
        }
    }

    private fun publish(preset: Int = _state.value.preset) {
        val e = eq ?: return
        try {
            val range = e.bandLevelRange
            val bands = (0 until e.numberOfBands.toInt()).map { i ->
                Band(i, e.getCenterFreq(i.toShort()) / 1000, e.getBandLevel(i.toShort()).toInt())
            }
            val presets = (0 until e.numberOfPresets.toInt()).map { e.getPresetName(it.toShort()) }
            _state.value = State(
                available = true,
                enabled = e.enabled,
                bands = bands,
                minLevel = range[0].toInt(),
                maxLevel = range[1].toInt(),
                presets = presets,
                preset = preset,
            )
        } catch (t: Throwable) {
            _state.value = State()
        }
    }

    fun setEnabled(on: Boolean) {
        val e = eq ?: return
        runCatching { e.setEnabled(on) }
        prefs?.edit()?.putBoolean("enabled", on)?.apply()
        publish()
    }

    fun setBand(index: Int, level: Int) {
        val e = eq ?: return
        runCatching { e.setBandLevel(index.toShort(), level.toShort()) }
        prefs?.edit()?.putInt("band_$index", level)?.putInt("preset", -1)?.apply()
        publish(-1)
    }

    fun usePreset(index: Int) {
        val e = eq ?: return
        runCatching { e.usePreset(index.toShort()) }
        val edit = prefs?.edit() ?: return publish(index)
        edit.putInt("preset", index)
        runCatching {
            for (i in 0 until e.numberOfBands.toInt()) edit.putInt("band_$i", e.getBandLevel(i.toShort()).toInt())
        }
        edit.apply()
        publish(index)
    }

    fun reset() {
        val e = eq ?: return
        val edit = prefs?.edit()
        runCatching {
            for (i in 0 until e.numberOfBands.toInt()) {
                e.setBandLevel(i.toShort(), 0)
                edit?.putInt("band_$i", 0)
            }
        }
        edit?.putInt("preset", -1)?.apply()
        publish(-1)
    }

    fun release() {
        releaseEq()
        _state.value = State()
    }

    private fun releaseEq() {
        runCatching { eq?.release() }
        eq = null
        sessionId = 0
    }
}
