package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ChatEntity
import com.example.data.model.MessageEntity
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    chatId: String,
    onNavigateBack: () -> Unit,
    onNavigateToCall: () -> Unit
) {
    val chats by viewModel.chats.collectAsState()
    val activeChat = chats.find { it.id == chatId }
    val messagesList by viewModel.messages.collectAsState()
    val scope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    val clipboardManager = LocalClipboardManager.current

    var textInput by remember { mutableStateOf("") }
    var replyMessage by remember { mutableStateOf<MessageEntity?>(null) }
    var editMessageMode by remember { mutableStateOf<MessageEntity?>(null) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showEmojiDrawer by remember { mutableStateOf(false) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var recordingDuration by remember { mutableStateOf(0) }
    
    // Message context option sheet
    var selectedMessageForOptions by remember { mutableStateOf<MessageEntity?>(null) }
    var showSearchInChat by remember { mutableStateOf(false) }
    var searchInChatQuery by remember { mutableStateOf("") }

    // Audio recording duration timer
    LaunchedEffect(isRecordingAudio) {
        if (isRecordingAudio) {
            recordingDuration = 0
            while (isRecordingAudio) {
                delay(1000)
                recordingDuration++
            }
        }
    }

    // Scroll to bottom when message list changes
    LaunchedEffect(messagesList.size) {
        if (messagesList.isNotEmpty()) {
            lazyListState.animateScrollToItem(messagesList.size - 1)
        }
    }

    if (activeChat == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("চ্যাট লোড হচ্ছে...")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { /* Show contact details */ }
                    ) {
                        AsyncImage(
                            model = activeChat.avatar,
                            contentDescription = activeChat.name,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                activeChat.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (activeChat.typingUser != null) {
                                Text(
                                    text = "টাইপিং...",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                val statusText = if (activeChat.id == "chat_c1" || activeChat.id == "chat_c2" || activeChat.id == "chat_c5") {
                                    "অনলাইন"
                                } else {
                                    "অফলাইন"
                                }
                                Text(
                                    statusText,
                                    fontSize = 11.sp,
                                    color = if (statusText == "অনলাইন") Color(0xFF10B981) else Color.Gray
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.initiateCall(activeChat.id.replace("chat_", ""), activeChat.name, activeChat.avatar, isVideo = false)
                            onNavigateToCall()
                        }
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Audio Call")
                    }
                    IconButton(
                        onClick = {
                            viewModel.initiateCall(activeChat.id.replace("chat_", ""), activeChat.name, activeChat.avatar, isVideo = true)
                            onNavigateToCall()
                        }
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call")
                    }
                    IconButton(onClick = { showSearchInChat = !showSearchInChat }) {
                        Icon(Icons.Default.Search, contentDescription = "Search Messages")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    if (viewModel.chatWallpaper.collectAsState().value == "lavender_mist") Color(0xFFF0E6FF)
                    else MaterialTheme.colorScheme.background
                )
        ) {
            // Dynamic Search Box inside Chat Header
            if (showSearchInChat) {
                OutlinedTextField(
                    value = searchInChatQuery,
                    onValueChange = { searchInChatQuery = it },
                    placeholder = { Text("মেসেজ খুঁজুন...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            searchInChatQuery = ""
                            showSearchInChat = false
                        }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Messages List Space
            val filteredMessages = if (searchInChatQuery.isBlank()) {
                messagesList
            } else {
                messagesList.filter { it.content.contains(searchInChatQuery, ignoreCase = true) }
            }

            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredMessages) { msg ->
                    MessageBubble(
                        message = msg,
                        isMe = msg.senderId == "me",
                        onLongClick = { selectedMessageForOptions = msg }
                    )
                }
            }

            // Active Typing Indicator row if typing
            if (activeChat.typingUser != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${activeChat.typingUser} টাইপ করছেন...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Replying To Indicator Row
            if (replyMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Replying to ${replyMessage!!.senderName}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(replyMessage!!.content, fontSize = 12.sp, maxLines = 1)
                    }
                    IconButton(onClick = { replyMessage = null }) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Editing Mode Indicator Row
            if (editMessageMode != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("মেসেজ এডিট মোড", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Text(editMessageMode!!.content, fontSize = 12.sp, maxLines = 1)
                    }
                    IconButton(onClick = {
                        editMessageMode = null
                        textInput = ""
                    }) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Input Actions Tray
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Emoji drawer button
                IconButton(onClick = { showEmojiDrawer = !showEmojiDrawer }) {
                    Icon(
                        imageVector = if (showEmojiDrawer) Icons.Default.Keyboard else Icons.Default.SentimentSatisfied,
                        contentDescription = "Emojis"
                    )
                }

                // Attachments Button
                IconButton(onClick = { showAttachSheet = true }) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Attach Files")
                }

                // Text Input Box or Audio Recording Waveform Box
                if (isRecordingAudio) {
                    // Audio Recording Mode Waveform Simulator
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ভয়েস রেকর্ড হচ্ছে... ${recordingDuration}s",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Interactive Slide to Cancel simulation
                            Text(
                                text = "বাতিল করতে স্লাইড করুন <<<",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    isRecordingAudio = false
                                }
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("মেসেজ লিখুন...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_text_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Send or Voice Record Floating Button
                if (textInput.isBlank() && !isRecordingAudio) {
                    // Hold to record voice button
                    IconButton(
                        onClick = { isRecordingAudio = true },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .size(46.dp)
                            .testTag("mic_record_button")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Message", tint = Color.White)
                    }
                } else {
                    // Send Button
                    IconButton(
                        onClick = {
                            if (isRecordingAudio) {
                                // Save voice message simulation
                                viewModel.sendMessage(
                                    chatId = chatId,
                                    content = "ভয়েস মেসেজ (${recordingDuration} সেকেন্ড)",
                                    mediaType = "voice",
                                    mediaName = "Voice_Note_${UUID.randomUUID().toString().take(4)}.ogg"
                                )
                                isRecordingAudio = false
                            } else if (editMessageMode != null) {
                                viewModel.editMessage(editMessageMode!!.id, textInput)
                                editMessageMode = null
                                textInput = ""
                            } else {
                                viewModel.sendMessage(
                                    chatId = chatId,
                                    content = textInput,
                                    replyToId = replyMessage?.id,
                                    replyToContent = replyMessage?.content
                                )
                                textInput = ""
                                replyMessage = null
                            }
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .size(46.dp)
                            .testTag("send_msg_button")
                    ) {
                        Icon(
                            imageVector = if (isRecordingAudio) Icons.Default.Check else Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White
                        )
                    }
                }
            }

            // Emoji Picker Drawer simulator
            if (showEmojiDrawer) {
                EmojiDrawer { emoji ->
                    textInput += emoji
                    showEmojiDrawer = false
                }
            }
        }
    }

    // Media attachment bottom options list dialog
    if (showAttachSheet) {
        AlertDialog(
            onDismissRequest = { showAttachSheet = false },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAttachSheet = false }) { Text("বাতিল") }
            },
            title = { Text("সংযুক্তি যুক্ত করুন (Attachments)", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AttachOptionItem(Icons.Default.CameraAlt, "ক্যামেরা") {
                            viewModel.sendMessage(chatId, "ক্যামেরা ফটো", "image", "IMG_Camera.jpg")
                            showAttachSheet = false
                        }
                        AttachOptionItem(Icons.Default.PhotoLibrary, "গ্যালারি") {
                            viewModel.sendMessage(chatId, "গ্যালারি ছবি", "image", "IMG_Gallery.png")
                            showAttachSheet = false
                        }
                        AttachOptionItem(Icons.Default.Article, "ডকুমেন্ট") {
                            viewModel.sendMessage(chatId, "রিপোর্ট এবং ডকুমেন্টস", "document", "Infinity_Doc.pdf")
                            showAttachSheet = false
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AttachOptionItem(Icons.Default.Headphones, "অডিও") {
                            viewModel.sendMessage(chatId, "রেকর্ড করা ভয়েস ক্লিপ", "audio", "Music.mp3")
                            showAttachSheet = false
                        }
                        AttachOptionItem(Icons.Default.MyLocation, "লোকেশন") {
                            viewModel.sendMessage(chatId, "ঢাকা, বাংলাদেশ (টিএসসি মোড়)", "location")
                            showAttachSheet = false
                        }
                        AttachOptionItem(Icons.Default.ContactPhone, "কন্ট্যাক্ট") {
                            viewModel.sendMessage(chatId, "আরিফ রহমান (+88017******)", "contact")
                            showAttachSheet = false
                        }
                    }
                }
            }
        )
    }

    // Message options dialog (Reply, Edit, Copy, Delete, Star, React)
    if (selectedMessageForOptions != null) {
        val msg = selectedMessageForOptions!!
        AlertDialog(
            onDismissRequest = { selectedMessageForOptions = null },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedMessageForOptions = null }) { Text("বন্ধ করুন") }
            },
            title = { Text("মেসেজ অপশন", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Emoji Reactions Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("❤️", "👍", "😂", "😮", "😢", "🙏").forEach { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .clickable {
                                        viewModel.reactToMessage(msg.id, emoji)
                                        selectedMessageForOptions = null
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DropdownMenuItem(
                        text = { Text("রিপ্লাই দিন (Reply)") },
                        onClick = {
                            replyMessage = msg
                            selectedMessageForOptions = null
                        },
                        leadingIcon = { Icon(Icons.Default.Reply, contentDescription = null) }
                    )

                    if (msg.senderId == "me" && !msg.isDeletedForEveryone) {
                        DropdownMenuItem(
                            text = { Text("এডিট করুন (Edit)") },
                            onClick = {
                                editMessageMode = msg
                                textInput = msg.content
                                selectedMessageForOptions = null
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                    }

                    DropdownMenuItem(
                        text = { Text("মেসেজ স্টার করুন / আনস্টার") },
                        onClick = {
                            viewModel.toggleStarMessage(msg.id)
                            selectedMessageForOptions = null
                        },
                        leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) }
                    )

                    DropdownMenuItem(
                        text = { Text("কপি করুন (Copy)") },
                        onClick = {
                            clipboardManager.setText(AnnotatedString(msg.content))
                            selectedMessageForOptions = null
                        },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) }
                    )

                    DropdownMenuItem(
                        text = { Text("সবার জন্য মুছুন (Delete for Everyone)", color = Color.Red) },
                        onClick = {
                            viewModel.deleteMessage(msg.id, forEveryone = true)
                            selectedMessageForOptions = null
                        },
                        leadingIcon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.Red) }
                    )

                    DropdownMenuItem(
                        text = { Text("আমার থেকে মুছুন (Delete for Me)") },
                        onClick = {
                            viewModel.deleteMessage(msg.id, forEveryone = false)
                            selectedMessageForOptions = null
                        },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
                    )
                }
            }
        )
    }
}

@Composable
fun AttachOptionItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EmojiDrawer(onEmojiSelected: (String) -> Unit) {
    val emojis = listOf(
        "😊", "😂", "🤣", "❤️", "👍", "🔥", "✨", "🙌", "🙏", "⚡",
        "🎉", "😍", "💡", "🎮", "🎵", "💬", "✈️", "☕", "🍕", "🌟"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    emojis.take(10).forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .clickable { onEmojiSelected(emoji) }
                                .padding(4.dp)
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    emojis.drop(10).forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .clickable { onEmojiSelected(emoji) }
                                .padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: MessageEntity,
    isMe: Boolean,
    onLongClick: () -> Unit
) {
    var playbackSpeed by remember { mutableStateOf(1.0f) }

    val bubbleBg = if (isMe) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = if (isMe) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val bubbleAlignment = if (isMe) Alignment.End else Alignment.Start
    val shape = if (isMe) {
        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = bubbleAlignment
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (!isMe) {
                AsyncImage(
                    model = message.senderAvatar,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .padding(end = 4.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                // Reply Context Banner inside bubble if replied
                if (message.replyToId != null) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                            .padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = "↩️ " + message.replyToContent.orEmpty(),
                            fontSize = 11.sp,
                            color = textColor.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                }

                Card(
                    shape = shape,
                    colors = CardDefaults.cardColors(containerColor = bubbleBg),
                    modifier = Modifier.combinedClickable(
                        onClick = {},
                        onLongClick = onLongClick
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Header Sender Name for Groups
                        if (!isMe && message.senderId != "me") {
                            Text(
                                text = message.senderName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        // Attachments UI Renderer
                        if (message.mediaType != null) {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .background(Color.Black.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (message.mediaType) {
                                            "image" -> Icons.Default.Image
                                            "document" -> Icons.Default.Article
                                            "audio" -> Icons.Default.Headphones
                                            "location" -> Icons.Default.LocationOn
                                            "voice" -> Icons.Default.Mic
                                            else -> Icons.Default.ContactPage
                                        },
                                        contentDescription = null,
                                        tint = if (isMe) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = message.mediaName ?: "সংযুক্ত মিডিয়া",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                        Text(
                                            text = message.mediaType.uppercase(),
                                            fontSize = 9.sp,
                                            color = textColor.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }

                        // Voice messages Playback Speed Controls
                        if (message.mediaType == "voice") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                IconButton(onClick = {}) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play voice", tint = textColor)
                                }
                                Text(
                                    "~~~~~~~~",
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    letterSpacing = 2.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = {
                                        playbackSpeed = when (playbackSpeed) {
                                            1.0f -> 1.5f
                                            1.5f -> 2.0f
                                            else -> 1.0f
                                        }
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = textColor)
                                ) {
                                    Text("${playbackSpeed}x", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Main Text Message Content
                        Text(
                            text = message.content,
                            fontSize = 14.sp,
                            color = textColor,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Footer (Edited tag + Stars + Time)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            if (message.isEdited) {
                                Text(
                                    "এডিটেড • ",
                                    fontSize = 9.sp,
                                    color = textColor.copy(alpha = 0.5f)
                                )
                            }
                            if (message.starred) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "Starred",
                                    tint = if (isMe) Color.Yellow else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                            }
                            val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp))
                            Text(
                                text = timeStr,
                                fontSize = 9.sp,
                                color = textColor.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // Reactions Row on message bubble bottom
                if (message.reactions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .offset(y = (-4).dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        message.reactions.split(",").forEach { emoji ->
                            Text(emoji, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
