package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SmartRoutine
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiAndRoutinesScreen(viewModel: MainViewModel) {
    val aiHistory by viewModel.aiHistory.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val aiHelpText by viewModel.aiHelpText.collectAsStateWithLifecycle()

    val tvStorageUsage by viewModel.tvStorageUsage.collectAsStateWithLifecycle()
    val tvRamUsage by viewModel.tvRamUsage.collectAsStateWithLifecycle()
    val smartRoutines by viewModel.smartRoutines.collectAsStateWithLifecycle()

    var textInputState by remember { mutableStateOf("") }
    var showRoutineCreatorDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- 1. AI SMART ASSISTANT BANNER ---
        item {
            Text(
                text = "🎙️ " + viewModel.l("AI Voice & Remote Assistant", "এআই ভয়েস এসিস্ট্যান্ট"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text(
                        text = viewModel.l("Command your TV naturally using our Gemini AI-powered speech parsing engine.", "জেডআইএমএমআই এআই ইঞ্জিন দিয়ে যেকোনো ভয়েস নির্দেশে টিভি ও রুটিন নিয়ন্ত্রণ করুন।"),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Text Command Input Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = textInputState,
                            onValueChange = { textInputState = it },
                            placeholder = { Text(viewModel.l("Type voice cmd e.g. 'Mute TV'...", "ভয়েস প্রম্পট টাইপ করুন...")) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_assistant_input_text")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Mic/Send trigger button
                        FloatingActionButton(
                            onClick = {
                                if (textInputState.isNotEmpty()) {
                                    viewModel.sendAiVoiceTextCommand(textInputState)
                                    textInputState = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("send_ai_cmd_btn")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Assistant")
                        }
                    }

                    // AI Processing Loader
                    if (aiLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(viewModel.l("Analyzing speech syntax containing intents...", "প্রম্পট সেন্ট্যাক্স বিশ্লেষণ করা হচ্ছে..."), fontSize = 10.sp, color = Color.Gray)
                        }
                    }

                    // AI Prompt Feedback Message
                    AnimatedVisibility(visible = aiHelpText.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), MaterialTheme.shapes.small)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = viewModel.l("AI RESPONSE RESULT:", "এআই উত্তর ফলাফল:"),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = aiHelpText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                    // Suggested shortcuts list
                    Text(viewModel.l("Suggested Commands (Tap to execute):", "পরামর্শকৃত নির্দেশনা (ট্যাপ করুন):"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val suggestions = listOf(
                            "Turn Off TV" to "টিভি অফ করো",
                            "Open YouTube" to "ইউটিউব ওপেন করো",
                            "Mute TV" to "টিভি নিঃশব্দ করো",
                            "Launch Netflix" to "নেটফ্লিক্স চালাও",
                            "Set sleep timer 45m" to "স্লিপ টাইমার ৪৫ মিনিট করো"
                        )
                        suggestions.forEach { item ->
                            val textCmd = if (viewModel.language.value == "bn") item.second else item.first
                            Box(
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
                                    .clickable { viewModel.sendAiVoiceTextCommand(textCmd) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("ai_suggestion_${item.first.replace(" ", "_").lowercase()}")
                            ) {
                                Text(textCmd, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- 2. AUTOMATION & SMART ROUTINES ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚡ " + viewModel.l("Smart Automation Routines", "স্মার্ট অটোমেশন রুটিনসমূহ"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                TextButton(
                    onClick = { showRoutineCreatorDialog = true },
                    modifier = Modifier.testTag("open_routine_creator_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add routine", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(viewModel.l("NEW", "নতুন"))
                }
            }
        }

        if (smartRoutines.isEmpty()) {
            item {
                Text(
                    text = viewModel.l("No active routines. Creating one above to schedule custom triggers.", "কোনো রুটিন সংজ্ঞায়িত নেই। সংজ্ঞায়িত করতে নতুনে চাপুন।"),
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            }
        } else {
            items(smartRoutines) { routine ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_card_${routine.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            // Routine icon
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (routine.iconName) {
                                        "movie" -> Icons.Default.Movie
                                        "tv" -> Icons.Default.Tv
                                        "timer" -> Icons.Default.Timer
                                        "play_arrow" -> Icons.Default.PlayArrow
                                        else -> Icons.Default.Bolt
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(routine.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = viewModel.l("Trigger: ${routine.triggerTime}", "সময়কাল: ${routine.triggerTime}"),
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Instantly Execute Button
                            IconButton(
                                onClick = { viewModel.executeSmartRoutine(routine) },
                                modifier = Modifier.testTag("run_routine_btn_${routine.id}")
                            ) {
                                Icon(Icons.Default.PlayCircle, contentDescription = "Run", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            }
                            
                            // Delete Routine click
                            IconButton(onClick = { viewModel.deleteRoutine(routine.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // --- 3. TV MANAGEMENT CENTER ---
        item {
            Text(
                text = "🖥️ " + viewModel.l("TV Management Center", "টিভি ম্যানেজমেন্ট সেন্টার"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // RAM/ROM Gauge metrics visualizers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // RAM
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(viewModel.l("TV RAM Resource", "র‍্যাম ব্যবহার"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("${(tvRamUsage * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { tvRamUsage },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        }

                        // Storage
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(viewModel.l("TV Storage Space", "স্টোরেজ ব্যবহার"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("${(tvStorageUsage * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { tvStorageUsage },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        }
                    }

                    // Optimizer buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.performTvMemoryBoost() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1.2f).testTag("release_tv_ram_btn")
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = "Boost", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(viewModel. l("OPTIMIZE RAM", "মেমোরি বুস্ট"), fontSize = 10.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.performTvRestart() },
                            modifier = Modifier.weight(1f).testTag("reboot_tv_btn")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reboot", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(viewModel.l("REBOOT TV", "রিবুট টিভি"), fontSize = 10.sp)
                        }
                    }

                    // Static hardware metrics
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(viewModel.l("Firmware Version: BraviaOS v9.4.15-Pro", "ফার্মওয়্যার: BraviaOS v9.4.15-Pro"), fontSize = 10.sp, color = Color.Gray)
                        Text(viewModel.l("Local Subnet: 192.168.1.100 (WLAN)", "লোকাল আইপি: 192.168.1.100 (WLAN)"), fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }

    // New Routine Creator Dialog
    if (showRoutineCreatorDialog) {
        var routineName by remember { mutableStateOf("") }
        var routineTime by remember { mutableStateOf("Instant") }
        var routineType by remember { mutableStateOf("CINEMA_MODE") }

        AlertDialog(
            onDismissRequest = { showRoutineCreatorDialog = false },
            title = { Text(viewModel.l("Define Smart Routine", "স্মার্ট অটোমেশন রুটিন তৈরি করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(viewModel.l("Configure customized fast automation macro button for triggering multiple device behaviors.", "টিভির একাধিক সেটিংস অটোমেট করার জন্য কাস্টম ম্যাক্রো শর্টকাট বাটন তৈরি করুন।"), fontSize = 11.sp, color = Color.Gray)
                    
                    OutlinedTextField(
                        value = routineName,
                        onValueChange = { routineName = it },
                        label = { Text(viewModel.l("Routine Custom Name", "অটোমেশন রুটিনের নাম")) },
                        singleLine = true,
                        placeholder = { Text(viewModel.l("e.g. Bedtime Setup", "যেমন: ঘুমানোর প্রিসেট")) },
                        modifier = Modifier.fillMaxWidth().testTag("routine_name_textfield")
                    )

                    OutlinedTextField(
                        value = routineTime,
                        onValueChange = { routineTime = it },
                        label = { Text(viewModel.l("Time Trigger / Duration", "অনুষ্ঠানের সময়সূচী")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(viewModel.l("Select Macro Preset Behavior:", "ম্যাক্রো প্রিসেট অ্যাকশন বাছাই করুন:"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    
                    // Simple radio columns
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { routineType = "CINEMA_MODE" }) {
                            RadioButton(selected = routineType == "CINEMA_MODE", onClick = { routineType = "CINEMA_MODE" })
                            Text(viewModel.l("Cinema Optimal Mode (Set vol 35)", "সিনেমা মোড (ভলিউম ৩৫)"), fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { routineType = "ONE_TAP_NETFLIX" }) {
                            RadioButton(selected = routineType == "ONE_TAP_NETFLIX", onClick = { routineType = "ONE_TAP_NETFLIX" })
                            Text(viewModel.l("One-Tap Netflix launch", "ওয়ান-ট্যাপ নেটফ্লিক্স লঞ্চ"), fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { routineType = "SLEEP_TIMER" }) {
                            RadioButton(selected = routineType == "SLEEP_TIMER", onClick = { routineType = "SLEEP_TIMER" })
                            Text(viewModel.l("Sleep Timer Shutdown (45 mins)", "স্লিপ টাইমার বন্ধকরণ (৪৫ মিনিট)"), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (routineName.isNotEmpty()) {
                            viewModel.addNewRoutine(routineName, routineTime, routineType)
                            showRoutineCreatorDialog = false
                        } else {
                            viewModel.showToast(viewModel.l("Name cannot be empty", "নাম খালি রাখা যাবে না"))
                        }
                    },
                    modifier = Modifier.testTag("submit_routine_confirm_btn")
                ) {
                    Text(viewModel.l("CREATE ROUTINE", "তৈরি করুন"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRoutineCreatorDialog = false }) {
                    Text(viewModel.l("CANCEL", "বাতিল"))
                }
            }
        )
    }
}
