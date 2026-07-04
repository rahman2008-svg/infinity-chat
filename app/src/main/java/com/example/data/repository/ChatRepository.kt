package com.example.data.repository

import com.example.data.dao.ChatDao
import com.example.data.dao.MessageDao
import com.example.data.dao.ContactDao
import com.example.data.dao.StatusDao
import com.example.data.dao.CallDao
import com.example.data.model.ChatEntity
import com.example.data.model.MessageEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StatusEntity
import com.example.data.model.CallLogEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val contactDao: ContactDao,
    private val statusDao: StatusDao,
    private val callDao: CallDao
) {
    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChats()

    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> = messageDao.getMessagesForChat(chatId)

    val starredMessages: Flow<List<MessageEntity>> = messageDao.getStarredMessages()

    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()

    fun searchContacts(query: String): Flow<List<ContactEntity>> = contactDao.searchContacts(query)

    fun searchMessages(query: String): Flow<List<MessageEntity>> = messageDao.searchMessages(query)

    fun getActiveStatuses(): Flow<List<StatusEntity>> {
        val oneDayAgo = System.currentTimeMillis() - (24 * 60 * 60 * 1000)
        return statusDao.getActiveStatuses(oneDayAgo)
    }

    val callLogs: Flow<List<CallLogEntity>> = callDao.getAllCallLogs()

    suspend fun insertChat(chat: ChatEntity) = chatDao.insertChat(chat)

    suspend fun updateChat(chat: ChatEntity) = chatDao.updateChat(chat)

    suspend fun deleteChat(chat: ChatEntity) = chatDao.deleteChat(chat)

    suspend fun getChatById(id: String): ChatEntity? = chatDao.getChatById(id)

    suspend fun insertMessage(message: MessageEntity) = messageDao.insertMessage(message)

    suspend fun updateMessage(message: MessageEntity) = messageDao.updateMessage(message)

    suspend fun deleteMessage(message: MessageEntity) = messageDao.deleteMessage(message)

    suspend fun getMessageById(id: String): MessageEntity? = messageDao.getMessageById(id)

    suspend fun insertContact(contact: ContactEntity) = contactDao.insertContact(contact)

    suspend fun updateContact(contact: ContactEntity) = contactDao.updateContact(contact)

    suspend fun getContactById(id: String): ContactEntity? = contactDao.getContactById(id)

    suspend fun insertStatus(status: StatusEntity) = statusDao.insertStatus(status)

    suspend fun deleteStatus(status: StatusEntity) = statusDao.deleteStatus(status)

    suspend fun insertCallLog(callLog: CallLogEntity) = callDao.insertCallLog(callLog)

    suspend fun clearCallLogs() = callDao.clearCallLogs()

    suspend fun populateDemoData() {
        // Only populate if chats are empty
        // To avoid overlapping Flow collection, we can just fetch a single chat value or run a helper
        val demoContacts = listOf(
            ContactEntity(
                id = "c1",
                name = "আরিফ রহমান",
                username = "arif_rahman",
                avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                bio = "কাজের ফাঁকে গান শুনতে ভালোবাসি। 🎶",
                phone = "+8801711111111",
                email = "arif@gmail.com",
                onlineStatus = "online"
            ),
            ContactEntity(
                id = "c2",
                name = "তানজিলা সুলতানা",
                username = "tanjila_s",
                avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                bio = "আকাশ পানে চেয়ে থাকি... ☁️",
                phone = "+8801822222222",
                email = "tanjila@gmail.com",
                onlineStatus = "typing..."
            ),
            ContactEntity(
                id = "c3",
                name = "সাকিব আল হাসান",
                username = "shakib_75",
                avatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                bio = "খেলাধুলাই জীবন। 🏏",
                phone = "+8801933333333",
                email = "shakib@gmail.com",
                onlineStatus = "offline",
                lastSeen = System.currentTimeMillis() - 3600000
            ),
            ContactEntity(
                id = "c4",
                name = "মিথিলা চৌধুরী",
                username = "mithila_ch",
                avatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150",
                bio = "প্রকৃতির সান্নিধ্যে প্রশান্তি। 🌿",
                phone = "+8801644444444",
                email = "mithila@gmail.com",
                onlineStatus = "online"
            ),
            ContactEntity(
                id = "c5",
                name = "Infinity AI (Gemini)",
                username = "infinity_ai",
                avatar = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                bio = "আমি আপনার পার্সোনাল AI অ্যাসিস্ট্যান্ট। আমাকে যেকোনো কিছু জিজ্ঞেস করুন! ✨",
                phone = "AI-SERVICE",
                email = "ai@infinitychat.com",
                onlineStatus = "online"
            )
        )

        for (contact in demoContacts) {
            insertContact(contact)
        }

        val demoChats = listOf(
            ChatEntity(
                id = "chat_c1",
                name = "আরিফ রহমান",
                avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                isGroup = false,
                lastMessage = "আজকে সন্ধ্যায় মিটআপ হবে তো?",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 10,
                pinned = true,
                unreadCount = 2
            ),
            ChatEntity(
                id = "chat_c2",
                name = "তানজিলা সুলতানা",
                avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                isGroup = false,
                lastMessage = "টাইপিং...",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 2,
                typingUser = "তানজিলা সুলতানা"
            ),
            ChatEntity(
                id = "chat_c5",
                name = "Infinity AI (Gemini)",
                avatar = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                isGroup = false,
                lastMessage = "স্বাগতম! আমি ইনফিনিটি চ্যাটের অফিসিয়াল AI অ্যাসিস্ট্যান্ট। আপনাকে কীভাবে সাহায্য করতে পারি?",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 60
            ),
            ChatEntity(
                id = "chat_group1",
                name = "ভার্সিটি ফ্রেন্ডস সার্কেল",
                avatar = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=150",
                isGroup = true,
                lastMessage = "সাকিব: কালকের ক্লাসের অ্যাসাইনমেন্ট কে করছিস?",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 30,
                groupDescription = "আমাদের ভার্সিটির সব দুষ্টু মিষ্টি বন্ধুদের আড্ডাখানা। 😎",
                groupAdminId = "c1"
            )
        )

        for (chat in demoChats) {
            insertChat(chat)
        }

        // Demo Messages
        val demoMessages = listOf(
            // Chat with Arif
            MessageEntity(
                id = "m1",
                chatId = "chat_c1",
                senderId = "c1",
                senderName = "আরিফ রহমান",
                senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                content = "হ্যালো দোস্ত! কী খবর?",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60
            ),
            MessageEntity(
                id = "m2",
                chatId = "chat_c1",
                senderId = "me",
                senderName = "আমি",
                senderAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                content = "এই তো ভালো, তুই কেমন আছিস?",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 50
            ),
            MessageEntity(
                id = "m3",
                chatId = "chat_c1",
                senderId = "c1",
                senderName = "আরিফ রহমান",
                senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                content = "আমিও দারুণ। আজকে সন্ধ্যায় মিটআপ হবে তো?",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
                reactions = "👍,❤️"
            ),

            // Chat with Tanjila
            MessageEntity(
                id = "m4",
                chatId = "chat_c2",
                senderId = "c2",
                senderName = "তানজিলা সুলতানা",
                senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                content = "প্রজেক্টের ফাইলগুলো পাঠিয়ে দিয়েছি। চেক করে নিও।",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
                mediaType = "document",
                mediaName = "Project_Requirements.pdf"
            ),

            // Chat with AI
            MessageEntity(
                id = "m5",
                chatId = "chat_c5",
                senderId = "c5",
                senderName = "Infinity AI (Gemini)",
                senderAvatar = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                content = "স্বাগতম! আমি ইনফিনিটি চ্যাটের অফিসিয়াল AI অ্যাসিস্ট্যান্ট। আপনাকে কীভাবে সাহায্য করতে পারি?",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60
            ),

            // Chat in Group
            MessageEntity(
                id = "m6",
                chatId = "chat_group1",
                senderId = "c4",
                senderName = "মিথিলা চৌধুরী",
                senderAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150",
                content = "বন্ধুরা! কালকে টিএসসিতে আড্ডা হবে!",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120
            ),
            MessageEntity(
                id = "m7",
                chatId = "chat_group1",
                senderId = "c3",
                senderName = "সাকিব আল হাসান",
                senderAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                content = "কালকের ক্লাসের অ্যাসাইনমেন্ট কে করছিস?",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30
            )
        )

        for (msg in demoMessages) {
            insertMessage(msg)
        }

        // Demo Status updates
        val demoStatuses = listOf(
            StatusEntity(
                id = "s1",
                userId = "c1",
                userName = "আরিফ রহমান",
                userAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                content = "ঘুরতে যাওয়ার দারুণ একটা মুহূর্ত! 🏞️",
                type = "image",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 2
            ),
            StatusEntity(
                id = "s2",
                userId = "c2",
                userName = "তানজিলা সুলতানা",
                userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                content = "জীবনের মানে কী? 🤔",
                type = "text",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 5
            )
        )

        for (status in demoStatuses) {
            insertStatus(status)
        }

        // Demo Call Logs
        val demoCalls = listOf(
            CallLogEntity(
                id = "call1",
                userId = "c1",
                userName = "আরিফ রহমান",
                userAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                isIncoming = true,
                isVideo = false,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 3,
                duration = 182,
                status = "answered"
            ),
            CallLogEntity(
                id = "call2",
                userId = "c2",
                userName = "তানজিলা সুলতানা",
                userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                isIncoming = false,
                isVideo = true,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
                duration = 0,
                status = "declined"
            ),
            CallLogEntity(
                id = "call3",
                userId = "c4",
                userName = "মিথিলা চৌধুরী",
                userAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150",
                isIncoming = true,
                isVideo = false,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 28,
                duration = 0,
                status = "missed"
            )
        )

        for (call in demoCalls) {
            insertCallLog(call)
        }
    }
}
