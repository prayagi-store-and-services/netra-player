package com.prayagi.netraplayer

import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/** Owns playback beyond the activity. Media3 owns the foreground media notification. */
class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private val checkpointHandler = Handler(Looper.getMainLooper())
    private val checkpoint = object : Runnable {
        override fun run() {
            val player = session?.player
            val item = player?.currentMediaItem
            val id = item?.mediaId?.takeIf { it.isNotEmpty() }
            if (player != null && item != null && id != null) {
                LastPlayed.save(this@PlaybackService, id,
                    item.mediaMetadata.title?.toString() ?: "Selected file", player.currentPosition)
            }
            if (player?.isPlaying == true) checkpointHandler.postDelayed(this, 5_000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (RegionPolicy.isBlocked(this)) { stopSelf(); return }
        val player = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
            setHandleAudioBecomingNoisy(true)
            // A stable session id lets the headphone 3D effect attach once.
            setAudioSessionId(
                (getSystemService(AUDIO_SERVICE) as android.media.AudioManager).generateAudioSessionId(),
            )
        }
        // Session/notification queue transitions can happen with no activity.
        // Restore this item's persisted choice before video is selected.
        player.addListener(object : androidx.media3.common.Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                checkpointHandler.removeCallbacks(checkpoint)
                if (isPlaying) checkpointHandler.postDelayed(checkpoint, 5_000L)
                else checkpoint.run()
            }
            override fun onMediaItemTransition(item: androidx.media3.common.MediaItem?, reason: Int) {
                checkpointHandler.removeCallbacks(checkpoint)
                checkpoint.run()
                val audioOnly = item?.mediaId?.takeIf { it.isNotEmpty() }
                    ?.let { AudioOnlyMode.isAudioOnly(this@PlaybackService, it) } ?: false
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO,
                        AudioOnlyMode.disableVideoTrack(audioOnly, AudioOnlyMode.appForeground)).build()
            }
        })
        HeadphoneEffect.attach(this, player.audioSessionId)
        session = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        if (RegionPolicy.isBlocked(this)) {
            session?.player?.stop()
            stopSelf()
            return null
        }
        // Own UI and Android's trusted media controls only. Other apps cannot browse local files.
        return if (controllerInfo.packageName == packageName || controllerInfo.isTrusted) session else null
    }

    override fun onDestroy() {
        checkpointHandler.removeCallbacks(checkpoint)
        session?.let {
            val item = it.player.currentMediaItem
            val uri = item?.mediaId?.takeIf { it.isNotEmpty() }
            if (uri != null) LastPlayed.save(this, uri,
                item.mediaMetadata.title?.toString() ?: "Selected file", it.player.currentPosition)
            it.player.release()
            it.release()
        }
        session = null
        HeadphoneEffect.detach()
        super.onDestroy()
    }
}
