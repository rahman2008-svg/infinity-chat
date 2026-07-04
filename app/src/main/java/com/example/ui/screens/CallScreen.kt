package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay

@Composable
fun CallScreen(
    viewModel: ChatViewModel,
    onHangUp: () -> Unit
) {
    val callState by viewModel.activeCall.collectAsState()
    
    // Call controls states
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(false) }
    var isBluetoothOn by remember { mutableStateOf(false) }
    var isScreenSharing by remember { mutableStateOf(false) }
    var isVideoEnabled by remember { mutableStateOf(callState?.isVideo ?: false) }
    var callSeconds by remember { mutableStateOf(0) }

    // Timer for active call
    LaunchedEffect(callState) {
        if (callState != null && callState!!.status == "connected") {
            callSeconds = 0
            while (callState != null && callState!!.status == "connected") {
                delay(1000)
                callSeconds++
            }
        }
    }

    if (callState == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
        ) {
            Text("কল শেষ হয়েছে", color = Color.White, fontSize = 18.sp)
            LaunchedEffect(Unit) {
                delay(1000)
                onHangUp()
            }
        }
        return
    }

    val call = callState!!

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // High-end dark cosmic UI
    ) {
        // If Video Call and Camera enabled, show user preview background
        if (isVideoEnabled) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600", // User placeholder video stream
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.5f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.6f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
        }

        // Call Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 64.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (call.status == "dialing") "ডায়াল করা হচ্ছে..." else "কানেক্টেড",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (call.status == "dialing") MaterialTheme.colorScheme.primary else Color(0xFF10B981),
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Contact Avatar with breathing ring
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = call.userAvatar,
                    contentDescription = call.userName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = call.userName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (call.status == "connected") {
                val mins = callSeconds / 60
                val secs = callSeconds % 60
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    fontSize = 16.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Simulating My Front Camera corner view if video call is active
        if (isVideoEnabled) {
            Box(
                modifier = Modifier
                    .padding(24.dp)
                    .size(width = 100.dp, height = 150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                    .align(Alignment.TopEnd)
                    .offset(y = 40.dp)
            ) {
                AsyncImage(
                    model = viewModel.currentUser.collectAsState().value?.avatar,
                    contentDescription = "My Feed",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Text(
                    "You",
                    color = Color.White,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        // Screen Sharing Active Indicator
        if (isScreenSharing) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ScreenShare, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("স্ক্রিন শেয়ারিং চালু রয়েছে (Screen Sharing Active)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }

        // Bottom Call controls panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 48.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // First control row: Speaker, Bluetooth, Video stream trigger, Screen Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speaker Button
                IconButton(
                    onClick = { isSpeakerOn = !isSpeakerOn },
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            if (isSpeakerOn) Color.White else Color.White.copy(alpha = 0.15f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                        contentDescription = "Speaker",
                        tint = if (isSpeakerOn) Color.Black else Color.White
                    )
                }

                // Bluetooth Button
                IconButton(
                    onClick = { isBluetoothOn = !isBluetoothOn },
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            if (isBluetoothOn) Color.White else Color.White.copy(alpha = 0.15f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth",
                        tint = if (isBluetoothOn) Color.Black else Color.White
                    )
                }

                // Video stream switch
                IconButton(
                    onClick = { isVideoEnabled = !isVideoEnabled },
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            if (isVideoEnabled) Color.White else Color.White.copy(alpha = 0.15f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                        contentDescription = "Camera",
                        tint = if (isVideoEnabled) Color.Black else Color.White
                    )
                }

                // Screen share trigger
                IconButton(
                    onClick = { isScreenSharing = !isScreenSharing },
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            if (isScreenSharing) Color.White else Color.White.copy(alpha = 0.15f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isScreenSharing) Icons.Default.ScreenShare else Icons.Default.StopScreenShare,
                        contentDescription = "Screen Share",
                        tint = if (isScreenSharing) Color.Black else Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Second control row: Mute, Hang Up
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mic Mute Button
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            if (isMuted) Color.White else Color.White.copy(alpha = 0.15f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        tint = if (isMuted) Color.Black else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(48.dp))

                // Hang Up Button
                IconButton(
                    onClick = {
                        viewModel.endCall()
                        onHangUp()
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.Red, CircleShape)
                        .testTag("hangup_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "Hang Up",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}
