package com.example.legallens

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.legallens.databinding.ActivityChatbotBinding
import com.example.legallens.models.ChatMessage
import com.example.legallens.adapter.ChatAdapter
import com.example.legallens.utils.ChatHistoryManager
import com.example.legallens.utils.FAISSHelper
import kotlinx.coroutines.*

class ChatbotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatbotBinding
    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private lateinit var faissHelper: FAISSHelper
    private lateinit var historyManager: ChatHistoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        faissHelper = FAISSHelper(this)
        historyManager = ChatHistoryManager(this)
        setupToolbar()
        setupChat()
        loadHistory()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_chat, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_clear_chat) {
            historyManager.clearChatHistory()
            messages.clear()
            adapter.notifyDataSetChanged()
            addWelcomeMessage()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupChat() {
        adapter = ChatAdapter(messages)
        binding.rvChat.adapter = adapter
        binding.rvChat.layoutManager = LinearLayoutManager(this)

        binding.btnSend.setOnClickListener {
            val query = binding.etMessage.text.toString().trim()
            if (query.isNotEmpty()) {
                sendMessage(query)
            }
        }
    }

    private fun loadHistory() {
        val history = historyManager.getChatHistory()
        if (history.isEmpty()) {
            addWelcomeMessage()
        } else {
            messages.addAll(history)
            adapter.notifyDataSetChanged()
            binding.rvChat.scrollToPosition(messages.size - 1)
        }
    }

    private fun addWelcomeMessage() {
        val welcome = "<b>Hello!</b> I'm your Legal Guide.<br><br>I can explain laws in simple terms from the <b>BNS, IT Acts, or the Constitution</b>. What would you like to know?"
        addMessage(welcome, false)
    }

    private fun sendMessage(query: String) {
        addMessage(query, true)
        binding.etMessage.text.clear()

        // Show typing indicator
        binding.tvTypingIndicator.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.Main).launch {
            // Little animation/thinking time delay
            delay(1500)
            
            val response = getBotResponse(query)
            
            binding.tvTypingIndicator.visibility = View.GONE
            addMessage(response, false)
        }
    }

    private suspend fun getBotResponse(query: String): String = withContext(Dispatchers.IO) {
        if (handleNormalConversations(query) != null) {
            return@withContext handleNormalConversations(query)!!
        }

        try {
            val results = faissHelper.search(query, topK = 5)
            
            if (results.isNotEmpty()) {
                val bestResult = results[0]
                val sourceName = when(bestResult.source) {
                    "BNS" -> "Bharatiya Nyaya Sanhita (New Criminal Law)"
                    "IT Acts" -> "Information Technology Act (Digital Laws)"
                    "Constitution" -> "Constitution of India"
                    else -> bestResult.source
                }

                val simpleExplanation = getSimpleExplanation(query, bestResult.text)
                
                "<b>$simpleExplanation</b><br><br>" +
                "Here is the official text from the <b>$sourceName</b>:<br>" +
                "<i style='color:#444444;'>\"${formatLegalText(bestResult.text)}\"</i><br><br>" +
                "<b>Section/Ref:</b> ${bestResult.section}"
            } else {
                "I couldn't find a direct match for that. Generally, legal matters are complex. Could you try asking about a specific topic like 'theft', 'rights', or 'internet rules'?"
            }
        } catch (e: Exception) {
            "I'm sorry, I'm having a little trouble looking that up right now. Please try again."
        }
    }

    private fun getSimpleExplanation(query: String, legalText: String): String {
        val q = query.lowercase()
        return when {
            q.contains("murder") -> "In simple terms, this law covers how the legal system deals with the act of taking a life and the punishments involved."
            q.contains("theft") -> "This explains what counts as stealing and what happens if someone is caught taking property that isn't theirs."
            q.contains("harassment") -> "This law is designed to protect people from being troubled or bothered, especially in ways that make them feel unsafe."
            q.contains("cyber") || q.contains("internet") -> "This section deals with rules for the digital world and how to stay safe and legal online."
            q.contains("rights") -> "This part of the law explains the fundamental freedoms and protections every citizen has."
            else -> "I've found the legal rule that most closely matches your question."
        }
    }

    private fun handleNormalConversations(query: String): String? {
        val q = query.lowercase().trim()
        return when {
            q.contains(Regex("^(hi|hello|hey)")) -> "Hello! I'm here to help you understand the law in plain English. What's on your mind?"
            q.contains(Regex("how are you")) -> "I'm doing great and ready to help! How can I assist you today?"
            q.contains(Regex("thank you|thanks")) -> "Happy to help! Let me know if you need anything else explained."
            else -> null
        }
    }

    private fun formatLegalText(text: String): String {
        return text.replace(Regex("\\s+"), " ").trim()
    }

    private fun addMessage(content: String, isUser: Boolean) {
        val newMessage = ChatMessage(content, isUser)
        messages.add(newMessage)
        adapter.notifyItemInserted(messages.size - 1)
        binding.rvChat.scrollToPosition(messages.size - 1)
        
        // Save to history
        historyManager.saveChatHistory(messages)
    }
}
