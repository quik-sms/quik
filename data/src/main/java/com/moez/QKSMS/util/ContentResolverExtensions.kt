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
package dev.octoshrimpy.quik.util

import android.content.ContentResolver
import android.net.Uri
import android.provider.Telephony.Sms

/**
 * Deletes the provider row of a single message, given its content uri
 */
fun ContentResolver.deleteMessage(uri: Uri): Int =
    deleteMessage(uri, Sms.CONTENT_URI, ::delete)

internal fun deleteMessage(
    uri: Uri,
    smsUri: Uri,
    delete: (Uri, String?, Array<String>?) -> Int
): Int {
    // The telephony provider parses the id in content://sms/<id> as an Int and throws for anything
    // larger, so such a message has to be matched with a selection on the sms table instead
    val id = uri.lastPathSegment?.toLongOrNull()
    return if (uri.authority == "sms" && id != null && id > Int.MAX_VALUE) {
        delete(smsUri, "${Sms._ID} = ?", arrayOf(id.toString()))
    } else {
        delete(uri, null, null)
    }
}
