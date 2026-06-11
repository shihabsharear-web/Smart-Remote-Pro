package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConnectedDevice
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToTab: (Int) -> Unit
) {
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val activeDevice by viewModel.activeDevice.collectAsStateWithLifecycle()
    val isCasting by viewModel.isCasting.collectAsStateWithLifecycle()
    val castingMediaName by viewModel.castingMediaName.collectAsStateWithLifecycle()
    val isMirroring by viewModel.isMirroring.collectAsStateWithLifecycle()
    val favoriteDevices by viewModel.favoriteDevices.collectAsStateWithLifecycle()

    val volumeLevel by viewModel.volumeLevel.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val isTvPowerOn by viewModel.isTvPowerOn.collectAsStateWithLifecycle()

    val tvInstalledApps by viewModel.tvInstalledApps.collectAsStateWithLifecycle()
    val savedDevices by viewModel.savedDevices.collectAsStateWithLifecycle()

    // Local state for Quick IP Connection Dialog
    var showIpDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Connected TV State Banner
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(24.dp), // 3xl corners
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        if (isConnected && isTvPowerOn) Color.Green else Color.Gray,
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isConnected) {
                                    if (isTvPowerOn) viewModel.l("CONNECTED & ON", "সংযুক্ত ও চালু")
                                    else viewModel.l("STANDBY MODE", "স্ট্যান্ডবাই মুড")
                                } else {
                                    viewModel.l("DISCONNECTED", "ডিসকানেক্টেড")
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isConnected && isTvPowerOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }

                        // Connect Manual Button
                        IconButton(
                            onClick = { showIpDialog = true },
                            modifier = Modifier.testTag("open_manual_ip_dialog_btn")
                        ) {
                            Icon(Icons.Default.AddLink, contentDescription = "Manual IP Connect")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isConnected && activeDevice != null) {
                        Text(
                            text = activeDevice!!.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (activeDevice!!.type == "WIFI") "Wi-Fi TV (${activeDevice!!.ipAddress})" else "IR Blaster [${activeDevice!!.hardwareBrand}]",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    } else {
                        Text(
                            text = viewModel.l("No Connected TV", "কোনো টিভি সংযুক্ত নেই"),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated State Readout
                    if (isConnected && isTvPowerOn) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🔊 " + if (isMuted) "MUTED" else "$volumeLevel%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), MaterialTheme.shapes.small).padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "📱 ${viewModel.currentAppOpen.collectAsStateWithLifecycle().value}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), MaterialTheme.shapes.small).padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else if (isConnected && !isTvPowerOn) {
                        Text(
                            text = viewModel.l("TV is sleep mode. Press Power to wake.", "টিভি এখন স্লিপ মুডে। চালু করতে পাওয়ার বাটনে চাপুন।"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons inside Active Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.togglePower() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTvPowerOn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f).testTag("card_toggle_power")
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isTvPowerOn) viewModel.l("POWER OFF", "বন্ধ করুন") else viewModel.l("POWER ON", "চালু করুন"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { onNavigateToTab(1) }, // Navigate to Wi-Fi Control
                            modifier = Modifier.weight(1f).testTag("card_open_remote")
                        ) {
                            Icon(Icons.Default.SettingsRemote, contentDescription = "Open Remote")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(viewModel.l("CONTROL", "রিমোট"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Active Casting Status Bar (If Casting)
        if (isCasting || isMirroring) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text("🎬", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isMirroring) viewModel.l("Screen Mirroring Active", "স্ক্রিন মিররিং চলছে") else viewModel.l("Casting Media", "মিডিয়া কাস্ট হচ্ছে"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.dp.value.sp
                                )
                                Text(
                                    text = if (isMirroring) viewModel.l("Broadcasting mobile screen...", "মোবাইল স্ক্রিন টিভিতে শেয়ার হচ্ছে...") else "$castingMediaName",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.stopCasting() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp).testTag("stop_cast_btn")
                        ) {
                            Text(viewModel.l("STOP", "বন্ধ"), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- SAVED & CONNECTED REMOTES ---
        item {
            Text(
                text = viewModel.l("My Active & Saved Remotes", "আমার সক্রিয় ও সংরক্ষিত রিমোটসমূহ"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (savedDevices.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.SettingsRemote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = viewModel.l("No saved remotes yet", "কোনো রিমোট সংরক্ষিত নেই"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = viewModel.l("Connect Wifi TVs or save custom IR profiles to see them here.", "সরাসরি কন্ট্রোল পাঠাতে ওয়াই-ফাই টিভি বা কাস্টম আইআর রিমোট সেভ করুন।"),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(savedDevices) { dev ->
                        val isDevActive = activeDevice?.id == dev.id || (activeDevice?.ipAddress == dev.ipAddress && dev.type == "WIFI" && isConnected)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDevActive) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                }
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .width(170.dp)
                                .clickable {
                                    if (dev.type == "WIFI") {
                                        viewModel.connectToScannedDevice(dev)
                                        onNavigateToTab(1) // Open Wifi remote directly
                                    } else {
                                        viewModel.setIrBrand(dev.hardwareBrand)
                                        onNavigateToTab(2) // Open IR remote directly
                                    }
                                }
                                .border(
                                    width = 1.dp,
                                    color = if (isDevActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = MaterialTheme.shapes.medium
                                )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (dev.type == "WIFI") "📶 WI-FI" else "🔌 IR BLAST",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDevActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isDevActive) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color.Green, CircleShape)
                                                .size(6.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = dev.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (dev.type == "WIFI") dev.ipAddress ?: "" else dev.hardwareBrand + " (" + dev.deviceType + ")",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isDevActive) {
                                        viewModel.l("• ACTIVE NOW •", "• এখন সক্রিয় •")
                                    } else {
                                        viewModel.l("Tap to select", "নির্বাচন করতে ট্যাপ")
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDevActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Casting Library Section
        item {
            Text(
                text = viewModel.l("Casting & Mirroring", "কাস্টিং ও শেয়ারিং"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Mirroring Row Action
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.shapes.medium
                            )
                            .clickable { viewModel.toggleScreenMirroring() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ScreenShare, contentDescription = "Mirror", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(viewModel.l("Screen Mirroring Pro", "স্ক্রিন মিররিং প্রো"), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(viewModel.l("Realtime responsive video mirroring", "প্রকৃত সময়ে মোবাইল স্ক্রিন ব্রডকাস্ট করুন"), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        Switch(
                            checked = isMirroring,
                            onCheckedChange = { viewModel.toggleScreenMirroring() },
                            modifier = Modifier.testTag("mirroring_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(viewModel.l("Click Item to Cast Directly:", "সরাসরি টিভিতে কাস্ট করতে ক্লিক করুন:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Media Categories (Photos, Videos, Audios)
                    Text(viewModel.l("Photos Gallery", "ছবিসমূহ"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        val photos = listOf(
                            "Family Vacation 2026" to "🏕️",
                            "Climbing Trip" to "🏔️",
                            "Scenic Sunset JPG" to "🌅",
                            "Graduation Dinner" to "🎓"
                        )
                        items(photos) { item ->
                            MediaCastChip(
                                label = item.first,
                                emoji = item.second,
                                onClick = { viewModel.castMedia("Photo", item.first) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(viewModel.l("Video Library", "ভিডিওসমূহ"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        val videos = listOf(
                            "Nature Drone 4K.mp4" to "🎬",
                            "Smart Remote Tutorial" to "🎥",
                            "Baby First Footsteps" to "👶",
                            "Summer Vlog Reel" to "🏄"
                        )
                        items(videos) { item ->
                            MediaCastChip(
                                label = item.first,
                                emoji = item.second,
                                onClick = { viewModel.castMedia("Video", item.first) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(viewModel.l("Music Tracks", "অডিও গান"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        val songs = listOf(
                            "Chill Focus Synth.mp3" to "🎵",
                            "Binaural Breathing Beeps" to "🎧",
                            "Rain Ambient Waves" to "🌧️",
                            "Bengali Folk Mix" to "🎼"
                        )
                        items(songs) { item ->
                            MediaCastChip(
                                label = item.first,
                                emoji = item.second,
                                onClick = { viewModel.castMedia("Audio", item.first) }
                            )
                        }
                    }
                }
            }
        }

        // TV App Launcher Shortcuts
        item {
            Text(
                text = viewModel.l("TV Application Shortcuts", "টিভি অ্যাপ সর্টকাটসমূহ"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = viewModel.l("Instantly open popular smart apps on your TV screen", "আপনার টিভিতে এক ক্লিকে জনপ্রিয় অ্যাপগুলো চালু করুন"),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf("YouTube", "Netflix", "Prime Video").forEach { app ->
                            Button(
                                onClick = { viewModel.launchAppShortCut(app) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when (app) {
                                        "YouTube" -> Color(0xFFE50914)
                                        "Netflix" -> Color(0xFF141414)
                                        else -> Color(0xFF00A8E1)
                                    }
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("launch_${app.lowercase()}")
                            ) {
                                Text(app, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf("Spotify", "Disney+", "Hulu").forEach { app ->
                            Button(
                                onClick = { viewModel.launchAppShortCut(app) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when (app) {
                                        "Spotify" -> Color(0xFF1DB954)
                                        "Disney+" -> Color(0xFF113CCF)
                                        else -> Color(0xFF3DBB3E)
                                    }
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("launch_${app.lowercase()}")
                            ) {
                                Text(app, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Find My Remotes & Device Status
        item {
            Text(
                text = viewModel.l("Quick Brand Helpers", "কুইক সার্ভিস ও হেল্পার্স"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Find My Remote Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.findConnectedRemote() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔊", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = viewModel.l("Find My Remote", "রিমোট খুঁজুন"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = viewModel.l("Play buzzer on device", "টিভি রিমোট সংকেত"),
                            fontSize = 9.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Find My Phone card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.findMyPhone() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📳", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = viewModel.l("Find My Phone", "ফোন খুঁজুন"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = viewModel.l("Vibrate phone max", "ফোন রিং করুন সর্বোচ্চ"),
                            fontSize = 9.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Manual Network IP Connection Dialog
    if (showIpDialog) {
        var ipInput by remember { mutableStateOf("192.168.1.100") }
        var deviceNameInput by remember { mutableStateOf("Living Room bravia") }
        var tvBrandInput by remember { mutableStateOf("Sony") }

        AlertDialog(
            onDismissRequest = { showIpDialog = false },
            title = { Text(viewModel.l("Manual Smart Connection", "ম্যানুয়াল টিভি সংযোগ")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = viewModel.l("Enter the IP address of your Smart TV to initiate link directly over your local Wi-Fi router network.", "আপনার локаল ওয়াই-ফাই রাউটার নেটওয়ার্কের মাধ্যমে সরাসরি লিঙ্ক করতে স্মার্ট টিভির আইপি এড্রেসটি দিন।"),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = deviceNameInput,
                        onValueChange = { deviceNameInput = it },
                        label = { Text(viewModel.l("Device Custom Name", "ডিভাইসের নাম")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ipInput,
                        onValueChange = { ipInput = it },
                        label = { Text("IP Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ip_address_input")
                    )
                    OutlinedTextField(
                        value = tvBrandInput,
                        onValueChange = { tvBrandInput = it },
                        label = { Text(viewModel.l("TV Hardware Brand", "টেলিভিশন ব্র্যান্ড")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveManualConnection(deviceNameInput, ipInput, tvBrandInput)
                        showIpDialog = false
                    },
                    modifier = Modifier.testTag("dialog_connect_confirm_btn")
                ) {
                    Text(viewModel.l("CONNECT", "সংযোগ করুন"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showIpDialog = false }) {
                    Text(viewModel.l("CANCEL", "বাতিল"))
                }
            }
        )
    }
}

@Composable
fun MediaCastChip(
    label: String,
    emoji: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .clickable { onClick() }
            .width(140.dp)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), MaterialTheme.shapes.small),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "Tap to Cast",
                fontSize = 8.sp,
                color = Color.Gray
            )
        }
    }
}
