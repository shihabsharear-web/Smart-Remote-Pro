package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.MainViewModel

@Composable
fun PinLockScreen(
    viewModel: MainViewModel,
    onSuccessUnlock: () -> Unit
) {
    var pinValueText by remember { mutableStateOf("") }
    var pinErrorHighlight by remember { mutableStateOf(false) }

    val isBn = viewModel.language.collectAsStateWithLifecycle().value == "bn"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔏", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isBn) "স্মার্ট রিমোট প্রো লক" else "Smart Remote Pro Secured",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isBn) "রিমোট প্যানেল খুলতে পিন কোড দিন" else "Enter 4-Digit Security PIN to Unlock Grid",
                fontSize = 12.sp,
                color = if (pinErrorHighlight) MaterialTheme.colorScheme.error else Color.Gray,
                fontWeight = if (pinErrorHighlight) FontWeight.Bold else FontWeight.Normal
            )
        }

        // Animated dots indicator representing entered digits
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 24.dp)
        ) {
            repeat(4) { idx ->
                val entered = idx < pinValueText.length
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = if (entered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape
                        )
                )
            }
        }

        // Numeric Keypad Grid
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "◀")
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(keys) { cell ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1.2f)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .clickable {
                                viewModel.triggerVibration()
                                when (cell) {
                                    "C" -> {
                                        pinValueText = ""
                                        pinErrorHighlight = false
                                    }
                                    "◀" -> {
                                        if (pinValueText.isNotEmpty()) {
                                            pinValueText = pinValueText.dropLast(1)
                                        }
                                        pinErrorHighlight = false
                                    }
                                    else -> {
                                        if (pinValueText.length < 4) {
                                            pinValueText += cell
                                        }
                                        // Auto audit pin on completing 4 digits
                                        if (pinValueText.length == 4) {
                                            if (viewModel.unlockApp(pinValueText)) {
                                                onSuccessUnlock()
                                            } else {
                                                viewModel.showToast(if (isBn) "ভুল পিন কোড! আবার ট্রাই করুন।" else "Incorrect security code!")
                                                pinValueText = ""
                                                pinErrorHighlight = true
                                            }
                                        }
                                    }
                                }
                            }
                            .testTag("keypad_$cell"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (cell == "◀") {
                            Icon(Icons.Default.Backspace, contentDescription = "backspace", modifier = Modifier.size(18.dp))
                        } else {
                            Text(
                                text = cell,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
