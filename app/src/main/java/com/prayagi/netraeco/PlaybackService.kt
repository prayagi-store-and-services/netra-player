package com.prayagi.netraplayer

import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/** Owns playback beyond the activity. Media3 owns the foreground media notification. */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private var audioManager: AudioManager? = null
    private var outputCallback: AudioDeviceCallback? = null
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

    private fun isCurrentItemAudioOnly(player: Player): Boolean {
        val id = player.currentMediaItem?.mediaId?.takeIf { it.isNotEmpty() } ?: return false
        return AudioOnlyMode.isAudioOnly(this, id)
    }

    /**
     * Fail closed for explicit audio-only playback: route to a connected headset, otherwise
     * pause. Never deliberately resume to the default device after a headset disappears.
     * The disconnect callback is best-effort at Android's device-change boundary; physical
     * device testing is still required to verify OEM routing latency.
     */
    private fun enforceHeadphoneOnly(player: ExoPlayer) {
        if (!isCurrentItemAudioOnly(player)) {
            player.volume = 1f
            runCatching { player.setPreferredAudioDevice(null) }
            return
        }
        val am = audioManager ?: return
        val headset = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .firstOrNull { HeadphoneEffect.isHeadphoneDevice(it.type) }
        if (headset == null) {
            // Mute before pausing so any platform fallback after disconnect is silent.
            player.volume = 0f
            player.pause()
            runCatching { player.setPreferredAudioDevice(null) }
        } else {
            try {
                player.setPreferredAudioDevice(headset)
                player.volume = 1f
            } catch (e: Exception) {
                player.volume = 0f
                player.pause()
                Log.w("PlaybackService", "Could not route audio-only playback to headset; pausing", e)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (RegionPolicy.isBlocked(this)) { stopSelf(); return }
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        audioManager = am
        val player = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
            setHandleAudioBecomingNoisy(true)
            setAudioSessionId(am.generateAudioSessionId())
        }
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                checkpointHandler.removeCallbacks(checkpoint)
                if (isPlaying) {
                    enforceHeadphoneOnly(player)
                    if (player.isPlaying) checkpointHandler.postDelayed(checkpoint, 5_000L)
                } else checkpoint.run()
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (playWhenReady) enforceHeadphoneOnly(player)
            }
            override fun onTrackSelectionParametersChanged(trackSelectionParameters: androidx.media3.common.TrackSelectionParameters) {
                enforceHeadphoneOnly(player)
            }
            override fun onMediaItemTransition(item: androidx.media3.common.MediaItem?, reason: Int) {
                checkpointHandler.removeCallbacks(checkpoint)
                checkpoint.run()
                val audioOnly = item?.mediaId?.takeIf { it.isNotEmpty() }
                    ?.let { AudioOnlyMode.isAudioOnly(this@PlaybackService, it) } ?: false
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO,
                        AudioOnlyMode.disableVideoTrack(audioOnly, AudioOnlyMode.appForeground)).build()
                enforceHeadphoneOnly(player)
            }
        })
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                enforceHeadphoneOnly(player)
            }
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                enforceHeadphoneOnly(player)
            }
        }
        am.registerAudioDeviceCallback(callback, checkpointHandler)
        outputCallback = callback
        HeadphoneEffect.attach(this, player.audioSessionId)
        session = MediaSession.Builder(this, player).build()
        enforceHeadphoneOnly(player)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        if (RegionPolicy.isBlocked(this)) {
            session?.player?.stop()
            stopSelf()
            return null
        }
        return if (controllerInfo.packageName == packageName || controllerInfo.isTrusted) session else null
    }

    override fun onDestroy() {
        checkpointHandler.removeCallbacks(checkpoint)
        outputCallback?.let { audioManager?.unregisterAudioDeviceCallback(it) }
        outputCallback = null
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
        audioManager = null
        super.onDestroy()
    }
}
