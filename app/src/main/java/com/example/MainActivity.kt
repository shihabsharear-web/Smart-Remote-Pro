package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.SmartRemoteTheme
import com.example.viewmodel.MainViewModel
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create the MainViewModel instance cleanly
        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setContent {
            val themeType by viewModel.theme.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val isBengali = language == "bn"

            SmartRemoteTheme(themeType = themeType) {
                // Request permissions at app launch
                val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
                    contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
                ) { _ -> }
                LaunchedEffect(Unit) {
                    launcher.launch(
                        arrayOf(
                            android.Manifest.permission.CAMERA,
                            "android.permission.TRANSMIT_IR"
                        )
                    )
                }

                // Navigation / Screen routing State
                var currentScreenStep by remember { mutableStateOf("splash") } // "splash", "onboarding", "main_app"
                
                // Security Lock State matching database values
                val isSecurityLocked by viewModel.isSecurityLocked.collectAsStateWithLifecycle()

                // Bottom bar active selection
                var activeTabIndex by remember { mutableIntStateOf(0) }

                // Dynamic feedback toast trigger
                val feedbackToast by viewModel.feedbackToast.collectAsStateWithLifecycle()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val baseBgColor = when (themeType) {
                                "light" -> Color(0xFFF3F4F6)
                                "amoled" -> Color(0xFF000000)
                                "accessibility_hc" -> Color(0xFF000000)
                                else -> Color(0xFF0A0A0A)
                            }
                            drawRect(baseBgColor)
                            
                            if (themeType != "accessibility_hc") {
                                val glowColorLeft = when (themeType) {
                                    "light" -> Color(0x3C00ABC5) // Cyan glowing
                                    "amoled" -> Color(0x1800E676) // Green
                                    else -> Color(0x339333EA) // Purple
                                }
                                val glowColorRight = when (themeType) {
                                    "light" -> Color(0x34A855F7) // Lavender
                                    "amoled" -> Color.Transparent
                                    else -> Color(0x332563EB) // Blue
                                }
                                
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(glowColorLeft, Color.Transparent),
                                        center = Offset(0f, 0f),
                                        radius = size.maxDimension * 0.60f
                                    ),
                                    radius = size.maxDimension * 0.60f,
                                    center = Offset(0f, 0f)
                                )
                                if (glowColorRight != Color.Transparent) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(glowColorRight, Color.Transparent),
                                            center = Offset(size.width, size.height * 0.7f),
                                            radius = size.maxDimension * 0.75f
                                        ),
                                        radius = size.maxDimension * 0.75f,
                                        center = Offset(size.width, size.height * 0.7f)
                                    )
                                }
                            }
                        }
                ) {
                    when (currentScreenStep) {
                        "splash" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                SplashScreen(
                                    onFinished = {
                                        currentScreenStep = "onboarding"
                                    }
                                )
                            }
                        }

                        "onboarding" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                OnboardingScreen(
                                    isBengali = isBengali,
                                    onFinished = {
                                        // Lock checks on startup!
                                        viewModel.lockApp()
                                        currentScreenStep = "main_app"
                                    }
                                )
                            }
                        }

                        "main_app" -> {
                            if (isSecurityLocked) {
                                PinLockScreen(
                                    viewModel = viewModel,
                                    onSuccessUnlock = {
                                        // callback on successfully inputting PIN
                                    }
                                )
                            } else {
                                // Unified Main Dashboard layout containing sub-panels
                                 Scaffold(
                                    modifier = Modifier.fillMaxSize(),
                                    containerColor = Color.Transparent, // Let the background glow elements show through
                                    topBar = {
                                        @OptIn(ExperimentalMaterial3Api::class)
                                        TopAppBar(
                                            colors = TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color.Transparent,
                                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                                actionIconContentColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            title = {
                                                Column {
                                                    Text(
                                                        text = viewModel.l("Smart Remote Pro", "স্মার্ট রিমোট প্রো"),
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Black
                                                    )
                                                    Text(
                                                        text = viewModel.l("All-in-one smart controls hub", "অল-ইন-ওয়ান হোম রিমোট হাব"),
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF94A3B8) // Slate 400
                                                    )
                                                }
                                            },
                                            actions = {
                                                // Optional fast button to lock app for security demo
                                                if (viewModel.pinCode.value.isNotEmpty()) {
                                                    IconButton(onClick = { viewModel.lockApp() }) {
                                                        Icon(Icons.Default.Lock, contentDescription = "Lock App")
                                                    }
                                                }
                                            }
                                        )
                                    },
                                    bottomBar = {
                                        // Bottom Navigation bar respecting native safe areas with glass visual styling
                                        val isLight = themeType == "light"
                                        NavigationBar(
                                            containerColor = if (isLight) Color(0x0A000000) else Color(0x0EFFFFFF), // Adaptive glass container
                                            modifier = Modifier
                                                .drawBehind {
                                                    // Distinct top border line for the glass navigation bar
                                                    drawLine(
                                                        color = if (isLight) Color(0x10000000) else Color(0x1BFFFFFF), // Adaptive top border line
                                                        start = Offset(0f, 0f),
                                                        end = Offset(size.width, 0f),
                                                        strokeWidth = 1.dp.toPx()
                                                    )
                                                }
                                                .windowInsetsPadding(WindowInsets.navigationBars)
                                                .testTag("app_navigation_bar")
                                        ) {
                                            val tabs = listOf(
                                                NavigationTabItem(
                                                    titleEn = "Dashboard",
                                                    titleBn = "ড্যাশবোর্ড",
                                                    icon = Icons.Default.Dashboard,
                                                    id = 0
                                                ),
                                                NavigationTabItem(
                                                    titleEn = "Wi-Fi TV",
                                                    titleBn = "ওয়াইফাই টিভি",
                                                    icon = Icons.Default.Tv,
                                                    id = 1
                                                ),
                                                NavigationTabItem(
                                                    titleEn = "Universal IR",
                                                    titleBn = "আইআর রিমোট",
                                                    icon = Icons.Default.SettingsRemote,
                                                    id = 2
                                                ),
                                                NavigationTabItem(
                                                    titleEn = "AI & Routines",
                                                    titleBn = "এআই ও রুটিন",
                                                    icon = Icons.Default.Bolt,
                                                    id = 3
                                                ),
                                                NavigationTabItem(
                                                    titleEn = "Settings",
                                                    titleBn = "সেটিংস",
                                                    icon = Icons.Default.Settings,
                                                    id = 4
                                                )
                                            )

                                            tabs.forEach { item ->
                                                val selected = activeTabIndex == item.id
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { 
                                                        viewModel.triggerVibration()
                                                        activeTabIndex = item.id 
                                                    },
                                                    icon = { Icon(item.icon, contentDescription = item.titleEn) },
                                                    label = {
                                                        Text(
                                                            text = if (isBengali) item.titleBn else item.titleEn,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("tab_icon_${item.id}")
                                                )
                                            }
                                        }
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        when (activeTabIndex) {
                                            0 -> DashboardScreen(
                                                viewModel = viewModel,
                                                onNavigateToTab = { idx -> activeTabIndex = idx }
                                            )
                                            1 -> WifiRemoteScreen(viewModel = viewModel)
                                            2 -> IrRemoteScreen(viewModel = viewModel)
                                            3 -> AiAndRoutinesScreen(viewModel = viewModel)
                                            4 -> SettingsScreen(viewModel = viewModel)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Simulated Floating Snackbar Notifications
                    AnimatedVisibility(
                        visible = feedbackToast != null,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = MaterialTheme.shapes.medium,
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Text(
                                text = feedbackToast ?: "",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// Custom typography helper for Subtitle surface tint matching
@Composable
fun ColorScheme.onSurfaceSurfaceVariantColor(): Color {
    return onSurface.copy(alpha = 0.5f)
}

data class NavigationTabItem(
    val titleEn: String,
    val titleBn: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val id: Int
)
