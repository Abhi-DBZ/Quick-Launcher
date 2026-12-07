package com.quicklauncher.app.core

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.quicklauncher.app.data.MediaPlaybackState
import com.quicklauncher.app.service.LauncherNotificationListener
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MediaControllerHelper(private val context: Context) {
    private val sessionManager = context.getSystemService(MediaSessionManager::class.java)
    private val listenerComponent = ComponentName(context, LauncherNotificationListener::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _playback = MutableStateFlow<MediaPlaybackState?>(null)
    val playback: StateFlow<MediaPlaybackState?> = _playback

    private var activeController: MediaController? = null
    private var enabled = false

    /** Track the user closed with the X button; hidden until a different track or app plays. */
    private var dismissedKey: String? = null
    private var currentKey: String? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = refresh(enabled)
        override fun onPlaybackStateChanged(state: PlaybackState?) = refresh(enabled)
        override fun onSessionDestroyed() = refresh(enabled)
    }

    fun refresh(enabled: Boolean) {
        this.enabled = enabled
        if (!enabled || !NotificationStore.isAccessGranted(context)) {
            setController(null)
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

        setController(chosen)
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

        val key = trackKey(chosen.packageName, title, artist)
        if (dismissedKey != null && dismissedKey != key) {
            dismissedKey = null
        }
        if (dismissedKey == key) {
            _playback.value = null
            return
        }

        currentKey = key
        val isPlaying = chosen.playbackState?.state == PlaybackState.STATE_PLAYING
        _playback.value = MediaPlaybackState(
            title = title.ifBlank { "Playing" },
            artist = artist,
            isPlaying = isPlaying,
            packageName = chosen.packageName,
            albumArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        )
    }

    private fun setController(controller: MediaController?) {
        if (controller?.sessionToken == activeController?.sessionToken) {
            activeController = controller
            return
        }
        activeController?.let { runCatching { it.unregisterCallback(controllerCallback) } }
        activeController = controller
        controller?.let { runCatching { it.registerCallback(controllerCallback, mainHandler) } }
    }

    private fun trackKey(pkg: String, title: String, artist: String) = "$pkg|$title|$artist"

    /** Hides the Home player for the current track (the X button). Playback is not stopped. */
    fun dismiss() {
        dismissedKey = currentKey ?: return
        _playback.value = null
    }

    /** Opens the app that is playing, at its player screen when the app provides one. */
    fun openPlayer(): Boolean {
        val c = activeController
        val session = c?.sessionActivity
        if (session != null) {
            val sent = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val opts = ActivityOptions.makeBasic()
                        .setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                        )
                    session.send(context, 0, null, null, null, null, opts.toBundle())
                } else {
                    session.send()
                }
            }.isSuccess
            if (sent) return true
        }
        val pkg = c?.packageName ?: _playback.value?.packageName ?: return false
        val launch = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        return runCatching {
            context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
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
