package com.iosuilauncher.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.IBinder
import android.util.Log
import com.iosuilauncher.island.DynamicIslandView
import com.iosuilauncher.overlay.OverlayService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MediaControllerService : Service() {

    @Inject lateinit var overlayService: OverlayService
    private val scope = CoroutineScope(Dispatchers.Main)
    private var controller: MediaController? = null
    private var sessionManager: MediaSessionManager? = null

    override fun onCreate() {
        super.onCreate()
        sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        setupController()
    }

    private fun setupController() {
        sessionManager?.activeSessions?.firstOrNull()?.let { token ->
            controller = MediaController(this, token)
            controller?.registerCallback(callback)
            updateMediaInfo()
        }
    }

    private val callback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            super.onPlaybackStateChanged(state)
            updateMediaInfo()
        }
        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) {
            super.onMetadataChanged(metadata)
            updateMediaInfo()
        }
        override fun onSessionDestroyed() {
            super.onSessionDestroyed()
            controller = null
            clearMediaInfo()
            setupController()
        }
    }

    private fun updateMediaInfo() {
        val md = controller?.metadata
        val ps = controller?.playbackState
        val title = md?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: ""
        val artist = md?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST) ?: ""
        val art = md?.getString(android.media.MediaMetadata.METADATA_KEY_ALBUM_ART_URI) ?: ""
        val playing = ps?.state == PlaybackState.STATE_PLAYING
        val progress = ps?.position?.toFloat() ?: 0f
        val dur = md?.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION) ?: 0L

        if (title.isNotBlank()) {
            scope.launch {
                overlayService.updateDynamicIsland(DynamicIslandView.IslandState.EXPANDED)
            }
        } else clearMediaInfo()
    }

    private fun clearMediaInfo() {
        scope.launch {
            // overlayService.updateDynamicIsland(DynamicIslandView.IslandState.HIDDEN)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        controller?.unregisterCallback(callback)
        controller = null
        super.onDestroy()
    }
}