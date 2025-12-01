package com.example.webviewapp

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient

object WebViewSetup {

    @SuppressLint("SetJavaScriptEnabled")
    fun setupWebView(webView: WebView, context: Context) {
        val webSettings = webView.settings
        webSettings.javaScriptEnabled = true
        webSettings.domStorageEnabled = true

        // Add the JavaScript Interface
        // "Android" is the name used in JS: Android.sendToApp(...)
        webView.addJavascriptInterface(WebBridge(context), "Android")

        webView.webViewClient = WebViewClient()
    }
    
    fun loadExampleContent(webView: WebView) {
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: sans-serif; padding: 20px; }
                    button { padding: 10px 20px; font-size: 16px; margin-top: 10px; }
                    #log { background: #f0f0f0; padding: 10px; margin-top: 20px; border: 1px solid #ccc; min-height: 100px; }
                </style>
            </head>
            <body>
                <h2>WebView IPC Demo</h2>
                <p>Click the button to request data from the Target App via ContentProvider.</p>
                
                <button onclick="fetchData()">Get Data</button>
                
                <div id="log">Log output...</div>

                <script>
                    function log(msg) {
                        document.getElementById('log').innerText += '\n' + msg;
                    }

                    function fetchData() {
                        log("Sending request...");
                        try {
                            if (window.Android) {
                                const request = {
                                    action: "getData",
                                    params: { userId: "user_123" }
                                };
                                
                                const jsonString = JSON.stringify(request);
                                const response = window.Android.sendToApp(jsonString);
                                
                                log("Response: " + response);
                                
                                const result = JSON.parse(response);
                                if (result.success) {
                                    log("Success! Data: " + JSON.stringify(result.data));
                                } else {
                                    log("Error: " + result.error);
                                }
                            } else {
                                log("Error: Android interface not found.");
                            }
                        } catch (e) {
                            log("JS Error: " + e.message);
                        }
                    }
                </script>
            </body>
            </html>
        """.trimIndent()
        
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}

