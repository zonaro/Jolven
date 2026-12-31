package com.swordfish.lemuroid.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.swordfish.lemuroid.app.mobile.feature.main.BrowserActivity

class ManualActivity : Activity() {
    private lateinit var reader: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "Manual do Jolven"
        reader = WebView(this)
        setContentView(reader)
        reader.settings.apply {
            allowContentAccess = false
            allowFileAccess = false
            blockNetworkLoads = true
            builtInZoomControls = true
            displayZoomControls = false
        }
        reader.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url
                if (url.toString().substringBefore('#') == MANUAL_URL) return false
                if (request.isForMainFrame && url.scheme == "https") {
                    startActivity(Intent(this@ManualActivity, BrowserActivity::class.java).apply {
                        action = Intent.ACTION_VIEW
                        data = url
                    })
                }
                return true
            }
        }
        val html = assets.open("manual.html").bufferedReader().use { it.readText() }
        reader.loadDataWithBaseURL(MANUAL_URL, html, "text/html", "utf-8", null)
        reader.requestFocus()
    }

    override fun onDestroy() {
        (reader.parent as? android.view.ViewGroup)?.removeView(reader)
        reader.destroy()
        super.onDestroy()
    }

    companion object {
        private const val MANUAL_URL = "https://manual.invalid/manual.html"

        fun open(context: Context) {
            context.startActivity(Intent(context, ManualActivity::class.java))
        }
    }
}
