package com.tamilnature.vattikadaimagic

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var systemBackCallback: OnBackInvokedCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(20, 55, 45)

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url ?: return false
                return handlePhoneLink(url.toString())
            }

            @Deprecated("Deprecated")
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                url: String?
            ): Boolean {
                return handlePhoneLink(url ?: return false)
            }
        }

        webView.webChromeClient = WebChromeClient()
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        // Android 13+ uses the system back dispatcher. This also supports
        // predictive-back compatible navigation without relying only on the
        // deprecated Activity.onBackPressed() callback.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val callback = OnBackInvokedCallback {
                handleSystemBack()
            }
            systemBackCallback = callback
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                callback
            )
        }
    }

    private fun handleSystemBack() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            finish()
        }
    }

    private fun handlePhoneLink(url: String): Boolean {
        try {
            if (url.startsWith("tel:", ignoreCase = true)) {
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse(url)))
                return true
            }

            if (url.startsWith("intent://", ignoreCase = true)) {
                val parsedIntent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                val phoneUri = parsedIntent.data
                if (phoneUri?.scheme == "tel") {
                    startActivity(Intent(Intent.ACTION_DIAL, phoneUri))
                }
                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return true
        }
        return false
    }

    @Deprecated("Deprecated")
    override fun onBackPressed() {
        // Android 12 and below use the legacy callback. Android 13+ is
        // handled by OnBackInvokedDispatcher above.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            handleSystemBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            systemBackCallback?.let {
                onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it)
            }
        }
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
