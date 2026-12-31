/*
 * Copyright (C) 2025
 *
 * This file is part of QUIK.
 *
 * QUIK is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * QUIK is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with QUIK.  If not, see <http://www.gnu.org/licenses/>.
 */
package dev.octoshrimpy.quik.feature.blocking.filtered

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import dev.octoshrimpy.quik.R
import dev.octoshrimpy.quik.common.base.QkBindingViewHolder
import dev.octoshrimpy.quik.common.base.QkRealmAdapter
import dev.octoshrimpy.quik.common.util.DateFormatter
import dev.octoshrimpy.quik.databinding.FilteredMessageListItemBinding
import dev.octoshrimpy.quik.model.FilteredMessage
import io.reactivex.subjects.PublishSubject
import io.reactivex.subjects.Subject
import javax.inject.Inject

class FilteredMessagesAdapter @Inject constructor(
    private val dateFormatter: DateFormatter
) : QkRealmAdapter<FilteredMessage, QkBindingViewHolder<FilteredMessageListItemBinding>>() {

    val clicks: Subject<Long> = PublishSubject.create()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QkBindingViewHolder<FilteredMessageListItemBinding> {
        val binding = FilteredMessageListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QkBindingViewHolder(binding).apply {
            binding.root.setOnClickListener {
                val message = getItem(adapterPosition) ?: return@setOnClickListener
                clicks.onNext(message.id)
            }
        }
    }

    override fun onBindViewHolder(holder: QkBindingViewHolder<FilteredMessageListItemBinding>, position: Int) {
        val message = getItem(position) ?: return
        val context = holder.binding.root.context
        val mmsLabel = context.getString(R.string.filtered_messages_mms)

        holder.binding.address.text = message.address
        holder.binding.date.text = dateFormatter.getConversationTimestamp(message.date)
        holder.binding.body.text = when {
            message.isMms && message.body.isBlank() -> mmsLabel
            message.isMms -> "[$mmsLabel] ${message.body}"
            else -> message.body
        }

        val filterLines = listOfNotNull(
            message.filterSender.takeIf { it.isNotEmpty() }
                ?.let { context.getString(R.string.message_content_filters_sender_prefix, it) },
            message.filterContent.takeIf { it.isNotEmpty() }
                ?.let { context.getString(R.string.message_content_filters_content_prefix, it) }
        )
        holder.binding.filter.isVisible = filterLines.isNotEmpty()
        holder.binding.filter.text = filterLines.joinToString("\n")
    }

}
