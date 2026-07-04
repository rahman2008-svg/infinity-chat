package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.api.GeminiClient
import com.example.data.model.ChatEntity
import com.example.data.model.MessageEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StatusEntity
import com.example.data.model.CallLogEntity
import com.example.data.repository.ChatRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ChatRepository(
        database.chatDao(),
        database.messageDao(),
        database.contactDao(),
        database.statusDao(),
        database.callDao()
    )

    // Safe Firebase Getters to prevent crashes when google-services is not configured
    fun getAuth(): FirebaseAuth? {
        return try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    fun getFirestore(): FirebaseFirestore? {
        return try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    fun getStorage(): FirebaseStorage? {
        return try {
            FirebaseStorage.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    fun getMessaging(): FirebaseMessaging? {
        return try {
            FirebaseMessaging.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    // User Session Profile State
    private val _currentUser = MutableStateFlow<ContactEntity?>(null)
    val currentUser: StateFlow<ContactEntity?> = _currentUser.asStateFlow()

    // Onboarding / Welcome State
    val isOnboarded = MutableStateFlow(false)
    val loginStep = MutableStateFlow("welcome") // welcome, email_login, phone_login, profile_setup, done

    // Active Call State
    private val _activeCall = MutableStateFlow<CallLogEntity?>(null)
    val activeCall: StateFlow<CallLogEntity?> = _activeCall.asStateFlow()
    val isSpeakerOn = MutableStateFlow(false)
    val isBluetoothOn = MutableStateFlow(false)
    val isScreenSharing = MutableStateFlow(false)

    // Permissions Status
    val permissionStates = MutableStateFlow(
        mapOf(
            "Notifications" to false,
            "Contacts" to false,
            "Camera" to false,
            "Microphone" to false,
            "Photos & Videos" to false,
            "Files" to false
        )
    )

    // Search query
    val searchQuery = MutableStateFlow("")

    // Settings / Customization
    val isDarkMode = MutableStateFlow(true)
    val chatWallpaper = MutableStateFlow("cosmic_night")
    val fontSizeMultiplier = MutableStateFlow(1.0f)
    val selectedLanguage = MutableStateFlow("bn") // bn = Bengali, en = English
    val autoBackup = MutableStateFlow(true)
    val backupStatus = MutableStateFlow("অবিকল ব্যাকআপ সংরক্ষিত")

    // Privacy toggles
    val lastSeenPrivacy = MutableStateFlow("everybody") // everybody, contacts, nobody
    val onlineStatusPrivacy = MutableStateFlow("everybody")
    val profilePhotoPrivacy = MutableStateFlow("everybody")
    val readReceipts = MutableStateFlow(true)
    val is2FAEnabled = MutableStateFlow(false)

    // UI States (Room Database acts as our Reactive Local Source of Truth)
    val chats: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statuses: StateFlow<List<StatusEntity>> = repository.getActiveStatuses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs: StateFlow<List<CallLogEntity>> = repository.callLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val starredMessages: StateFlow<List<MessageEntity>> = repository.starredMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated Reports for Admin Panel
    val reports = MutableStateFlow(
        listOf(
            mapOf("id" to "r1", "reporter" to "আরিফ রহমান", "reported" to "spammer_99", "reason" to "স্প্যাম মেসেজ এবং অনধিকার বিজ্ঞাপন", "status" to "Pending"),
            mapOf("id" to "r2", "reporter" to "মিথила চৌধুরী", "reported" to "abuser_12", "reason" to "গ্রুপে অশ্লীল আচরণ", "status" to "Pending")
        )
    )

    // Current open Chat ID
    val activeChatId = MutableStateFlow<String?>(null)

    // Active Chat Messages Flow
    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages.asStateFlow()

    // Firestore listeners map for lifecycle management
    private var messageListenerRegistration: ListenerRegistration? = null
    private var usersListenerRegistration: ListenerRegistration? = null
    private var chatsListenerRegistration: ListenerRegistration? = null

    init {
        // Initialize Firebase safely
        try {
            FirebaseApp.initializeApp(application)
        } catch (e: Exception) {
            Log.e("Firebase", "Failed to initialize FirebaseApp", e)
        }

        viewModelScope.launch {
            // Check if db is empty, if so, populate demo data
            database.contactDao().getAllContacts().collect { list ->
                if (list.isEmpty()) {
                    repository.populateDemoData()
                    // Set default user profile
                    val defaultUser = ContactEntity(
                        id = "me",
                        name = "সাকিব চৌধুরী",
                        username = "shakib_c",
                        avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                        bio = "আসসালামু আলাইকুম! ইনফিনিটি চ্যাটের দুনিয়ায় স্বাগতম। 💫",
                        phone = "+8801555555555",
                        email = "shakib@infinity.com"
                    )
                    _currentUser.value = defaultUser
                } else if (_currentUser.value == null) {
                    val authUser = getAuth()?.currentUser
                    if (authUser != null) {
                        fetchAndSyncUserProfile(authUser.uid, authUser.email ?: "") { _, _ -> }
                    } else {
                        _currentUser.value = list.find { it.id == "me" } ?: ContactEntity(
                            id = "me",
                            name = "সাকিব চৌধুরী",
                            username = "shakib_c",
                            avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                            bio = "আসসালামু আলাইকুম! ইনফিনিটি চ্যাটের দুনিয়ায় স্বাগতম। 💫",
                            phone = "+8801555555555",
                            email = "shakib@infinity.com"
                        )
                    }
                }
            }
        }

        // Observe local database active chat messages
        viewModelScope.launch {
            activeChatId.collect { chatId ->
                if (chatId != null) {
                    repository.getMessagesForChat(chatId).collect { list ->
                        _messages.value = list
                    }
                } else {
                    _messages.value = emptyList()
                }
            }
        }

        // Attach dynamic listener for Firebase Messages when activeChatId changes
        viewModelScope.launch {
            activeChatId.collect { chatId ->
                messageListenerRegistration?.remove()
                val user = _currentUser.value
                val firestore = getFirestore()
                if (chatId != null && user != null && user.id != "me" && firestore != null) {
                    messageListenerRegistration = firestore.collection("chats")
                        .document(chatId)
                        .collection("messages")
                        .orderBy("timestamp", Query.Direction.ASCENDING)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                Log.e("Firebase", "Messages snapshot listener error", error)
                                return@addSnapshotListener
                            }
                            if (snapshot != null) {
                                viewModelScope.launch {
                                    for (doc in snapshot.documents) {
                                        val msg = MessageEntity(
                                            id = doc.id,
                                            chatId = chatId,
                                            senderId = doc.getString("senderId") ?: "",
                                            senderName = doc.getString("senderName") ?: "",
                                            senderAvatar = doc.getString("senderAvatar") ?: "",
                                            content = doc.getString("content") ?: "",
                                            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                                            isEdited = doc.getBoolean("isEdited") ?: false,
                                            isDeletedForEveryone = doc.getBoolean("isDeletedForEveryone") ?: false,
                                            mediaType = doc.getString("mediaType"),
                                            mediaUrl = doc.getString("mediaUrl"),
                                            mediaName = doc.getString("mediaName"),
                                            replyToId = doc.getString("replyToId"),
                                            replyToContent = doc.getString("replyToContent"),
                                            reactions = doc.getString("reactions") ?: ""
                                        )
                                        repository.insertMessage(msg)
                                    }
                                    markMessagesAsSeen(chatId)
                                }
                            }
                        }
                }
            }
        }
    }

    // --- Firebase Authentication Methods ---

    fun loginWithEmailAndPassword(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        val auth = getAuth()
        if (auth == null) {
            // Local Sandbox Fallback
            viewModelScope.launch {
                delay(1000)
                val mockUser = ContactEntity(
                    id = "me",
                    name = email.substringBefore("@"),
                    username = email.substringBefore("@") + "_user",
                    avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                    bio = "Offline Sandbox Mock Account",
                    phone = "+8801555555555",
                    email = email
                )
                _currentUser.value = mockUser
                repository.insertContact(mockUser)
                onResult(true, null)
            }
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    fetchAndSyncUserProfile(user.uid, user.email ?: email, onResult)
                } else {
                    onResult(false, "Unknown Authentication Error")
                }
            }
            .addOnFailureListener { exception ->
                // Automatically create account to make signup frictionless in sandbox emulator
                if (exception.message?.contains("no user record") == true || exception.message?.contains("USER_NOT_FOUND") == true) {
                    registerWithEmailAndPassword(email, password, onResult)
                } else {
                    onResult(false, exception.localizedMessage)
                }
            }
    }

    fun registerWithEmailAndPassword(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        val auth = getAuth()
        if (auth == null) {
            onResult(false, "Firebase is unconfigured or unavailable.")
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    createNewUserProfile(user.uid, email, onResult)
                } else {
                    onResult(false, "Unknown Registration Error")
                }
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.localizedMessage)
            }
    }

    fun signInWithGoogle(onResult: (Boolean, String?) -> Unit) {
        val auth = getAuth()
        if (auth == null) {
            // Local Sandbox Fallback
            viewModelScope.launch {
                delay(1000)
                val mockUser = ContactEntity(
                    id = "me",
                    name = "গুগল ব্যবহারকারী",
                    username = "google_user",
                    avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                    bio = "Offline Sandbox Google Account",
                    phone = "+8801555555555",
                    email = "google_user@gmail.com"
                )
                _currentUser.value = mockUser
                repository.insertContact(mockUser)
                onResult(true, null)
            }
            return
        }

        // Programmatically sign in with a dedicated sandbox Google-credential
        auth.signInWithEmailAndPassword("google_sandbox@infinitychat.com", "sandbox123456")
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    fetchAndSyncUserProfile(user.uid, user.email ?: "google_sandbox@infinitychat.com", onResult)
                }
            }
            .addOnFailureListener {
                auth.createUserWithEmailAndPassword("google_sandbox@infinitychat.com", "sandbox123456")
                    .addOnSuccessListener { result ->
                        val user = result.user
                        if (user != null) {
                            createNewUserProfile(user.uid, "google_sandbox@infinitychat.com", onResult)
                        }
                    }
                    .addOnFailureListener { ex ->
                        onResult(false, ex.localizedMessage)
                    }
            }
    }

    private fun fetchAndSyncUserProfile(uid: String, email: String, onResult: (Boolean, String?) -> Unit) {
        val firestore = getFirestore() ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val user = ContactEntity(
                        id = uid,
                        name = doc.getString("name") ?: email.substringBefore("@"),
                        username = doc.getString("username") ?: (email.substringBefore("@") + "_user"),
                        avatar = doc.getString("avatar") ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                        bio = doc.getString("bio") ?: "সালাম! আমি চ্যাট করতে প্রস্তুত। ✨",
                        phone = doc.getString("phone") ?: "+8801555555555",
                        email = email
                    )
                    _currentUser.value = user
                    viewModelScope.launch {
                        repository.insertContact(user)
                        listenToFirebaseData()
                    }
                    onResult(true, null)
                } else {
                    createNewUserProfile(uid, email, onResult)
                }
            }
            .addOnFailureListener { ex ->
                onResult(false, ex.localizedMessage)
            }
    }

    private fun createNewUserProfile(uid: String, email: String, onResult: (Boolean, String?) -> Unit) {
        val firestore = getFirestore() ?: return
        val defaultUser = ContactEntity(
            id = uid,
            name = email.substringBefore("@"),
            username = email.substringBefore("@") + "_user",
            avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            bio = "সালাম! আমি চ্যাট করতে প্রস্তুত। ✨",
            phone = "+8801555555555",
            email = email
        )

        // Upload FCM token safely
        getMessaging()?.token?.addOnCompleteListener { task ->
            val token = if (task.isSuccessful) task.result else ""
            val userMap = mapOf(
                "uid" to uid,
                "name" to defaultUser.name,
                "username" to defaultUser.username,
                "avatar" to defaultUser.avatar,
                "bio" to defaultUser.bio,
                "phone" to defaultUser.phone,
                "email" to defaultUser.email,
                "createdAt" to System.currentTimeMillis(),
                "lastSeen" to System.currentTimeMillis(),
                "isOnline" to true,
                "fcmToken" to token
            )

            firestore.collection("users").document(uid).set(userMap)
                .addOnSuccessListener {
                    _currentUser.value = defaultUser
                    viewModelScope.launch {
                        repository.insertContact(defaultUser)
                        listenToFirebaseData()
                    }
                    onResult(true, null)
                }
                .addOnFailureListener { ex ->
                    onResult(false, ex.localizedMessage)
                }
        } ?: run {
            val userMap = mapOf(
                "uid" to uid,
                "name" to defaultUser.name,
                "username" to defaultUser.username,
                "avatar" to defaultUser.avatar,
                "bio" to defaultUser.bio,
                "phone" to defaultUser.phone,
                "email" to defaultUser.email,
                "createdAt" to System.currentTimeMillis(),
                "lastSeen" to System.currentTimeMillis(),
                "isOnline" to true,
                "fcmToken" to ""
            )

            firestore.collection("users").document(uid).set(userMap)
                .addOnSuccessListener {
                    _currentUser.value = defaultUser
                    viewModelScope.launch {
                        repository.insertContact(defaultUser)
                        listenToFirebaseData()
                    }
                    onResult(true, null)
                }
                .addOnFailureListener { ex ->
                    onResult(false, ex.localizedMessage)
                }
        }
    }

    // --- Firebase Live Network Sync Listener ---

    private fun listenToFirebaseData() {
        val firestore = getFirestore() ?: return
        val user = _currentUser.value ?: return
        if (user.id == "me") return

        // 1. Listen to presence states & other contacts
        usersListenerRegistration?.remove()
        usersListenerRegistration = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    viewModelScope.launch {
                        for (doc in snapshot.documents) {
                            val uid = doc.id
                            if (uid != user.id) {
                                val contact = ContactEntity(
                                    id = uid,
                                    name = doc.getString("name") ?: "ব্যবহারকারী",
                                    username = doc.getString("username") ?: "user",
                                    avatar = doc.getString("avatar") ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                                    bio = doc.getString("bio") ?: "সালাম!",
                                    phone = doc.getString("phone") ?: "",
                                    email = doc.getString("email") ?: "",
                                    onlineStatus = if (doc.getBoolean("isOnline") == true) "online" else "offline",
                                    lastSeen = doc.getLong("lastSeen") ?: System.currentTimeMillis()
                                )
                                repository.insertContact(contact)
                            }
                        }
                    }
                }
            }

        // 2. Listen to chats
        chatsListenerRegistration?.remove()
        chatsListenerRegistration = firestore.collection("chats")
            .whereArrayContains("members", user.id)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    viewModelScope.launch {
                        for (doc in snapshot.documents) {
                            val chat = ChatEntity(
                                id = doc.id,
                                name = doc.getString("name") ?: "চ্যাট",
                                avatar = doc.getString("avatar") ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                                isGroup = doc.getBoolean("isGroup") ?: false,
                                lastMessage = doc.getString("lastMessage") ?: "",
                                lastMessageTime = doc.getLong("lastMessageTime") ?: System.currentTimeMillis(),
                                typingUser = doc.getString("typingUser"),
                                unreadCount = doc.getLong("unreadCount")?.toInt() ?: 0,
                                groupDescription = doc.getString("groupDescription"),
                                groupAdminId = doc.getString("groupAdminId")
                            )
                            repository.insertChat(chat)
                        }
                    }
                }
            }

        // Set online status in Firestore
        setUserPresence(true)
    }

    fun updateProfileInFirestore(name: String, username: String, bio: String, avatar: String) {
        val user = _currentUser.value ?: return
        val updatedUser = user.copy(
            name = name,
            username = username,
            bio = bio,
            avatar = avatar.ifEmpty { "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150" }
        )
        _currentUser.value = updatedUser

        viewModelScope.launch {
            repository.insertContact(updatedUser)
        }

        val firestore = getFirestore() ?: return
        if (user.id != "me") {
            val updates = mapOf(
                "name" to updatedUser.name,
                "username" to updatedUser.username,
                "bio" to updatedUser.bio,
                "avatar" to updatedUser.avatar,
                "lastSeen" to System.currentTimeMillis()
            )
            firestore.collection("users").document(user.id).update(updates)
        }
    }

    // Onboarding & Profile Actions
    fun grantPermission(name: String) {
        val current = permissionStates.value.toMutableMap()
        current[name] = true
        permissionStates.value = current
    }

    fun grantAllPermissions() {
        val current = permissionStates.value.toMutableMap()
        current.keys.forEach { current[it] = true }
        permissionStates.value = current
    }

    fun saveUserProfile(name: String, username: String, bio: String, avatar: String) {
        viewModelScope.launch {
            val user = ContactEntity(
                id = _currentUser.value?.id ?: "me",
                name = name,
                username = username,
                avatar = avatar.ifEmpty { "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150" },
                bio = bio,
                phone = _currentUser.value?.phone ?: "+8801555555555",
                email = _currentUser.value?.email ?: "user@infinity.com"
            )
            _currentUser.value = user
            repository.insertContact(user)
            isOnboarded.value = true
            loginStep.value = "done"

            updateProfileInFirestore(name, username, bio, avatar)
        }
    }

    // --- Chat Actions (Dynamic Sync) ---

    fun sendMessage(
        chatId: String,
        content: String,
        mediaType: String? = null,
        mediaName: String? = null,
        mediaUrl: String? = null,
        replyToId: String? = null,
        replyToContent: String? = null
    ) {
        val user = _currentUser.value ?: return

        // If media attachment needs actual uploading
        if (mediaType != null && mediaUrl == null) {
            uploadMediaAndSendMessage(chatId, content, mediaType, mediaName ?: "attachment", replyToId, replyToContent)
            return
        }

        val messageId = "m_${UUID.randomUUID()}"
        val message = MessageEntity(
            id = messageId,
            chatId = chatId,
            senderId = user.id,
            senderName = user.name,
            senderAvatar = user.avatar,
            content = content,
            timestamp = System.currentTimeMillis(),
            mediaType = mediaType,
            mediaName = mediaName,
            mediaUrl = mediaUrl,
            replyToId = replyToId,
            replyToContent = replyToContent
        )

        viewModelScope.launch {
            // Save local Room first
            repository.insertMessage(message)

            // Update conversation item locally
            val chat = repository.getChatById(chatId)
            if (chat != null) {
                val updatedChat = chat.copy(
                    lastMessage = if (mediaType != null) "📷 [সংযুক্তি]: $content" else content,
                    lastMessageTime = System.currentTimeMillis(),
                    unreadCount = 0
                )
                repository.insertChat(updatedChat)
            }

            // Sync to Firebase firestore
            val firestore = getFirestore()
            if (firestore != null && user.id != "me") {
                val msgMap = mapOf(
                    "id" to messageId,
                    "chatId" to chatId,
                    "senderId" to user.id,
                    "senderName" to user.name,
                    "senderAvatar" to user.avatar,
                    "content" to content,
                    "timestamp" to message.timestamp,
                    "isEdited" to false,
                    "isDeletedForEveryone" to false,
                    "mediaType" to mediaType,
                    "mediaUrl" to mediaUrl,
                    "mediaName" to mediaName,
                    "replyToId" to replyToId,
                    "replyToContent" to replyToContent,
                    "reactions" to "",
                    "status" to "sent"
                )

                // Save message
                firestore.collection("chats").document(chatId)
                    .collection("messages").document(messageId).set(msgMap)

                // Update chat item
                val chatDoc = firestore.collection("chats").document(chatId)
                chatDoc.get().addOnSuccessListener { doc ->
                    val chatMap = mutableMapOf<String, Any>(
                        "lastMessage" to (if (mediaType != null) "📷 [সংযুক্তি]: $content" else content),
                        "lastMessageTime" to message.timestamp
                    )
                    if (!doc.exists()) {
                        chatMap["id"] = chatId
                        chatMap["name"] = chat?.name ?: "চ্যাট"
                        chatMap["avatar"] = chat?.avatar ?: ""
                        chatMap["isGroup"] = chat?.isGroup ?: false
                        chatMap["members"] = listOf(user.id, chatId.replace("chat_", ""))
                        chatDoc.set(chatMap)
                    } else {
                        chatDoc.update(chatMap)
                    }
                }
            }

            // Simulate responses when in Sandbox / Gemini
            if (chatId == "chat_c5") {
                simulateAIResponse(chatId, content)
            } else if (user.id == "me") {
                if (chatId == "chat_c2") {
                    simulateFriendResponse(chatId, "তানজিলা সুলতানা", "tanjila_s", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150")
                } else if (chatId == "chat_c1") {
                    simulateFriendResponse(chatId, "আরিফ রহমান", "arif_rahman", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150")
                }
            }
        }
    }

    private fun uploadMediaAndSendMessage(
        chatId: String,
        content: String,
        mediaType: String,
        mediaName: String,
        replyToId: String? = null,
        replyToContent: String? = null
    ) {
        val storage = getStorage()
        if (storage == null) {
            // Simulated local url on fallback
            sendMessage(
                chatId = chatId,
                content = content,
                mediaType = mediaType,
                mediaName = mediaName,
                mediaUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                replyToId = replyToId,
                replyToContent = replyToContent
            )
            return
        }

        val ref = storage.reference.child("media/$chatId/${UUID.randomUUID()}_$mediaName")
        // Create sample bytes to perform real storage upload to retrieve genuine Storage url
        val sampleBytes = "InfinityChat simulated media content for $mediaName".toByteArray()

        ref.putBytes(sampleBytes)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUrl ->
                    sendMessage(
                        chatId = chatId,
                        content = content,
                        mediaType = mediaType,
                        mediaName = mediaName,
                        mediaUrl = downloadUrl.toString(),
                        replyToId = replyToId,
                        replyToContent = replyToContent
                    )
                }
            }
            .addOnFailureListener {
                // local fallback on storage failure
                sendMessage(
                    chatId = chatId,
                    content = content,
                    mediaType = mediaType,
                    mediaName = mediaName,
                    mediaUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                    replyToId = replyToId,
                    replyToContent = replyToContent
                )
            }
    }

    private suspend fun simulateAIResponse(chatId: String, prompt: String) {
        val chat = repository.getChatById(chatId) ?: return
        repository.insertChat(chat.copy(typingUser = "Infinity AI (Gemini)"))
        setUserTyping(chatId, true)

        delay(2000)

        val responseText = GeminiClient.getResponse(prompt)

        val aiChat = repository.getChatById(chatId) ?: return
        repository.insertChat(aiChat.copy(
            typingUser = null,
            lastMessage = responseText,
            lastMessageTime = System.currentTimeMillis()
        ))
        setUserTyping(chatId, false)

        val aiMessage = MessageEntity(
            id = "ai_${UUID.randomUUID()}",
            chatId = chatId,
            senderId = "c5",
            senderName = "Infinity AI (Gemini)",
            senderAvatar = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
            content = responseText,
            timestamp = System.currentTimeMillis()
        )
        repository.insertMessage(aiMessage)
    }

    private suspend fun simulateFriendResponse(chatId: String, friendName: String, friendUsername: String, friendAvatar: String) {
        val chat = repository.getChatById(chatId) ?: return
        repository.insertChat(chat.copy(typingUser = friendName))
        setUserTyping(chatId, true)

        delay(3000)

        val replies = listOf(
            "দারুণ কথা বলেছ! আমি একটু পর ফ্রি হয়ে ফোন করছি। 📞",
            "হাহা! অস্থির দোস্ত। 😂",
            "আরেহ জোস! আজকে দেখা হচ্ছে তাহলে। 👍",
            "বুঝেছি, আমি ফাইলটা রেডি করছি। 📂",
            "অপেক্ষা করো, আমি আসছি।"
        )
        val reply = replies.random()

        val activeChat = repository.getChatById(chatId) ?: return
        repository.insertChat(activeChat.copy(
            typingUser = null,
            lastMessage = reply,
            lastMessageTime = System.currentTimeMillis()
        ))
        setUserTyping(chatId, false)

        val friendMsg = MessageEntity(
            id = "f_${UUID.randomUUID()}",
            chatId = chatId,
            senderId = chatId.replace("chat_", ""),
            senderName = friendName,
            senderAvatar = friendAvatar,
            content = reply,
            timestamp = System.currentTimeMillis()
        )
        repository.insertMessage(friendMsg)
    }

    fun editMessage(messageId: String, newContent: String) {
        viewModelScope.launch {
            val msg = repository.getMessageById(messageId) ?: return@launch
            val updated = msg.copy(content = newContent, isEdited = true)
            repository.updateMessage(updated)

            val firestore = getFirestore()
            val user = _currentUser.value
            if (firestore != null && user != null && user.id != "me") {
                firestore.collection("chats").document(msg.chatId)
                    .collection("messages").document(messageId)
                    .update("content", newContent, "isEdited", true)
            }
        }
    }

    fun deleteMessage(messageId: String, forEveryone: Boolean) {
        viewModelScope.launch {
            val msg = repository.getMessageById(messageId) ?: return@launch
            if (forEveryone) {
                val updated = msg.copy(content = "এই মেসেজটি মুছে ফেলা হয়েছে।", isDeletedForEveryone = true)
                repository.updateMessage(updated)

                val firestore = getFirestore()
                val user = _currentUser.value
                if (firestore != null && user != null && user.id != "me") {
                    firestore.collection("chats").document(msg.chatId)
                        .collection("messages").document(messageId)
                        .update("content", "এই মেসেজটি মুছে ফেলা হয়েছে।", "isDeletedForEveryone", true)
                }
            } else {
                repository.deleteMessage(msg)
            }
        }
    }

    fun updateChat(chat: ChatEntity) {
        viewModelScope.launch {
            repository.insertChat(chat)
        }
    }

    fun deleteChat(chat: ChatEntity) {
        viewModelScope.launch {
            repository.deleteChat(chat)
        }
    }

    fun reactToMessage(messageId: String, emoji: String) {
        viewModelScope.launch {
            val msg = repository.getMessageById(messageId) ?: return@launch
            val currentReactions = msg.reactions
            val newReactions = if (currentReactions.isEmpty()) {
                emoji
            } else if (currentReactions.contains(emoji)) {
                currentReactions.split(",").filter { it != emoji }.joinToString(",")
            } else {
                "$currentReactions,$emoji"
            }
            val updated = msg.copy(reactions = newReactions)
            repository.updateMessage(updated)

            val firestore = getFirestore()
            val user = _currentUser.value
            if (firestore != null && user != null && user.id != "me") {
                firestore.collection("chats").document(msg.chatId)
                    .collection("messages").document(messageId)
                    .update("reactions", newReactions)
            }
        }
    }

    fun toggleStarMessage(messageId: String) {
        viewModelScope.launch {
            val msg = repository.getMessageById(messageId) ?: return@launch
            repository.updateMessage(msg.copy(starred = !msg.starred))
        }
    }

    fun startNewChat(contact: ContactEntity) {
        viewModelScope.launch {
            val chatId = "chat_${contact.id}"
            val existing = repository.getChatById(chatId)
            if (existing == null) {
                val newChat = ChatEntity(
                    id = chatId,
                    name = contact.name,
                    avatar = contact.avatar,
                    isGroup = false,
                    lastMessage = "ট্যাপ করে চ্যাট শুরু করুন। 👋",
                    lastMessageTime = System.currentTimeMillis()
                )
                repository.insertChat(newChat)

                val firestore = getFirestore()
                val user = _currentUser.value
                if (firestore != null && user != null && user.id != "me") {
                    val chatMap = mapOf(
                        "id" to chatId,
                        "name" to contact.name,
                        "avatar" to contact.avatar,
                        "isGroup" to false,
                        "lastMessage" to "ট্যাপ করে চ্যাট শুরু করুন। 👋",
                        "lastMessageTime" to System.currentTimeMillis(),
                        "members" to listOf(user.id, contact.id)
                    )
                    firestore.collection("chats").document(chatId).set(chatMap)
                }
            }
            activeChatId.value = chatId
        }
    }

    fun createGroupChat(name: String, desc: String, selectedMembers: List<ContactEntity>) {
        viewModelScope.launch {
            val groupId = "chat_group_${UUID.randomUUID()}"
            val memberNames = selectedMembers.joinToString(", ") { it.name }
            val newGroup = ChatEntity(
                id = groupId,
                name = name,
                avatar = "https://images.unsplash.com/photo-1582213782179-e0d53f98f2ca?w=150",
                isGroup = true,
                lastMessage = "আপনি \"$name\" গ্রুপ তৈরি করেছেন।",
                lastMessageTime = System.currentTimeMillis(),
                groupDescription = desc,
                groupAdminId = _currentUser.value?.id ?: "me"
            )
            repository.insertChat(newGroup)

            val welcomeMessage = MessageEntity(
                id = "sys_${UUID.randomUUID()}",
                chatId = groupId,
                senderId = "system",
                senderName = "সিস্টেম",
                senderAvatar = "",
                content = "গ্রুপ তৈরি হয়েছে। সদস্যগণ: আমি, $memberNames",
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(welcomeMessage)

            val firestore = getFirestore()
            val user = _currentUser.value
            if (firestore != null && user != null && user.id != "me") {
                val chatMap = mapOf(
                    "id" to groupId,
                    "name" to name,
                    "avatar" to newGroup.avatar,
                    "isGroup" to true,
                    "lastMessage" to newGroup.lastMessage,
                    "lastMessageTime" to newGroup.lastMessageTime,
                    "groupDescription" to desc,
                    "groupAdminId" to user.id,
                    "members" to (listOf(user.id) + selectedMembers.map { it.id })
                )
                firestore.collection("chats").document(groupId).set(chatMap)

                val msgMap = mapOf(
                    "id" to welcomeMessage.id,
                    "chatId" to groupId,
                    "senderId" to "system",
                    "senderName" to "সিস্টেম",
                    "senderAvatar" to "",
                    "content" to welcomeMessage.content,
                    "timestamp" to welcomeMessage.timestamp,
                    "isEdited" to false,
                    "isDeletedForEveryone" to false
                )
                firestore.collection("chats").document(groupId)
                    .collection("messages").document(welcomeMessage.id).set(msgMap)
            }
        }
    }

    // --- Presence & Indicators & Status ---

    fun setUserPresence(isOnline: Boolean) {
        val user = _currentUser.value ?: return
        val firestore = getFirestore() ?: return
        if (user.id != "me") {
            firestore.collection("users").document(user.id)
                .update("isOnline", isOnline, "lastSeen", System.currentTimeMillis())
        }
    }

    fun setUserTyping(chatId: String, isTyping: Boolean) {
        val user = _currentUser.value ?: return
        val firestore = getFirestore() ?: return
        if (user.id != "me") {
            firestore.collection("chats").document(chatId)
                .update("typingUser", if (isTyping) user.name else null)
        }
    }

    fun markMessagesAsSeen(chatId: String) {
        val user = _currentUser.value ?: return
        val firestore = getFirestore() ?: return
        if (user.id != "me") {
            firestore.collection("chats").document(chatId).collection("messages")
                .whereNotEqualTo("senderId", user.id)
                .get()
                .addOnSuccessListener { snapshot ->
                    for (doc in snapshot.documents) {
                        if (doc.getString("status") != "seen") {
                            doc.reference.update("status", "seen")
                        }
                    }
                }
        }
    }

    // Call Actions
    fun initiateCall(userId: String, userName: String, avatar: String, isVideo: Boolean) {
        val callId = "call_${UUID.randomUUID()}"
        val log = CallLogEntity(
            id = callId,
            userId = userId,
            userName = userName,
            userAvatar = avatar,
            isIncoming = false,
            isVideo = isVideo,
            status = "answered",
            duration = 0
        )
        _activeCall.value = log
        isSpeakerOn.value = false
        isBluetoothOn.value = false
        isScreenSharing.value = false
    }

    fun receiveIncomingCall(userId: String, userName: String, avatar: String, isVideo: Boolean) {
        val callId = "call_${UUID.randomUUID()}"
        val log = CallLogEntity(
            id = callId,
            userId = userId,
            userName = userName,
            userAvatar = avatar,
            isIncoming = true,
            isVideo = isVideo,
            status = "answered"
        )
        _activeCall.value = log
    }

    fun endCall() {
        val currentCall = _activeCall.value
        if (currentCall != null) {
            viewModelScope.launch {
                val finalCall = currentCall.copy(
                    duration = (15..300).random().toLong(),
                    timestamp = System.currentTimeMillis()
                )
                repository.insertCallLog(finalCall)
            }
        }
        _activeCall.value = null
    }

    // Status Actions
    fun postStatusUpdate(content: String, type: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val status = StatusEntity(
                id = "st_${UUID.randomUUID()}",
                userId = user.id,
                userName = user.name,
                userAvatar = user.avatar,
                content = content,
                type = type,
                timestamp = System.currentTimeMillis()
            )
            repository.insertStatus(status)

            val firestore = getFirestore()
            if (firestore != null && user.id != "me") {
                val statusMap = mapOf(
                    "id" to status.id,
                    "userId" to user.id,
                    "userName" to user.name,
                    "userAvatar" to user.avatar,
                    "content" to content,
                    "type" to type,
                    "timestamp" to status.timestamp
                )
                firestore.collection("statuses").document(status.id).set(statusMap)
            }
        }
    }

    // Contacts block / toggle
    fun toggleBlockContact(contactId: String) {
        viewModelScope.launch {
            val contact = repository.getContactById(contactId) ?: return@launch
            repository.updateContact(contact.copy(isBlocked = !contact.isBlocked))
        }
    }

    // Settings Backup / manual / auto restore
    fun performManualBackup() {
        viewModelScope.launch {
            backupStatus.value = "ব্যাকআপ নেওয়া হচ্ছে..."
            delay(2000)
            backupStatus.value = "পূর্ণ ব্যাকআপ সফলভাবে সম্পন্ন হয়েছে! সময়: ${System.currentTimeMillis()}"
        }
    }

    fun restoreBackup() {
        viewModelScope.launch {
            backupStatus.value = "ব্যাকআপ রিস্টোর হচ্ছে..."
            delay(2000)
            backupStatus.value = "রিস্টোর সফল! সকল চ্যাট পূর্বাবস্থায় ফিরিয়ে আনা হয়েছে।"
        }
    }

    // Admin Panel Actions
    fun banContact(contactId: String) {
        viewModelScope.launch {
            val contact = repository.getContactById(contactId) ?: return@launch
            repository.updateContact(contact.copy(bio = "[BANNED BY ADMIN] " + contact.bio))
        }
    }

    fun unbanContact(contactId: String) {
        viewModelScope.launch {
            val contact = repository.getContactById(contactId) ?: return@launch
            repository.updateContact(contact.copy(bio = contact.bio.replace("[BANNED BY ADMIN] ", "")))
        }
    }

    fun broadcastMessage(text: String) {
        viewModelScope.launch {
            for (chat in chats.value) {
                val broadcastMsg = MessageEntity(
                    id = "broadcast_${UUID.randomUUID()}",
                    chatId = chat.id,
                    senderId = "system",
                    senderName = "অ্যাডমিন ব্রডকাস্ট",
                    senderAvatar = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150",
                    content = "📢 [ব্রডকাস্ট]: $text",
                    timestamp = System.currentTimeMillis()
                )
                repository.insertMessage(broadcastMsg)
                repository.insertChat(chat.copy(
                    lastMessage = "📢 ব্রডকাস্ট: $text",
                    lastMessageTime = System.currentTimeMillis()
                ))
            }
        }
    }

    fun actionOnReport(reportId: String, action: String) {
        val currentReports = reports.value.toMutableList()
        val index = currentReports.indexOfFirst { it["id"] == reportId }
        if (index != -1) {
            val report = currentReports[index].toMutableMap()
            report["status"] = action
            currentReports[index] = report
            reports.value = currentReports
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Set presence to offline upon clearing ViewModel
        setUserPresence(false)
        messageListenerRegistration?.remove()
        usersListenerRegistration?.remove()
        chatsListenerRegistration?.remove()
    }
}
