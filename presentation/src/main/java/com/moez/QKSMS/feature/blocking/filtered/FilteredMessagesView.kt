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

import dev.octoshrimpy.quik.common.base.QkViewContract
import io.reactivex.Observable

interface FilteredMessagesView : QkViewContract<FilteredMessagesState> {

    fun messageClicks(): Observable<Long>
    fun restoreMessage(): Observable<Long>
    fun deleteMessage(): Observable<Long>
    fun deleteAllClicks(): Observable<*>
    fun confirmDeleteAll(): Observable<*>

    fun showMessageActions(id: Long)
    fun showDeleteAllDialog()

}
