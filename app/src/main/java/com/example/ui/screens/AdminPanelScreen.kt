package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: ChatViewModel,
    onNavigateBack: () -> Unit
) {
    val contactsList by viewModel.contacts.collectAsState()
    val reportsList by viewModel.reports.collectAsState()
    val chatsList by viewModel.chats.collectAsState()
    val callLogsList by viewModel.callLogs.collectAsState()
    val statusList by viewModel.statuses.collectAsState()

    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastBody by remember { mutableStateOf("") }
    var isBroadcastSent by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("অ্যাডমিন ড্যাশবোর্ড (Console)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            // Stats Grid Overview Cards
            item {
                Text("সিস্টেম অ্যানালিটিক্স ও ডাটা", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnalyticsCard("মোট ইউজার", "${contactsList.size}", Icons.Default.People, MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1.5f))
                    AnalyticsCard("সক্রিয় চ্যাট", "${chatsList.size}", Icons.Default.ChatBubble, MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1.5f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnalyticsCard("মোট কল", "${callLogsList.size}", Icons.Default.Phone, MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1.5f))
                    AnalyticsCard("স্ট্যাটাস", "${statusList.size}", Icons.Default.Star, MaterialTheme.colorScheme.errorContainer, Modifier.weight(1.5f))
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
            }

            // Global Notification Broadcast Section
            item {
                Text("গ্লোবাল নোটিফিকেশন ব্রডকাস্ট", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = broadcastTitle,
                            onValueChange = { broadcastTitle = it },
                            label = { Text("ব্রডকাস্ট শিরোনাম (Title)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = broadcastBody,
                            onValueChange = { broadcastBody = it },
                            label = { Text("মেসেজ বডি (Message Body)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (broadcastTitle.isNotBlank() && broadcastBody.isNotBlank()) {
                                    viewModel.broadcastMessage("$broadcastTitle: $broadcastBody")
                                    broadcastTitle = ""
                                    broadcastBody = ""
                                    isBroadcastSent = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("send_broadcast_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("সকলের নিকট নোটিফিকেশন পাঠান")
                        }

                        if (isBroadcastSent) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("সফলভাবে ব্রডকাস্ট সম্পন্ন হয়েছে! 📢", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            LaunchedEffect(isBroadcastSent) {
                                delay(2000)
                                isBroadcastSent = false
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
            }

            // Reports Management Section
            item {
                Text("ব্যবহারকারী রিপোর্টস (${reportsList.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (reportsList.isEmpty()) {
                item {
                    Text("কোনো রিপোর্ট জমা পড়েনি। 🏖️", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
                }
            } else {
                items(reportsList) { report ->
                    val reportId = report["id"].orEmpty()
                    val reporterName = report["reporter"].orEmpty()
                    val reportedUsername = report["reported"].orEmpty()
                    val reason = report["reason"].orEmpty()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$reporterName রিপোর্ট করেছে @$reportedUsername",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("কারণ: $reason", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                OutlinedButton(
                                    onClick = { viewModel.actionOnReport(reportId, "Dismissed") },
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text("Dismiss", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = {
                                        val reportedContact = contactsList.find { it.username == reportedUsername }
                                        if (reportedContact != null) {
                                            viewModel.banContact(reportedContact.id)
                                        }
                                        viewModel.actionOnReport(reportId, "Dismissed")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                ) {
                                    Text("Ban User", fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // User list for admin action
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
                Text("ব্যবহারকারী তালিকা ও ম্যানেজমেন্ট", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
            }

            items(contactsList.filter { it.id != "me" }) { contact ->
                val isBanned = contact.isBlocked // Simulating banned using isBlocked state for easy integration
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = contact.avatar,
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("@${contact.username}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            if (isBanned) {
                                viewModel.unbanContact(contact.id)
                            } else {
                                viewModel.banContact(contact.id)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBanned) MaterialTheme.colorScheme.primary else Color.Red
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isBanned) "Unban" else "Ban", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, containerColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
