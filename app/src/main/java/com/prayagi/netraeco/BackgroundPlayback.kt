package com.prayagi.netraplayer

import android.content.Context

/**
 * Explicit background-playback setting (owner command 28 Nov 2026, spec section 3C).
 *
 * Audio continues with the screen off or the app backgrounded ONLY while this
 * setting is enabled. When it is disabled, the player screen applies the
 * selected policy (pause or stop) as the app leaves the foreground. The
 * setting is app-wide and stored in SharedPreferences. Default ON preserves
 * the behavior existing users know; the visible toggle makes the choice
 * explicit, as the spec requires.
 */
object BackgroundPlayback {
    private const val PREFS = "background_playback"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_POLICY = "policy"

    /** What the user wants when background playback is disabled. */
    enum class Policy { PAUSE, STOP }

    /** What the player screen must do when the app leaves the foreground. */
    enum class Action { NONE, PAUSE, STOP }

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, on).apply()
    }

    fun policy(context: Context): Policy =
        if (prefs(context).getString(KEY_POLICY, null) == Policy.STOP.name) Policy.STOP else Policy.PAUSE

    fun setPolicy(context: Context, policy: Policy) {
        prefs(context).edit().putString(KEY_POLICY, policy.name).apply()
    }

    /** Single source of truth for what happens when the app leaves the foreground. */
    fun actionOnBackground(
        enabled: Boolean,
        policy: Policy,
        explicitAudioOnly: Boolean = false
    ): Action = when {
        // A deliberate per-video MP3/Audio-only choice is explicit permission to keep its sound
        // playing with the display off, even when the general background setting is disabled.
        enabled || explicitAudioOnly -> Action.NONE
        policy == Policy.STOP -> Action.STOP
        else -> Action.PAUSE
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
