package com.example.legallens.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.legallens.models.ChatMessage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ChatHistoryManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("legal_lens_chat_history", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveChatHistory(chatHistory: List<ChatMessage>) {
        val historyJson = gson.toJson(chatHistory)
        prefs.edit().putString("chat_history_list", historyJson).apply()
    }

    fun getChatHistory(): MutableList<ChatMessage> {
        val historyJson = prefs.getString("chat_history_list", null) ?: return mutableListOf()
        val type = object : TypeToken<List<ChatMessage>>() {}.type
        return gson.fromJson(historyJson, type)
    }

    fun clearChatHistory() {
        prefs.edit().remove("chat_history_list").apply()
    }
}
