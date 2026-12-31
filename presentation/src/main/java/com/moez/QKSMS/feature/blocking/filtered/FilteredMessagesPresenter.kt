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

import com.uber.autodispose.android.lifecycle.scope
import com.uber.autodispose.autoDisposable
import dev.octoshrimpy.quik.common.base.QkPresenter
import dev.octoshrimpy.quik.repository.FilteredMessageRepository
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

class FilteredMessagesPresenter @Inject constructor(
    private val filteredMessageRepo: FilteredMessageRepository
) : QkPresenter<FilteredMessagesView, FilteredMessagesState>(
    FilteredMessagesState(messages = filteredMessageRepo.getFilteredMessages())
) {

    override fun bindIntents(view: FilteredMessagesView) {
        super.bindIntents(view)

        view.messageClicks()
            .autoDisposable(view.scope())
            .subscribe(view::showMessageActions)

        view.restoreMessage()
            .observeOn(Schedulers.io())
            .autoDisposable(view.scope())
            .subscribe(filteredMessageRepo::restore)

        view.deleteMessage()
            .observeOn(Schedulers.io())
            .autoDisposable(view.scope())
            .subscribe(filteredMessageRepo::delete)

        view.deleteAllClicks()
            .autoDisposable(view.scope())
            .subscribe { view.showDeleteAllDialog() }

        view.confirmDeleteAll()
            .observeOn(Schedulers.io())
            .autoDisposable(view.scope())
            .subscribe { filteredMessageRepo.deleteAll() }
    }

}
