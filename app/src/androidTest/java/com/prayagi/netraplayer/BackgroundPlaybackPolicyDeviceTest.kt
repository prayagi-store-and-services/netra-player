package com.prayagi.netraplayer

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Device-side check that the background-playback setting persists and drives the policy. */
@RunWith(AndroidJUnit4::class)
class BackgroundPlaybackPolicyDeviceTest {
    @Test fun settingPersistsAndDrivesPolicyOnDevice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("background_playback", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(BackgroundPlayback.isEnabled(context))
        BackgroundPlayback.setEnabled(context, false)
        BackgroundPlayback.setPolicy(context, BackgroundPlayback.Policy.STOP)
        assertFalse(BackgroundPlayback.isEnabled(context))
        assertEquals(BackgroundPlayback.Action.STOP, BackgroundPlayback.actionOnBackground(
            BackgroundPlayback.isEnabled(context), BackgroundPlayback.policy(context)))
        BackgroundPlayback.setEnabled(context, true)
        assertEquals(BackgroundPlayback.Action.NONE, BackgroundPlayback.actionOnBackground(
            BackgroundPlayback.isEnabled(context), BackgroundPlayback.policy(context)))
    }
}
