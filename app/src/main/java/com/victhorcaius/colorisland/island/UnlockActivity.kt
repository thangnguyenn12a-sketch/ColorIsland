/*
 * ColorIsland — GNU GPL v3
 * Part of ColorIsland, not of the original app.
 */

package com.victhorcaius.colorisland.island

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.victhorcaius.colorisland.util.runCatchingLogged

/** Brings up the phone's own unlock screen and does what was asked for only once that has succeeded. */
class UnlockActivity : Activity() {
    private var asked = false

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setShowWhenLocked(true)
    }

    override fun onResume() {
        super.onResume()
        if (asked) return
        asked = true
        val job = pending
        val keyguard = getSystemService(KeyguardManager::class.java)
        if (job == null || keyguard == null) return done()
        keyguard.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() {
                // A later request replaces an earlier one; only the newest is done
                val newest = pending
                done()
                runCatchingLogged(TAG, "Not done after unlock") { newest?.invoke() }
            }

            override fun onDismissCancelled() = done()
            override fun onDismissError() = done()
        })
    }

    private fun done() {
        pending = null
        finish()
    }

    companion object {
        private const val TAG = "UnlockActivity"
        private var pending: (() -> Unit)? = null

        fun run(context: Context, job: () -> Unit) {
            pending = job
            runCatchingLogged(TAG, "Unlock screen not opened") {
                context.startActivity(Intent(context, UnlockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}
