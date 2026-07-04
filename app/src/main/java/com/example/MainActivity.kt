package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ChatViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Instantiate ViewModel
            val viewModel: ChatViewModel = viewModel()
            val isDark by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        // 1. Splash Screen Route
                        composable("splash") {
                            SplashScreen(
                                onNavigateToNext = {
                                    val currentUser = viewModel.currentUser.value
                                    if (currentUser != null && currentUser.name.isNotBlank()) {
                                        navController.navigate("home") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("welcome") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        // 2. Welcome Screen Route
                        composable("welcome") {
                            WelcomeScreen(
                                viewModel = viewModel,
                                onNavigateToPermissions = {
                                    navController.navigate("permissions")
                                },
                                onNavigateToProfileSetup = {
                                    navController.navigate("profile_setup")
                                }
                            )
                        }

                        // 3. Permissions Screen Route
                        composable("permissions") {
                            PermissionsScreen(
                                viewModel = viewModel,
                                onNavigateToProfileSetup = {
                                    navController.navigate("profile_setup") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 4. Profile Setup Route
                        composable("profile_setup") {
                            ProfileSetupScreen(
                                viewModel = viewModel,
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("profile_setup") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 5. Home Screen Route (Tabs: Chats, Calls, Status, Contacts, Settings)
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToChat = { chatId ->
                                    viewModel.activeChatId.value = chatId
                                    navController.navigate("chat/$chatId")
                                },
                                onNavigateToNewChat = {
                                    navController.navigate("new_chat")
                                },
                                onNavigateToCall = {
                                    navController.navigate("call")
                                },
                                onNavigateToAdminPanel = {
                                    navController.navigate("admin_panel")
                                }
                            )
                        }

                        // 6. Active Chat Screen Route
                        composable(
                            route = "chat/{chatId}",
                            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val chatId = backStackEntry.arguments?.getString("chatId").orEmpty()
                            ChatScreen(
                                viewModel = viewModel,
                                chatId = chatId,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToCall = {
                                    navController.navigate("call")
                                }
                            )
                        }

                        // 7. New Chat / Create Group Route
                        composable("new_chat") {
                            NewChatScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToChat = { chatId ->
                                    viewModel.activeChatId.value = chatId
                                    navController.navigate("chat/$chatId") {
                                        popUpTo("new_chat") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 8. Immersive Calling Route
                        composable("call") {
                            CallScreen(
                                viewModel = viewModel,
                                onHangUp = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 9. Admin Dashboard Console Route
                        composable("admin_panel") {
                            AdminPanelScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
