package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    isBengali: Boolean,
    onFinished: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    val pages = listOf(
        OnboardingPageData(
            titleEn = "Universal Controller",
            titleBn = "ইউনিভার্সাল রিমোট",
            descEn = "Control any Smart TV over Wi-Fi and legacy home appliances using the IR (Infrared) Blaster of your device.",
            descBn = "আপনার ডিভাইসের ওয়াই-ফাই এবং আইআর ব্লাস্টার ব্যবহার করে যেকোনো স্মার্ট টিভি ও ক্যাটাগরির হোম অ্যাপ্লায়েন্স সহজে নিয়ন্ত্রণ করুন।",
            emoji = "📺"
        ),
        OnboardingPageData(
            titleEn = "AI Voice Assistant & Cast",
            titleBn = "এআই ভয়েস অ্যাসিস্ট্যান্ট",
            descEn = "Cast local media files directly to your TV screens and trigger custom commands using our Gemini AI voice engine.",
            descBn = "জেডআইডিআইএমআই এআই ইঞ্জিনের সাহায্যে ভয়েস কমান্ড দিয়ে মিডিয়া এবং স্ক্রিন সরাসরি টিভিতে কাস্ট এবং প্লে করুন।",
            emoji = "🎙️"
        ),
        OnboardingPageData(
            titleEn = "Permissions Required",
            titleBn = "প্রয়োজনীয় পারমিশন",
            descEn = "Please grant local network scanning, Camera (for pairing scan), and IR Blaster permissions to unlock the full remote suite.",
            descBn = "সর্বোচ্চ অভিজ্ঞতার জন্য লোকাল নেটওয়ার্ক স্ক্যান, ক্যামেরা (কিউআর কোড স্ক্যান) এবং ইনফ্লারেড ব্ল্যাক পারমিশন মঞ্জুর করুন।",
            emoji = "🛡️"
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Top skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("skip_onboarding_btn")
                ) {
                    Text(
                        text = if (isBengali) "এড়িয়ে যান" else "SKIP",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Central Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val data = pages[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                Math.min(24.dp.value, 32.dp.value).dp.let { CircleShape }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = data.emoji, fontSize = 64.sp)
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = if (isBengali) data.titleBn else data.titleEn,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isBengali) data.descBn else data.descEn,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    if (page == 2) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBengali) "সুরক্ষিত অফলাইন ডেটা স্টোর" else "Secured Offline Database",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Bottom Navigation indicators and Next button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Page Indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(height = 8.dp, width = if (active) 24.dp else 8.dp)
                                .background(
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                // Next Button
                Button(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onFinished()
                        }
                    },
                    modifier = Modifier
                        .testTag("onboarding_next_btn")
                        .height(48.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = if (pagerState.currentPage == 2) {
                            if (isBengali) "শুরু করুন" else "GET STARTED"
                        } else {
                            if (isBengali) "পরবর্তী" else "NEXT"
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next"
                    )
                }
            }
        }
    }
}

data class OnboardingPageData(
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val emoji: String
)
