package com.james.telugubible.utils

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class AudioPlayerManager {

    enum class PlayerState {
        IDLE, PREPARING, PLAYING, PAUSED
    }

    private var mediaPlayer: MediaPlayer? = null
    private var isPaused = false

    private val _playerState = MutableLiveData<PlayerState>(PlayerState.IDLE)
    val playerState: LiveData<PlayerState> = _playerState

    // New LiveData for completion event
    private val _playbackCompleted = MutableLiveData<Event<Boolean>>()
    val playbackCompleted: LiveData<Event<Boolean>> = _playbackCompleted

    fun play(url: String) {
        release()
        isPaused = false
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(url)
            _playerState.postValue(PlayerState.PREPARING)

            setOnPreparedListener {
                _playerState.postValue(PlayerState.PLAYING)
                start()
            }

            setOnCompletionListener {
                _playbackCompleted.postValue(Event(true)) // Signal completion
                release()
            }

            setOnErrorListener { _, _, _ ->
                release()
                true
            }

            prepareAsync()
        }
    }

    fun togglePlayPause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                isPaused = true
                _playerState.postValue(PlayerState.PAUSED)
            } else if (isPaused) {
                it.start()
                isPaused = false
                _playerState.postValue(PlayerState.PLAYING)
            }
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        isPaused = false
        _playerState.postValue(PlayerState.IDLE)
    }
}
