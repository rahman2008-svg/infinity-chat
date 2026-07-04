package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatar: String,
    val isGroup: Boolean,
    val lastMessage: String,
    val lastMessageTime: Long,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val typingUser: String? = null,
    val unreadCount: Int = 0,
    val groupDescription: String? = null,
    val groupAdminId: String? = null
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatar: String,
    val content: String,
    val timestamp: Long,
    val isEdited: Boolean = false,
    val isDeletedForEveryone: Boolean = false,
    val mediaType: String? = null, // "image", "video", "audio", "document", "voice", "location", "contact"
    val mediaUrl: String? = null,
    val mediaName: String? = null,
    val replyToId: String? = null,
    val replyToContent: String? = null,
    val starred: Boolean = false,
    val reactions: String = "" // Comma separated, e.g., "❤️,👍"
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val username: String,
    val avatar: String,
    val bio: String,
    val phone: String,
    val email: String,
    val isBlocked: Boolean = false,
    val onlineStatus: String = "offline", // "online", "offline", "typing..."
    val lastSeen: Long = System.currentTimeMillis()
)

@Entity(tableName = "status_updates")
data class StatusEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val content: String, // Text, or Image/Video URI
    val type: String, // "text", "image", "video", "voice"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val isIncoming: Boolean,
    val isVideo: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val duration: Long = 0, // in seconds
    val status: String // "missed", "answered", "declined"
)
