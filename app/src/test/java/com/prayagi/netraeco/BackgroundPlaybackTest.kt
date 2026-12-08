package com.prayagi.netraplayer

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class BackgroundPlaybackTest {
    private fun freshContext(): Context {
        val context: Context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("background_playback", Context.MODE_PRIVATE).edit().clear().commit()
        return context
    }

    @Test fun defaultIsEnabledWithPausePolicy() {
        val context = freshContext()
        assertTrue(BackgroundPlayback.isEnabled(context))
        assertEquals(BackgroundPlayback.Policy.PAUSE, BackgroundPlayback.policy(context))
    }

    @Test fun enabledMeansNoBackgroundAction() {
        assertEquals(BackgroundPlayback.Action.NONE,
            BackgroundPlayback.actionOnBackground(true, BackgroundPlayback.Policy.PAUSE))
        assertEquals(BackgroundPlayback.Action.NONE,
            BackgroundPlayback.actionOnBackground(true, BackgroundPlayback.Policy.STOP))
    }

    @Test fun disabledAppliesSelectedPolicy() {
        assertEquals(BackgroundPlayback.Action.PAUSE,
            BackgroundPlayback.actionOnBackground(false, BackgroundPlayback.Policy.PAUSE))
        assertEquals(BackgroundPlayback.Action.STOP,
            BackgroundPlayback.actionOnBackground(false, BackgroundPlayback.Policy.STOP))
    }


    @Test fun explicitMp3ModeOverridesGeneralBackgroundPauseOrStopPolicy() {
        assertEquals(BackgroundPlayback.Action.NONE,
            BackgroundPlayback.actionOnBackground(false, BackgroundPlayback.Policy.PAUSE, explicitAudioOnly = true))
        assertEquals(BackgroundPlayback.Action.NONE,
            BackgroundPlayback.actionOnBackground(false, BackgroundPlayback.Policy.STOP, explicitAudioOnly = true))
    }

    @Test fun ordinaryVideoStillFollowsDisabledBackgroundPolicy() {
        assertEquals(BackgroundPlayback.Action.PAUSE,
            BackgroundPlayback.actionOnBackground(false, BackgroundPlayback.Policy.PAUSE, explicitAudioOnly = false))
        assertEquals(BackgroundPlayback.Action.STOP,
            BackgroundPlayback.actionOnBackground(false, BackgroundPlayback.Policy.STOP, explicitAudioOnly = false))
    }

    @Test fun choiceSurvivesReload() {
        val context = freshContext()
        BackgroundPlayback.setEnabled(context, false)
        BackgroundPlayback.setPolicy(context, BackgroundPlayback.Policy.STOP)
        assertFalse(BackgroundPlayback.isEnabled(context))
        assertEquals(BackgroundPlayback.Policy.STOP, BackgroundPlayback.policy(context))
        assertEquals(BackgroundPlayback.Action.STOP, BackgroundPlayback.actionOnBackground(
            BackgroundPlayback.isEnabled(context), BackgroundPlayback.policy(context)))
        BackgroundPlayback.setEnabled(context, true)
        assertEquals(BackgroundPlayback.Action.NONE, BackgroundPlayback.actionOnBackground(
            BackgroundPlayback.isEnabled(context), BackgroundPlayback.policy(context)))
    }
}
