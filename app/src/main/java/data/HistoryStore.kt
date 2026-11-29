package com.odisha.bloodrisk.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class Profile(
    val name: String,
    val mobile: String,
    val district: String,
    val age: String,
    val sexMale: Boolean,
)

data class SavedReport(
    val id: Long,
    val savedAt: Long,
    val report: PredictResponse,
)

/** Stores the profile and saved reports ON THE PHONE ONLY. Nothing here is sent to the server. */
class HistoryStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("bloodcare_store", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadReports(): List<SavedReport> {
        val json = prefs.getString("reports", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SavedReport>>() {}.type
            gson.fromJson<List<SavedReport>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveReports(list: List<SavedReport>) {
        prefs.edit().putString("reports", gson.toJson(list)).apply()
    }

    fun loadProfile(): Profile? {
        val json = prefs.getString("profile", null) ?: return null
        return try {
            gson.fromJson(json, Profile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun saveProfile(p: Profile) {
        prefs.edit().putString("profile", gson.toJson(p)).apply()
    }
}