package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoMutedText
import com.example.ui.theme.SyncGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SalonChatBotAssistant(
    viewModel: SalonViewModel,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var isExpanded by remember { mutableStateOf(true) }
    var typedText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    // Auto Call Simulator States
    var showCallSimulator by remember { mutableStateOf(false) }
    var isCallConnected by remember { mutableStateOf(false) }
    var callMessageIndex by remember { mutableStateOf(0) }
    var showCallSelectionDialog by remember { mutableStateOf(false) }

    // Initialize Local TextToSpeech (TTS) Engine
    var tts by remember { mutableStateOf<android.speech.tts.TextToSpeech?>(null) }
    DisposableEffect(context) {
        var speech: android.speech.tts.TextToSpeech? = null
        speech = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                val result = speech?.setLanguage(java.util.Locale("bn", "BD"))
                if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                    speech?.setLanguage(java.util.Locale.US)
                }
            }
        }
        tts = speech
        onDispose {
            speech?.stop()
            speech?.shutdown()
        }
    }

    val speakText = { text: String ->
        val cleanText = text
            .replace("**", "")
            .replace("📍", "")
            .replace("🚂", "")
            .replace("🕌", "")
            .replace("📞", "")
            .replace("✂️", "")
            .replace("🗺️", "")
            .replace("😊", "")
            .replace("📢", "")
            .replace("🗣️", "")
            .replace("🔔", "")
            .replace("📵", "")
            .replace("★", "")
            .replace("•", "")
            .replace("৳", "টাকা")
            .replace("/-", " টাকা")
        tts?.speak(cleanText, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, null)
    }

    // Collect persisted messages and call logs from Room Database
    val dbMessages by viewModel.chatBotMessagesStream.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogsStream.collectAsStateWithLifecycle()

    // Seeds initial welcome message automatically in database if it is empty
    LaunchedEffect(dbMessages.size) {
        if (dbMessages.isEmpty()) {
            viewModel.sendChatBotMessage(
                sender = "bot",
                text = "স্বাগতম! ✂️ আমি সুমন সেলুন লোকাল এআই সাহায্যকারী ও গাইড। বীরভূম জেলার নলহাটি কয়থা বড় মসজিদ পাড়ায় (Koytha Boro Mosjid Para) আমাদের সেলুনটির সঠিক রাস্তা খুঁজছেন?\n\nআপনি বীরভূমের যেখান থেকেই আসুন না কেন, নিচের রুটগুলো টাচ করে বা প্রশ্ন টাইপ করে সঠিক রাস্তা ও অফারের তালিকা জেনে নিন!"
            )
        }
    }

    // Function to handle selected action
    val handleSelection = { query: String ->
        viewModel.sendChatBotMessage(sender = "user", text = query)
        isTyping = true
        coroutineScope.launch {
            delay(150)
            scrollState.animateScrollTo(scrollState.maxValue)
            
            delay(1000)
            isTyping = false
            val response = getBotResponse(query)
            viewModel.sendChatBotMessage(sender = "bot", text = response)
            
            // Automatically speak bot's reply
            speakText(response)
            
            delay(150)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // Call Selection Modal (Real call vs local simulation)
    if (showCallSelectionDialog) {
        AlertDialog(
            onDismissRequest = { showCallSelectionDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.PhoneInTalk,
                    contentDescription = null,
                    tint = BentoPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "কল টাইপ নির্বাচন করুন",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "আপনি কি সরাসরি সুমন ভাইয়ের আসল মোবাইলে (+91 89679 06509) কল করতে চান, নাকি এআই ভয়েস কল গাইড শুনতে চান?",
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    color = BentoMutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCallSelectionDialog = false
                        try {
                            val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918967906509"))
                            context.startActivity(callIntent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "ফোন ডায়াল করা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("সরাসরি কল (Real Call)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showCallSelectionDialog = false
                        showCallSimulator = true
                        isCallConnected = false
                        callMessageIndex = 0
                    },
                    border = BorderStroke(1.2.dp, BentoPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ভয়েস গাইড টেস্ট (Simulator)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("salon_chatbot_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.5.dp, Color(0xFFECEFF1))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isExpanded = !isExpanded 
                    }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(BentoPrimary, Color(0xFF003333))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(SyncGreen)
                                .border(1.5.dp, BentoPrimary, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "সুমন সেলুন এআই গাইড (Robot)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "কয়থা বড় মসজিদ পাড়া • ডিরেকশন ও সাহায্যকারী",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (showCallSimulator) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                                .border(2.dp, Color(0xFF34D399), RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "লাইভ ভয়েস কল অ্যাসিস্ট্যান্ট",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF34D399).copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isCallConnected) "CONNECTED" else "CALLING...",
                                            color = Color(0xFF34D399),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.1f))
                                            .border(1.5.dp, if (isCallConnected) Color(0xFF34D399) else Color(0xFFFF9800), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📞", fontSize = 28.sp)
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = "মালিক: সুমন ভাই (Sumon Salon Owner)",
                                        color = Color.White,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = if (isCallConnected) "লাইভ রুট ভয়েস সহকারী" else "কলিং... রিং হচ্ছে",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 11.5.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(vertical = 10.dp)
                                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (callMessageIndex) {
                                            0 -> "🔔 মালিক সুমনের ফোনে রিং হচ্ছে... রিসিভ বাটনে প্রেস করুন!"
                                            1 -> "🗣️ \"স্বাগতম! আমি সুমন সেলুন অটো-টেলিফোন ভয়েস সাহায্যকারীতে আপনাকে স্বাগত জানাচ্ছি।\""
                                            2 -> "🗣️ \"আমাদের সেলুনটি বীরভূম জেলার নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়া (Boro Mosjid Para, Koytha) মোড়েই অবস্থিত।\""
                                            3 -> "🗣️ \"স্টেশন বা বাসস্ট্যান্ড থেকে বের হয়ে যেকোনো টোটো চেপে বলুন কয়থা বড় মসজিদ পাড়া যাব। ২ মিনিটে নামিয়ে দেবে!\""
                                            4 -> "🗣️ \"চ্যাটবক্সে আপনি যেকোনো প্রশ্নও জিজ্ঞেস করতে পারেন! ধন্যবাদ।\""
                                            else -> "📵 line disconnected..."
                                        },
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 17.sp
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!isCallConnected) {
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                isCallConnected = true
                                                callMessageIndex = 1
                                                speakText("স্বাগতম! আমি সুমন সেলুন অটো-টেলিফোন ভয়েস সাহায্যকারীতে আপনাকে স্বাগত জানাচ্ছি।")
                                                viewModel.addCallLog(callerName = "সুমন সেলুন (AI)", status = "Answered")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("রিসিভ করুন 📞", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                    } else {
                                        if (callMessageIndex in 1..4) {
                                            Button(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    callMessageIndex++
                                                    val msg = when (callMessageIndex) {
                                                        2 -> "আমাদের সেলুনটি বীরভূম জেলার নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়া মোড়েই অবস্থিত।"
                                                        3 -> "স্টেশন বা বাসস্ট্যান্ড থেকে বের হয়ে যেকোনো টোটো চেপে বলুন কয়থা বড় মসজিদ পাড়া যাব। ২ মিনিটে নামিয়ে দেবে!"
                                                        4 -> "চ্যাটবক্সে আপনি যেকোনো প্রশ্নও জিজ্ঞেস করতে পারেন! ধন্যবাদ।"
                                                        else -> "লাইন কেটে গেছে..."
                                                    }
                                                    speakText(msg)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            ) {
                                                Text("পরবর্তী বাক্য ➔", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            showCallSimulator = false
                                            tts?.stop()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(if (isCallConnected) "কেটে দিন 📵" else "বাতিল ✖", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
                                .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showCallSelectionDialog = true
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34D399).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "📞 সুমন ভাই অটো-ভয়েস কল সহকারী",
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "সরাসরি ফোন দিন বা এআই ভয়েস ম্যাপ গাইড শুনুন!",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF34D399))
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "কল করুন ☎️",
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 240.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(18.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            dbMessages.forEach { msg ->
                                val isUser = msg.sender == "user"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    if (!isUser) {
                                        Box(
                                            modifier = Modifier
                                                .padding(end = 6.dp)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(BentoPrimary.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SmartToy,
                                                contentDescription = null,
                                                tint = BentoPrimary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        color = if (isUser) BentoPrimary else Color.White,
                                        contentColor = if (isUser) Color.White else BentoTextDark,
                                        shape = RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isUser) 14.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 14.dp
                                        ),
                                        border = if (isUser) null else BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.widthIn(max = 260.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = msg.text,
                                                fontSize = 13.5.sp,
                                                lineHeight = 18.sp,
                                                fontWeight = if (isUser) FontWeight.Medium else FontWeight.Normal
                                            )
                                            if (!isUser) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            speakText(msg.text)
                                                        },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.VolumeUp,
                                                            contentDescription = "Speak text",
                                                            tint = BentoPrimary,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "শুনুন 🗣️ (Voice)",
                                                        fontSize = 10.sp,
                                                        color = BentoPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            speakText(msg.text)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (isTyping) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(BentoPrimary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SmartToy,
                                            contentDescription = null,
                                            tint = BentoPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }

                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.padding(4.dp)
                                    ) {
                                        Text(
                                            text = "উত্তর লিখছে... ✍️",
                                            fontSize = 11.5.sp,
                                            color = BentoMutedText,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (callLogs.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("call_logs_card"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📁 ভয়েস কল রেকর্ড ডেটাবেস লগ:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BentoPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(SyncGreen.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "AUTO-SAVED",
                                            color = SyncGreen,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                callLogs.take(3).forEach { log ->
                                    val logTimeString = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "📞",
                                                fontSize = 10.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${log.callerName}: ${log.status}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF334155),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Text(
                                            text = logTimeString,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    InteractiveRoadmap(onSelectDirection = { query ->
                        handleSelection(query)
                    })

                    Spacer(modifier = Modifier.height(14.dp))

                    val chips = listOf(
                        "📍 সঠিক ঠিকানা" to "📍 সেলুনের একদম সঠিক ঠিকানা কী?",
                        "🚂 নলহাটি স্টেশন" to "🚂 নলহাটি জংশন স্টেশন থেকে কীভাবে আসবো?",
                        "🚌 বাসস্ট্যান্ড" to "🚌 নলহাটি বাসস্ট্যান্ড থেকে সহজ রাস্তা?",
                        "🕌 বড় মসজিদ ও কয়থা" to "🕌 বড় মসজিদ পাড়া বা মেয়াপাড়া থেকে কোন দিকে?",
                        "📞 সুমনের নাম্বার" to "📞 সুমন ভাইয়ের সাথে কীভাবে যোগাযোগ করবো?",
                        "✂️ সার্ভিস তালিকা" to "✂️ কোন কোন সার্ভিসের দাম কত?"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.clearChatBotHistory()
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFFEF4444)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "🧹 হিস্ট্রি মুছুন",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        chips.forEach { (label, query) ->
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (label == "📞 সুমনের নাম্বার") {
                                        showCallSelectionDialog = true
                                    } else {
                                        handleSelection(query)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, BentoPrimary.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = BentoPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = typedText,
                            onValueChange = { typedText = it },
                            placeholder = { Text("কয়থা বড় মসজিদ থেকে রাস্তা কী?...", fontSize = 13.sp, color = BentoMutedText.copy(alpha = 0.6f)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.5.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = Color(0xFFCFD8DC),
                                focusedContainerColor = Color(0xFFFAFBFB),
                                unfocusedContainerColor = Color(0xFFFAFBFB)
                            )
                        )

                        IconButton(
                            onClick = {
                                if (typedText.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val query = typedText.trim()
                                    typedText = ""
                                    handleSelection(query)
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BentoPrimary),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send Message",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getBotResponse(input: String): String {
    val text = input.lowercase()
    return when {
        text.contains("station") || text.contains("স্টেশন") || text.contains("train") || text.contains("rail") -> {
            "🚂 **নলহাটি জংশন স্টেশন (Nalhati Jn) থেকে সহজ গাইড:**\n\n" +
            "১. নলহাটি জংশন স্টেশন থেকে বের হয়ে বাম দিকের অটো বা টোটো (Toto) স্ট্যান্ডে যান।\n" +
            "২. চালককে বলুন **কয়থা রোড, বড় মসজিদ পাড়া (Boro Mosjid Para, Koytha)** যাবেন। প্রতিটি টোটোর ভাড়া মাত্র ১০-১৫ টাকা লাগবে।\n" +
            "৩. স্টেশন থেকে রোডম্যাপ পথটি হলো ১.৫ কিমি (সময় লাগবে মাত্র ৪-৫ মিনিট)।\n\n" +
            "📍 দোকানটি কয়থা বড় মসজিদ পাড়া মোড়ের ঠিক মেইন রোডের উপর অবস্থিত!"
        }
        text.contains("bus") || text.contains("বাস") || text.contains("stand") || text.contains("স্ট্যান্ড") -> {
            "🚌 **নলহাটি বাসস্ট্যান্ড থেকে সোজা গাইড:**\n\n" +
            "নলহাটি বাসস্ট্যান্ড থেকে আপনি সোজা মেইন রোড তথা কয়থা রোডের দিকে হেঁটে আসলে মাত্র ৭-৮ মিনিট সময় লাগবে। আর যদি টোটো (Toto) নেন, তবে মাত্র ৩ মিনিটে পৌঁছে যাবেন। আমাদের সুমন সেলুনটি কয়থা বড় মসজিদ ও মেয়াপাড়া মোড়ের একদম সংযোগস্থলে বড় রাস্তার পাশেই অবস্থিত!"
        }
        text.contains("masjid") || text.contains("mosjid") || text.contains("মসজিদ") || text.contains("meyapara") || text.contains("meya") || text.contains("মেয়া") || text.contains("para") || text.contains("পাড়া") || text.contains("koytha") || text.contains("কয়থা") -> {
            "🕌 **কয়থা বড় মসজিদ পাড়া ও মেয়াপাড়া মোড় ল্যান্ডমার্ক:**\n\n" +
            "লাল সুসজ্জিত বিলবোর্ড করা 'সুমন সেলুন' টি ঠিক কয়থা বড় মসজিদ পাড়া রোডেই অবস্থিত! মেয়াপাড়া মোড় বা সুপ্রসিদ্ধ বড় মসজিদ এর কাছে এসে যদি ஜিলানী রোডের মুখে তাকান, তবেই আমাদের চকচকে সেলুনটি আপনার নজরে পড়বে। এটি অসাধারণ ও অত্যন্ত জনবহুল ল্যান্ডমার্ক। যেকোনো স্থানীয় বাসিন্দাকে জিজ্ঞেস করলেই সুমনের সেলুন দেখিয়ে দেবে।"
        }
        text.contains("map") || text.contains("roadmap") || text.contains("ম্যাপ") || text.contains("রাস্তা") || text.contains("road") || text.contains("direction") || text.contains("location") || text.contains("কোথায়") || text.contains("ঠিকানা") -> {
            "🗺️ **সুমন সেলুন ম্যাপ ও লোকেশন গাইড:**\n\n" +
            "📍 **সঠিক ঠিকানা:** কয়থা বড় মসজিদ পাড়া মোড়, মেয়াপাড়া রোড সংলগ্ন, নলহাটি, বীরভূম, পশ্চিমবঙ্গ (Nalhati, Birbhum, West Bengal, Pin: 731220).\n\n" +
            "নিচের ইন্টারেক্টিভ রোডম্যাপে লাল ডটটি আমাদের চলমান পথ দেখায়। আপনি যেকোনো নোডে ক্লিক করে তাৎক্ষণিক সাহায্য পেতে পারেন!"
        }
        text.contains("contact") || text.contains("phone") || text.contains("মোবাইল") || text.contains("নাম্বার") || text.contains("যোগাযোগ") || text.contains("sumon") || text.contains("সুমন") || text.contains("call") || text.contains("কল") -> {
            "📞 **সুমন ভাইয়ের সরাসরি যোগাযোগ নাম্বার:**\n\n" +
            "হোয়াটসঅ্যাপ বা ডিরেক্ট কল করে আপনার সিরিয়াল বুক করুন বা সঠিক রাস্তা জেনে নিন:\n" +
            "📱 **ফোন নাম্বার:** +91 89679 06509\n" +
            "★ অথবা আপনি আমাদের ইন-অ্যাপ **'অটোমেটিক ভয়েস কল সহকারী'** চালু করে সরাসরি লাইভ ভয়েস নির্দেশনা শুনতে পারেন!"
        }
        text.contains("price") || text.contains("service") || text.contains("টাকা") || text.contains("দাম") || text.contains("rate") || text.contains("৳") || text.contains("haircut") || text.contains("facial") || text.contains("মূল্য") -> {
            "✂️ **সুমন সেলুন আকর্ষণীয় মূল্য তালিকা:**\n\n" +
            "• সাধারণ চুল কাটা (Simple Haircut) - ৫০/- টাকা\n" +
            "• স্টাইলিশ চুল কাটা (Stylish Haircut) - ৭০/- টাকা\n" +
            "• দাড়ি ছাঁটা ও ডিজাইন (Beard Trim) - ৩০/- টাকা\n" +
            "• ফেস ওয়াশ ও গোল্ডেন ফেসিয়াল - ৫০/- টাকা\n" +
            "• রাজকীয় হেয়ার কালার ও স্পা - ৮০/- টাকা\n" +
            "★ বিশেষ অফার: চুল কাটা + দাড়ি ডিজাইন কম্বো প্যাক মাত্র ৮০ টাকা!"
        }
        else -> {
            "😊 **নলহাটি সুমন সেলুনে স্বাগতম!**\n\n" +
            "আমরা বীরভূমের নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়াতে (মেয়াপাড়া মোড় সংলগ্ন) অবস্থিত। এটি অত্যন্ত পরিচিত ল্যান্ডমার্ক। আপনি স্টেশন বা বাসস্ট্যান্ড থেকে টোটোযোগে অতি সহজেই জিলানী মোড় সংলগ্ন মসজিদ রোডে প্রবেশ করলেই আমাদের আকর্ষণীয় সেলুনটি দেখতে পাবেন। কোনো সহায়তা লাগলে আমাদের সাথে যোগাযোগ করুন।"
        }
    }
}
