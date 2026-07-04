package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.ChatEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StatusEntity
import com.example.data.model.CallLogEntity
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ChatViewModel,
    onNavigateToChat: (String) -> Unit,
    onNavigateToNewChat: () -> Unit,
    onNavigateToCall: () -> Unit,
    onNavigateToAdminPanel: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Chats, 1: Calls, 2: Status, 3: Contacts, 4: Settings
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = when (selectedTab) {
                                0 -> "ইনফিনিটি চ্যাট"
                                1 -> "কল লগ"
                                2 -> "স্ট্যাটাস"
                                3 -> "কন্ট্যাক্টস"
                                else -> "সেটিংস"
                            },
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                    },
                    actions = {
                        IconButton(onClick = { viewModel.isDarkMode.value = !isDark }) {
                            Icon(
                                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark Mode"
                            )
                        }
                        if (selectedTab == 4 && viewModel.currentUser.value?.username == "shakib_c") {
                            IconButton(onClick = onNavigateToAdminPanel) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Panel",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                // Shared Search Bar for tabs 0, 1, 3
                if (selectedTab == 0 || selectedTab == 3) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("shared_search_bar"),
                        placeholder = { Text("খুঁজুন (ইউজারনেম, কন্ট্যাক্ট বা মেসেজ)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(if (selectedTab == 0) Icons.Default.Chat else Icons.Outlined.Chat, contentDescription = "Chats") },
                    label = { Text("Chats", fontSize = 11.sp) },
                    modifier = Modifier.testTag("tab_chats")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(if (selectedTab == 1) Icons.Default.Call else Icons.Outlined.Call, contentDescription = "Calls") },
                    label = { Text("Calls", fontSize = 11.sp) },
                    modifier = Modifier.testTag("tab_calls")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(if (selectedTab == 2) Icons.Default.Stars else Icons.Outlined.Stars, contentDescription = "Status") },
                    label = { Text("Status", fontSize = 11.sp) },
                    modifier = Modifier.testTag("tab_status")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(if (selectedTab == 3) Icons.Default.People else Icons.Outlined.People, contentDescription = "Contacts") },
                    label = { Text("Contacts", fontSize = 11.sp) },
                    modifier = Modifier.testTag("tab_contacts")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(if (selectedTab == 4) Icons.Default.Settings else Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontSize = 11.sp) },
                    modifier = Modifier.testTag("tab_settings")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onNavigateToNewChat,
                    containerColor = if (isDark) MaterialTheme.colorScheme.primaryContainer else PolishFABBg,
                    contentColor = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else PolishFABText,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("new_chat_fab")
                ) {
                    Icon(Icons.Default.ChatBubble, contentDescription = "New Chat")
                }
            } else if (selectedTab == 2) {
                FloatingActionButton(
                    onClick = { viewModel.postStatusUpdate("আজকের দিনটি চমৎকার কাটছে! 🌟", "text") },
                    containerColor = if (isDark) MaterialTheme.colorScheme.secondaryContainer else PolishFABBg,
                    contentColor = if (isDark) MaterialTheme.colorScheme.onSecondaryContainer else PolishFABText,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("new_status_fab")
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = "Post Status")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> ChatsTabScreen(viewModel, onNavigateToChat)
                1 -> CallsTabScreen(viewModel, onNavigateToCall)
                2 -> StatusTabScreen(viewModel)
                3 -> ContactsTabScreen(viewModel)
                4 -> SettingsTabScreen(viewModel, onNavigateToAdminPanel)
            }
        }
    }
}

// -------------------- CHATS TAB --------------------
@Composable
fun ChatsTabScreen(viewModel: ChatViewModel, onNavigateToChat: (String) -> Unit) {
    val chatsList by viewModel.chats.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var showArchived by remember { mutableStateOf(false) }

    val filteredChats = chatsList.filter {
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) || it.lastMessage.contains(searchQuery, ignoreCase = true)
        val matchesArchive = it.archived == showArchived
        matchesSearch && matchesArchive
    }

    val pinnedChats = filteredChats.filter { it.pinned }
    val regularChats = filteredChats.filter { !it.pinned }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Archive Toggle Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showArchived = !showArchived }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (showArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (showArchived) "প্রধান চ্যাট লিস্টে ফিরে যান" else "আর্কাইভড মেসেজ সমূহ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.weight(1f))
                if (!showArchived) {
                    val archiveCount = chatsList.count { it.archived }
                    if (archiveCount > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("$archiveCount", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        if (pinnedChats.isNotEmpty()) {
            item {
                Text(
                    "পিন করা চ্যাট",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(pinnedChats) { chat ->
                ChatItemRow(chat, viewModel, onNavigateToChat)
            }
            item {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        if (regularChats.isNotEmpty()) {
            item {
                Text(
                    if (showArchived) "আর্কাইভ করা চ্যাট" else "সাম্প্রতিক চ্যাট",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(regularChats) { chat ->
                ChatItemRow(chat, viewModel, onNavigateToChat)
            }
        }

        if (filteredChats.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 100.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("কোনো চ্যাট পাওয়া যায়নি", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun ChatItemRow(chat: ChatEntity, viewModel: ChatViewModel, onNavigateToChat: (String) -> Unit) {
    var expandedMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToChat(chat.id) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar with online status ring if not group
        Box(modifier = Modifier.size(54.dp)) {
            AsyncImage(
                model = chat.avatar,
                contentDescription = chat.name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(
                        1.5.dp,
                        if (chat.typingUser != null) MaterialTheme.colorScheme.primary else Color.Transparent,
                        CircleShape
                    ),
                contentScale = ContentScale.Crop
            )
            // Simulating green online dot for active chats (c1, c2, c5 are online in demo data)
            if (chat.id == "chat_c1" || chat.id == "chat_c2" || chat.id == "chat_c5") {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(chat.lastMessageTime))
                Text(
                    text = timeStr,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (chat.typingUser != null) {
                    Text(
                        text = "টাইপিং...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = chat.lastMessage,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (chat.pinned) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(14.dp)
                                .padding(end = 4.dp)
                        )
                    }

                    if (chat.unreadCount > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("${chat.unreadCount}", color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Long press/Options simulation trigger
        Box {
            IconButton(onClick = { expandedMenu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Options")
            }
            DropdownMenu(
                expanded = expandedMenu,
                onDismissRequest = { expandedMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text(if (chat.pinned) "আনপিন করুন" else "পিন করুন") },
                    onClick = {
                        viewModel.updateChat(chat.copy(pinned = !chat.pinned))
                        expandedMenu = false
                    },
                    leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text(if (chat.archived) "লিস্টে ফেরত নিন" else "আর্কাইভ করুন") },
                    onClick = {
                        viewModel.updateChat(chat.copy(archived = !chat.archived))
                        expandedMenu = false
                    },
                    leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text("মুছে ফেলুন", color = Color.Red) },
                    onClick = {
                        viewModel.deleteChat(chat)
                        expandedMenu = false
                    },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) }
                )
            }
        }
    }
}


// -------------------- CALLS TAB --------------------
@Composable
fun CallsTabScreen(viewModel: ChatViewModel, onNavigateToCall: () -> Unit) {
    val callLogsList by viewModel.callLogs.collectAsState()
    val contactsList by viewModel.contacts.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PhoneCallback, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("তাৎক্ষণিক ডায়ালার ও কল করুন", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("যেকোনো কন্ট্যাক্ট সিলেক্ট করে সরাসরি ভয়েস বা ভিডিও কল করুন।", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Text(
                "সাম্প্রতিক কলসমূহ",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        items(callLogsList) { log ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = log.userAvatar,
                    contentDescription = log.userName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(log.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (log.isIncoming) Icons.Default.CallReceived else Icons.Default.CallMade,
                            contentDescription = null,
                            tint = if (log.status == "missed") Color.Red else Color(0xFF10B981),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val timeStr = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(log.timestamp))
                        Text(
                            text = "$timeStr (${log.duration}s)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        viewModel.initiateCall(log.userId, log.userName, log.userAvatar, log.isVideo)
                        onNavigateToCall()
                    }
                ) {
                    Icon(
                        imageVector = if (log.isVideo) Icons.Default.Videocam else Icons.Default.Call,
                        contentDescription = "Redial",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (callLogsList.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 100.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.PhoneCallback, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("কলের কোনো রেকর্ড নেই", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}


// -------------------- STATUS TAB --------------------
@Composable
fun StatusTabScreen(viewModel: ChatViewModel) {
    val statusList by viewModel.statuses.collectAsState()
    var selectedStatusForViewer by remember { mutableStateOf<StatusEntity?>(null) }
    var textStatusInput by remember { mutableStateOf("") }
    var isPostingTextStatus by remember { mutableStateOf(false) }

    if (selectedStatusForViewer != null) {
        // Fullscreen Status Viewer Simulator
        AlertDialog(
            onDismissRequest = { selectedStatusForViewer = null },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedStatusForViewer = null }) {
                    Text("বন্ধ করুন", color = Color.White)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = selectedStatusForViewer!!.userAvatar,
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(selectedStatusForViewer!!.userName, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("২৪ ঘণ্টার জন্য স্ট্যাটাস", fontSize = 10.sp, color = Color.LightGray)
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedStatusForViewer!!.content,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // My Status add box
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isPostingTextStatus = true }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(56.dp)) {
                    AsyncImage(
                        model = viewModel.currentUser.collectAsState().value?.avatar,
                        contentDescription = "My Avatar",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .align(Alignment.BottomEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text("আমার স্ট্যাটাস (My Status)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("আজকের গল্প বা চিন্তাভাবনা শেয়ার করতে ট্যাপ করুন", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
        }

        if (isPostingTextStatus) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("একটি স্ট্যাটাস লিখুন (২৪ ঘণ্টার পর স্বয়ংক্রিয়ভাবে মুছে যাবে)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = textStatusInput,
                            onValueChange = { textStatusInput = it },
                            placeholder = { Text("কী ভাবছেন আজ?") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { isPostingTextStatus = false }) { Text("বাতিল") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (textStatusInput.isNotBlank()) {
                                        viewModel.postStatusUpdate(textStatusInput, "text")
                                        textStatusInput = ""
                                        isPostingTextStatus = false
                                    }
                                }
                            ) {
                                Text("পোস্ট করুন")
                            }
                        }
                    }
                }
            }
        }

        // Recent Updates circle horizontal row
        item {
            Text("সাম্প্রতিক স্ট্যাটাস আপডেটসমূহ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            if (statusList.isEmpty()) {
                Text("আজ কেউ কোনো নতুন স্ট্যাটাস পোস্ট করেনি। ☁️", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
            } else {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(statusList) { status ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { selectedStatusForViewer = status }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    .padding(3.dp)
                            ) {
                                AsyncImage(
                                    model = status.userAvatar,
                                    contentDescription = status.userName,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(status.userName.split(" ")[0], fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// -------------------- CONTACTS TAB --------------------
@Composable
fun ContactsTabScreen(viewModel: ChatViewModel) {
    val contactsList by viewModel.contacts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val filteredContacts = contactsList.filter {
        (it.name.contains(searchQuery, ignoreCase = true) || it.username.contains(searchQuery, ignoreCase = true)) && it.id != "me"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Invite Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("বন্ধুদের আমন্ত্রণ জানান", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("ইনফিনিটি চ্যাট অ্যাপ লিংক শেয়ার করে বন্ধুদের ইনভাইট করুন।", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = {}, shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                        Text("Invite", fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Text("সব কন্ট্যাক্টস (${filteredContacts.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(filteredContacts) { contact ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startNewChat(contact) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(48.dp)) {
                    AsyncImage(
                        model = contact.avatar,
                        contentDescription = contact.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    val onlineColor = when (contact.onlineStatus) {
                        "online", "typing..." -> Color(0xFF10B981)
                        "away" -> Color(0xFFF59E0B)
                        else -> Color.Gray
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(onlineColor)
                            .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("@${contact.username} • ${contact.bio}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                IconButton(onClick = { viewModel.toggleBlockContact(contact.id) }) {
                    Icon(
                        imageVector = if (contact.isBlocked) Icons.Default.Block else Icons.Default.CheckCircle,
                        contentDescription = "Block/Unblock",
                        tint = if (contact.isBlocked) Color.Red else Color.LightGray
                    )
                }
            }
        }
    }
}


// -------------------- SETTINGS TAB --------------------
@Composable
fun SettingsTabScreen(viewModel: ChatViewModel, onNavigateToAdminPanel: () -> Unit) {
    val user by viewModel.currentUser.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()
    val wallpaper by viewModel.chatWallpaper.collectAsState()
    val language by viewModel.selectedLanguage.collectAsState()
    val backupInfo by viewModel.backupStatus.collectAsState()
    val is2FA by viewModel.is2FAEnabled.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // User Profile Header Box
        item {
            if (user != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = user!!.avatar,
                            contentDescription = user!!.name,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(user!!.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                            Text("@${user!!.username}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(user!!.bio, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Appearance Header
        item {
            Text("অ্যাপের রূপরেখা ও থিম (Appearance)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            ListItem(
                headlineContent = { Text("ডার্ক মোড (Dark Theme)") },
                supportingContent = { Text("চোখের সুরক্ষায় ডার্ক ব্যাকগ্রাউন্ড চালু করুন") },
                trailingContent = {
                    Switch(checked = isDark, onCheckedChange = { viewModel.isDarkMode.value = it })
                }
            )
            ListItem(
                headlineContent = { Text("চ্যাট ওয়ালপেপার") },
                supportingContent = { Text("বর্তমান থিম: $wallpaper") },
                trailingContent = {
                    Row {
                        IconButton(onClick = { viewModel.chatWallpaper.value = "cosmic_night" }) { Icon(Icons.Default.Wallpaper, "Cosmic", tint = if (wallpaper == "cosmic_night") MaterialTheme.colorScheme.primary else Color.Gray) }
                        IconButton(onClick = { viewModel.chatWallpaper.value = "lavender_mist" }) { Icon(Icons.Default.Wallpaper, "Lavender", tint = if (wallpaper == "lavender_mist") MaterialTheme.colorScheme.primary else Color.Gray) }
                    }
                }
            )
        }

        // Privacy & Security Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("গোপনীয়তা ও নিরাপত্তা (Privacy & Security)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            ListItem(
                headlineContent = { Text("টু-ফ্যাক্টর অথেনটিকেশন (2FA)") },
                supportingContent = { Text("আপনার অ্যাকাউন্ট পিন দ্বারা অতিরিক্ত সুরক্ষিত করুন") },
                trailingContent = {
                    Switch(checked = is2FA, onCheckedChange = { viewModel.is2FAEnabled.value = it })
                }
            )
            ListItem(
                headlineContent = { Text("ভাষা নির্বাচন (Language)") },
                supportingContent = { Text(if (language == "bn") "বাংলা চালু রয়েছে" else "English selected") },
                trailingContent = {
                    TextButton(onClick = { viewModel.selectedLanguage.value = if (language == "bn") "en" else "bn" }) {
                        Text(if (language == "bn") "English" else "বাংলা")
                    }
                }
            )
        }

        // Backup Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("চ্যাট ব্যাকআপ ও রিস্টোর (Chat Backup)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(backupInfo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { viewModel.performManualBackup() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ব্যাকআপ নিন", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.restoreBackup() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("রিস্টোর করুন", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Admin Panel Quick Link
        if (viewModel.currentUser.value?.username == "shakib_c") {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onNavigateToAdminPanel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("অ্যাডমিন প্যানেল প্রবেশ করুন (Admin Console)")
                }
            }
        }
    }
}
