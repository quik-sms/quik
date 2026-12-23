package dev.octoshrimpy.quik.util

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock

class ContentResolverExtensionsTest {

    private data class Delete(val uri: Uri, val where: String?, val args: List<String>?)

    private val smsUri = mock(Uri::class.java)
    private val deletes = mutableListOf<Delete>()

    private fun messageUri(authority: String, id: Long) = mock(Uri::class.java).also { uri ->
        `when`(uri.authority).thenReturn(authority)
        `when`(uri.lastPathSegment).thenReturn(id.toString())
    }

    // Like the telephony provider, rejects a content://sms/<id> delete if the id isn't an Int
    private fun delete(uri: Uri) = deleteMessage(uri, smsUri) { target, where, args ->
        if (target.authority == "sms" && target.lastPathSegment?.toIntOrNull() == null) {
            throw IllegalArgumentException("Bad message id: ${target.lastPathSegment}")
        }
        deletes.add(Delete(target, where, args?.toList()))
        1
    }

    @Test
    fun smsWithIdAboveIntRangeIsDeletedBySelection() {
        val id = 1758015095391L

        assertEquals(1, delete(messageUri("sms", id)))

        assertEquals(listOf(Delete(smsUri, "_id = ?", listOf(id.toString()))), deletes)
    }

    @Test
    fun smsWithIdInIntRangeIsDeletedByItsUri() {
        val uri = messageUri("sms", Int.MAX_VALUE.toLong())

        delete(uri)

        assertEquals(listOf(Delete(uri, null, null)), deletes)
    }

    @Test
    fun mmsWithIdAboveIntRangeIsDeletedByItsUri() {
        val uri = messageUri("mms", 1758015095391L)

        delete(uri)

        assertEquals(listOf(Delete(uri, null, null)), deletes)
    }

}
