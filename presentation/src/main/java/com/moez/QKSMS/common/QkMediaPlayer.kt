package com.moez.QKSMS.common

import android.media.MediaPlayer

// singleton class for a media player that can be re-used throughout the app
// because we probably don't ever want to play multiple media files at the
// same time
object QkMediaPlayer : MediaPlayer() {
    private var onCompletionListener: OnCompletionListener? = null

    enum class PlayingState {
        None,
        Stopped,
        Playing,
        Paused
    }
    private var playingState = PlayingState.Stopped

    override fun start() {
        playingState = PlayingState.Playing
        super.start()
    }

    override fun pause() {
        playingState = PlayingState.Paused
        super.pause()
    }

    override fun reset() {
        if (playingState != PlayingState.Stopped)
            stop()
        // this player lives as long as the app, so don't keep the listeners. they lead to the
        // screen that was playing. Set them after calling this, not before
        setOnPreparedListener(null)
        setOnCompletionListener(null)
        super.reset()
    }

    override fun stop() {
        playingState = PlayingState.Stopped
        super.stop()
        onCompletionListener?.onCompletion(this)    // and manually call on completion handler
    }

    override fun setOnCompletionListener(listener: OnCompletionListener?) {
        onCompletionListener = listener
        super.setOnCompletionListener(listener)
    }
}