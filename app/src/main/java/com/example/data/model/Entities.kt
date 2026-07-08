package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val username: String,
    val phone: String,
    val avatarUrl: String,
    val bio: String,
    val isSelf: Boolean = false,
    val isTwoFactorEnabled: Boolean = false,
    val pin2FA: String = "",
    val isBusiness: Boolean = false,
    val isVerified: Boolean = false,
    val businessCategory: String = "",
    val businessHours: String = "",
    val autoReplyText: String = "",
    val appointmentSlots: String = ""
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarUrl: String,
    val isGroup: Boolean,
    val lastMessageText: String = "",
    val lastMessageTime: Long = 0L,
    val unreadCount: Int = 0,
    val customThemeHex: String = "", // For custom chat bubble colors!
    val isAI: Boolean = false,
    val customBgUrl: String = "",
    val customTextColorHex: String = "",
    val customFontStyle: String = "",
    val isBusiness: Boolean = false,
    val isVerified: Boolean = false,
    val businessCategory: String = "",
    val businessHours: String = "",
    val autoReplyText: String = "",
    val appointmentSlots: String = "",
    val phone: String = ""
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val translatedText: String = "",
    val timestamp: Long,
    val type: String, // "TEXT", "IMAGE", "VIDEO", "AUDIO", "FILE"
    val fileUrl: String = "",
    val fileName: String = "",
    val fileSize: String = "",
    val audioDurationSeconds: Int = 0,
    val isRead: Boolean = false,
    val isOutgoing: Boolean = true
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarUrl: String,
    val timestamp: Long,
    val isVideo: Boolean,
    val isIncoming: Boolean,
    val isMissed: Boolean,
    val durationSeconds: Int = 0
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userAvatarUrl: String,
    val mediaUrl: String = "", // Image/Video url
    val text: String = "",
    val timestamp: Long,
    val expiresAt: Long
)
