package com.prayagi.netraplayer

import android.content.Context

/** Local-only 20/20/20 reminder settings and testable timing policy. */
object HealthMode {
    const val VIEWING_INTERVAL_SECONDS = 20 * 60
    const val REST_INTERVAL_SECONDS = 20
    private const val PREFS = "health_mode"
    private const val KEY_ENABLED = "enabled"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, enabled).apply()
    }

    /** Only visible, actively playing video counts; audio-only and background audio never count. */
    fun shouldCount(isPlaying: Boolean, hasVideo: Boolean, audioOnly: Boolean,
                    isForeground: Boolean, isPictureInPicture: Boolean): Boolean =
        isPlaying && hasVideo && !audioOnly && isForeground && !isPictureInPicture

    fun nextViewingSeconds(current: Int): Int =
        (current + 1).coerceAtMost(VIEWING_INTERVAL_SECONDS)
}
