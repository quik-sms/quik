package dev.octoshrimpy.quik.common

import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import com.moez.QKSMS.common.QkMediaPlayer
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.subjects.BehaviorSubject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface AudioPlayer {
    /**
     * Loads [uri] and starts preparing it. [onPrepared] is called when it is ready to start.
     * [onCompletion] is called when playback finishes, fails, or is stopped while playing.
     * Throws if the source cannot be loaded.
     */
    fun prepare(uri: Uri, onPrepared: () -> Unit, onCompletion: () -> Unit)
    fun start()
    fun pause()
    fun seekTo(positionMs: Int)
    fun reset()
}

class QkAudioPlayer(private val context: Context) : AudioPlayer {
    override fun prepare(uri: Uri, onPrepared: () -> Unit, onCompletion: () -> Unit) {
        QkMediaPlayer.setOnPreparedListener { onPrepared() }
        // also called on error because we don't have an onerrorlistener
        QkMediaPlayer.setOnCompletionListener { onCompletion() }
        QkMediaPlayer.setAudioAttributes(
            AudioAttributes.Builder()
                // music, maybe?? could be voice. don't want to use CONTENT_TYPE_UNKNOWN though
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build()
        )
        QkMediaPlayer.setDataSource(context, uri)
        QkMediaPlayer.prepareAsync()
    }

    override fun start() = QkMediaPlayer.start()
    override fun pause() = QkMediaPlayer.pause()
    override fun seekTo(positionMs: Int) = QkMediaPlayer.seekTo(positionMs)
    override fun reset() = QkMediaPlayer.reset()
}

/**
 * Single, app-wide owner of "which message audio part is playing, and in what state".
 */
@Singleton
class AudioPlaybackController internal constructor(private val player: AudioPlayer) {

    @Inject constructor(context: Context) : this(QkAudioPlayer(context))

    enum class State { Idle, Preparing, Playing, Paused }

    data class Playback(val partId: Long = -1, val state: State = State.Idle)

    private val subject = BehaviorSubject.createDefault(Playback())

    /** Emits the current playback immediately on subscribe, then on every change */
    val changes: Observable<Playback> = subject.hide()

    val current: Playback get() = subject.value!!

    /**
     * Emits on the main thread whenever playback changes, and also every 500ms while playing,
     * so a screen can keep seek bars moving. Ends when the subscriber is disposed.
     */
    fun uiUpdates(): Observable<Playback> = changes
        .observeOn(AndroidSchedulers.mainThread())
        .switchMap { playback ->
            if (playback.state == State.Playing)
                Observable.interval(0, 500, TimeUnit.MILLISECONDS, AndroidSchedulers.mainThread())
                    .map { playback }
            else
                Observable.just(playback)
        }

    fun play(partId: Long, uri: Uri) {
        stop()  // reset before trying to (re-)use
        subject.onNext(Playback(partId, State.Preparing))   // record it before loading
        try {
            player.prepare(
                uri,
                onPrepared = {
                    // ignore if something else has taken over the player since
                    if (current == Playback(partId, State.Preparing)) {
                        player.start()
                        subject.onNext(Playback(partId, State.Playing))
                    }
                },
                onCompletion = {
                    if (current.partId == partId)
                        subject.onNext(Playback())
                }
            )
        } catch (e: Exception) {
            stop()
        }
    }

    fun pause() {
        if (current.state != State.Playing) return
        player.pause()
        subject.onNext(current.copy(state = State.Paused))
    }

    fun resume() {
        if (current.state != State.Paused) return
        player.start()
        subject.onNext(current.copy(state = State.Playing))
    }

    fun seekTo(partId: Long, positionMs: Int) {
        val playback = current
        if (playback.partId == partId &&
            (playback.state == State.Playing || playback.state == State.Paused))
            player.seekTo(positionMs)
    }

    fun stop() {
        player.reset()
        // reset() doesn't call the completion callback when stopping during preparing
        if (current != Playback())
            subject.onNext(Playback())
    }
}
