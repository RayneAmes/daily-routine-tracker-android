package com.dailyroutine.tracker

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * Daily Routine Tracker for Android.
 *
 * A native Kotlin shell around the Daily Routine Tracker web app. The app screens
 * live on your website, so every time you update the site the phone app updates too,
 * and your data is the same account data you see on the web.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var web: WebView
    private lateinit var refresh: SwipeRefreshLayout
    private lateinit var offline: View

    private val startUrl: String = BuildConfig.START_URL
    private val appHost: String = Uri.parse(BuildConfig.START_URL).host ?: ""

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        web = findViewById(R.id.web)
        refresh = findViewById(R.id.refresh)
        offline = findViewById(R.id.offline)

        findViewById<Button>(R.id.retry).setOnClickListener {
            offline.visibility = View.GONE
            refresh.isRefreshing = true
            web.reload()
        }

        setupWebView()

        // The phone's back button walks back through the app's pages first.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) {
                    web.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState)
        } else {
            web.loadUrl(targetUrl(intent))
        }
    }

    /** Opens a link to your own site inside the app, otherwise the normal start page. */
    private fun targetUrl(i: Intent?): String {
        val data = i?.data
        return if (data != null && data.host == appHost) data.toString() else startUrl
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        with(web.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true      // keeps you signed in and saves settings
            databaseEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            setSupportMultipleWindows(false)
            // Lets the website know it is running inside the Android app.
            userAgentString = userAgentString + " DRTApp/" + BuildConfig.VERSION_NAME
        }

        // Lets the web app save exports and share your shopping list with Android.
        web.addJavascriptInterface(AppBridge(this), "AndroidBridge")

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                if (uri.host == appHost) return false
                // Maps links, websites and anything else open in the right app.
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: Exception) {
                    // No app can open it: ignore.
                }
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                refresh.isRefreshing = false
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    refresh.isRefreshing = false
                    offline.visibility = View.VISIBLE
                }
            }
        }
        web.webChromeClient = WebChromeClient()

        refresh.setColorSchemeResources(R.color.indigo)
        refresh.setOnRefreshListener { web.reload() }
        // Pull to refresh only when the page is scrolled to the top.
        web.viewTreeObserver.addOnScrollChangedListener { refresh.isEnabled = web.scrollY == 0 }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }
}
