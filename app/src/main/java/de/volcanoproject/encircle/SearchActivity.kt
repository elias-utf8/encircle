// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 The Encircle contributors

package de.volcanoproject.encircle

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import de.volcanoproject.encircle.actions.SystemActions
import kotlin.math.roundToInt

/**
 * Invisible host for the search results. Browsers only show a Custom Tab as a panel when they know which app
 * asked for it, which takes an activity waiting for a result; the overlay itself is not an activity.
 */
class SearchActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Recreated, for example after a rotation: the panel is already open.
        if (savedInstanceState != null) return
        val url = intent.data
        if (url == null) finishAndRemoveTask() else open(url)
    }

    private fun open(url: Uri) {
        val tab = CustomTabsIntent.Builder()
            .setInitialActivityHeightPx((resources.displayMetrics.heightPixels * PANEL_HEIGHT).roundToInt())
            .setToolbarCornerRadiusDp(CORNER_RADIUS_DP)
            .setShowTitle(true)
            .build()
            .intent
            .setData(url)
            // The default browser, not an app that claims links to the search engine.
            // Null when it has no Custom Tabs; it then opens the page as an ordinary link.
            .setPackage(CustomTabsClient.getPackageName(this, null))
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(tab, REQUEST_RESULTS)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.feedback_no_app, Toast.LENGTH_SHORT).show()
            finishAndRemoveTask()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_RESULTS) finishAndRemoveTask()
    }

    /** The panel may let touches above it through to this window: they close it instead of getting lost. */
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            finishActivity(REQUEST_RESULTS)
            finishAndRemoveTask()
        }
        return true
    }

    companion object {
        private const val REQUEST_RESULTS = 1
        private const val PANEL_HEIGHT = 0.6f
        private const val CORNER_RADIUS_DP = 16

        fun start(context: Context, url: String): Boolean = SystemActions.launch(
            context,
            // Clearing the task replaces a panel that is still open; otherwise Android would only bring the old one back.
            Intent(context, SearchActivity::class.java).setData(Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
    }
}
