package com.prayagi.netraplayer

import android.content.ComponentName
import android.os.ParcelFileDescriptor
import androidx.lifecycle.Lifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class BackgroundPlaybackBehaviorDeviceTest {
    private val ins get() = InstrumentationRegistry.getInstrumentation()
    private fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(
        ins.uiAutomation.executeShellCommand(command)).use { it.readBytes() }
    private fun awaitState(label: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 12000
        while (System.currentTimeMillis() < until) {
            var passed = false
            ins.runOnMainSync { passed = check() }
            if (passed) return
            Thread.sleep(100)
        }
        fail(label)
    }
    @Test fun disabledPauseActuallyPausesAndResumes() = exercise(BackgroundPlayback.Policy.PAUSE, false)
    @Test fun disabledStopActuallyStopsOnScreenOffAndResumes() = exercise(BackgroundPlayback.Policy.STOP, true)

    private fun exercise(policy: BackgroundPlayback.Policy, screenOff: Boolean) {
        val context = ins.targetContext
        shell("input keyevent 224")
        shell("wm dismiss-keyguard")
        shell("pm grant com.prayagi.netraplayer android.permission.POST_NOTIFICATIONS")
        val oldEnabled = BackgroundPlayback.isEnabled(context)
        val oldPolicy = BackgroundPlayback.policy(context)
        BackgroundPlayback.setEnabled(context, false)
        BackgroundPlayback.setPolicy(context, policy)
        val wav = File(context.filesDir, "background-policy-${policy.name}.wav")
        val rate = 8000
        val size = rate * 2 * 120
        val bytes = ByteBuffer.allocate(44 + size).order(ByteOrder.LITTLE_ENDIAN)
        bytes.put("RIFF".toByteArray()).putInt(36 + size).put("WAVEfmt ".toByteArray())
        bytes.putInt(16).putShort(1).putShort(1).putInt(rate).putInt(rate * 2)
            .putShort(2).putShort(16).put("data".toByteArray()).putInt(size)
        while (bytes.hasRemaining()) bytes.putShort(0)
        wav.writeBytes(bytes.array())
        var controller: MediaController? = null
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val connected = CountDownLatch(1)
                ins.runOnMainSync {
                    val future = MediaController.Builder(context,
                        SessionToken(context, ComponentName(context, PlaybackService::class.java))).buildAsync()
                    future.addListener({ controller = future.get(); connected.countDown() },
                        androidx.core.content.ContextCompat.getMainExecutor(context))
                }
                assertTrue("Service connected", connected.await(15, TimeUnit.SECONDS))
                ins.runOnMainSync {
                    controller!!.stop()
                    controller!!.clearMediaItems()
                    val uri = wav.toURI().toString()
                    controller!!.setMediaItem(MediaItem.Builder().setUri(uri).setMediaId(uri)
                        .setMediaMetadata(MediaMetadata.Builder().setTitle("Policy ${policy.name}").build()).build())
                    controller!!.prepare()
                    controller!!.seekTo(5000)
                    controller!!.play()
                }
                awaitState("Fixture started") { controller!!.isPlaying && controller!!.currentPosition >= 5000 }
                ins.waitForIdleSync()
                Thread.sleep(1000)
                shell("screencap -p /data/local/tmp/player-background-off-${policy.name.lowercase()}.png")
                if (screenOff) shell("input keyevent 223")
                else scenario.moveToState(Lifecycle.State.CREATED)
                awaitState("OFF policy must affect the actual service-owned player") {
                    if (policy == BackgroundPlayback.Policy.STOP) controller!!.playbackState == Player.STATE_IDLE
                    else !controller!!.isPlaying && !controller!!.playWhenReady
                }
                var stoppedPosition = 0L
                ins.runOnMainSync { stoppedPosition = controller!!.currentPosition }
                Thread.sleep(1200)
                ins.runOnMainSync {
                    assertFalse("Playback stays stopped in background", controller!!.isPlaying)
                    assertTrue("Position preserved", controller!!.currentPosition >= 4500)
                    assertTrue("Position not advancing", kotlin.math.abs(controller!!.currentPosition - stoppedPosition) < 300)
                }
                shell("input keyevent 224")
                shell("wm dismiss-keyguard")
                scenario.moveToState(Lifecycle.State.RESUMED)
                ins.runOnMainSync { controller!!.play() }
                awaitState("Normal media Play resumes after policy action") { controller!!.isPlaying }
                awaitState("Playback advances after resume") { controller!!.currentPosition > stoppedPosition + 500 }
                ins.runOnMainSync { controller!!.pause() }
            }
        } finally {
            shell("input keyevent 224")
            shell("wm dismiss-keyguard")
            ins.runOnMainSync { controller?.release() }
            BackgroundPlayback.setEnabled(context, oldEnabled)
            BackgroundPlayback.setPolicy(context, oldPolicy)
            wav.delete()
        }
    }
}
