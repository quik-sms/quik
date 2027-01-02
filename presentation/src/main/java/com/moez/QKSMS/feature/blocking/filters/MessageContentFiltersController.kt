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
package dev.octoshrimpy.quik.feature.blocking.filters

import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import com.jakewharton.rxbinding2.view.clicks
import com.uber.autodispose.android.lifecycle.scope
import com.uber.autodispose.autoDisposable
import dev.octoshrimpy.quik.R
import dev.octoshrimpy.quik.common.base.QkController
import dev.octoshrimpy.quik.common.util.Colors
import dev.octoshrimpy.quik.common.util.extensions.setBackgroundTint
import dev.octoshrimpy.quik.common.util.extensions.setTint
import dev.octoshrimpy.quik.common.widget.PreferenceView
import dev.octoshrimpy.quik.util.tryOrNull
import dev.octoshrimpy.quik.injection.appComponent
import dev.octoshrimpy.quik.model.MessageContentFilterData
import dev.octoshrimpy.quik.databinding.MessageContentFiltersControllerBinding
import dev.octoshrimpy.quik.databinding.MessageContentFiltersAddDialogBinding
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import io.reactivex.subjects.Subject
import javax.inject.Inject

class MessageContentFiltersController : QkController<MessageContentFiltersControllerBinding, MessageContentFiltersView, MessageContentFiltersState,
        MessageContentFiltersPresenter>(), MessageContentFiltersView {

    @Inject override lateinit var presenter: MessageContentFiltersPresenter
    @Inject lateinit var colors: Colors

    private val adapter = MessageContentFiltersAdapter()
    private val saveFilterSubject: Subject<MessageContentFilterData> = PublishSubject.create()

    init {
        appComponent.inject(this)
        retainViewMode = RetainViewMode.RETAIN_DETACH
    }

    override fun inflateBinding(inflater: android.view.LayoutInflater, container: android.view.ViewGroup): MessageContentFiltersControllerBinding =
        MessageContentFiltersControllerBinding.inflate(inflater, container, false)

    override fun onAttach(view: View) {
        super.onAttach(view)
        presenter.bindIntents(this)
        setTitle(R.string.message_content_filters_title)
        showBackButton(true)
    }

    override fun onViewCreated() {
        super.onViewCreated()
        binding.add.setBackgroundTint(colors.theme().theme)
        binding.add.setTint(colors.theme().textPrimary)
        adapter.emptyView = binding.empty
        binding.filters.adapter = adapter
    }

    override fun render(state: MessageContentFiltersState) {
        adapter.updateData(state.filters)
    }

    override fun removeFilter(): Observable<Long> = adapter.removeMessageContentFilter
    override fun addFilter(): Observable<*> = binding.add.clicks()
    override fun saveFilter(): Observable<MessageContentFilterData> = saveFilterSubject

    override fun showAddDialog() {
        val layout = MessageContentFiltersAddDialogBinding.inflate(LayoutInflater.from(activity))

        (0 until layout.addDialog.childCount)
            .map { index -> layout.addDialog.getChildAt(index) }
            .mapNotNull { view -> view as? PreferenceView }
            .map { preference -> preference.clicks().map { preference } }
            .let { Observable.merge(it) }
            .autoDisposable(scope())
            .subscribe { pref ->
                pref.checkbox?.let { it.isChecked = !it.isChecked }
                layout.caseSensitivity.isEnabled = !layout.regexp.isChecked()
                layout.senderCaseSensitivity.isEnabled = !layout.senderRegexp.isChecked()
            }

        val dialog = AlertDialog.Builder(activity!!)
                .setView(layout.root)
                .setPositiveButton(R.string.message_content_filters_dialog_create, null)
                .setNegativeButton(R.string.button_cancel) { _, _ -> }
                .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { saveFilterIfValid(layout, dialog) }
    }

    private fun saveFilterIfValid(layout: MessageContentFiltersAddDialogBinding, dialog: AlertDialog) {
        val data = createFilter(layout) ?: return
        saveFilterSubject.onNext(data)
        dialog.dismiss()
    }

    private fun createFilter(layout: MessageContentFiltersAddDialogBinding): MessageContentFilterData? {
        val contentRegex = layout.regexp.isChecked()
        val senderRegex = layout.senderRegexp.isChecked()
        val content = layout.input.text.toString().trim()
        val sender = layout.senderInput.text.toString().trim()

        if (content.isEmpty() && sender.isEmpty()) {
            showError(layout.input, R.string.message_content_filters_dialog_error_empty)
            return null
        }

        if (senderRegex && !isValidRegex(sender)) {
            showError(layout.senderInput, R.string.message_content_filters_dialog_error_invalid_regex)
            return null
        }

        if (contentRegex && !isValidRegex(content)) {
            showError(layout.input, R.string.message_content_filters_dialog_error_invalid_regex)
            return null
        }

        return MessageContentFilterData(
            value = content,
            caseSensitive = layout.caseSensitivity.isChecked() && !contentRegex,
            isRegex = contentRegex,
            includeContacts = layout.contacts.isChecked(),
            senderValue = sender,
            senderCaseSensitive = layout.senderCaseSensitivity.isChecked() && !senderRegex,
            senderIsRegex = senderRegex
        )
    }

    private fun showError(input: EditText, @StringRes message: Int) {
        input.error = activity?.getString(message)
        input.requestFocus()
    }

    // Check if regex is valid. We must use tryOrNull or otherwise risk leaking PII
    private fun isValidRegex(pattern: String): Boolean =
        tryOrNull(logOnError = false) { Regex(pattern) } != null

    private fun PreferenceView.isChecked(): Boolean = checkbox?.isChecked == true

}
