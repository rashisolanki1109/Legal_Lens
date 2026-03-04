package com.example.legallens.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.legallens.models.HistoryItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("legal_lens_history", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveSearch(query: String) {
        val history = getHistory().toMutableList()
        // Remove duplicate if exists
        history.removeAll { it.query.equals(query, ignoreCase = true) }
        
        val newItem = HistoryItem(
            id = System.currentTimeMillis(),
            query = query,
            timestamp = System.currentTimeMillis()
        )
        history.add(0, newItem)
        
        // Keep only last 50 items
        val limitedHistory = if (history.size > 50) history.take(50) else history
        
        prefs.edit().putString("history_list", gson.toJson(limitedHistory)).apply()
    }

    fun getHistory(): List<HistoryItem> {
        val historyJson = prefs.getString("history_list", null) ?: return emptyList()
        val type = object : TypeToken<List<HistoryItem>>() {}.type
        return gson.fromJson(historyJson, type)
    }

    fun deleteHistoryItem(id: Long) {
        val history = getHistory().toMutableList()
        history.removeAll { it.id == id }
        prefs.edit().putString("history_list", gson.toJson(history)).apply()
    }

    fun clearHistory() {
        prefs.edit().remove("history_list").apply()
    }
}
