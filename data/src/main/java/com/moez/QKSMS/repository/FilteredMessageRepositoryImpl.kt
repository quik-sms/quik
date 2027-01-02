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
package dev.octoshrimpy.quik.repository

import dev.octoshrimpy.quik.model.FilteredMessage
import dev.octoshrimpy.quik.model.Message
import dev.octoshrimpy.quik.model.MessageContentFilter
import io.realm.Realm
import io.realm.RealmResults
import io.realm.Sort
import javax.inject.Inject

class FilteredMessageRepositoryImpl @Inject constructor(
    private val messageRepo: MessageRepository,
    private val conversationRepo: ConversationRepository
) : FilteredMessageRepository {

    override fun save(message: Message, filter: MessageContentFilter) {
        Realm.getDefaultInstance().use { realm ->
            realm.executeTransaction {
                val maxId = realm.where(FilteredMessage::class.java)
                    .max("id")?.toLong() ?: -1

                realm.insert(
                    FilteredMessage(
                        id = maxId + 1,
                        address = message.address,
                        body = message.getText(),
                        date = message.date,
                        subId = message.subId,
                        isMms = message.isMms(),
                        filterSender = filter.senderValue,
                        filterContent = filter.value
                    )
                )
            }
        }
    }

    override fun getFilteredMessages(): RealmResults<FilteredMessage> {
        return Realm.getDefaultInstance()
            .where(FilteredMessage::class.java)
            .sort("date", Sort.DESCENDING)
            .findAllAsync()
    }

    override fun delete(id: Long) {
        Realm.getDefaultInstance().use { realm ->
            realm.executeTransaction {
                realm.where(FilteredMessage::class.java)
                    .equalTo("id", id)
                    .findAll()
                    .deleteAllFromRealm()
            }
        }
    }

    override fun deleteAll() {
        Realm.getDefaultInstance().use { realm ->
            realm.executeTransaction {
                realm.delete(FilteredMessage::class.java)
            }
        }
    }

    override fun restore(id: Long) {
        val filtered = Realm.getDefaultInstance().use { realm ->
            realm.refresh()
            realm.where(FilteredMessage::class.java)
                .equalTo("id", id)
                .findFirst()
                ?.let(realm::copyFromRealm)
        } ?: return

        val message = messageRepo.insertReceivedSms(
            filtered.subId,
            filtered.address,
            filtered.body,
            filtered.date,
            filtered.date
        )
        conversationRepo.updateConversations(listOf(message.threadId))
        conversationRepo.getOrCreateConversation(message.threadId)

        delete(id)
    }

}
