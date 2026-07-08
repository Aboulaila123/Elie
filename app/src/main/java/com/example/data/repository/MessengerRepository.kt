package com.example.data.repository

import com.example.data.api.GeminiApiClient
import com.example.data.local.MessengerDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class MessengerRepository(private val dao: MessengerDao) {

    val selfUser: Flow<UserEntity?> = dao.getSelfUserFlow()
    val allChats: Flow<List<ChatEntity>> = dao.getAllChatsFlow()
    val allCalls: Flow<List<CallEntity>> = dao.getAllCallsFlow()

    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> {
        return dao.getMessagesForChatFlow(chatId)
    }

    fun getActiveStories(currentTime: Long): Flow<List<StoryEntity>> {
        return dao.getActiveStoriesFlow(currentTime)
    }

    suspend fun saveSelfProfile(
        name: String,
        username: String,
        phone: String,
        avatarUrl: String,
        bio: String,
        isBusiness: Boolean = false,
        isVerified: Boolean = false,
        businessCategory: String = "",
        businessHours: String = "",
        autoReplyText: String = "",
        appointmentSlots: String = ""
    ) {
        val existing = dao.getSelfUser()
        val user = UserEntity(
            id = existing?.id ?: "self",
            name = name,
            username = username,
            phone = phone,
            avatarUrl = avatarUrl,
            bio = bio,
            isSelf = true,
            isTwoFactorEnabled = existing?.isTwoFactorEnabled ?: false,
            pin2FA = existing?.pin2FA ?: "",
            isBusiness = existing?.isBusiness ?: isBusiness,
            isVerified = existing?.isVerified ?: isVerified,
            businessCategory = if (existing?.businessCategory.isNullOrBlank()) businessCategory else existing!!.businessCategory,
            businessHours = if (existing?.businessHours.isNullOrBlank()) businessHours else existing!!.businessHours,
            autoReplyText = if (existing?.autoReplyText.isNullOrBlank()) autoReplyText else existing!!.autoReplyText,
            appointmentSlots = if (existing?.appointmentSlots.isNullOrBlank()) appointmentSlots else existing!!.appointmentSlots
        )
        dao.insertUser(user)
    }

    suspend fun update2FASettings(isEnabled: Boolean, pin: String) {
        val self = dao.getSelfUser() ?: UserEntity(
            id = "self",
            name = "Elie",
            username = "eliezaarour60",
            phone = "+96170123456",
            avatarUrl = "",
            bio = "ELIE W - Connect Everyone ✨",
            isSelf = true
        )
        dao.insertUser(self.copy(isTwoFactorEnabled = isEnabled, pin2FA = pin))
    }

    suspend fun getSelfUserDirectly(): UserEntity? = dao.getSelfUser()

    suspend fun insertChat(chat: ChatEntity) = dao.insertChat(chat)

    suspend fun insertMessage(message: MessageEntity) {
        dao.insertMessage(message)
        // Update last message in Chat
        val chat = dao.getChatById(message.chatId)
        if (chat != null) {
            dao.insertChat(chat.copy(
                lastMessageText = if (message.type == "TEXT") message.text else "[${message.type}]",
                lastMessageTime = message.timestamp
            ))
        }
    }

    suspend fun insertCall(call: CallEntity) = dao.insertCall(call)

    suspend fun deleteCall(callId: String) = dao.deleteCallById(callId)

    suspend fun clearAllCalls() = dao.clearCalls()

    suspend fun insertStory(story: StoryEntity) = dao.insertStory(story)

    suspend fun deleteExpiredStories(currentTime: Long) = dao.deleteExpiredStories(currentTime)

    suspend fun deleteChat(chatId: String) {
        dao.deleteChatById(chatId)
        dao.deleteMessagesForChat(chatId)
    }

    // Custom bubble color customization
    suspend fun updateChatTheme(chatId: String, themeHex: String) {
        val chat = dao.getChatById(chatId)
        if (chat != null) {
            dao.insertChat(chat.copy(customThemeHex = themeHex))
        }
    }

    // Fully customize chat room styling (Background, text color, font style)
    suspend fun customizeChatTheme(
        chatId: String,
        themeHex: String? = null,
        bgUrl: String? = null,
        textColorHex: String? = null,
        fontStyle: String? = null,
        applyToAll: Boolean = false
    ) {
        if (applyToAll) {
            val chats = dao.getAllChatsFlow().first()
            chats.forEach { chat ->
                dao.insertChat(chat.copy(
                    customThemeHex = themeHex ?: chat.customThemeHex,
                    customBgUrl = bgUrl ?: chat.customBgUrl,
                    customTextColorHex = textColorHex ?: chat.customTextColorHex,
                    customFontStyle = fontStyle ?: chat.customFontStyle
                ))
            }
        } else {
            val chat = dao.getChatById(chatId)
            if (chat != null) {
                dao.insertChat(chat.copy(
                    customThemeHex = themeHex ?: chat.customThemeHex,
                    customBgUrl = bgUrl ?: chat.customBgUrl,
                    customTextColorHex = textColorHex ?: chat.customTextColorHex,
                    customFontStyle = fontStyle ?: chat.customFontStyle
                ))
            }
        }
    }

    // Direct Live Chat Translation using Gemini
    suspend fun translateMessage(messageId: String, messageText: String, targetLanguage: String = "العربية") {
        val prompt = "Translate the following message to $targetLanguage. Output ONLY the translated text, do not add any quotes, prefaces or notes.\n\nMessage: $messageText"
        val systemInstruction = "You are an expert translator. Provide high quality, natural and accurate translation."
        val result = GeminiApiClient.askGemini(prompt, systemInstruction)
        dao.updateMessageTranslation(messageId, result)
    }

    // Handle interactive AI Assistant chat bubble messaging!
    suspend fun sendToAIAssistant(chatId: String, text: String) {
        // 1. Insert user message
        val userMsgId = UUID.randomUUID().toString()
        val userMsg = MessageEntity(
            id = userMsgId,
            chatId = chatId,
            senderId = "self",
            senderName = "أنا",
            text = text,
            timestamp = System.currentTimeMillis(),
            type = "TEXT",
            isOutgoing = true
        )
        insertMessage(userMsg)

        // 2. Trigger AI thinking reply
        val aiMsgId = UUID.randomUUID().toString()
        val aiThinkingMsg = MessageEntity(
            id = aiMsgId,
            chatId = chatId,
            senderId = "ai_assistant",
            senderName = "ELIE W AI",
            text = "جاري التفكير...",
            timestamp = System.currentTimeMillis() + 50,
            type = "TEXT",
            isOutgoing = false
        )
        insertMessage(aiThinkingMsg)

        // 3. Ask Gemini
        val systemInstruction = """
            أنت مساعد الذكاء الاصطناعي الذكي داخل تطبيق ELIE W Messenger، وهو تطبيق تواصل عالمي فاخر.
            تحدث دائماً بأسلوب راقٍ ومساعد باللغة العربية.
            شعارنا: ELIE W - Connect Everyone.
            ساعد المستخدم في كافة استفساراته بلطف وفخامة.
        """.trimIndent()
        
        val aiReplyText = GeminiApiClient.askGemini(text, systemInstruction)
        
        // 4. Update the thinking message with actual reply
        dao.insertMessage(aiThinkingMsg.copy(text = aiReplyText))
        
        // 5. Update chat's last message
        val chat = dao.getChatById(chatId)
        if (chat != null) {
            dao.insertChat(chat.copy(
                lastMessageText = aiReplyText,
                lastMessageTime = System.currentTimeMillis()
            ))
        }
    }

    // Prepopulate with outstanding elegant mockup data if database is empty!
    suspend fun prepopulateDatabaseIfEmpty() {
        val existingChats = dao.getSelfUser()
        if (existingChats != null) return // Already populated

        // 1. Create Self User Profile
        val self = UserEntity(
            id = "self",
            name = "Elie",
            username = "elie60",
            phone = "+96170123456",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
            bio = "ELIE W - Connect Everyone ✨ Designer & Developer",
            isSelf = true
        )
        dao.insertUser(self)

        // 2. Create Chats
        val chatAI = ChatEntity(
            id = "chat_ai",
            name = "ELIE W AI Assistant",
            avatarUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=300&q=80",
            isGroup = false,
            lastMessageText = "مرحباً بك! أنا مساعدك الذكي في تطبيق ELIE W Messenger. كيف يمكنني مساعدتك اليوم؟",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 5,
            unreadCount = 1,
            isAI = true,
            phone = "AI-SYSTEM"
        )
        val chat1 = ChatEntity(
            id = "chat_1",
            name = "Elie (Developer)",
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
            isGroup = false,
            lastMessageText = "The gold theme looks incredible! Check the screens.",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 30,
            unreadCount = 0,
            phone = "+961 70 888 999"
        )
        val chat2 = ChatEntity(
            id = "chat_2",
            name = "Team EW",
            avatarUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=300&q=80",
            isGroup = true,
            lastMessageText = "أحمد: We have updated the design guidelines to support full high-contrast gold layouts.",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 60,
            unreadCount = 2,
            phone = "مجموعة"
        )
        val chat3 = ChatEntity(
            id = "chat_3",
            name = "عائلة Family",
            avatarUrl = "https://images.unsplash.com/photo-1511895426328-dc8714191300?auto=format&fit=crop&w=300&q=80",
            isGroup = true,
            lastMessageText = "أمي: بالتوفيق يا بني في مشروعك الجديد ❤️",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 60 * 3,
            unreadCount = 0,
            phone = "مجموعة"
        )
        val chatBusiness = ChatEntity(
            id = "chat_business",
            name = "ELIE W Luxury Boutique",
            avatarUrl = "https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=300&q=80",
            isGroup = false,
            lastMessageText = "مرحباً بك في بوتيك إيلي دبليو الفاخر ✨. يرجى حجز موعد قياس أو استشارة.",
            lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 15,
            unreadCount = 0,
            isBusiness = true,
            isVerified = true,
            businessCategory = "أزياء راقية وتفصيل فاخر",
            businessHours = "10:00 AM - 08:00 PM",
            autoReplyText = "مرحباً بك في بوتيك إيلي دبليو الفاخر ✨. نحن سعداء بتواصلك معنا. نحن متواجدون الآن لمساعدتك! يمكنك حجز موعد قياس أو استشارة وتصفح مجموعتنا الحصرية مباشرة.",
            appointmentSlots = "الاثنين - السبت: 11 صباحاً، 2 ظهراً، 5 عصراً",
            phone = "+961 1 999 999"
        )

        dao.insertChat(chatAI)
        dao.insertChat(chat1)
        dao.insertChat(chat2)
        dao.insertChat(chat3)
        dao.insertChat(chatBusiness)

        // 3. Add Messages for Elie Developer Chat
        val msgs1 = listOf(
            MessageEntity("m1_1", "chat_1", "chat_1", "Elie (Developer)", "مرحباً! أهلاً بك في ELIE W Messenger 🌟", "", System.currentTimeMillis() - 1000 * 60 * 45, "TEXT", isOutgoing = false),
            MessageEntity("m1_2", "chat_1", "self", "أنا", "أهلاً بك! التصميم الفاخر مذهل جداً.", "", System.currentTimeMillis() - 1000 * 60 * 40, "TEXT", isOutgoing = true),
            MessageEntity("m1_3", "chat_1", "chat_1", "Elie (Developer)", "The gold theme looks incredible! Check the screens.", "", System.currentTimeMillis() - 1000 * 60 * 30, "TEXT", isOutgoing = false)
        )
        msgs1.forEach { dao.insertMessage(it) }

        // Add Messages for Business Boutique Chat
        val msgsBusiness = listOf(
            MessageEntity("mb_1", "chat_business", "chat_business", "ELIE W Luxury Boutique", "مرحباً بك في بوتيك إيلي دبليو الفاخر ✨. نحن سعداء بتواصلك معنا. نحن متواجدون الآن لمساعدتك! يمكنك حجز موعد قياس أو استشارة وتصفح مجموعتنا الحصرية مباشرة.", "", System.currentTimeMillis() - 1000 * 60 * 15, "TEXT", isOutgoing = false)
        )
        msgsBusiness.forEach { dao.insertMessage(it) }

        // Add Messages for AI Assistant
        val msgsAI = listOf(
            MessageEntity("m_ai_1", "chat_ai", "chat_ai", "ELIE W AI Assistant", "مرحباً بك! أنا مساعدك الذكي في تطبيق ELIE W Messenger. كيف يمكنني مساعدتك اليوم؟", "", System.currentTimeMillis() - 1000 * 60 * 5, "TEXT", isOutgoing = false)
        )
        msgsAI.forEach { dao.insertMessage(it) }

        // Add Messages for Team EW
        val msgs2 = listOf(
            MessageEntity("m2_1", "chat_2", "user_team_1", "أحمد", "لقد أرسلت ملف التصميم الفاخر لشعار ELIE W", "", System.currentTimeMillis() - 1000 * 60 * 80, "FILE", fileUrl = "https://example.com/logo_gold.pdf", fileName = "ELIE_W_Logo_Vector.pdf", fileSize = "24.5 MB", isOutgoing = false),
            MessageEntity("m2_2", "chat_2", "chat_1", "Elie (Developer)", "أحمد: We have updated the design guidelines to support full high-contrast gold layouts.", "", System.currentTimeMillis() - 1000 * 60 * 60, "TEXT", isOutgoing = false)
        )
        msgs2.forEach { dao.insertMessage(it) }

        // 4. Add Calls
        val calls = listOf(
            CallEntity("call_1", "Elie (Developer)", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80", System.currentTimeMillis() - 1000 * 60 * 120, isVideo = true, isIncoming = true, isMissed = false, durationSeconds = 342),
            CallEntity("call_2", "أحمد (Team EW)", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80", System.currentTimeMillis() - 1000 * 60 * 360, isVideo = false, isIncoming = false, isMissed = false, durationSeconds = 120),
            CallEntity("call_3", "عائلة Family", "https://images.unsplash.com/photo-1511895426328-dc8714191300?auto=format&fit=crop&w=300&q=80", System.currentTimeMillis() - 1000 * 60 * 1440, isVideo = true, isIncoming = true, isMissed = true, durationSeconds = 0)
        )
        calls.forEach { dao.insertCall(it) }

        // 5. Add Stories
        val now = System.currentTimeMillis()
        val day = 24 * 60 * 60 * 1000L
        val stories = listOf(
            StoryEntity("story_1", "chat_1", "Elie (Developer)", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=600&q=80", "اللوجو الجديد فخم جداً! ✨", now - 1000 * 60 * 30, now + day),
            StoryEntity("story_2", "user_team_1", "أحمد", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80", "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=600&q=80", "العمل الدؤوب في مقر EW 🏢", now - 1000 * 60 * 120, now + day)
        )
        stories.forEach { dao.insertStory(it) }
    }
}
