package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.AppScreen
import com.example.ui.MessengerViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(viewModel: MessengerViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Chats", "Calls", "Stories", "Groups", "AI Assistant")

    val chats by viewModel.allChats.collectAsState()
    val calls by viewModel.allCalls.collectAsState()
    val stories by viewModel.activeStories.collectAsState()
    val selfUser by viewModel.selfUser.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showAddStoryDialog by remember { mutableStateOf(false) }

    val themeIsDark = LocalThemeIsDark.current

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                // Immersive Premium Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gradient Emblem EW
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = if (themeIsDark.value) {
                                            listOf(GoldPrimary, GoldGradientEnd)
                                        } else {
                                            listOf(TechPrimary, TechPrimary.copy(alpha = 0.7f))
                                        }
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "EW",
                                color = if (themeIsDark.value) Color(0xFF0A0A0A) else Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                letterSpacing = (-1).sp
                            )
                        }

                        Column {
                            Text(
                                text = "ELIE W",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (themeIsDark.value) GoldPrimary else TechPrimary,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = "CONNECT EVERYONE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.5f),
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Premium Theme Toggle Button
                        IconButton(
                            onClick = {
                                themeIsDark.value = !themeIsDark.value
                                viewModel.isDarkTheme.value = themeIsDark.value
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (themeIsDark.value) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
                        ) {
                            Icon(
                                imageVector = if (themeIsDark.value) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "تغيير المظهر",
                                tint = if (themeIsDark.value) GoldPrimary else TechPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Premium Profile Avatar Launcher
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .border(
                                        width = 2.dp,
                                        color = if (themeIsDark.value) GoldPrimary else TechPrimary,
                                        shape = CircleShape
                                    )
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .clickable { viewModel.navigateTo(AppScreen.ProfileSettings) }
                            ) {
                                if (selfUser?.avatarUrl.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(if (themeIsDark.value) GoldPrimary else TechPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = "حسابي", tint = ObsidianBg, modifier = Modifier.size(20.dp))
                                    }
                                } else {
                                    AsyncImage(
                                        model = selfUser?.avatarUrl,
                                        contentDescription = "الملف الشخصي",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            if (viewModel.hideOnlineStatus.value) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53935))
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "وضع التخفي",
                                        tint = Color.White,
                                        modifier = Modifier.size(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Immersive Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("بحث عن جهات اتصال، مجموعات...", color = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f), fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = if (themeIsDark.value) GoldPrimary else TechPrimary, modifier = Modifier.size(20.dp)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (themeIsDark.value) GoldPrimary.copy(alpha = 0.3f) else TechPrimary.copy(alpha = 0.3f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = if (themeIsDark.value) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f),
                        unfocusedContainerColor = if (themeIsDark.value) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f),
                        focusedTextColor = if (themeIsDark.value) TextWhite else Color.Black,
                        unfocusedTextColor = if (themeIsDark.value) TextWhite else Color.Black
                    ),
                    singleLine = true
                )

                // Navigation Pills Bar (Tailwind Layout)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 8.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        val isAIAssistant = title == "AI Assistant"
                        
                        val containerColor = if (isSelected) {
                            if (themeIsDark.value) GoldPrimary else TechPrimary
                        } else {
                            if (themeIsDark.value) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f)
                        }
                        
                        val contentColor = if (isSelected) {
                            if (themeIsDark.value) ObsidianBg else Color.White
                        } else {
                            if (isAIAssistant) {
                                if (themeIsDark.value) GoldPrimary.copy(alpha = 0.8f) else TechPrimary.copy(alpha = 0.8f)
                            } else {
                                (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.6f)
                            }
                        }
                        
                        val borderModifier = if (!isSelected && isAIAssistant) {
                            Modifier.border(
                                width = 1.dp,
                                color = (if (themeIsDark.value) GoldPrimary else TechPrimary).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp)
                            )
                        } else {
                            Modifier
                        }

                        Box(
                            modifier = Modifier
                                .then(borderModifier)
                                .clip(RoundedCornerShape(20.dp))
                                .background(containerColor)
                                .clickable { selectedTab = index }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isAIAssistant && !isSelected) {
                                    Text(text = "✨ ", fontSize = 14.sp)
                                }
                                Text(
                                    text = title,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = contentColor
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Dynamic floating buttons based on active Tab
            when (selectedTab) {
                0 -> { // Chats FAB
                    FloatingActionButton(
                        onClick = { viewModel.navigateTo(AppScreen.ChatDetail("chat_ai")) },
                        containerColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        contentColor = if (themeIsDark.value) ObsidianBg else Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.SmartToy, contentDescription = "تحدث مع المساعد")
                    }
                }
                1 -> { // Calls FAB
                    FloatingActionButton(
                        onClick = {
                            // Launch simulated call instantly to Developer Elie
                            viewModel.startCall("Elie (Developer)", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80", true)
                        },
                        containerColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        contentColor = if (themeIsDark.value) ObsidianBg else Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.PhoneEnabled, contentDescription = "إجراء مكالمة")
                    }
                }
                2 -> { // Stories FAB
                    FloatingActionButton(
                        onClick = { showAddStoryDialog = true },
                        containerColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        contentColor = if (themeIsDark.value) ObsidianBg else Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = "إضافة حالة")
                    }
                }
                3 -> { // Groups FAB
                    FloatingActionButton(
                        onClick = { showCreateGroupDialog = true },
                        containerColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        contentColor = if (themeIsDark.value) ObsidianBg else Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = "مجموعة جديدة")
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = if (themeIsDark.value) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.02f),
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = if (themeIsDark.value) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                tonalElevation = 0.dp
            ) {
                // Chats Tab (Activates tab 0)
                NavigationBarItem(
                    selected = selectedTab == 0 || selectedTab == 3,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "Chats") },
                    label = { Text("الدردشات", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        selectedTextColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        unselectedIconColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        unselectedTextColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        indicatorColor = Color.Transparent
                    )
                )

                // Calls Tab (Activates tab 1)
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Phone, contentDescription = "Calls") },
                    label = { Text("المكالمات", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        selectedTextColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        unselectedIconColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        unselectedTextColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        indicatorColor = Color.Transparent
                    )
                )

                // Security Tab (Launches Two Factor screen directly)
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(AppScreen.TwoFactorVerify) },
                    icon = { Icon(Icons.Default.Security, contentDescription = "Security") },
                    label = { Text("الأمان", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        selectedTextColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        unselectedIconColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        unselectedTextColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        indicatorColor = Color.Transparent
                    )
                )

                // Profile Tab (Launches Settings)
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(AppScreen.ProfileSettings) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("الحساب", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        selectedTextColor = if (themeIsDark.value) GoldPrimary else TechPrimary,
                        unselectedIconColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        unselectedTextColor = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.4f),
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> ChatsTab(viewModel, chats, searchQuery)
                1 -> CallsTab(viewModel, calls, searchQuery)
                2 -> StoriesTab(viewModel, stories)
                3 -> GroupsTab(viewModel, chats, searchQuery)
                4 -> AIAssistantTab(viewModel)
            }
        }
    }

    // Story status full screen player overlay
    StoryPlayerOverlay(viewModel)

    // Dialog sheets
    CreateGroupDialog(viewModel, showCreateGroupDialog, onDismiss = { showCreateGroupDialog = false })
    AddStoryDialog(viewModel, showAddStoryDialog, onDismiss = { showAddStoryDialog = false })
}

// --- TAB SUB-COMPOSABLES ---

@Composable
fun ChatsTab(viewModel: MessengerViewModel, chats: List<ChatEntity>, query: String) {
    val filteredChats = chats.filter {
        it.name.contains(query, ignoreCase = true) && !it.isGroup && it.id != "chat_ai"
    }

    if (filteredChats.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لا توجد محادثات خاصة حالياً.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Smart AI Prompt Banner
                val themeIsDark = LocalThemeIsDark.current
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (themeIsDark.value) {
                                    listOf(GoldPrimary.copy(alpha = 0.12f), Color.Transparent)
                                } else {
                                    listOf(TechPrimary.copy(alpha = 0.08f), Color.Transparent)
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (themeIsDark.value) GoldPrimary.copy(alpha = 0.2f) else TechPrimary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.navigateTo(AppScreen.ChatDetail("chat_ai")) }
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = (if (themeIsDark.value) GoldPrimary else TechPrimary).copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🪄", fontSize = 20.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مترجم ومساعد ELIE W الذكي",
                                color = if (themeIsDark.value) GoldPrimary else TechPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ترجمة فورية للمحادثات وصياغة نصوص احترافية بالذكاء الاصطناعي.",
                                color = (if (themeIsDark.value) TextWhite else Color.Black).copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            items(filteredChats) { chat ->
                ChatListItem(chat) {
                    viewModel.navigateTo(AppScreen.ChatDetail(chat.id))
                }
            }
        }
    }
}

@Composable
fun CallsTab(viewModel: MessengerViewModel, calls: List<CallEntity>, query: String) {
    val filteredCalls = calls.filter { it.name.contains(query, ignoreCase = true) }

    if (filteredCalls.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("سجل المكالمات فارغ.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            items(filteredCalls) { call ->
                CallListItem(call, viewModel)
            }
        }
    }
}

@Composable
fun StoriesTab(viewModel: MessengerViewModel, stories: List<StoryEntity>) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Upper section to add status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { viewModel.addStoryStatus("دردشة سريعة وأمان فائق في ELIE W! 💫") },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة حالة", tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text("حالتي", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("اضغط لإضافة تحديث لحالتك الشخصية لمدة 24 ساعة", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }

        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))

        Text("الحالات الحديثة", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 12.dp))

        if (stories.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لا توجد حالات حديثة مضافة.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(stories) { story ->
                    StoryListItem(story) {
                        viewModel.activeStoryView.value = story
                    }
                }
            }
        }
    }
}

@Composable
fun GroupsTab(viewModel: MessengerViewModel, chats: List<ChatEntity>, query: String) {
    val filteredGroups = chats.filter { it.isGroup && it.name.contains(query, ignoreCase = true) }

    if (filteredGroups.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لم تنضم لأي مجموعات بعد.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            items(filteredGroups) { group ->
                ChatListItem(group) {
                    viewModel.navigateTo(AppScreen.ChatDetail(group.id))
                }
            }
        }
    }
}

@Composable
fun AIAssistantTab(viewModel: MessengerViewModel) {
    // Launch a direct AI conversation interface
    Box(modifier = Modifier.fillMaxSize()) {
        ChatDetailLayout(viewModel = viewModel, chatId = "chat_ai")
    }
}

// --- SUB LEVEL LIST ITEMS ---

@Composable
fun ChatListItem(chat: ChatEntity, onClick: () -> Unit) {
    val themeIsDark = LocalThemeIsDark.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Glowing gold profile circle for Story indicator
        Box(
            modifier = Modifier
                .size(54.dp)
                .border(
                    width = 2.dp,
                    color = if (chat.unreadCount > 0) (if (themeIsDark.value) GoldPrimary else TechPrimary) else Color.Transparent,
                    shape = CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
        ) {
            AsyncImage(
                model = chat.avatarUrl,
                contentDescription = chat.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = chat.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!chat.isGroup && !chat.isAI && chat.phone.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${chat.phone})",
                            color = (if (themeIsDark.value) GoldPrimary else TechPrimary).copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(chat.lastMessageTime)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.lastMessageText,
                    color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )

                if (chat.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .background(if (themeIsDark.value) GoldPrimary else TechPrimary, CircleShape)
                            .size(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chat.unreadCount.toString(),
                            color = ObsidianBg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CallListItem(call: CallEntity, viewModel: MessengerViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = call.avatarUrl,
            contentDescription = call.name,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = call.name,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (call.isIncoming) Icons.Default.CallReceived else Icons.Default.CallMade,
                    contentDescription = "اتجاه المكالمة",
                    tint = if (call.isMissed) Color.Red else Color.Green,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (call.isMissed) "لم يتم الرد عليها" else "${call.durationSeconds} ثانية",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }

        IconButton(onClick = {
            // Trigger instant dial simulator
            viewModel.startCall(call.name, call.avatarUrl, call.isVideo)
        }) {
            Icon(
                imageVector = if (call.isVideo) Icons.Default.Videocam else Icons.Default.Call,
                contentDescription = "اتصال",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun StoryListItem(story: StoryEntity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .border(2.dp, GoldPrimary, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
        ) {
            AsyncImage(
                model = story.userAvatarUrl,
                contentDescription = story.userName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = story.userName,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = story.text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- SHEET DIALOG COMPOSABLES ---

@Composable
fun CreateGroupDialog(viewModel: MessengerViewModel, show: Boolean, onDismiss: () -> Unit) {
    if (show) {
        var groupName by remember { mutableStateOf("") }
        val contacts = listOf("Elie", "أحمد", "رامي", "فاطمة", "سارة")
        val selectedMembers = remember { mutableStateListOf<String>() }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = ObsidianSurface,
            modifier = Modifier.border(1.dp, GoldPrimary, RoundedCornerShape(16.dp)),
            title = { Text("إنشاء مجموعة جديدة", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("اسم المجموعة", color = GoldPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("اختر الأعضاء للإنضمام:", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.height(150.dp)) {
                        items(contacts) { contact ->
                            val isSelected = selectedMembers.contains(contact)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedMembers.remove(contact)
                                        else selectedMembers.add(contact)
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(contact, color = TextWhite)
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = {
                                        if (isSelected) selectedMembers.remove(contact)
                                        else selectedMembers.add(contact)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = GoldPrimary)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createNewGroup(groupName, selectedMembers.toList())
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                    enabled = groupName.isNotBlank() && selectedMembers.isNotEmpty()
                ) {
                    Text("إنشاء", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = GoldPrimary)) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun AddStoryDialog(viewModel: MessengerViewModel, show: Boolean, onDismiss: () -> Unit) {
    if (show) {
        var storyText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = ObsidianSurface,
            modifier = Modifier.border(1.dp, GoldPrimary, RoundedCornerShape(16.dp)),
            title = { Text("إضافة حالة جديدة", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("أضف لمستك الإبداعية لحالتك الشخصية:", color = TextWhite, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = storyText,
                        onValueChange = { storyText = it },
                        label = { Text("رسالة الحالة", color = GoldPrimary) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addStoryStatus(storyText)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                    enabled = storyText.isNotBlank()
                ) {
                    Text("نشر الآن", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = GoldPrimary)) {
                    Text("إلغاء")
                }
            }
        )
    }
}

// --- STORY FULL SCREEN VIEWER OVERLAY ---

@Composable
fun StoryPlayerOverlay(viewModel: MessengerViewModel) {
    val activeStory = viewModel.activeStoryView.value

    if (activeStory != null) {
        var progress by remember { mutableStateOf(0f) }

        // Progress bar simulation effect
        LaunchedEffect(activeStory) {
            progress = 0f
            while (progress < 1.0f) {
                delay(50)
                progress += 0.01f
            }
            viewModel.activeStoryView.value = null // Close on finish
        }

        AlertDialog(
            onDismissRequest = { viewModel.activeStoryView.value = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Black,
            title = null,
            text = {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Back Image
                    AsyncImage(
                        model = activeStory.mediaUrl,
                        contentDescription = "الحالة",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Black gradient shade for text clarity
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Progress bar indicator
                        Column {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = GoldPrimary,
                                trackColor = Color.White.copy(alpha = 0.3f),
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Partner Header
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = activeStory.userAvatarUrl,
                                    contentDescription = activeStory.userName,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(activeStory.userName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("منذ قليل", color = TextMuted, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                if (viewModel.hideStatusViews.value) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(Color(0xFF2E7D32).copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = "مشاهدة خفية", tint = Color.White, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("مشاهدة خفية 👤", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(Color(0xFF1565C0).copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = "مشاهدة مرئية", tint = Color.White, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("مشاهدة مرئية 👁️", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Text caption centered beautifully
                        Text(
                            text = activeStory.text,
                            color = TextWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        )

                        // Tap instructions
                        Text(
                            text = "انقر خارج الإطار أو انتظر للإنهاء",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}
