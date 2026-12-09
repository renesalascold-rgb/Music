package com.rene.musicpp.playback

import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Temporizador para dormir: baja el volumen poco a poco y pausa la música. */
object SleepTimer {
    private const val FADE_MS = 8_000L
    private const val FADE_STEPS = 16

    private val scope = MainScope()
    private var job: Job? = null

    private val _endsAt = MutableStateFlow<Long?>(null)
    val endsAt: StateFlow<Long?> = _endsAt.asStateFlow()

    fun start(minutes: Int) {
        cancel()
        val total = minutes * 60_000L
        _endsAt.value = System.currentTimeMillis() + total
        job = scope.launch {
            var originalVolume: Float? = null
            try {
                delay((total - FADE_MS).coerceAtLeast(0))
                val player = PlaybackService.current
                if (player != null) {
                    val start = player.volume
                    originalVolume = start
                    repeat(FADE_STEPS) { k ->
                        player.volume = start * (1f - (k + 1f) / FADE_STEPS)
                        delay(FADE_MS / FADE_STEPS)
                    }
                    player.pause()
                }
            } finally {
                originalVolume?.let { PlaybackService.current?.volume = it }
                // Solo limpia si este sigue siendo el temporizador activo.
                if (job === coroutineContext[Job]) {
                    job = null
                    _endsAt.value = null
                }
            }
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        _endsAt.value = null
    }
}
