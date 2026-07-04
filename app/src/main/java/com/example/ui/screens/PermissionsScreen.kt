package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    viewModel: ChatViewModel,
    onNavigateToProfileSetup: () -> Unit
) {
    val permissionStates by viewModel.permissionStates.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("অ্যাপ পারমিশন", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Shield,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "নিরাপত্তা ও অ্যাক্সেস",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ইনফিনিটি চ্যাটের সব চমৎকার ফিচারগুলো ব্যবহার করার জন্য নিচের সাধারণ পারমিশনগুলোর অ্যাক্সেস দিন।",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Permission Items
            PermissionItem(
                title = "Notifications (নোটিফিকেশন)",
                description = "নতুন মেসেজ এবং ইনকামিং কলের তাৎক্ষণিক নোটিফিকেশন পেতে সাহায্য করে।",
                icon = Icons.Default.Notifications,
                isGranted = permissionStates["Notifications"] ?: false,
                onToggle = { viewModel.grantPermission("Notifications") }
            )

            PermissionItem(
                title = "Contacts (কন্ট্যাক্টস)",
                description = "আপনার ফোনের বন্ধুদের খুঁজে বের করে চ্যাট লিস্ট সাজাতে সাহায্য করে।",
                icon = Icons.Default.Contacts,
                isGranted = permissionStates["Contacts"] ?: false,
                onToggle = { viewModel.grantPermission("Contacts") }
            )

            PermissionItem(
                title = "Camera (ক্যামেরা)",
                description = "সরাসরি ছবি তুলে পাঠানো এবং ভিডিও কলিং করতে ক্যামেরা অ্যাক্সেস প্রয়োজন।",
                icon = Icons.Default.CameraAlt,
                isGranted = permissionStates["Camera"] ?: false,
                onToggle = { viewModel.grantPermission("Camera") }
            )

            PermissionItem(
                title = "Microphone (মাইক্রোফোন)",
                description = "ভয়েস মেসেজ রেকর্ড করতে এবং ক্লিয়ার অডিও কল করার জন্য অ্যাক্সেস প্রয়োজন।",
                icon = Icons.Default.Mic,
                isGranted = permissionStates["Microphone"] ?: false,
                onToggle = { viewModel.grantPermission("Microphone") }
            )

            PermissionItem(
                title = "Photos, Videos & Files (গ্যালারি ও ফাইল)",
                description = "মিডিয়া ফাইল, ডকুমেন্টস, ছবি এবং পিডিএফ ফাইল অন্য বন্ধুদের কাছে শেয়ার করতে সাহায্য করে।",
                icon = Icons.Default.Folder,
                isGranted = permissionStates["Photos & Videos"] ?: false,
                onToggle = {
                    viewModel.grantPermission("Photos & Videos")
                    viewModel.grantPermission("Files")
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Bottom Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.grantAllPermissions() },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("allow_all_permissions_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Allow All")
                }

                Button(
                    onClick = onNavigateToProfileSetup,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("permissions_next_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("পরবর্তী ধাপ", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun PermissionItem(
    title: String,
    description: String,
    icon: ImageVector,
    isGranted: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isGranted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (isGranted) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isGranted,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("switch_${title.replace(" ", "_")}")
            )
        }
    }
}
