package com.example.webviewapp

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.widget.FrameLayout

class MainActivity : Activity() {
    
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // programmatic layout for simplicity
        val layout = FrameLayout(this)
        webView = WebView(this)
        layout.addView(webView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        setContentView(layout)

        WebViewSetup.setupWebView(webView, this)
        WebViewSetup.loadExampleContent(webView)
    }
    
    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}

