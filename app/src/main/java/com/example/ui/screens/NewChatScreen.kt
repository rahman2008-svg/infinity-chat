package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ContactEntity
import com.example.ui.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatScreen(
    viewModel: ChatViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    val contactsList by viewModel.contacts.collectAsState()
    var searchUsernameQuery by remember { mutableStateOf("") }
    
    // Group creation form states
    var isCreatingGroup by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var groupDesc by remember { mutableStateOf("") }
    val selectedGroupMembers = remember { mutableStateListOf<ContactEntity>() }

    // QR scanner simulator states
    var showQRScanner by remember { mutableStateOf(false) }

    val filteredContacts = contactsList.filter {
        (it.name.contains(searchUsernameQuery, ignoreCase = true) || it.username.contains(searchUsernameQuery, ignoreCase = true)) && it.id != "me"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isCreatingGroup) "নতুন গ্রুপ তৈরি করুন" else "নতুন চ্যাট শুরু করুন", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isCreatingGroup) {
                            isCreatingGroup = false
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            if (isCreatingGroup) {
                // Group Form UI
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("গ্রুপের বিবরণ সেট করুন", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = groupName,
                            onValueChange = { groupName = it },
                            label = { Text("গ্রুপের নাম (Group Name)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = groupDesc,
                            onValueChange = { groupDesc = it },
                            label = { Text("গ্রুপের বর্ণনা (Description)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("গ্রুপের সদস্য নির্বাচন করুন (${selectedGroupMembers.size}):", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(contactsList.filter { it.id != "me" }) { contact ->
                        val isSelected = selectedGroupMembers.contains(contact)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isSelected) selectedGroupMembers.remove(contact)
                                    else selectedGroupMembers.add(contact)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = contact.avatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(contact.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = {
                                    if (isSelected) selectedGroupMembers.remove(contact)
                                    else selectedGroupMembers.add(contact)
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (groupName.isNotBlank() && selectedGroupMembers.isNotEmpty()) {
                            viewModel.createGroupChat(groupName, groupDesc, selectedGroupMembers)
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_create_group_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("গ্রুপ তৈরি সম্পন্ন করুন")
                }

            } else if (showQRScanner) {
                // QR Scanner simulator UI
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("QR কোড স্ক্যানার", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("বন্ধুর ফোনে ইনফিনিটি প্রোফাইল কিউআর স্ক্যান করুন", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(24.dp))

                    // QR scanning box
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(140.dp), tint = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            // Simulate scanning Arif's QR
                            val arif = contactsList.find { it.id == "c1" }
                            if (arif != null) {
                                viewModel.startNewChat(arif)
                                onNavigateToChat("chat_c1")
                            }
                            showQRScanner = false
                        }
                    ) {
                        Text("সফলভাবে স্ক্যান করুন (Simulate Scan)")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { showQRScanner = false }) { Text("বাতিল") }
                }
            } else {
                // Standard Chat selection + Group list + QR triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { isCreatingGroup = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("group_creation_trigger"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন গ্রুপ তৈরি", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { showQRScanner = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("qr_scanner_trigger"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("QR স্ক্যান করুন", fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = searchUsernameQuery,
                    onValueChange = { searchUsernameQuery = it },
                    placeholder = { Text("বন্ধুর নাম বা ইউজারনেম দিয়ে খুঁজুন...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("আপনার কন্ট্যাক্টস তালিকা", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredContacts) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.startNewChat(contact)
                                    onNavigateToChat("chat_${contact.id}")
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = contact.avatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("@${contact.username}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
