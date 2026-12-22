/*
 * Copyright (C) 2026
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
package dev.octoshrimpy.quik.util

/**
 * Android doesn't guarantee that lookup keys are unique, so the contact ID is needed as well to tell
 * different contacts apart.
 *
 * The result has the "lookupKey/contactId" format that Android recommends to append to
 * [android.provider.ContactsContract.Contacts.CONTENT_LOOKUP_URI]
 */
fun uniqueLookupKey(lookupKey: String?, contactId: Long): String = "${lookupKey.orEmpty()}/$contactId"
