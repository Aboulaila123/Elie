package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MessageEntity
import com.example.ui.AppScreen
import com.example.ui.MessengerViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailLayout(viewModel: MessengerViewModel, chatId: String) {
    val activeChat by viewModel.activeChat.collectAsState()
    val messages by viewModel.activeChatMessages.collectAsState()
    val keyboardScope = rememberCoroutineScope()

    var messageText by remember { mutableStateOf("") }
    var showThemeCustomizer by remember { mutableStateOf(false) }
    var showAttachmentMenu by remember { mutableStateOf(false) }

    // Voice Note simulation state
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceRecordSeconds by remember { mutableStateOf(0) }

    val lazyListState = rememberLazyListState()

    // Auto scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            lazyListState.animateScrollToItem(messages.size - 1)
        }
    }

    // Voice recording timer effect
    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceRecordSeconds = 0
            while (isRecordingVoice) {
                delay(1000)
                voiceRecordSeconds++
            }
        }
    }

    val themeIsDark = LocalThemeIsDark.current

    // Custom background styling depending on activeChat theme ColorHex
    val isFlowerTheme = viewModel.flowerThemeEnabled.value
    val themeColorHex = activeChat?.customThemeHex ?: ""
    val chatThemeColor = if (isFlowerTheme) {
        if (themeIsDark.value) Color(0xFF2C1621) else Color(0xFFFFF0F5)
    } else {
        when (themeColorHex) {
            "Blue" -> Color(0xFF1E3A8A)
            "Gold" -> Color(0xFF2C2415)
            "Rose" -> Color(0xFF4A1521)
            "Green" -> Color(0xFF0F3A20)
            else -> MaterialTheme.colorScheme.background
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showThemeCustomizer = !showThemeCustomizer }
                    ) {
                        AsyncImage(
                            model = activeChat?.avatarUrl,
                            contentDescription = activeChat?.name,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeChat?.name ?: "مستخدم",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (activeChat?.isVerified == true) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "حساب موثق",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (activeChat?.isAI == true) {
                                    "مساعد ذكي نشط"
                                } else {
                                    val phoneText = activeChat?.phone ?: ""
                                    val statusText = if (activeChat?.isBusiness == true) {
                                        "${activeChat?.businessCategory} • ${activeChat?.businessHours}"
                                    } else {
                                        "متصل حالياً"
                                    }
                                    if (phoneText.isNotEmpty() && activeChat?.isGroup == false) {
                                        "$phoneText • $statusText"
                                    } else {
                                        statusText
                                    }
                                },
                                fontSize = 11.sp,
                                color = if (activeChat?.isBusiness == true) GoldPrimary else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.Main) }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.startCall(
                            activeChat?.name ?: "مجهول",
                            activeChat?.avatarUrl ?: "",
                            false
                        )
                    }) {
                        Icon(Icons.Default.Call, contentDescription = "اتصال صوتي", tint = MaterialTheme.colorScheme.primary)
                    }

                    IconButton(onClick = {
                        viewModel.startCall(
                            activeChat?.name ?: "مجهول",
                            activeChat?.avatarUrl ?: "",
                            true
                        )
                    }) {
                        Icon(Icons.Default.Videocam, contentDescription = "اتصال مرئي", tint = MaterialTheme.colorScheme.primary)
                    }

                    IconButton(onClick = { showThemeCustomizer = !showThemeCustomizer }) {
                        Icon(Icons.Default.Palette, contentDescription = "تخصيص اللون", tint = GoldPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(chatThemeColor)
        ) {
            if (isFlowerTheme) {
                // Scattered beautiful floral graphics in the background corners as elegant watermark decoration
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "🌸",
                        fontSize = 72.sp,
                        modifier = Modifier.align(Alignment.TopStart).offset(x = 16.dp, y = 32.dp).alpha(0.12f)
                    )
                    Text(
                        text = "🌹",
                        fontSize = 100.sp,
                        modifier = Modifier.align(Alignment.CenterEnd).offset(x = 24.dp, y = (-48).dp).alpha(0.08f)
                    )
                    Text(
                        text = "🌺",
                        fontSize = 80.sp,
                        modifier = Modifier.align(Alignment.BottomStart).offset(x = (-8).dp, y = (-72).dp).alpha(0.12f)
                    )
                    Text(
                        text = "🌻",
                        fontSize = 64.sp,
                        modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-24).dp, y = (-24).dp).alpha(0.08f)
                    )
                }
            }

            // Immersive background wallpaper image support
            val customBgUrl = activeChat?.customBgUrl
            if (!customBgUrl.isNullOrBlank()) {
                AsyncImage(
                    model = customBgUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().alpha(0.15f),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Theme selection bar
                AnimatedVisibility(
                    visible = showThemeCustomizer,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    ThemeSelectorBar(
                        activeChatBgUrl = activeChat?.customBgUrl,
                        activeChatTextColor = activeChat?.customTextColorHex,
                        activeChatFontStyle = activeChat?.customFontStyle,
                        onThemeCustomize = { theme, bgUrl, textColor, fontStyle, applyToAll ->
                            viewModel.customizeChatTheme(
                                chatId = chatId,
                                themeColorHex = theme,
                                bgUrl = bgUrl ?: "",
                                textColorHex = textColor ?: "",
                                fontStyle = fontStyle ?: "",
                                applyToAll = applyToAll
                            )
                            showThemeCustomizer = false
                        }
                    )
                }

                // Messages Area
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        // End to End Encryption Alert
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = "مشفر", tint = GoldPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "المحادثات والملفات مشفرة بالكامل بين الطرفين أمنياً. لا أحد خارج هذه المحادثة يستطيع قراءتها.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    items(messages) { message ->
                        MessageBubble(
                            message = message,
                            viewModel = viewModel,
                            customTextColorHex = activeChat?.customTextColorHex,
                            customFontStyle = activeChat?.customFontStyle
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Voice Recording state feedback
                AnimatedVisibility(visible = isRecordingVoice) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF2C1E1A))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(Color.Red, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري تسجيل الرسالة الصوتية...", color = TextWhite, fontSize = 14.sp)
                        }

                        Text(
                            text = String.format("%02d:%02d", voiceRecordSeconds / 60, voiceRecordSeconds % 60),
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                // Input Bar Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column {
                        // Attachments drawer
                        AnimatedVisibility(
                            visible = showAttachmentMenu,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            AttachmentDrawerMenu(onAttach = { type, name, size ->
                                viewModel.sendMessage(chatId, "[رسالة ملف مرفق]", type, name, size)
                                showAttachmentMenu = false
                            })
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showAttachmentMenu = !showAttachmentMenu }) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "إرفاق ملف",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Dynamic input textbox / audio recorder button
                            if (isRecordingVoice) {
                                // Stop voice record & send notes button
                                Button(
                                    onClick = {
                                        isRecordingVoice = false
                                        viewModel.sendMessage(
                                            chatId = chatId,
                                            text = "رسالة صوتية (${voiceRecordSeconds} ثانية)",
                                            type = "AUDIO",
                                            fileName = "صوت_مرافق.wav",
                                            fileSize = "${(voiceRecordSeconds * 12.5).toInt()} KB"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = "إرسال", tint = TextWhite)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("إنهاء وإرسال التسجيل", color = TextWhite)
                                }
                            } else {
                                OutlinedTextField(
                                    value = messageText,
                                    onValueChange = { messageText = it },
                                    placeholder = { Text("اكتب رسالتك الفاخرة هنا...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(max = 120.dp)
                                        .testTag("chat_text_input"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    maxLines = 4
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                if (messageText.isBlank()) {
                                    // Voice note recorder button
                                    IconButton(
                                        onClick = { isRecordingVoice = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Mic,
                                            contentDescription = "تسجيل صوتي",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else {
                                    // Send text message button
                                    IconButton(
                                        onClick = {
                                            viewModel.sendMessage(chatId, messageText)
                                            messageText = ""
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                                        enabled = messageText.isNotBlank()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "إرسال",
                                            tint = ObsidianBg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- CHAT MESSAGE BUBBLE ---

@Composable
fun MessageBubble(
    message: MessageEntity,
    viewModel: MessengerViewModel,
    customTextColorHex: String? = null,
    customFontStyle: String? = null
) {
    val themeIsDark = LocalThemeIsDark.current

    val alignment = if (message.isOutgoing) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (message.isOutgoing) {
        if (themeIsDark.value) Brush.linearGradient(colors = listOf(GoldPrimary, GoldTertiary))
        else Brush.linearGradient(colors = listOf(TechPrimary, TechPrimary.copy(alpha = 0.8f)))
    } else {
        Brush.linearGradient(colors = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
    }

    val bubbleShape = if (message.isOutgoing) {
        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    }

    // Resolve custom text color safely
    val customTextColor = remember(customTextColorHex) {
        if (!customTextColorHex.isNullOrBlank()) {
            try {
                Color(android.graphics.Color.parseColor(customTextColorHex))
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    val textColor = if (message.isOutgoing) {
        if (themeIsDark.value) ObsidianBg else TextWhite
    } else {
        customTextColor ?: MaterialTheme.colorScheme.onSurface
    }

    // Resolve custom font style safely
    val fontFamily = when (customFontStyle) {
        "Monospace" -> FontFamily.Monospace
        "Serif" -> FontFamily.Serif
        else -> FontFamily.Default
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = alignment
    ) {
        Column(horizontalAlignment = if (message.isOutgoing) Alignment.End else Alignment.Start) {
            // Sender Name (For Groups)
            if (!message.isOutgoing && message.senderId != "ai_assistant" && message.senderId != "chat_ai") {
                Text(
                    text = message.senderName,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = fontFamily,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }

            // Message Body Bubble Card
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .background(bubbleColor, bubbleShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column {
                    // Render content dynamically based on Message Type
                    when (message.type) {
                        "TEXT" -> {
                            Text(text = message.text, color = textColor, fontSize = 15.sp, fontFamily = fontFamily)
                        }
                        "IMAGE" -> {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    AsyncImage(
                                        model = message.fileUrl.ifBlank { "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=600&q=80" },
                                        contentDescription = "صورة مرفقة",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = message.text, color = textColor, fontSize = 13.sp, fontFamily = fontFamily)
                            }
                        }
                        "FILE" -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.InsertDriveFile, contentDescription = "ملف", tint = if (message.isOutgoing) ObsidianBg else GoldPrimary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(message.fileName, color = textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, fontFamily = fontFamily)
                                    Text(message.fileSize, color = textColor.copy(alpha = 0.7f), fontSize = 11.sp, fontFamily = fontFamily)
                                }
                            }
                        }
                        "AUDIO" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "تشغيل الصوت", tint = if (message.isOutgoing) ObsidianBg else GoldPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    // Audio waveform simulation dots
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                                        repeat(12) {
                                            Box(modifier = Modifier.width(3.dp).height((8..24).random().dp).background(if (message.isOutgoing) ObsidianBg else GoldPrimary))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(message.fileSize, color = textColor.copy(alpha = 0.7f), fontSize = 10.sp, fontFamily = fontFamily)
                                }
                            }
                        }
                    }

                    // Secondary translation box
                    if (message.translatedText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(color = textColor.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Translate, contentDescription = "مترجم", tint = if (message.isOutgoing) ObsidianBg else GoldPrimary, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = message.translatedText, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = fontFamily)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Time and read receipts (Ticks)
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                            color = textColor.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            fontFamily = fontFamily
                        )

                        if (message.isOutgoing) {
                            Spacer(modifier = Modifier.width(4.dp))
                            // Gold double ticks for read, gray ticks for received
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = "قرأت الرسالة",
                                tint = if (themeIsDark.value) ObsidianBg else Color.White,
                                modifier = Modifier.size(12.dp)
                              )
                        }
                    }
                }
            }

            // Translation triggering helper
            if (!message.isOutgoing && message.type == "TEXT") {
                Row(
                    modifier = Modifier
                        .clickable { viewModel.translateMessage(message) }
                        .padding(top = 2.dp, start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Translate, contentDescription = "ترجمة مباشرة", tint = GoldPrimary, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("ترجمة فورية", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                }
            }
        }
    }
}

// --- SUB-COMPONENTS ---

@Composable
fun ThemeSelectorBar(
    activeChatBgUrl: String?,
    activeChatTextColor: String?,
    activeChatFontStyle: String?,
    onThemeCustomize: (theme: String?, bgUrl: String?, textColor: String?, fontStyle: String?, applyToAll: Boolean) -> Unit
) {
    var selectedTheme by remember { mutableStateOf("Gold") }
    var bgUrlInput by remember { mutableStateOf(activeChatBgUrl ?: "") }
    var selectedTextColorHex by remember { mutableStateOf(activeChatTextColor ?: "") }
    var selectedFontStyle by remember { mutableStateOf(activeChatFontStyle ?: "Default") }
    var applyToAll by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF16161C))
            .border(width = 1.dp, color = GoldPrimary.copy(alpha = 0.3f), shape = RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "تخصيص مظهر غرفة الدردشة الفاخرة ✨",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 1. Text color choices
        Text("لون نص الرسائل:", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val textColors = listOf(
                Pair("", "تلقائي"),
                Pair("#BD923C", "ذهبي"),
                Pair("#FFFFFF", "أبيض"),
                Pair("#2ECC71", "أخضر"),
                Pair("#3498DB", "أزرق"),
                Pair("#FDA4AF", "وردي")
            )

            textColors.forEach { (hex, label) ->
                val isSelected = selectedTextColorHex == hex
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) GoldPrimary.copy(alpha = 0.2f) else Color(0xFF25252E),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) GoldPrimary else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedTextColorHex = hex }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = label, color = if (isSelected) GoldPrimary else TextMuted, fontSize = 11.sp)
                }
            }
        }

        // 2. Font family choices
        Spacer(modifier = Modifier.height(4.dp))
        Text("نمط خط الكتابة:", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val fonts = listOf("Default", "Monospace", "Serif")
            fonts.forEach { font ->
                val isSelected = selectedFontStyle == font
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) GoldPrimary.copy(alpha = 0.2f) else Color(0xFF25252E),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) GoldPrimary else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedFontStyle = font }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    val fontNameAr = when (font) {
                        "Monospace" -> "أحادي المسافة"
                        "Serif" -> "مذيل كلاسيك"
                        else -> "الافتراضي"
                    }
                    Text(text = fontNameAr, color = if (isSelected) GoldPrimary else TextMuted, fontSize = 11.sp)
                }
            }
        }

        // 3. Background Wallpaper Preset choices
        Spacer(modifier = Modifier.height(4.dp))
        Text("خلفية الغرفة (Wallpaper):", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val backgrounds = listOf(
                Pair("", "بدون"),
                Pair("https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=600&q=80", "ذهبي غامض"),
                Pair("https://images.unsplash.com/photo-1518895949257-7621c3c786d7?auto=format&fit=crop&w=600&q=80", "حرير ملكي"),
                Pair("https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?auto=format&fit=crop&w=600&q=80", "فضاء ونجوم")
            )

            backgrounds.forEach { (url, name) ->
                val isSelected = bgUrlInput == url
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) GoldPrimary.copy(alpha = 0.2f) else Color(0xFF25252E),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) GoldPrimary else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { bgUrlInput = url }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = name, color = if (isSelected) GoldPrimary else TextMuted, fontSize = 11.sp)
                }
            }
        }

        // Custom image URL input
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = bgUrlInput,
            onValueChange = { bgUrlInput = it },
            placeholder = { Text("أو أدخل رابط صورة خلفية مخصص...", color = TextMuted.copy(alpha = 0.5f), fontSize = 11.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = Color(0xFF25252E),
                focusedContainerColor = Color(0xFF1E1E24),
                unfocusedContainerColor = Color(0xFF1E1E24),
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            ),
            singleLine = true
        )

        // 4. Apply to all option & Save button
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { applyToAll = !applyToAll }
        ) {
            Checkbox(
                checked = applyToAll,
                onCheckedChange = { applyToAll = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = GoldPrimary,
                    uncheckedColor = GoldTertiary,
                    checkmarkColor = ObsidianBg
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "تطبيق هذا المظهر على جميع المحادثات",
                color = TextWhite,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = {
                    onThemeCustomize(selectedTheme, bgUrlInput, selectedTextColorHex, selectedFontStyle, applyToAll)
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("حفظ التنسيق ✨", color = ObsidianBg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AttachmentDrawerMenu(onAttach: (type: String, name: String, size: String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF16161C))
            .border(width = 1.dp, color = GoldPrimary.copy(alpha = 0.2f))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        AttachmentItem(Icons.Default.Photo, "صورة", GoldPrimary) {
            onAttach("IMAGE", "صورة_مرفقة.jpg", "4.2 MB")
        }
        AttachmentItem(Icons.Default.Videocam, "فيديو", GoldSecondary) {
            onAttach("VIDEO", "فيديو_مرفق.mp4", "45.0 MB")
        }
        AttachmentItem(Icons.Default.InsertDriveFile, "ملف كبير", GoldTertiary) {
            onAttach("FILE", "مستند_عرض_الشركة.pdf", "102.4 MB")
        }
    }
}

@Composable
fun AttachmentItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color.copy(alpha = 0.2f), CircleShape)
                .border(1.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(title, color = TextWhite, fontSize = 12.sp)
    }
}
