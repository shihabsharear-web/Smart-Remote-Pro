package com.example.ui.screens

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConnectedDevice
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WifiRemoteScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val themeType by viewModel.theme.collectAsStateWithLifecycle()
    val isLight = themeType == "light"
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val activeDevice by viewModel.activeDevice.collectAsStateWithLifecycle()
    val volumeLevel by viewModel.volumeLevel.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val isTvPowerOn by viewModel.isTvPowerOn.collectAsStateWithLifecycle()

    var showScannerDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }

    var hasCameraPermission by remember { mutableStateOf(false) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(showQrDialog) {
        if (showQrDialog) {
            val currentPerm = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            hasCameraPermission = currentPerm
            if (!currentPerm) {
                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }
    }
    var activeRemoteMode by remember { mutableStateOf("dpad") } // "dpad", "touchpad", "numberpad", "keyboard"
    
    // Remote text keyboard input state
    var keyboardInputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Device scanning / selection top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InputChip(
                selected = isConnected,
                onClick = { showScannerDialog = true },
                label = {
                    Text(
                        if (isConnected && activeDevice != null) activeDevice!!.name 
                        else viewModel.l("Pair / Scan TV", "টিভি পেয়ার করুন"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (isConnected) Icons.Default.Tv else Icons.Default.TvOff,
                        contentDescription = "tv",
                        modifier = Modifier.size(16.dp),
                        tint = if (isConnected) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                },
                modifier = Modifier.testTag("device_pair_chip")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // QR scan icon button
                IconButton(
                    onClick = { showQrDialog = true },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .size(36.dp)
                        .testTag("qr_link_btn")
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "QR scan", modifier = Modifier.size(18.dp))
                }

                // Power Toggle Button
                IconButton(
                    onClick = { viewModel.togglePower() },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (isTvPowerOn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("wifi_power_btn")
                ) {
                    Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power toggle", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

        // Large Remote Mode Mode Tabs Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val modes = listOf(
                "dpad" to viewModel.l("NAV-PAD", "প্যাড"),
                "touchpad" to viewModel.l("MOUSE", "মাউস"),
                "numberpad" to viewModel.l("1 2 3", "সংখ্যা"),
                "keyboard" to viewModel.l("INPUT", "কিবোর্ড")
            )
            modes.forEach { item ->
                val isSelected = activeRemoteMode == item.first
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                        .clickable { activeRemoteMode = item.first }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.second,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // --- DYNAMIC REMOTE PANEL ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when (activeRemoteMode) {
                "dpad" -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Quick Home / Back / Menu buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RemoteUtilityBtn(
                                icon = Icons.Default.ArrowBack,
                                label = viewModel.l("Back", "ফেরত"),
                                onClick = { viewModel.sendRemoteNavigation("BACK") },
                                tag = "remote_back_btn"
                            )
                            RemoteUtilityBtn(
                                icon = Icons.Default.Home,
                                label = viewModel.l("Home", "হোম"),
                                onClick = { viewModel.sendRemoteNavigation("HOME") },
                                tag = "remote_home_btn"
                            )
                            RemoteUtilityBtn(
                                icon = Icons.Default.Menu,
                                label = viewModel.l("Menu", "মেনু"),
                                onClick = { viewModel.sendRemoteNavigation("MENU") },
                                tag = "remote_menu_btn"
                            )
                        }
 
                        // Central D-Pad Circle with Application shortcuts on both sides
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left side shortcuts: 3 apps stacked vertically
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                listOf(
                                    "YouTube" to Color(0xFFE50914),
                                    "Netflix" to Color(0xFF141414),
                                    "Prime Video" to Color(0xFF00A8E1)
                                ).forEach { (app, color) ->
                                    SmallAppShortcutBtn(app = app, color = color, viewModel = viewModel)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(
                                modifier = Modifier
                                    .size(240.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = if (isLight) {
                                                listOf(Color(0x18000000), Color(0x04000000))
                                            } else {
                                                listOf(Color(0x19FFFFFF), Color(0x05FFFFFF))
                                            }
                                        ),
                                        CircleShape
                                    )
                                    .border(1.dp, if (isLight) Color(0x1A000000) else Color(0x1EFFFFFF), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                // Up Arrow Button
                                IconButton(
                                    onClick = { viewModel.sendRemoteNavigation("UP") },
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 12.dp)
                                        .size(54.dp)
                                        .testTag("dpad_up")
                                ) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(36.dp))
                                 }
 
                                // Left Arrow Button
                                IconButton(
                                    onClick = { viewModel.sendRemoteNavigation("LEFT") },
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(start = 12.dp)
                                        .size(54.dp)
                                        .testTag("dpad_left")
                                ) {
                                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Left", modifier = Modifier.size(36.dp))
                                }
 
                                // Center OK Button
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = if (isLight) {
                                                    listOf(Color(0x2E000000), Color(0x0F000000))
                                                } else {
                                                    listOf(Color(0x2BFFFFFF), Color(0x0DFFFFFF))
                                                }
                                            ),
                                            CircleShape
                                        )
                                        .border(1.dp, if (isLight) Color(0x3B000000) else Color(0x3BFFFFFF), CircleShape)
                                        .clickable { viewModel.sendRemoteNavigation("OK") }
                                        .testTag("dpad_ok"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "OK",
                                        color = if (isLight) MaterialTheme.colorScheme.onSurface else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
 
                                // Right Arrow Button
                                IconButton(
                                    onClick = { viewModel.sendRemoteNavigation("RIGHT") },
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 12.dp)
                                        .size(54.dp)
                                        .testTag("dpad_right")
                                ) {
                                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Right", modifier = Modifier.size(36.dp))
                                }
 
                                // Down Arrow Button
                                IconButton(
                                    onClick = { viewModel.sendRemoteNavigation("DOWN") },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                        .size(54.dp)
                                        .testTag("dpad_down")
                                ) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(36.dp))
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Right side shortcuts: 3 apps stacked vertically
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                listOf(
                                    "Spotify" to Color(0xFF1DB954),
                                    "Disney+" to Color(0xFF113CCF),
                                    "Browser" to Color(0xFF4285F4)
                                ).forEach { (app, color) ->
                                    SmallAppShortcutBtn(app = app, color = color, viewModel = viewModel)
                                }
                            }
                        }

                        // Bottom utility row (Settings, Source, Mute)
                        Row(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RemoteUtilityBtn(
                                icon = Icons.Default.Settings,
                                label = viewModel.l("Settings", "সেটিংস"),
                                onClick = { viewModel.sendRemoteNavigation("SETTINGS") },
                                tag = "remote_settings_btn"
                            )
                            RemoteUtilityBtn(
                                icon = Icons.Default.Input,
                                label = viewModel.l("Source", "সোর্স"),
                                onClick = { viewModel.sendRemoteNavigation("SOURCE") },
                                tag = "remote_source_btn"
                            )
                            RemoteUtilityBtn(
                                icon = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                label = if (isMuted) viewModel.l("Muted", "নিঃশব্দ") else viewModel.l("Mute", "মিউট"),
                                onClick = { viewModel.toggleMute() },
                                tag = "remote_mute_btn"
                            )
                        }
                    }
                }

                "touchpad" -> {
                    // Active Smart Pointer Touchpad Receiver
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = viewModel.l("Active Smart Pointer Touchpad. Drag fingers to transmit real-time cursor actions to your connected Smart TV.", "স্মার্ট মাউস প্যাড। আঙুল নাড়িয়ে স্মার্ট টিভির মাউস কার্সর সরাসরি নিয়ন্ত্রণ করুন।"),
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Big interactive box
                        var isTouching by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(24.dp)
                                )
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                                .clickable {
                                    viewModel.triggerVibration()
                                    viewModel.showToast(viewModel.l("Mouse Clicked OK", "কার্সর ক্লিক ওয়ান"))
                                }
                                .testTag("touchpad_interactive_area"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🖱️", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = viewModel.l("TRACKPAD MOUSE MODE", "ট্র্যাকপ্যাড মাউস মুড"),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = viewModel.l("Tap anywhere to select", "যেকোনো জায়গায় ট্যাপ করুন সিলেক্ট এর জন্য"),
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Click Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.triggerVibration()
                                    viewModel.showToast(viewModel.l("Left Clicked", "বাছাই করা হয়েছে"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(viewModel.l("LEFT CLICK", "বাম ক্লিক"))
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.triggerVibration()
                                    viewModel.showToast(viewModel.l("Right Click (Exit/Back)", "ডান ক্লিক (ফেরত)"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(viewModel.l("RIGHT CLICK", "ডান ক্লিক"))
                            }
                        }
                    }
                }

                "numberpad" -> {
                    // Number Grid 0-9
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(viewModel.l("Direct Channel Selection Numbers", "চ্যানেল নম্বর বাটন সমূহ"), fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))
                        
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            val nums = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "EPG", "0", "ENT")
                            items(nums) { numeral ->
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1.2f)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
                                        .clickable { viewModel.sendRemoteKey(numeral) }
                                        .testTag("num_$numeral"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = numeral,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                "keyboard" -> {
                    // Keyboard input tactile transmitter
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = viewModel.l("Enter text and send instantly to search YouTube/Netflix on your TV.", "যেকোনো লেখা লিখে সরাসরি আপনার টিভিতে ইউটিউব অথবা নেটফ্লিক্সে সার্চ করার জন্য পাঠান।"),
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = keyboardInputText,
                            onValueChange = { keyboardInputText = it },
                            placeholder = { Text(viewModel.l("Type search query or app code...", "সার্চ করতে টাইপ করুন...")) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tv_search_keyboard_input")
                        )

                        Button(
                            onClick = {
                                if (keyboardInputText.isNotEmpty()) {
                                    viewModel.triggerVibration()
                                    viewModel.showToast(viewModel.l("Sent text to TV: \"$keyboardInputText\"", "টিভিতে পাঠানো হয়েছে: \"$keyboardInputText\""))
                                    keyboardInputText = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(viewModel.l("SEND TO SMART TV", "স্মার্ট টিভিতে পাঠান"))
                        }
                    }
                }
            }
        }

        // Channel / Volume Pill Controllers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Volume Pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .padding(vertical = 4.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.volumeDown() }, modifier = Modifier.testTag("vol_down_pill")) {
                    Icon(Icons.Default.Remove, contentDescription = "Volume Down")
                }
                Text(
                    text = "VOL\n${volumeLevel}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = { viewModel.volumeUp() }, modifier = Modifier.testTag("vol_up_pill")) {
                    Icon(Icons.Default.Add, contentDescription = "Volume Up")
                }
            }

            // Channel Pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .padding(vertical = 4.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.sendRemoteKey("CH DOWN") }, modifier = Modifier.testTag("ch_down_pill")) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Channel Down")
                }
                Text(
                    text = "CH",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = { viewModel.sendRemoteKey("CH UP") }, modifier = Modifier.testTag("ch_up_pill")) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Channel Up")
                }
            }
        }
    }

    // Wi-Fi Device Discovery & Scan Dialog
    if (showScannerDialog) {
        val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
        val scannedDevices by viewModel.scannedDevices.collectAsStateWithLifecycle()

        AlertDialog(
            onDismissRequest = { showScannerDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(viewModel.l("Auto Device Scanner", "স্মার্ট টিভি স্ক্যানার"))
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        viewModel.l("Search for Google TV, Bravia, LG WebOS, and Streaming devices connected on your current Wi-Fi network.", "আপনার বর্তমান ওয়াই-ফাই নেটওয়ার্কের আওতায় থাকা গুগল টিভি, ব্রাভিয়া, এবং স্ট্রিমিং ও টিভি বক্সগুলো খুঁজুন।"),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Button(
                        onClick = { viewModel.startScanning() },
                        enabled = !isScanning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_scan_btn")
                    ) {
                        Text(if (isScanning) viewModel.l("SCANNING...", "স্ক্যান হচ্ছে...") else viewModel.l("SCAN NETWORK", "নেটওয়ার্ক স্ক্যান"))
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                    if (scannedDevices.isEmpty() && !isScanning) {
                        Text(
                            text = viewModel.l("No devices. Run scan to discover active Smart TVs.", "কোনো টিভি পাওয়া যায়নি। স্ক্যান বাটন চাপুন।"),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.heightIn(max = 200.dp)
                        ) {
                            items(scannedDevices) { device ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            MaterialTheme.shapes.small
                                        )
                                        .clickable {
                                            viewModel.connectToScannedDevice(device)
                                            showScannerDialog = false
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(device.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(device.ipAddress ?: "", fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Text(
                                        text = device.hardwareBrand,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)).padding(horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showScannerDialog = false }) {
                    Text(viewModel.l("CLOSE", "বন্ধ"))
                }
            }
        )
    }

    // QR Code Pairing dialog (Uses real Camera Viewfinder)
    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text(viewModel.l("QR Code TV Pairing", "কিউআর কোড পেয়ারিং")) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = viewModel.l("Point your camera at the QR code displayed on your Smart TV to establish a secure link.", "আপনার স্মার্ট টিভিতে দেওয়া কিউআর কোডের দিকে ক্যামেরাটি ধরুন এবং সিকিউর লিংক স্থাপন করুন।"),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                    
                    if (hasCameraPermission) {
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            CameraPreview(modifier = Modifier.fillMaxSize())
                            
                            // Laser scan bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color.Red)
                                    .align(Alignment.Center)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.l("Camera permission is required suitable for QR scanning.", "কিউআর স্ক্যানের জন্য ক্যামেরা পারমিশন প্রয়োজন।"),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.triggerVibration()
                            viewModel.saveManualConnection("Living Room TV Box", "192.168.1.100", "Sony")
                            showQrDialog = false
                        },
                        modifier = Modifier.testTag("confirm_qr_scan_sim")
                    ) {
                        Text(viewModel.l("CONNECT DISCOVERED TV", "টেলিভিশন সংযুক্ত করুন"))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text(viewModel.l("CANCEL", "বাতিল"))
                }
            }
        )
    }
}

@Composable
fun RemoteUtilityBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(56.dp)
    ) {
        IconButton(
            onClick = onClick,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .size(44.dp)
                .testTag(tag)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
        }
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier
) {
    val localContext = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(localContext) }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        modifier = modifier,
        update = { previewView ->
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview
                    )
                } catch (exc: Exception) {
                    Log.e("CameraPreview", "Use case binding failed", exc)
                }
            }, androidx.core.content.ContextCompat.getMainExecutor(localContext))
        }
    )
}

@Composable
fun SmallAppShortcutBtn(
    app: String,
    color: Color,
    viewModel: MainViewModel
) {
    val icon = when (app) {
        "YouTube" -> Icons.Default.PlayArrow
        "Netflix" -> Icons.Default.Movie
        "Prime Video" -> Icons.Default.Tv
        "Spotify" -> Icons.Default.MusicNote
        "Disney+" -> Icons.Default.Star
        "Browser" -> Icons.Default.Language
        else -> Icons.Default.Apps
    }
    
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(color, CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
            .clickable { viewModel.launchAppShortCut(app) }
            .testTag("dpad_shortcut_${app.lowercase().replace(" ", "_")}"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = app,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}
