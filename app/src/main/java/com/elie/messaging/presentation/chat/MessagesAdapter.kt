package com.elie.messaging.presentation.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.elie.messaging.R
import com.elie.messaging.data.model.Message

class MessagesAdapter : RecyclerView.Adapter<MessagesAdapter.MessageViewHolder>() {
    
    private var messages: List<Message> = emptyList()
    private val currentUserId = "" // TODO: Get current user ID
    
    fun setMessages(newMessages: List<Message>) {
        messages = newMessages
        notifyDataSetChanged()
    }
    
    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layoutId = if (viewType == VIEW_TYPE_SENT) {
            R.layout.item_message_sent
        } else {
            R.layout.item_message_received
        }
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return MessageViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }
    
    override fun getItemCount() = messages.size
    
    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageText: TextView = itemView.findViewById(R.id.messageText)
        private val timestamp: TextView = itemView.findViewById(R.id.timestamp)
        private val statusIcon: TextView? = itemView.findViewById(R.id.statusIcon)
        
        fun bind(message: Message) {
            messageText.text = message.content
            
            // TODO: Format timestamp
            timestamp.text = ""
            
            // Show delivery/read status for sent messages
            if (statusIcon != null) {
                when {
                    message.isRead -> statusIcon.text = "✓✓"
                    message.isDelivered -> statusIcon.text = "✓"
                    message.isSent -> statusIcon.text = "✓"
                    else -> statusIcon.text = "○"
                }
            }
        }
    }
    
    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }
}
