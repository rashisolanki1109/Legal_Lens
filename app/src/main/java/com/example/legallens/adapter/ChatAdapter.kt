package com.example.legallens.adapter

import android.graphics.Color
import android.text.Html
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.legallens.databinding.ItemChatMessageBinding
import com.example.legallens.models.ChatMessage

class ChatAdapter(private val messages: MutableList<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.ChatMessageViewHolder>() {

    inner class ChatMessageViewHolder(private val binding: ItemChatMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(chatMessage: ChatMessage) {
            if (chatMessage.isUser) {
                binding.tvMessage.text = chatMessage.message
                binding.tvMessage.setTextColor(Color.WHITE)
                binding.cvMessage.setCardBackgroundColor(Color.parseColor("#1A73E8")) // Blue for user
            } else {
                binding.tvMessage.text = Html.fromHtml(chatMessage.message, Html.FROM_HTML_MODE_COMPACT)
                binding.tvMessage.setTextColor(Color.BLACK)
                binding.cvMessage.setCardBackgroundColor(Color.parseColor("#F1F1F1")) // Light Grey for bot
            }
            binding.llMessageContainer.gravity = if (chatMessage.isUser) android.view.Gravity.END else android.view.Gravity.START
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatMessageViewHolder {
        val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatMessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatMessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}
