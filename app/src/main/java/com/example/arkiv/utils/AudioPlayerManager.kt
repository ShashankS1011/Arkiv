package com.example.arkiv.utils

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface PlaybackState {
    object Idle : PlaybackState
    data class Playing(val currentUrl: String, val title: String) : PlaybackState
    data class Paused(val currentUrl: String, val title: String) : PlaybackState
    data class Error(val message: String) : PlaybackState
}

object AudioPlayerManager {

    private var mediaPlayer: MediaPlayer? = null
    private var currentAudioUrl: String? = null
    private var currentAudioTitle: String? = null

    private val _playbackState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    fun playAudio(url: String, title: String) {
        if (currentAudioUrl == url && mediaPlayer != null) {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                _playbackState.value = PlaybackState.Paused(url, title)
            } else {
                mediaPlayer?.start()
                _playbackState.value = PlaybackState.Playing(url, title)
            }
            return
        }

        stopAudio()

        try {
            currentAudioUrl = url
            currentAudioTitle = title
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    mp.start()
                    _playbackState.value = PlaybackState.Playing(url, title)
                }
                setOnCompletionListener {
                    _playbackState.value = PlaybackState.Idle
                }
                setOnErrorListener { _, _, _ ->
                    _playbackState.value = PlaybackState.Error("Unable to stream audio")
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _playbackState.value = PlaybackState.Error(e.localizedMessage ?: "Playback error")
        }
    }

    fun togglePlayPause() {
        val url = currentAudioUrl ?: return
        val title = currentAudioTitle ?: ""
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                _playbackState.value = PlaybackState.Paused(url, title)
            } else {
                player.start()
                _playbackState.value = PlaybackState.Playing(url, title)
            }
        } catch (_: Exception) {}
    }

    fun stopAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
        currentAudioUrl = null
        currentAudioTitle = null
        _playbackState.value = PlaybackState.Idle
    }
}
