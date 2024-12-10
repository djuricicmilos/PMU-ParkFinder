package com.example.parkfinder.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.example.parkfinder.R
import com.example.parkfinder.data.api.ApiClient
import org.json.JSONObject

object SessionManager {

    const val USER_TOKEN = "user_token"

    /**
     * Function to save auth token
     */
    fun saveAuthToken(context: Context, token: String) {
        saveString(context, USER_TOKEN, token)
        ApiClient.init(token)
    }

    fun updateApiClient(context: Context) {
        getToken(context)?.let { ApiClient.init(it) }
    }

    /**
     * Function to fetch auth token
     */
    fun getToken(context: Context): String? {
        return getString(context, USER_TOKEN)
    }

    fun saveString(context: Context, key: String, value: String) {
        val prefs: SharedPreferences =
            context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString(key, value)
        editor.apply()

    }

    fun getString(context: Context, key: String): String? {
        val prefs: SharedPreferences =
            context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
        return prefs.getString(this.USER_TOKEN, null)
    }

    fun getValue(context: Context, key: String): String? {
        val prefs: SharedPreferences =
            context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
        return prefs.getString(key, null)
    }

    fun clearData(context: Context){
        val editor = context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE).edit()
        ApiClient.init("")
        editor.clear()
        editor.apply()
    }

    fun getUserIdFromToken(token: String?): Long {
        if(!token.isNullOrBlank()) {
            try {
                val parts = token.split(".")
                if (parts.size == 3) {
                    val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
                    val jsonObject = JSONObject(payload)
                    return jsonObject.getString("nameid").toLong()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return 0
    }
}