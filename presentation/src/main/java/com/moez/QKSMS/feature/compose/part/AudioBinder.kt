/*
 * Copyright (C) 2017 Moez Bhatti <moez.bhatti@gmail.com>
 *
 * This file is part of QKSMS.
 *
 * QKSMS is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * QKSMS is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with QKSMS.  If not, see <http://www.gnu.org/licenses/>.
 */
package dev.octoshrimpy.quik.feature.compose.part

import android.content.Context
import android.content.res.ColorStateList
import android.media.MediaMetadataRetriever
import android.media.MediaMetadataRetriever.METADATA_KEY_TITLE
import android.view.View
import android.widget.SeekBar
import com.moez.QKSMS.common.QkMediaPlayer
import dev.octoshrimpy.quik.R
import dev.octoshrimpy.quik.common.AudioPlaybackController
import dev.octoshrimpy.quik.common.AudioPlaybackController.State
import dev.octoshrimpy.quik.common.base.QkViewHolder
import dev.octoshrimpy.quik.common.util.Colors
import dev.octoshrimpy.quik.common.util.extensions.resolveThemeColor
import dev.octoshrimpy.quik.common.util.extensions.setBackgroundTint
import dev.octoshrimpy.quik.common.util.extensions.setTint
import dev.octoshrimpy.quik.common.util.extensions.withAlpha
import dev.octoshrimpy.quik.common.widget.BubbleImageView
import dev.octoshrimpy.quik.databinding.MmsAudioPreviewListItemBinding
import dev.octoshrimpy.quik.extensions.isAudio
import dev.octoshrimpy.quik.extensions.resourceExists
import dev.octoshrimpy.quik.model.Message
import dev.octoshrimpy.quik.model.MmsPart
import dev.octoshrimpy.quik.util.GlideApp
import javax.inject.Inject


class AudioBinder @Inject constructor(
    colors: Colors,
    private val context: Context,
    private val audioController: AudioPlaybackController,
) : PartBinder() {

    companion object {
        /**
         * Draws a single audio bubble for [partId] according to the app-wide [playback] state.
         * Used for the first bind of a bubble and for every later update.
         */
        fun render(
            binding: MmsAudioPreviewListItemBinding,
            partId: Long,
            playback: AudioPlaybackController.Playback
        ) {
            if (playback.partId == partId) {
                when (playback.state) {
                    State.Playing -> uiToPlaying(binding)
                    State.Paused -> uiToPaused(binding)
                    // still loading, so there is no duration or position yet
                    State.Preparing, State.Idle -> uiToStopped(binding)
                }
            } else
                uiToStopped(binding)
        }

        private fun updateSeekBar(binding: MmsAudioPreviewListItemBinding) {
            val duration: Int
            val position: Int
            try {
                duration = QkMediaPlayer.duration
                position = QkMediaPlayer.currentPosition
            } catch (e: Exception) {
                return  // player is in a state that can't report these yet
            }

            binding.seekBar.isEnabled = true
            if (binding.seekBar.max != duration)
                binding.seekBar.max = duration
            // don't fight the user's finger while they are dragging
            if (!binding.seekBar.isPressed)
                binding.seekBar.progress = position
        }

        private fun uiToPlaying(binding: MmsAudioPreviewListItemBinding) {
            updateSeekBar(binding)
            binding.playPause.setImageResource(R.drawable.exo_icon_pause)
            binding.metadataTitle.isSelected = true     // start marquee
        }

        private fun uiToPaused(binding: MmsAudioPreviewListItemBinding) {
            updateSeekBar(binding)
            binding.playPause.setImageResource(R.drawable.exo_icon_play)
        }

        private fun uiToStopped(binding: MmsAudioPreviewListItemBinding) {
            binding.seekBar.progress = 0
            binding.seekBar.max = 0
            binding.seekBar.isEnabled = false
            binding.playPause.setImageResource(R.drawable.exo_icon_play)
            binding.metadataTitle.isSelected = false   // stop marquee
        }
    }

    override val partLayout = R.layout.mms_audio_preview_list_item
    override var theme = colors.theme()

    override fun canBindPart(part: MmsPart) = part.isAudio()

    /**
     * Each audio bubble is added here as it is bound, so the screen
     * can redraw them all when playback changes.
     */
    var audioBubbles: MutableMap<View, Long>? = null

    override fun bindPart(
        holder: QkViewHolder,
        part: MmsPart,
        message: Message,
        canGroupWithPrevious: Boolean,
        canGroupWithNext: Boolean,
    ) {
        val binding = MmsAudioPreviewListItemBinding.bind(holder.itemView)

        // click on background - passes back to compose view model
        holder.itemView.setOnClickListener { clicks.onNext(part.id) }

        // play/pause button click handling. what to do depends on the app-wide playback state, not
        // on anything stored in this view, so it is right even after the screen was recreated
        binding.playPause.setOnClickListener {
            val playback = audioController.current
            if ((playback.partId != part.id) || (playback.state == State.Idle)) {
                if (part.getUri().resourceExists(context))
                    audioController.play(part.id, part.getUri())
            } else when (playback.state) {
                State.Playing -> audioController.pause()
                State.Paused -> audioController.resume()
                else -> { /* still preparing, ignore */ }
            }
        }

        // register as an audio bubble so the screen can redraw it when playback changes
        audioBubbles?.put(holder.itemView, part.id)

        // tint colours
        val secondaryColor =
            if (!message.isMe())
                theme.theme
            else
                holder.itemView.context.resolveThemeColor(R.attr.bubbleColor)
        val primaryColor =
            if (!message.isMe())
                theme.textPrimary
            else
                holder.itemView.context.resolveThemeColor(android.R.attr.textColorPrimary)

        // sound wave
        binding.soundWave.setTint(primaryColor)

        // seek bar
        binding.seekBar.apply {
            setTint(secondaryColor)
            thumbTintList = ColorStateList.valueOf(secondaryColor)

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(p0: SeekBar?, progress: Int, fromUser: Boolean) {
                    // if seek was initiated by the user and this part is currently playing
                    if (fromUser)
                        audioController.seekTo(part.id, progress)
                }
                override fun onStartTrackingTouch(p0: SeekBar?) { /* nothing */ }
                override fun onStopTrackingTouch(p0: SeekBar?) { /* nothing */ }
            })
        }

        // playPause button
        binding.playPause.apply {
            setTint(secondaryColor)
            setBackgroundTint(primaryColor)
        }

        // show whatever the app-wide playback state says about this part
        render(binding, part.id, audioController.current)

        MediaMetadataRetriever().apply {
            try {
                if (part.getUri().resourceExists(context))
                    setDataSource(context, part.getUri())

                // metadata title
                binding.metadataTitle.apply {
                    text = extractMetadata(METADATA_KEY_TITLE)

                    if (text.isEmpty())
                        visibility = View.GONE
                    else {
                        visibility = View.VISIBLE
                        setTextColor(primaryColor)
                        setBackgroundTint(secondaryColor.withAlpha(0xcc))    // hex value is alpha
                    }
                }

                // bubble / embedded image
                binding.thumbnail.apply {
                    bubbleStyle = when {
                        !canGroupWithPrevious && canGroupWithNext ->
                            if (message.isMe()) BubbleImageView.Style.OUT_FIRST else BubbleImageView.Style.IN_FIRST

                        canGroupWithPrevious && canGroupWithNext ->
                            if (message.isMe()) BubbleImageView.Style.OUT_MIDDLE else BubbleImageView.Style.IN_MIDDLE

                        canGroupWithPrevious && !canGroupWithNext ->
                            if (message.isMe()) BubbleImageView.Style.OUT_LAST else BubbleImageView.Style.IN_LAST

                        else -> BubbleImageView.Style.ONLY
                    }

                    val embeddedPicture = embeddedPicture
                    if (embeddedPicture == null) {
                        binding.frame.layoutParams.height = (binding.frame.layoutParams.width / 2)
                        setTint(secondaryColor)
                        setImageResource(R.drawable.rectangle)
                    } else {
                        binding.frame.layoutParams.height = binding.frame.layoutParams.width
                        setTint(null)
                        GlideApp.with(context)
                            .asBitmap()
                            .load(embeddedPicture)
                            .override(
                                binding.frame.layoutParams.width,
                                binding.frame.layoutParams.height
                            )
                            .into(this)
                    }
                }
            } catch (e: Exception) { /* nothing */ }
            finally {
                release()
            }
        }
    }
}
