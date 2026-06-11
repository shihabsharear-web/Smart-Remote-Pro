package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IrRemoteScreen(viewModel: MainViewModel) {
    val irBlasterAvailable by viewModel.irBlasterAvailable.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedIrBrand.collectAsStateWithLifecycle()
    val bdBrands = viewModel.bdIrBrands
    val globalBrands = viewModel.globalIrBrands
    val selectedProtocol by viewModel.selectedIrProtocol.collectAsStateWithLifecycle()
    val irTestPassed by viewModel.irTestPassed.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf("TV") } // "TV", "AC", "Fan", "Projector", "STB"
    var showSaveDialog by remember { mutableStateOf(false) }

    // Adaptive real-time state feedback for AC and Fan
    var acTemperature by remember { mutableStateOf(24) }
    var acMode by remember { mutableStateOf("Cool") } // "Cool", "Dry", "Heat", "Fan"
    var fanSpeed by remember { mutableStateOf(3) } // 1, 2, 3, 4, 5

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. IR Hardware Detection Alert Banner
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (irBlasterAvailable) Color(0xFF2E7D32).copy(alpha = 0.15f) else Color(0xFFE65100).copy(alpha = 0.15f)
            ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (irBlasterAvailable) "📡" else "⚠",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column {
                    Text(
                        text = if (irBlasterAvailable) viewModel.l("IR Blaster Detected", "ইনফ্রারেড ব্লাস্টার পাওয়া গেছে") else viewModel.l("No IR Blaster Hardware", "আইআর ব্লাস্টার সেন্সর অনুপস্থিত"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (irBlasterAvailable) Color(0xFF2E7D32) else Color(0xFFE65100)
                    )
                    Text(
                        text = if (irBlasterAvailable) {
                            viewModel.l("Universal code beam is active. Keep remote window unblocked.", "ইউনিভার্সাল কোড বিমিং সক্রিয়। সেন্সর উইন্ডো সামনে রাখুন।")
                        } else {
                            viewModel.l("Universal IR Code Beam Active. Utilizing software integration.", "ইউনিভার্সাল কোড বিমিং সক্রিয়। সফটওয়্যার ইন্টিগ্রেশন ব্যবস্থার মাধ্যমে নিয়ন্ত্রণ পাঠানো হচ্ছে।")
                        },
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // 2. Category selection chips
        Text(
            text = viewModel.l("Select Appliance Category:", "অ্যাপ্লায়েন্স ক্যাটাগরি সিলেক্ট করুন:"),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.Start)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val categories = listOf(
                "TV" to "📺 TV",
                "AC" to "❄ AC / Aircon",
                "Fan" to "🌀 Smart Fan",
                "Projector" to "📽 Projector",
                "STB" to "📻 Set-Top Box"
            )
            items(categories) { cat ->
                val isSel = selectedCategory == cat.first
                FilterChip(
                    selected = isSel,
                    onClick = { selectedCategory = cat.first },
                    label = { Text(cat.second) },
                    modifier = Modifier.testTag("chip_cat_${cat.first}")
                )
            }
        }

        // 3. Brand Picker Caravan
        Text(
            text = viewModel.l("Bangladeshi TV/AC Brands:", "বাংলাদেশী স্থানীয় ব্র্যান্ডসমূহ:"),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.Start)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(bdBrands) { brand ->
                val isSel = selectedBrand == brand
                Box(
                    modifier = Modifier
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.shapes.medium
                        )
                        .clickable { viewModel.setIrBrand(brand) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("brand_code_bd_$brand")
                ) {
                    Text(
                        text = brand,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = viewModel.l("International Brands:", "আন্তর্জাতিক ব্র্যান্ডসমূহ:"),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.Start)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(globalBrands) { brand ->
                val isSel = selectedBrand == brand
                Box(
                    modifier = Modifier
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.shapes.medium
                        )
                        .clickable { viewModel.setIrBrand(brand) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("brand_code_global_$brand")
                ) {
                    Text(
                        text = brand,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Signal API / Protocol Tuning Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = viewModel.l("Active IR Code Engine / API Protocol:", "সক্রিয় আইআর এপিআই প্রোটোকল:"),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = selectedProtocol,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val protocols = listOf("NEC (38 kHz)", "Sony SIRC (40 kHz)", "Samsung (38 kHz)", "RC5 (36 kHz)", "Panasonic (37 kHz)", "Universal Multi-Beam")
            items(protocols) { proto ->
                val isSel = selectedProtocol == proto
                Box(
                    modifier = Modifier
                        .background(
                            if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            MaterialTheme.shapes.small
                        )
                        .clickable { viewModel.setIrProtocol(proto) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = proto,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

        // 5. Interactive Verification & Code Testing Panel
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.l("⚡ Test Signal Code Blaster", "⚡ সিগন্যাল কোড যাচাইকরণ"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Box(
                        modifier = Modifier
                            .background(
                                if (irTestPassed) Color(0xFF2E7D32) else Color(0xFFC62828),
                                MaterialTheme.shapes.small
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (irTestPassed) viewModel.l("PASSED & UNLOCKED", "যাচাই সফল / আনলক") else viewModel.l("UNVERIFIED", "যাচাই সম্পন্ন হয়নি"),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                
                Text(
                    text = viewModel.l(
                        "Tap on these test triggers while pointing at your TV. Did it respond?",
                        "যন্ত্রের দিকে তাক করে নিচের টেস্ট বাটনগুলো চাপুন। সিগন্যালটি কি কাজ করছে?"
                    ),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.testIrCommand("POWER") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        modifier = Modifier.weight(1f).height(34.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power", modifier = Modifier.size(14.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(viewModel.l("POWER TEST", "পাওয়ার টেস্ট"), fontSize = 9.sp, color = Color.White)
                    }
                    
                    Button(
                        onClick = { viewModel.testIrCommand("VOL_UP") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f).height(34.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Vol+", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(viewModel.l("VOL+ TEST", "ভলিউম টেস্ট"), fontSize = 9.sp)
                    }
                    
                    Button(
                        onClick = { viewModel.testIrCommand("MUTE") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f).height(34.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.VolumeMute, contentDescription = "Mute", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(viewModel.l("MUTE TEST", "মিউট টেস্ট"), fontSize = 9.sp)
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.l("Does this template work?", "কোড টেমপ্লেটটি কি কাজ করছে?"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.confirmIrTestSuccess(false) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                            border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f)),
                            modifier = Modifier.height(28.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Failed", modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(viewModel.l("Fail (না)", "ফেল (না)"), fontSize = 9.sp)
                        }
                        
                        Button(
                            onClick = { viewModel.confirmIrTestSuccess(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.height(28.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Passed", modifier = Modifier.size(12.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(viewModel.l("Pass (হ্যাঁ)", "পাস (হ্যাঁ)"), fontSize = 9.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Save Custom Remote action row (Locked until pass flag is positive!)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "${selectedBrand ?: "Universal"} - $selectedCategory Remote",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            
            if (irTestPassed) {
                Button(
                    onClick = { showSaveDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier.testTag("save_custom_ir_remote_btn").height(32.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save remote", modifier = Modifier.size(14.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(viewModel.l("SAVE REMOTE", "রিমোট সেভ করুন"), fontSize = 9.sp, color = Color.White)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = viewModel.l("Verify code to save", "সংরক্ষণের আগে কোডটি পাস করুন"),
                        fontSize = 9.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 6. TAILORED DYNAMIC CONTROLS PANEL
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), MaterialTheme.shapes.large)
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), MaterialTheme.shapes.large)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (selectedCategory) {
                "TV" -> {
                    // Standard IR TV keycaps
                    Column(
                        verticalArrangement = Arrangement.SpaceAround,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IrRoundBtn(icon = Icons.Default.PowerSettingsNew, color = Color.Red, label = "Power") { viewModel.testIrCommand("POWER") }
                            IrRoundBtn(icon = Icons.Default.VolumeMute, label = "Mute") { viewModel.testIrCommand("MUTE") }
                            IrRoundBtn(icon = Icons.Default.Tv, label = "Source") { viewModel.testIrCommand("SOURCE") }
                        }

                        // Volume / Channel click test pads
                        Row(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Button(onClick = { viewModel.testIrCommand("VOL_UP") }) { Text("VOL +") }
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(onClick = { viewModel.testIrCommand("VOL_DOWN") }) { Text("VOL -") }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Button(onClick = { viewModel.testIrCommand("CH_UP") }) { Text("CH +") }
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(onClick = { viewModel.testIrCommand("CH_DOWN") }) { Text("CH -") }
                            }
                        }

                        // Fast play, pause, stop buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(0.8f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(onClick = { viewModel.testIrCommand("MEDIA_PREV") }) { Icon(Icons.Default.SkipPrevious, contentDescription = "Prev") }
                            IconButton(onClick = { viewModel.testIrCommand("MEDIA_PLAY") }) { Icon(Icons.Default.PlayArrow, contentDescription = "Play") }
                            IconButton(onClick = { viewModel.testIrCommand("MEDIA_STOP") }) { Icon(Icons.Default.Stop, contentDescription = "Stop") }
                            IconButton(onClick = { viewModel.testIrCommand("MEDIA_NEXT") }) { Icon(Icons.Default.SkipNext, contentDescription = "Next") }
                        }
                    }
                }

                "AC" -> {
                    // Splendid AC temp regulator and swing presets
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(viewModel.l("AIR CONDITIONER REGULATOR", "এয়ার কন্ডিশনার কন্ট্রোলার"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)

                        // Circular dynamic gauge temperature display
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = {
                                    if (acTemperature > 16) {
                                        viewModel.triggerVibration()
                                        acTemperature--
                                        viewModel.testIrCommand("TEMP_DOWN_TO_${acTemperature}")
                                    }
                                },
                                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease Temp")
                            }

                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 24.dp)
                                    .size(110.dp)
                                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$acTemperature°C",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = acMode.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (acTemperature < 30) {
                                        viewModel.triggerVibration()
                                        acTemperature++
                                        viewModel.testIrCommand("TEMP_UP_TO_${acTemperature}")
                                    }
                                },
                                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase Temp")
                            }
                        }

                        // Mode selectors row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Cool", "Dry", "Heat", "Fan").forEach { mode ->
                                val active = acMode == mode
                                Text(
                                    text = mode,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent, MaterialTheme.shapes.small)
                                        .clickable {
                                            viewModel.triggerVibration()
                                            acMode = mode
                                            viewModel.testIrCommand("MODE_$mode")
                                        }
                                        .padding(6.dp)
                                )
                            }
                        }

                        // Fans swing buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.testIrCommand("SWING_VERTICAL") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Vertical Swing", fontSize = 10.sp)
                            }
                            Button(
                                onClick = { viewModel.testIrCommand("SWING_HORIZONTAL") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Horizontal Swing", fontSize = 10.sp)
                            }
                        }
                    }
                }

                "Fan" -> {
                    // Smart fan regulator dials
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(viewModel.l("CEILING / INDOOR FAN DIALS", "ফ্যান গতিবেগ নিয়ন্ত্রক"), fontSize = 11.sp, color = Color.Gray)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(0, 1, 2, 3, 4, 5).forEach { speed ->
                                val active = fanSpeed == speed
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                        .clickable {
                                            viewModel.triggerVibration()
                                            fanSpeed = speed
                                            viewModel.testIrCommand("FAN_SPEED_$speed")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (speed == 0) "OFF" else "$speed",
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.testIrCommand("FAN_OSCILLATION") },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Text(viewModel.l("TOGGLE SWING / OSCILLATE", "দোলন সক্রিয়/নিষ্ক্রিয়"))
                        }
                    }
                }

                "Projector" -> {
                    // Focus Keystone Projector keys
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text("PROJECTOR HARDWARE ACCELERATION", fontSize = 11.sp, color = Color.Gray)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(onClick = { viewModel.testIrCommand("KEYSTONE_UP") }) { Text("Keystone ▲") }
                            Button(onClick = { viewModel.testIrCommand("KEYSTONE_DOWN") }) { Text("Keystone ▼") }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(onClick = { viewModel.testIrCommand("FOCUS_IN") }) { Text("Focus Near 🔍") }
                            Button(onClick = { viewModel.testIrCommand("FOCUS_OUT") }) { Text("Focus Far 🔎") }
                        }

                        Button(
                            onClick = { viewModel.testIrCommand("PROJECTOR_FREEZE") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.fillMaxWidth(0.7f)
                        ) {
                            Text("Freeze Screen Frame")
                        }
                    }
                }

                "STB" -> {
                    // Set-Top Box controls
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text("SET-TOP BOX CABLE CHANNELS", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(onClick = { viewModel.testIrCommand("STB_GUIDE") }) { Text("TV Guide") }
                            Button(onClick = { viewModel.testIrCommand("STB_INFO") }) { Text("Channel Info") }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(onClick = { viewModel.testIrCommand("STB_FAV") }) { Text("Favorite Ch") }
                            Button(onClick = { viewModel.testIrCommand("STB_AUDIO") }) { Text("Audio Track") }
                        }
                    }
                }
            }
        }
    }

    // Save Custom Remote config dialog
    if (showSaveDialog) {
        var remoteCustomName by remember { mutableStateOf("$selectedBrand $selectedCategory Control") }

        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(viewModel.l("Save Custom Remote", "কাস্টম রিমোট সেভ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = viewModel.l("You can save this customized brand IR code profile to your secure offline database of favorite remotes.", "আপনি আপনার পছন্দের রিমোটের সুরক্ষতি অফলাইন ডাটাবেজে এই কাস্টমাইজড আইআর কোড প্রোফাইলটি সেভ করতে পারেন।"),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = remoteCustomName,
                        onValueChange = { remoteCustomName = it },
                        label = { Text(viewModel.l("Remote Friendly Label", "রিমোটের নাম")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveIrCustomRemote(remoteCustomName, selectedCategory)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("dialog_save_remote_confirm")
                ) {
                    Text(viewModel.l("SAVE", "সংরক্ষণ"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(viewModel.l("CANCEL", "বাতিল"))
                }
            }
        )
    }
}

// Custom internal Spacing alignment extension
@Suppress("ModifierFactoryUnreferencedReceiver")
private fun Modifier.Companion.SpaceSpaceBy(dp: Int): Modifier = Modifier.padding(bottom = dp.dp)

@Composable
fun IrRoundBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    label: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                .testTag("ir_btn_${label.lowercase()}")
        ) {
            Icon(icon, contentDescription = label, tint = color)
        }
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
    }
}
