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
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import dev.octoshrimpy.quik.R
import dev.octoshrimpy.quik.common.base.QkController
import dev.octoshrimpy.quik.databinding.FilteredMessagesControllerBinding
import dev.octoshrimpy.quik.injection.appComponent
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import io.reactivex.subjects.Subject
import javax.inject.Inject

class FilteredMessagesController : QkController<FilteredMessagesControllerBinding, FilteredMessagesView, FilteredMessagesState,
        FilteredMessagesPresenter>(), FilteredMessagesView {

    @Inject override lateinit var presenter: FilteredMessagesPresenter
    @Inject lateinit var adapter: FilteredMessagesAdapter

    private val restoreSubject: Subject<Long> = PublishSubject.create()
    private val deleteSubject: Subject<Long> = PublishSubject.create()
    private val deleteAllSubject: Subject<Unit> = PublishSubject.create()
    private val confirmDeleteAllSubject: Subject<Unit> = PublishSubject.create()

    init {
        appComponent.inject(this)
        retainViewMode = RetainViewMode.RETAIN_DETACH
    }

    override fun inflateBinding(inflater: LayoutInflater, container: ViewGroup): FilteredMessagesControllerBinding =
        FilteredMessagesControllerBinding.inflate(inflater, container, false)

    override fun onViewCreated() {
        super.onViewCreated()
        adapter.emptyView = binding.empty
        binding.messages.adapter = adapter
    }

    override fun onAttach(view: View) {
        super.onAttach(view)
        presenter.bindIntents(this)
        setTitle(R.string.filtered_messages_title)
        showBackButton(true)
        setHasOptionsMenu(true)
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.filtered_messages, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.deleteAll) return super.onOptionsItemSelected(item)
        deleteAllSubject.onNext(Unit)
        return true
    }

    override fun render(state: FilteredMessagesState) {
        adapter.updateData(state.messages)
    }

    override fun messageClicks(): Observable<Long> = adapter.clicks
    override fun restoreMessage(): Observable<Long> = restoreSubject
    override fun deleteMessage(): Observable<Long> = deleteSubject
    override fun deleteAllClicks(): Observable<*> = deleteAllSubject
    override fun confirmDeleteAll(): Observable<*> = confirmDeleteAllSubject

    override fun showMessageActions(id: Long) {
        val actions = arrayOf(
            activity!!.getString(R.string.filtered_messages_restore),
            activity!!.getString(R.string.filtered_messages_delete)
        )
        AlertDialog.Builder(activity!!)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> restoreSubject.onNext(id)
                    1 -> deleteSubject.onNext(id)
                }
            }
            .show()
    }

    override fun showDeleteAllDialog() {
        AlertDialog.Builder(activity!!)
            .setTitle(R.string.filtered_messages_delete_all)
            .setMessage(R.string.filtered_messages_delete_all_message)
            .setPositiveButton(R.string.button_delete) { _, _ -> confirmDeleteAllSubject.onNext(Unit) }
            .setNegativeButton(R.string.button_cancel, null)
            .show()
    }

}
