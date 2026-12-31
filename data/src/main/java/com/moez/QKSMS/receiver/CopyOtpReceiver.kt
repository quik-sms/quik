package dev.octoshrimpy.quik.receiver

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Copies a detected OTP code to the clipboard when the "Copy code" notification
 * action is tapped. Added for the OTP copy-code feature.
 *
 * Lives in the data module (alongside the other receivers) and is dependency-free
 * so it can't reach presentation-only helpers; the toast text is passed in as an
 * extra by the caller, which has access to string resources.
 */
class CopyOtpReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val code = intent.getStringExtra("code") ?: return
        (context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)
            ?.setPrimaryClip(ClipData.newPlainText("OTP", code))
        val msg = intent.getStringExtra("toast") ?: "Copied"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
}
