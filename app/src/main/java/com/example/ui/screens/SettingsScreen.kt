package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val themeType by viewModel.theme.collectAsStateWithLifecycle()
    val isBengali = viewModel.language.collectAsStateWithLifecycle().value == "bn"
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()

    val pinCode by viewModel.pinCode.collectAsStateWithLifecycle()
    val isFingerprintEnabled by viewModel.isFingerprintEnabled.collectAsStateWithLifecycle()
    val isChildLockEnabled by viewModel.isChildLockEnabled.collectAsStateWithLifecycle()
    val isSoundEnabled by viewModel.isSoundEnabled.collectAsStateWithLifecycle()
    val isHapticEnabled by viewModel.isHapticEnabled.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    var enteredPinText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- PREMIUM UPGRADE BANNER ---
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isPremium) MaterialTheme.colorScheme.primaryContainer else Color(0xFFFFB300).copy(alpha = 0.15f)
                ),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPremium) "🏅 Smart Remote Pro Premium" else "⭐ UPGRADE TO PRO",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = if (isPremium) MaterialTheme.colorScheme.primary else Color(0xFFE65100)
                        )
                        Box(
                            modifier = Modifier
                                .background(if (isPremium) MaterialTheme.colorScheme.primary else Color(0xFFE65100), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isPremium) "ACTIVE" else "SALE",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isPremium) {
                            viewModel.l("Thank you! You have safely unlocked custom AMOLED themes, advanced automations, and ad-free browsing.", "আপনাকে ধন্যবাদ! আপনার প্রো মেম্বারশিপ সক্রিয় করার মাধ্যমে এড-ফ্রি ও অ্যামোলেড থিম আনলক হয়েছে।")
                        } else {
                            viewModel.l("Get ultimate full access including completely ad-free triggers, AMOLED themes, unlimited devices, and unlimited AI voice commands.", "এডমোব এড অপসারণ করুন, আনলিমিটেড এআই ভয়েস কমান্ড এবং সুপার চার্জড অ্যামোলেড ডার্ক থিম আনলক করুন ওয়ান-টাইম পার্চেজে।")
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.triggerVibration()
                            viewModel.settingsManager.setPremium(!isPremium)
                            viewModel.showToast(if (!isPremium) viewModel.l("Premium subscription unlocked!", "প্রিমিয়াম সংস্করণ সফলভাবে আনলক করা হয়েছে!") else viewModel.l("Premium subscription deactivated", "প্রিমিয়াম সাবস্ক্রিপশন নিষ্ক্রিয় করা হয়েছে"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPremium) MaterialTheme.colorScheme.error else Color(0xFFFF9100)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("premium_purchase_toggle_btn")
                    ) {
                        Text(
                            text = if (isPremium) viewModel.l("CANCEL PRO (RESTORE ADMOB)", "প্রো ক্যান্সেল করুন (বিজ্ঞাপন ফিরিয়ে আনুন)") else viewModel.l("UNLOCK PREMIUM PRO - $4.99", "প্রিমিয়াম প্রো আনলক করুন"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // --- THEME OPTIONS ---
        item {
            Text(
                text = "🎨 " + viewModel.l("App Theme Selection", "অ্যাপ থিম নির্বাচন"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val themes = listOf(
                        "dark" to viewModel.l("Sleek Carbon (Dark)", "কার্বন ডার্ক"),
                        "light" to viewModel.l("Elegant Snow (Light)", "স্নো লাইট"),
                        "amoled" to viewModel.l("Deep AMOLED Black (Pro)", "অ্যামোলেড ব্ল্যাক"),
                        "accessibility_hc" to viewModel.l("Large Accessibility Mode", "অ্যাক্সেসিবিলিটি মুড")
                    )
                    themes.forEach { item ->
                        val isSel = themeType == item.first
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (item.first == "amoled" && !isPremium) {
                                        viewModel.showToast(viewModel.l("Premium access required for AMOLED theme!", "অ্যামোলেড ব্ল্যাক থিম আনলক করতে অনুগ্রহ করে প্রিমিয়াম সাবস্ক্রাইব করুন।"))
                                    } else {
                                        viewModel.settingsManager.setTheme(item.first)
                                    }
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = isSel,
                                onClick = {
                                    if (item.first == "amoled" && !isPremium) {
                                        viewModel.showToast(viewModel.l("Premium access required for AMOLED theme!", "অ্যামোলেড ব্ল্যাক থিম আনলক করতে অনুগ্রহ করে প্রিমিয়াম সাবস্ক্রাইব করুন।"))
                                    } else {
                                        viewModel.settingsManager.setTheme(item.first)
                                    }
                                },
                                modifier = Modifier.testTag("radio_theme_${item.first}")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.second, fontSize = 13.sp)
                            if (item.first == "amoled" && !isPremium) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("⭐ PRO", color = Color(0xFFFF9100), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- LOCALIZATION / LANGUAGE SWITCHER ---
        item {
            Text(
                text = "🌐 " + viewModel.l("Language Settings", "ভাষা পরিবর্তন"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // English Button
                    Button(
                        onClick = { viewModel.settingsManager.setLanguage("en") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isBengali) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("set_lang_en_btn")
                    ) {
                        Text("English", color = if (!isBengali) Color.White else MaterialTheme.colorScheme.onSurface)
                    }

                    // Bengali Button
                    Button(
                        onClick = { viewModel.settingsManager.setLanguage("bn") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBengali) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("set_lang_bn_btn")
                    ) {
                        Text("বাংলা (Bengali)", color = if (isBengali) Color.White else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // --- LOCK SCREEN SECURITY ---
        item {
            Text(
                text = "🛡️ " + viewModel.l("Device Security", "নিরাপত্তা ও চাইল্ড লক"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // PIN lock Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(viewModel.l("Application PIN Protection", "পিন প্রোটেকশন লক"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                text = if (pinCode.isNotEmpty()) viewModel.l("Protected: **** (Click to disable/change)", "সুরক্ষিত ও সক্রিয় রয়েছে") 
                                       else viewModel.l("Disabled (Require PIN on app start)", "অ্যাপ স্টার্ট করার জন্য পিন দিন"),
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }

                        Button(
                            onClick = { showPinDialog = true },
                            modifier = Modifier.testTag("open_pin_config_dialog_btn")
                        ) {
                            Text(
                                text = if (pinCode.isNotEmpty()) viewModel.l("MODIFY", "পরিবর্তন") else viewModel.l("ENABLE", "সক্রিয়"),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                    // Child Lock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(viewModel.l("Smart TV Child Lock", "টেলিভিশন চাইল্ড লক"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(viewModel.l("Prevent kids from clicking remote during standby", "স্ট্যান্ডবাই এর সময় কচি হাত থেকে বোতাম লক করুন"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isChildLockEnabled,
                            onCheckedChange = { viewModel.settingsManager.setChildLockEnabled(it) },
                            modifier = Modifier.testTag("child_lock_switch")
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                    // Fingerprint Touch Auth
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(viewModel.l("Fingerprint Biometric Unlock", "বায়োমেট্রিক স্ক্রিন লক"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(viewModel.l("Enable authentication using mobile scanner", "মোবাইল ফিঙ্গারপ্রিন্ট দিয়ে লক খুলুন"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isFingerprintEnabled,
                            onCheckedChange = { viewModel.settingsManager.setFingerprintEnabled(it) },
                            modifier = Modifier.testTag("fingerprint_lock_switch")
                        )
                    }
                }
            }
        }

        // --- CUES AND USER FEEDBACKS ---
        item {
            Text(
                text = "🔊 " + viewModel.l("Sound & Haptics Feedback", "সাউন্ড ও হ্যাপটিক্স ফিডব্যাক"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Sound Click
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(viewModel.l("Remote Click Audio Beep", "রিমোট ক্লিকের অডিও বিপ"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(viewModel.l("Play subtle chime sound on button presses", "বাটন প্রেস করার সময় মৃদু বিপ শব্দ করবে"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isSoundEnabled,
                            onCheckedChange = { viewModel.settingsManager.setSoundEnabled(it) },
                            modifier = Modifier.testTag("sound_feedback_switch")
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                    // Vibrator feedback
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(viewModel.l("Haptic Vibrate Feedback", "হ্যাপটিক কম্পন স্পর্শ অনুভূতি"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(viewModel.l("Vibrate phone lightly on button clicks", "বাটন ট্যাপ করার সময় ফোন হালকা কম্পিত করবে"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isHapticEnabled,
                            onCheckedChange = { viewModel.settingsManager.setHapticEnabled(it) },
                            modifier = Modifier.testTag("haptic_feedback_switch")
                        )
                    }
                }
            }
        }

        // --- SMART REMOTE CONFIGURATION PRO-TIP HELPER ---
        if (!isPremium) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = viewModel.l("💡 PRO-TIP: OPTIMIZE CONNECTION DENSITY", "💡 প্রো-টিপ: সংযোগ ও ব্যাটারি অপ্টিমাইজড রাখুন"),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = viewModel.l(
                                "Ensure your phone is connected to the same local Wi-Fi router (5GHz band preferred) for seamless 0ms IR/WIFI signaling and ultra-low battery drain.",
                                "সেরা পারফরম্যান্স ও সর্বনিম্ন ব্যাটারি খরচে ০-মিলিসেকেন্ড ল্যাগে রিমোট সিগন্যাল পাঠাতে আপনার ফোন ও স্মার্ট টিভি একই ওয়াই-ফাই সংস্করণে রাখুন।"
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // --- PLATFORM RATINGS & UTILITY LINKS ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = viewModel.l("Smart Remote Pro v1.4.15", "স্মার্ট রিমোট প্রো v1.4.15"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = "⭐ Rate App",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { viewModel.showToast(viewModel.l("Thank you for voting 5 stars!", "মতামত ভোট দেবার জন্য ধন্যবাদ!")) }
                        )
                        Text(
                            text = "📬 Support Staff",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { viewModel.showToast(viewModel.l("Connecting with support helpdesk...", "সাপোর্ট স্টাফ সংযোগ করা হচ্ছে...")) }
                        )
                        Text(
                            text = "🔒 Privacy Shield",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { viewModel.showToast(viewModel.l("Privacy manifest loaded.", "পলিসি ডকুমেন্ট লোড করা হয়েছে।")) }
                        )
                    }
                }
            }
        }
    }

    // Lock PIN Config dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = {
                Text(
                    text = if (pinCode.isNotEmpty()) viewModel.l("Modify / Disable PIN Lock", "পিন লক পরিবর্তন/বন্ধ করুন") 
                           else viewModel.l("Create Keypad PIN Lock", "নতুন পিন লক দিন")
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = viewModel.l("Set a 4-digit code. Every time you open 'Smart Remote Pro', this credential will secure your layout from children's access.", "৪ সংখ্যার একটি পিন প্রিসেট করুন। প্রতিবার অ্যাপ ওপেন করার সময় এটি লেয়াউটকে বাচ্চার স্পর্শ থেকে সুরক্ষিত রাখবে।"),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = enteredPinText,
                        onValueChange = { if (it.length <= 4) enteredPinText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("4-digit PIN Code") },
                        singleLine = true,
                        placeholder = { Text("e.g. 1234") },
                        modifier = Modifier.fillMaxWidth().testTag("pin_code_input_field")
                    )
                    
                    if (pinCode.isNotEmpty()) {
                        Button(
                            onClick = {
                                viewModel.setPin("")
                                enteredPinText = ""
                                showPinDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                        ) {
                            Text(viewModel.l("DISABLE PIN SECURITY ACCESS", "পিন লক বন্ধ করুন"))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (enteredPinText.length == 4) {
                            viewModel.setPin(enteredPinText)
                            enteredPinText = ""
                            showPinDialog = false
                        } else {
                            viewModel.showToast(viewModel.l("PIN must be exactly 4 digits", "পিন ৪ ডিজিটের হতে হবে"))
                        }
                    },
                    modifier = Modifier.testTag("save_pin_btn")
                ) {
                    Text(viewModel.l("CONFIRM PIN", "নিশ্চিত করুন"))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    enteredPinText = ""
                    showPinDialog = false
                }) {
                    Text(viewModel.l("CANCEL", "বাতিল"))
                }
            }
        )
    }
}
