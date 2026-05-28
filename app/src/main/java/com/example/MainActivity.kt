package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.EcoViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // ViewModel Instantiation with Application Scope Factory
                val appViewModel: EcoViewModel = viewModel(
                    factory = EcoViewModel.Factory(application)
                )

                // Reactive UserSession checks
                val userState by appViewModel.userProfile.collectAsStateWithLifecycle()
                val isLoggedIn = userState != null && !userState!!.username.isEmpty()

                if (!isLoggedIn) {
                    // Show Auth screen first
                    LoginScreen(viewModel = appViewModel)
                } else {
                    // Authenticated shell
                    var currentScreen by remember { mutableStateOf("dashboard") }
                    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Eco,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "EcoAware",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { currentScreen = "world_aqi" },
                                        modifier = Modifier.testTag("appbar_world_aqi_icon")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Public,
                                            contentDescription = "World AQI",
                                            tint = if (currentScreen == "world_aqi") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    IconButton(
                                        onClick = { currentScreen = "settings" },
                                        modifier = Modifier.testTag("appbar_settings_icon")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = "Settings"
                                        )
                                    }
                                },
                                scrollBehavior = scrollBehavior
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                modifier = Modifier.testTag("main_bottom_nav")
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == "dashboard" || currentScreen == "g_submit",
                                    onClick = { currentScreen = "dashboard" },
                                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                    label = { Text("Dashboard", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("nav_btn_dashboard")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "chapters",
                                    onClick = { currentScreen = "chapters" },
                                    icon = { Icon(Icons.Default.People, contentDescription = "Chapters") },
                                    label = { Text("Chapters", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("nav_btn_chapters")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "gazette",
                                    onClick = { currentScreen = "gazette" },
                                    icon = { Icon(Icons.Default.Campaign, contentDescription = "Gazette") },
                                    label = { Text("Gazette", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("nav_btn_gazette")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "quiz",
                                    onClick = { currentScreen = "quiz" },
                                    icon = { Icon(Icons.Default.Quiz, contentDescription = "Quiz") },
                                    label = { Text("Quiz", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("nav_btn_quiz")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "profile",
                                    onClick = { currentScreen = "profile" },
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                                    label = { Text("Profile", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("nav_btn_profile")
                                )
                            }
                        },
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { paddingValues ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            // Page Routing State Machine
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(220)) togetherWith
                                            fadeOut(animationSpec = tween(220))
                                },
                                label = "ScreenTransition"
                            ) { target ->
                                when (target) {
                                    "dashboard" -> DashboardScreen(
                                        viewModel = appViewModel,
                                        onSubmitClick = { currentScreen = "g_submit" },
                                        onWorldAqiClick = { currentScreen = "world_aqi" }
                                    )
                                    "g_submit" -> SubmitStatusScreen(
                                        viewModel = appViewModel,
                                        reporterName = userState?.username ?: "Anonymous",
                                        onNavigateBack = { currentScreen = "dashboard" }
                                    )
                                    "world_aqi" -> WorldAqiScreen(viewModel = appViewModel)
                                    "chapters" -> GroupsScreen(viewModel = appViewModel)
                                    "gazette" -> NewsScreen(viewModel = appViewModel)
                                    "quiz" -> QuizScreen(viewModel = appViewModel)
                                    "profile" -> ProfileScreen(viewModel = appViewModel)
                                    "settings" -> SettingsScreen(viewModel = appViewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
