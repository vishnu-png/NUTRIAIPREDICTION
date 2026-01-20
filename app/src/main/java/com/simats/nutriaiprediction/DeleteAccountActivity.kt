package com.simats.nutriaiprediction

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class DeleteAccountActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_account)

        val webView = findViewById<WebView>(R.id.webView)
        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val layHeader = findViewById<View>(R.id.layHeader)

        // Back Navigation
        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)

        // WebView Settings
        webView.settings.apply {
            javaScriptEnabled = true // Required for form submission script
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = false
            displayZoomControls = false
        }

        webView.webViewClient = object : WebViewClient() {
            // Handle mailto links or other navigation if necessary, mostly default behavior is fine for this form
        }

        // Load the local HTML file
        webView.loadUrl("file:///android_asset/delete_account.html")
    }
}
