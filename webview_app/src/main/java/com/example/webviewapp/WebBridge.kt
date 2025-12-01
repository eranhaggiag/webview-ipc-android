package com.example.webviewapp

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import org.json.JSONObject
import java.lang.Exception

class WebBridge(private val context: Context) {

    companion object {
        private const val TARGET_AUTHORITY = "com.targetapp.dataexchange"
        private const val PROVIDER_URI = "content://$TARGET_AUTHORITY"
        private const val ARG_PAYLOAD = "payload"
        private const val RESULT_DATA = "result_data"
    }

    /**
     * Method called from JavaScript.
     * Expects a JSON string with at least an "action" field.
     * Example: { "action": "getData", "params": { ... } }
     */
    @JavascriptInterface
    fun sendToApp(jsonPayload: String): String {
        return try {
            val inputJson = JSONObject(jsonPayload)
            val action = inputJson.optString("action", "default")
            
            // Prepare the call to ContentProvider
            val uri = Uri.parse(PROVIDER_URI)
            val extras = Bundle().apply {
                putString(ARG_PAYLOAD, jsonPayload)
            }

            // The call() method is blocking, so it provides a synchronous response
            // Note: JavascriptInterface methods run on a background thread (JavaBridge),
            // so blocking here is acceptable and won't freeze the UI thread.
            val resultBundle = context.contentResolver.call(
                uri,
                action,
                null, // arg not used
                extras
            )

            if (resultBundle == null) {
                return createErrorResponse("Provider returned null response")
            }

            val resultString = resultBundle.getString(RESULT_DATA)
            if (resultString != null) {
                return resultString
            } else {
                // Check if the provider set 'success' flag in the bundle itself
                val success = resultBundle.getBoolean("success", false)
                val error = resultBundle.getString("error", "Unknown error")
                
                if (!success) {
                    return createErrorResponse(error)
                }
                
                return createErrorResponse("No data returned from provider")
            }

        } catch (e: Exception) {
            e.printStackTrace()
            return createErrorResponse("Bridge Exception: ${e.message}")
        }
    }

    private fun createErrorResponse(message: String): String {
        return try {
            JSONObject().apply {
                put("success", false)
                put("error", message)
            }.toString()
        } catch (e: Exception) {
            "{ \"success\": false, \"error\": \"${message.replace("\"", "\\\"")}\" }"
        }
    }
}

