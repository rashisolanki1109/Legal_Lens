package com.example.legallens

import android.content.Intent
import android.text.Html
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.legallens.models.Message
import com.google.android.material.button.MaterialButton

class ChatAdapter(private val messages: List<Message>) : RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    class MessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.tvMessage)
        val btnOpenPdf: MaterialButton = view.findViewById(R.id.btnOpenPdf)
        val container: LinearLayout = view.findViewById(R.id.messageContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        
        if (!message.isUser) {
            holder.tvMessage.text = Html.fromHtml(message.content, Html.FROM_HTML_MODE_COMPACT)
        } else {
            holder.tvMessage.text = message.content
        }
        
        val params = holder.container.layoutParams as LinearLayout.LayoutParams
        if (message.isUser) {
            params.gravity = Gravity.END
            holder.tvMessage.setBackgroundResource(R.drawable.user_message_background)
            holder.tvMessage.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
            holder.btnOpenPdf.visibility = View.GONE
        } else {
            params.gravity = Gravity.START
            holder.tvMessage.setBackgroundResource(R.drawable.bot_message_background)
            holder.tvMessage.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.black))
            
            if (message.pdfSource != null) {
                holder.btnOpenPdf.visibility = View.VISIBLE
                holder.btnOpenPdf.setOnClickListener {
                    val intent = Intent(holder.itemView.context, PDFViewerActivity::class.java).apply {
                        putExtra("assetName", message.pdfSource)
                        putExtra("pageNumber", (message.pageNumber ?: 1) - 1)
                    }
                    holder.itemView.context.startActivity(intent)
                }
            } else {
                holder.btnOpenPdf.visibility = View.GONE
            }
        }
        holder.container.layoutParams = params
    }

    override fun getItemCount() = messages.size
}
