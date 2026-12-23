package dev.octoshrimpy.quik.common

import android.net.Uri
import dev.octoshrimpy.quik.common.AudioPlaybackController.Playback
import dev.octoshrimpy.quik.common.AudioPlaybackController.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock

class AudioPlaybackControllerTest {

    /** Behaves like QkMediaPlayer: reset() reports completion only if playback had started */
    private class FakePlayer : AudioPlayer {
        var onPrepared: (() -> Unit)? = null
        var onCompletion: (() -> Unit)? = null
        var failPrepare = false
        var started = false
        var seeks = mutableListOf<Int>()

        override fun prepare(uri: Uri, onPrepared: () -> Unit, onCompletion: () -> Unit) {
            if (failPrepare) throw IllegalStateException("can't load")
            this.onPrepared = onPrepared
            this.onCompletion = onCompletion
        }

        override fun start() { started = true }
        override fun pause() { started = false }
        override fun seekTo(positionMs: Int) { seeks.add(positionMs) }

        override fun reset() {
            val completion = onCompletion
            val wasStarted = started
            onPrepared = null
            onCompletion = null
            started = false
            if (wasStarted) completion?.invoke()
        }
    }

    private lateinit var player: FakePlayer
    private lateinit var controller: AudioPlaybackController
    private val uri: Uri = mock(Uri::class.java)

    @Before
    fun setUp() {
        player = FakePlayer()
        controller = AudioPlaybackController(player)
    }

    @Test
    fun startsIdle() {
        assertEquals(Playback(), controller.current)
    }

    @Test
    fun playGoesThroughPreparingToPlaying() {
        controller.play(1, uri)
        assertEquals(Playback(1, State.Preparing), controller.current)
        assertFalse(player.started)

        player.onPrepared!!.invoke()
        assertEquals(Playback(1, State.Playing), controller.current)
        assertTrue(player.started)
    }

    @Test
    fun pauseAndResume() {
        controller.play(1, uri)
        player.onPrepared!!.invoke()

        controller.pause()
        assertEquals(Playback(1, State.Paused), controller.current)
        assertFalse(player.started)

        controller.resume()
        assertEquals(Playback(1, State.Playing), controller.current)
        assertTrue(player.started)
    }

    @Test
    fun pauseAndResumeAreIgnoredInWrongState() {
        controller.pause()
        controller.resume()
        assertEquals(Playback(), controller.current)

        controller.play(1, uri)
        controller.pause()      // still preparing
        controller.resume()
        assertEquals(Playback(1, State.Preparing), controller.current)
        assertFalse(player.started)
    }

    @Test
    fun playingAnotherPartReplacesTheFirst() {
        controller.play(1, uri)
        player.onPrepared!!.invoke()

        controller.play(2, uri)
        assertEquals(Playback(2, State.Preparing), controller.current)

        player.onPrepared!!.invoke()
        assertEquals(Playback(2, State.Playing), controller.current)
    }

    @Test
    fun stopWhilePreparingIgnoresLatePrepared() {
        controller.play(1, uri)
        val latePrepared = player.onPrepared!!

        controller.stop()
        assertEquals(Playback(), controller.current)

        latePrepared.invoke()
        assertEquals(Playback(), controller.current)
        assertFalse(player.started)
    }

    @Test
    fun completionReturnsToIdle() {
        controller.play(1, uri)
        player.onPrepared!!.invoke()

        player.onCompletion!!.invoke()
        assertEquals(Playback(), controller.current)
    }

    @Test
    fun staleCompletionFromEarlierPartDoesNotStopNewPart() {
        controller.play(1, uri)
        player.onPrepared!!.invoke()
        val oldCompletion = player.onCompletion!!

        controller.play(2, uri)
        player.onPrepared!!.invoke()

        oldCompletion.invoke()
        assertEquals(Playback(2, State.Playing), controller.current)
    }

    @Test
    fun setupErrorReturnsToIdle() {
        player.failPrepare = true
        controller.play(1, uri)
        assertEquals(Playback(), controller.current)
    }

    @Test
    fun seekOnlyForActivePartThatIsPlayingOrPaused() {
        controller.seekTo(1, 100)       // idle
        controller.play(1, uri)
        controller.seekTo(1, 200)       // preparing
        player.onPrepared!!.invoke()
        controller.seekTo(2, 300)       // other part
        controller.seekTo(1, 400)       // playing
        controller.pause()
        controller.seekTo(1, 500)       // paused

        assertEquals(listOf(400, 500), player.seeks)
    }

    @Test
    fun newSubscriberImmediatelyGetsCurrentPlayback() {
        controller.play(1, uri)
        player.onPrepared!!.invoke()

        // like a screen that was just recreated after rotation
        controller.changes.test().assertValue(Playback(1, State.Playing))
    }
}
