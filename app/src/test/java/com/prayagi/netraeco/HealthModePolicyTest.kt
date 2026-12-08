package com.prayagi.netraplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthModePolicyTest {
    @Test fun countsOnlyVisibleForegroundVideoPlayback() {
        assertTrue(HealthMode.shouldCount(true, true, false, true, false))
        assertFalse(HealthMode.shouldCount(false, true, false, true, false))
        assertFalse(HealthMode.shouldCount(true, false, false, true, false))
        assertFalse(HealthMode.shouldCount(true, true, true, true, false))
        assertFalse(HealthMode.shouldCount(true, true, false, false, false))
        assertFalse(HealthMode.shouldCount(true, true, false, true, true))
    }

    @Test fun viewingCounterStopsAtTwentyMinutes() {
        assertEquals(1, HealthMode.nextViewingSeconds(0))
        assertEquals(HealthMode.VIEWING_INTERVAL_SECONDS,
            HealthMode.nextViewingSeconds(HealthMode.VIEWING_INTERVAL_SECONDS - 1))
        assertEquals(HealthMode.VIEWING_INTERVAL_SECONDS,
            HealthMode.nextViewingSeconds(HealthMode.VIEWING_INTERVAL_SECONDS))
    }

    @Test fun restDurationIsTwentySeconds() {
        assertEquals(20, HealthMode.REST_INTERVAL_SECONDS)
    }
}
