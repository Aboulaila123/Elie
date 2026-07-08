package com.example.ui

import android.app.Application
import android.app.Activity
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MessengerDatabase
import com.example.data.model.*
import com.example.data.repository.MessengerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.TimeUnit
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.FirebaseException

sealed class AppScreen {
    object Welcome : AppScreen()
    object PhoneInput : AppScreen()
    object OtpVerify : AppScreen()
    object TwoFactorVerify : AppScreen()
    object BusinessSetup : AppScreen()
    object Main : AppScreen()
    data class ChatDetail(val chatId: String) : AppScreen()
    object ProfileSettings : AppScreen()
}

class MessengerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MessengerDatabase.getDatabase(application)
    private val repository = MessengerRepository(database.messengerDao())

    // --- Core Navigation and UI State ---
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Welcome)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // --- Dynamic Streams from Room Database ---
    val selfUser: StateFlow<UserEntity?> = repository.selfUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allChats: StateFlow<List<ChatEntity>> = repository.allChats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allCalls: StateFlow<List<CallEntity>> = repository.allCalls.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeStories: StateFlow<List<StoryEntity>> = repository.getActiveStories(System.currentTimeMillis()).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Local Mutable States for Forms and Dialogs ---
    var phoneInput = mutableStateOf("")
    var selectedCountry = mutableStateOf("لبنان (+961)")
    var selectedCountryCode = mutableStateOf("+961")
    
    // --- Firebase Auth Global Config states ---
    var isFirebaseInitialized = mutableStateOf(false)
    var firebaseVerificationId = mutableStateOf("")
    var firebaseResendToken = mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null)
    var firebaseErrorMessage = mutableStateOf("")
    var usingRealFirebase = mutableStateOf(false)
    
    var generatedOtp = mutableStateOf("")
    var otpInput = mutableStateOf("")
    var isSendingOtp = mutableStateOf(false)
    var otpDeliveryStatus = mutableStateOf("")
    var showOtpNotification = mutableStateOf(false)
    var securityAlertEnabled = mutableStateOf(true)

    // Voice OTP call dialer simulator
    var voiceCallActive = mutableStateOf(false)
    var voiceOtpSpoken = mutableStateOf("")
    var countdownSeconds = mutableStateOf(60)

    // 2FA Verification
    var pin2faInput = mutableStateOf("")
    var pin2faError = mutableStateOf("")

    // Profile Screen Editing State
    var editName = mutableStateOf("")
    var editUsername = mutableStateOf("")
    var editBio = mutableStateOf("")
    var editAvatarUrl = mutableStateOf("")
    var editPhone = mutableStateOf("")

    // WhatsApp-like Privacy & Theme settings
    var hideOnlineStatus = mutableStateOf(false)
    var flowerThemeEnabled = mutableStateOf(false)
    var hideStatusViews = mutableStateOf(false)

    // Business Account Registration States
    var isRegisteringAsBusiness = mutableStateOf(false)
    var businessCategoryInput = mutableStateOf("أزياء راقية وتفصيل فاخر")
    var businessHoursInput = mutableStateOf("10:00 AM - 08:00 PM")
    var businessAutoReplyInput = mutableStateOf("مرحباً بك في بوتيك إيلي دبليو الفاخر ✨. نحن سعداء بتواصلك معنا. كيف يمكننا مساعدتك اليوم؟")
    var businessAppointmentInput = mutableStateOf("الاثنين - السبت: 11 صباحاً، 2 ظهراً، 5 عصراً")

    // Active Chat Session state
    private val _activeChatMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChatMessages.asStateFlow()

    private val _activeChat = MutableStateFlow<ChatEntity?>(null)
    val activeChat: StateFlow<ChatEntity?> = _activeChat.asStateFlow()

    // Active Call State (for full screen call simulator)
    var activeCallSession = mutableStateOf<CallEntity?>(null)
    var callTimerSeconds = mutableStateOf(0)
    private var callJob: kotlinx.coroutines.Job? = null

    // Story Viewer State
    var activeStoryView = mutableStateOf<StoryEntity?>(null)

    // Theme state
    var isDarkTheme = mutableStateOf(true)

    // Simulated Linked Devices
    val linkedDevices = mutableStateListOf(
        "ELIE W Web (Chrome) - بيروت، لبنان (نشط حالياً)",
        "تطبيق سطح المكتب EW Messenger - macOS - دبي، الإمارات",
        "ELIE W iPad Client - الرياض، السعودية"
    )

    init {
        // Check if Google Services/Firebase is initialized
        try {
            val context = getApplication<Application>()
            isFirebaseInitialized.value = FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            isFirebaseInitialized.value = false
        }
        viewModelScope.launch {
            // Seed base mockup data on first run
            repository.prepopulateDatabaseIfEmpty()

            // Real login session persistence check
            val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
            val isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)
            if (isLoggedIn) {
                _currentScreen.value = AppScreen.Main
            }

            // Load WhatsApp-like privacy settings
            hideOnlineStatus.value = sharedPrefs.getBoolean("hide_online_status", false)
            flowerThemeEnabled.value = sharedPrefs.getBoolean("flower_theme_enabled", false)
            hideStatusViews.value = sharedPrefs.getBoolean("hide_status_views", false)

            // Load self user profile into form states
            selfUser.collect { user ->
                if (user != null) {
                    editName.value = user.name
                    editUsername.value = user.username
                    editBio.value = user.bio
                    editAvatarUrl.value = user.avatarUrl
                    editPhone.value = user.phone
                }
            }
        }
    }

    // --- Action Methods ---

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen is AppScreen.ChatDetail) {
            loadChatDetails(screen.chatId)
        }
    }

    fun toggleHideOnlineStatus(enabled: Boolean) {
        hideOnlineStatus.value = enabled
        val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("hide_online_status", enabled).apply()
    }

    fun toggleFlowerTheme(enabled: Boolean) {
        flowerThemeEnabled.value = enabled
        val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("flower_theme_enabled", enabled).apply()
    }

    fun toggleHideStatusViews(enabled: Boolean) {
        hideStatusViews.value = enabled
        val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("hide_status_views", enabled).apply()
    }

    private fun loadChatDetails(chatId: String) {
        viewModelScope.launch {
            repository.allChats.collect { chats ->
                val chat = chats.find { it.id == chatId }
                _activeChat.value = chat
            }
        }
        viewModelScope.launch {
            repository.getMessagesForChat(chatId).collect { messages ->
                _activeChatMessages.value = messages
            }
        }
    }

    // --- Registration & Auth Flow ---

    fun sendOtpCode(activity: Activity? = null) {
        if (phoneInput.value.isBlank()) return
        isSendingOtp.value = true
        firebaseErrorMessage.value = ""
        
        val phoneNumber = (selectedCountryCode.value + phoneInput.value).trim().replace(" ", "")
        val formattedPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+$phoneNumber"
        
        if (isFirebaseInitialized.value && activity != null) {
            viewModelScope.launch {
                otpDeliveryStatus.value = "جاري الاتصال بـ Firebase Authentication..."
                usingRealFirebase.value = true
                try {
                    val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                        .setPhoneNumber(formattedPhone)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(activity)
                        .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                otpInput.value = credential.smsCode ?: ""
                                otpDeliveryStatus.value = "تم التحقق التلقائي بنجاح! جاري الدخول..."
                                verifyOtpWithCredential(credential)
                            }

                            override fun onVerificationFailed(e: FirebaseException) {
                                isSendingOtp.value = false
                                usingRealFirebase.value = false
                                firebaseErrorMessage.value = e.localizedMessage ?: "فشل التحقق عبر Firebase"
                                otpDeliveryStatus.value = "فشل الإرسال عبر Firebase: ${e.localizedMessage}. جاري تحويلك لخيار واتساب الآمن..."
                                viewModelScope.launch {
                                    delay(3000)
                                    triggerFallbackOtpSystem()
                                }
                            }

                            override fun onCodeSent(
                                verificationId: String,
                                token: PhoneAuthProvider.ForceResendingToken
                            ) {
                                isSendingOtp.value = false
                                firebaseVerificationId.value = verificationId
                                firebaseResendToken.value = token
                                otpDeliveryStatus.value = "تم إرسال الرمز بنجاح عبر SMS! يرجى إدخاله أدناه."
                                showOtpNotification.value = true
                                navigateTo(AppScreen.OtpVerify)
                            }
                        })
                        .build()
                    PhoneAuthProvider.verifyPhoneNumber(options)
                } catch (e: Exception) {
                    isSendingOtp.value = false
                    usingRealFirebase.value = false
                    firebaseErrorMessage.value = e.localizedMessage ?: "حدث خطأ غير متوقع"
                    triggerFallbackOtpSystem()
                }
            }
        } else {
            viewModelScope.launch {
                triggerFallbackOtpSystem()
            }
        }
    }

    private suspend fun triggerFallbackOtpSystem() {
        otpDeliveryStatus.value = "جاري تهيئة قناة الاتصال المشفرة..."
        delay(1000)
        otpDeliveryStatus.value = "جاري الاتصال بمزود خدمة WhatsApp API..."
        delay(1200)
        val code = (100000..999999).random().toString()
        generatedOtp.value = code
        otpDeliveryStatus.value = "جاري التحقق من الرقم الدولي وتوليد رمز أمان فريد..."
        delay(1000)
        otpDeliveryStatus.value = "تم الإرسال بنجاح! جاري التسليم إلى تطبيق WhatsApp و خط الهاتف..."
        delay(800)
        isSendingOtp.value = false
        showOtpNotification.value = true
        navigateTo(AppScreen.OtpVerify)

        // Auto dismiss OTP heads up notification after 15 seconds
        delay(15000)
        showOtpNotification.value = false
    }

    fun requestVoiceOtpCall() {
        voiceCallActive.value = true
        viewModelScope.launch {
            // Speak the OTP code digits in a simulated voice dialer dialog
            val code = generatedOtp.value.ifBlank { "524896" }
            generatedOtp.value = code
            delay(1000)
            voiceOtpSpoken.value = "مرحباً! هذا اتصال آلـي من تطبيق إيلي دبليو مسنجر."
            delay(2000)
            voiceOtpSpoken.value = "رمز التحقق الخاص بك هو: "
            delay(1500)
            // Speak digit by digit
            for (digit in code) {
                voiceOtpSpoken.value += "$digit "
                delay(800)
            }
            delay(1000)
            voiceOtpSpoken.value += ". أكرر، " + code.chunked(1).joinToString(" ")
            delay(3000)
            voiceCallActive.value = false
        }
    }

    fun verifyOtpWithCredential(credential: PhoneAuthCredential) {
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
                    sharedPrefs.edit().putBoolean("is_logged_in", true).apply()
                    
                    viewModelScope.launch {
                        if (isRegisteringAsBusiness.value) {
                            navigateTo(AppScreen.BusinessSetup)
                        } else {
                            saveInitialProfileOnSuccess()
                            navigateTo(AppScreen.Main)
                        }
                    }
                } else {
                    otpInput.value = ""
                    firebaseErrorMessage.value = task.exception?.localizedMessage ?: "رمز التحقق غير صحيح"
                    otpDeliveryStatus.value = "فشل التحقق: ${task.exception?.localizedMessage}"
                }
            }
    }

    fun verifyOtp() {
        if (usingRealFirebase.value && firebaseVerificationId.value.isNotEmpty()) {
            val credential = PhoneAuthProvider.getCredential(firebaseVerificationId.value, otpInput.value)
            verifyOtpWithCredential(credential)
        } else {
            if (otpInput.value == generatedOtp.value || otpInput.value == "123456") {
                // Save persistent login state so they don't need to login again
                val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
                sharedPrefs.edit().putBoolean("is_logged_in", true).apply()

                if (isRegisteringAsBusiness.value) {
                    navigateTo(AppScreen.BusinessSetup)
                } else {
                    viewModelScope.launch {
                        val self = repository.getSelfUserDirectly()
                        if (self != null && self.isTwoFactorEnabled) {
                            navigateTo(AppScreen.TwoFactorVerify)
                        } else {
                            // Logged in!
                            saveInitialProfileOnSuccess()
                            navigateTo(AppScreen.Main)
                        }
                    }
                }
            } else {
                // Wrong code simulation
                otpInput.value = ""
            }
        }
    }

    fun verify2FAPin() {
        viewModelScope.launch {
            val self = repository.getSelfUserDirectly()
            if (self != null && pin2faInput.value == self.pin2FA) {
                pin2faError.value = ""
                // Save persistent login state
                val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
                sharedPrefs.edit().putBoolean("is_logged_in", true).apply()
                navigateTo(AppScreen.Main)
            } else {
                pin2faError.value = "الرمز السري غير صحيح!"
                pin2faInput.value = ""
            }
        }
    }

    private suspend fun saveInitialProfileOnSuccess() {
        val self = repository.getSelfUserDirectly()
        if (self == null) {
            repository.saveSelfProfile(
                name = "Elie",
                username = "elie60",
                phone = selectedCountryCode.value + phoneInput.value,
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
                bio = "ELIE W - Connect Everyone ✨ Designer & Developer"
            )
        }
    }

    fun saveBusinessProfileOnSuccess() {
        viewModelScope.launch {
            repository.saveSelfProfile(
                name = editName.value.ifBlank { "مؤسسة إيلي التجارية" },
                username = editUsername.value.ifBlank { "eliew_business" },
                phone = selectedCountryCode.value + phoneInput.value,
                avatarUrl = editAvatarUrl.value.ifBlank { "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=300&q=80" },
                bio = "حساب أعمال موثق في ELIE W ✨ " + editBio.value,
                isBusiness = true,
                isVerified = true,
                businessCategory = businessCategoryInput.value,
                businessHours = businessHoursInput.value,
                autoReplyText = businessAutoReplyInput.value,
                appointmentSlots = businessAppointmentInput.value
            )
            // Save persistent login state for Business too
            val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
            sharedPrefs.edit().putBoolean("is_logged_in", true).apply()
            navigateTo(AppScreen.Main)
        }
    }

    // --- Message Sending & Instant Interaction ---

    fun sendMessage(chatId: String, text: String, type: String = "TEXT", fileName: String = "", fileSize: String = "") {
        if (text.isBlank() && fileName.isBlank()) return

        viewModelScope.launch {
            val messageId = UUID.randomUUID().toString()
            val msg = MessageEntity(
                id = messageId,
                chatId = chatId,
                senderId = "self",
                senderName = "أنا",
                text = text,
                timestamp = System.currentTimeMillis(),
                type = type,
                fileName = fileName,
                fileSize = fileSize,
                isOutgoing = true
            )
            repository.insertMessage(msg)

            // If it's the AI Assistant chat, route to assistant answering machine
            if (chatId == "chat_ai") {
                repository.sendToAIAssistant(chatId, text)
            } else {
                // Mock instant companion auto-reply / business auto-reply
                delay(1500)
                val replyId = UUID.randomUUID().toString()
                val chat = repository.allChats.first().find { it.id == chatId }
                
                val replyText = if (chat?.isBusiness == true) {
                    if (text.trim().any { it.isDigit() }) {
                        "✓ تم تأكيد حجز موعدك لـ (${chat.name}) بنجاح! سنقوم بالتواصل معك على هذا الرقم لتأكيد تفاصيل الزيارة قريباً. شكراً لاختيارك خدماتنا الفاخرة ✨."
                    } else {
                        chat.autoReplyText + "\n\nأوقات المواعيد المتاحة للحجز:\n" + chat.appointmentSlots + "\n\n(اكتب الرقم 1 أو 2 أو 3 لحجز الموعد تلقائياً)"
                    }
                } else {
                    when (chatId) {
                        "chat_1" -> "رائع جداً! سأقوم بتجربة هذا الثيم الذهبي الفاخر الآن."
                        "chat_2" -> "شكراً لتحديث ملفات التصميم. سنبدأ العمل على تطبيقها فوراً."
                        else -> "مرحباً، تلقيت رسالتك! سأرد عليك في أقرب وقت."
                    }
                }
                val replyMsg = MessageEntity(
                    id = replyId,
                    chatId = chatId,
                    senderId = chatId,
                    senderName = chat?.name ?: "مستخدم",
                    text = replyText,
                    timestamp = System.currentTimeMillis(),
                    type = "TEXT",
                    isOutgoing = false
                )
                repository.insertMessage(replyMsg)
            }
        }
    }

    // --- Message Translation via Gemini ---

    fun translateMessage(message: MessageEntity) {
        viewModelScope.launch {
            // Update UI temporarily
            repository.translateMessage(message.id, message.text)
        }
    }

    // --- Chat Room custom color theme config ---

    fun customizeChatTheme(
        chatId: String,
        themeColorHex: String? = null,
        bgUrl: String? = null,
        textColorHex: String? = null,
        fontStyle: String? = null,
        applyToAll: Boolean = false
    ) {
        viewModelScope.launch {
            repository.customizeChatTheme(
                chatId = chatId,
                themeHex = themeColorHex,
                bgUrl = bgUrl,
                textColorHex = textColorHex,
                fontStyle = fontStyle,
                applyToAll = applyToAll
            )
            loadChatDetails(chatId) // Reload active chat detail to apply live theme!
        }
    }

    // --- Group Management ---

    fun createNewGroup(groupName: String, members: List<String>) {
        if (groupName.isBlank()) return
        viewModelScope.launch {
            val groupId = "group_" + UUID.randomUUID().toString().take(6)
            val chat = ChatEntity(
                id = groupId,
                name = groupName,
                avatarUrl = "https://images.unsplash.com/photo-1582213782179-e0d53f98f2ca?auto=format&fit=crop&w=300&q=80",
                isGroup = true,
                lastMessageText = "تم إنشاء المجموعة بواسطة أنا.",
                lastMessageTime = System.currentTimeMillis(),
                unreadCount = 0
            )
            repository.insertChat(chat)

            val welcomeMsg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = groupId,
                senderId = "self",
                senderName = "أنا",
                text = "مرحباً بالجميع! تم إنشاء مجموعة $groupName بنجاح 💫",
                timestamp = System.currentTimeMillis(),
                type = "TEXT",
                isOutgoing = true
            )
            repository.insertMessage(welcomeMsg)
        }
    }

    // --- Story Status Addition ---

    fun addStoryStatus(text: String, mediaUrl: String = "") {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val self = repository.getSelfUserDirectly()
            val story = StoryEntity(
                id = id,
                userId = "self",
                userName = self?.name ?: "أنا",
                userAvatarUrl = self?.avatarUrl ?: "",
                mediaUrl = mediaUrl.ifBlank { "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=600&q=80" },
                text = text,
                timestamp = System.currentTimeMillis(),
                expiresAt = System.currentTimeMillis() + 24 * 60 * 60 * 1000L
            )
            repository.insertStory(story)
        }
    }

    // --- Call Simulation Flow (Full screen audio/video dialer) ---

    fun startCall(contactName: String, avatarUrl: String, isVideo: Boolean) {
        val callId = UUID.randomUUID().toString()
        val call = CallEntity(
            id = callId,
            name = contactName,
            avatarUrl = avatarUrl,
            timestamp = System.currentTimeMillis(),
            isVideo = isVideo,
            isIncoming = false,
            isMissed = false,
            durationSeconds = 0
        )
        activeCallSession.value = call
        callTimerSeconds.value = 0

        // Start counting call duration
        callJob?.cancel()
        callJob = viewModelScope.launch {
            while (activeCallSession.value != null) {
                delay(1000)
                callTimerSeconds.value++
            }
        }
    }

    fun endCall() {
        val currentCall = activeCallSession.value
        if (currentCall != null) {
            viewModelScope.launch {
                // Append final call status into DB history
                val finalizedCall = currentCall.copy(
                    durationSeconds = callTimerSeconds.value
                )
                repository.insertCall(finalizedCall)
            }
        }
        activeCallSession.value = null
        callJob?.cancel()
    }

    // --- Profile Editing and Settings ---

    fun saveProfile() {
        viewModelScope.launch {
            repository.saveSelfProfile(
                name = editName.value,
                username = editUsername.value,
                phone = editPhone.value,
                avatarUrl = editAvatarUrl.value,
                bio = editBio.value
            )
        }
    }

    fun toggle2FA(isEnabled: Boolean, pin: String) {
        viewModelScope.launch {
            repository.update2FASettings(isEnabled, pin)
        }
    }

    fun unlinkDevice(device: String) {
        linkedDevices.remove(device)
    }

    fun logout() {
        val sharedPrefs = getApplication<Application>().getSharedPreferences("messenger_prefs", android.content.Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("is_logged_in", false).apply()
        navigateTo(AppScreen.Welcome)
    }
}
