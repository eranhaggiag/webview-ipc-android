package com.targetapp

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import org.json.JSONObject

// Simple mock database to simulate "real" data access
object MockDatabase {
    fun getUser(userId: String?): JSONObject? {
        // Simulate logic
        return if (userId == "user_123") {
            JSONObject().apply {
                put("userId", userId)
                put("name", "Eran")
                put("email", "realuser@example.com")
                put("status", "Verified")
                put("lastLogin", System.currentTimeMillis())
            }
        } else {
            null
        }
    }
    
    fun saveData(data: JSONObject?) {
        // Simulate save
        println("Saving data to DB: $data")
    }
}

class DataExchangeProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.targetapp.dataexchange"
        const val ARG_PAYLOAD = "payload"
        const val RESULT_DATA = "result_data"
    }

    override fun onCreate(): Boolean {
        return true
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        // Ensure calling package is allowed if needed (security check)
        // For this example, we assume basic permission checks or open access as per requirements
        
        val responseBundle = Bundle()
        
        try {
            val payloadJson = extras?.getString(ARG_PAYLOAD)
            
            // Process request based on method
            val resultJson = processRequest(method, payloadJson)
            
            responseBundle.putString(RESULT_DATA, resultJson)
            responseBundle.putBoolean("success", true)
            
        } catch (e: Exception) {
            e.printStackTrace()
            responseBundle.putBoolean("success", false)
            responseBundle.putString("error", e.message)
            
            // Create a JSON error response
            val errorJson = JSONObject().apply {
                put("success", false)
                put("error", e.message)
            }.toString()
            responseBundle.putString(RESULT_DATA, errorJson)
        }
        
        return responseBundle
    }

    private fun processRequest(method: String, payload: String?): String {
        // Real processing logic would go here
        val jsonResponse = JSONObject()
        
        // Parse payload if available
        val inputParams = if (payload != null) JSONObject(payload) else JSONObject()
        
        jsonResponse.put("method", method)
        jsonResponse.put("received_at", System.currentTimeMillis())
        
        // Example of delegating to a real service or repository
        // In a real app, you might use a bound service, a static singleton, or a repository here.
        // Since ContentProvider is instantiated by the system, dependency injection (like Hilt/Dagger)
        // requires specific setup (EntryPoint).
        
        when (method) {
            "getData" -> {
                // Simulate fetching real data
                val userId = inputParams.optJSONObject("params")?.optString("userId")
                // Simulate a database lookup or network call (synchronous for this example)
                // Note: call() is blocking, so long operations should be handled carefully 
                // or offloaded if the caller expects async behavior (though the caller is on bg thread here).
                
                val user = MockDatabase.getUser(userId) // Replacing hardcoded mock with a function call
                
                if (user != null) {
                    jsonResponse.put("success", true)
                    jsonResponse.put("data", user)
                } else {
                    jsonResponse.put("success", false)
                    jsonResponse.put("error", "User not found")
                }
            }
            "postData" -> {
                 // Simulate writing data
                 val data = inputParams.optJSONObject("params")
                 MockDatabase.saveData(data)
                 
                jsonResponse.put("success", true)
                jsonResponse.put("message", "Data saved successfully")
            }
            else -> {
                jsonResponse.put("success", false)
                jsonResponse.put("error", "Unknown method: $method")
            }
        }
        
        return jsonResponse.toString()
    }

    // Default implementations for abstract methods not used in this IPC pattern
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
