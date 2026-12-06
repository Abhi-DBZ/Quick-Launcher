package com.quicklauncher.app.core

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import com.quicklauncher.app.data.MediaPlaybackState
import com.quicklauncher.app.service.LauncherNotificationListener
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MediaControllerHelper(private val context: Context) {
    private val sessionManager = context.getSystemService(MediaSessionManager::class.java)
    private val listenerComponent = ComponentName(context, LauncherNotificationListener::class.java)

    private val _playback = MutableStateFlow<MediaPlaybackState?>(null)
    val playback: StateFlow<MediaPlaybackState?> = _playback

    private var activeController: MediaController? = null

    fun refresh(enabled: Boolean) {
        if (!enabled || !NotificationStore.isAccessGranted(context)) {
            activeController = null
            _playback.value = null
            return
        }

        val controllers = runCatching {
            sessionManager.getActiveSessions(listenerComponent)
        }.getOrNull().orEmpty()

        val chosen = controllers.firstOrNull {
            val state = it.playbackState?.state
            state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()

        activeController = chosen
        if (chosen == null) {
            _playback.value = null
            return
        }

        val meta = chosen.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        if (title.isBlank() && artist.isBlank()) {
            _playback.value = null
            return
        }

        val isPlaying = chosen.playbackState?.state == PlaybackState.STATE_PLAYING
        _playback.value = MediaPlaybackState(
            title = title.ifBlank { "Playing" },
            artist = artist,
            isPlaying = isPlaying,
            packageName = chosen.packageName
        )
    }

    fun playPause() {
        val c = activeController ?: return
        val state = c.playbackState?.state
        if (state == PlaybackState.STATE_PLAYING) {
            c.transportControls.pause()
        } else {
            c.transportControls.play()
        }
        refresh(true)
    }

    fun next() {
        activeController?.transportControls?.skipToNext()
    }

    fun previous() {
        activeController?.transportControls?.skipToPrevious()
    }
}
