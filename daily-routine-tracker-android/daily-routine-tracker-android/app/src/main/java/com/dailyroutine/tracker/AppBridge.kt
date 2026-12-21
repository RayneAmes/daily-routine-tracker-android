package com.dailyroutine.tracker

import android.app.Activity
import android.content.Intent
import android.webkit.JavascriptInterface
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

/**
 * Small bridge between the web app (JavaScript) and Android.
 * The web app calls these as `AndroidBridge.saveFile(...)` and `AndroidBridge.shareText(...)`.
 */
class AppBridge(private val activity: Activity) {

    /** Saves an export (for example your sessions as a CSV) and opens Android's share sheet. */
    @JavascriptInterface
    fun saveFile(name: String, text: String) {
        try {
            val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_").ifEmpty { "export.csv" }
            val dir = File(activity.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, safeName)
            file.writeText(text, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(activity, activity.packageName + ".files", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.runOnUiThread {
                activity.startActivity(Intent.createChooser(send, "Save or share your export"))
            }
        } catch (e: Exception) {
            activity.runOnUiThread {
                Toast.makeText(activity, "Could not export: " + e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Shares plain text, such as your shopping list, with any app. */
    @JavascriptInterface
    fun shareText(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        activity.runOnUiThread {
            activity.startActivity(Intent.createChooser(send, "Share your list"))
        }
    }
}
