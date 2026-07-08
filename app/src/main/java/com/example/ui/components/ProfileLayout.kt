package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.AppScreen
import com.example.ui.MessengerViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileLayout(viewModel: MessengerViewModel) {
    val selfUser by viewModel.selfUser.collectAsState()

    var name by viewModel.editName
    var username by viewModel.editUsername
    var bio by viewModel.editBio
    var avatarUrl by viewModel.editAvatarUrl

    var showTwoFactorPinDialog by remember { mutableStateOf(false) }
    var pinSetupInput by remember { mutableStateOf("") }

    val themeIsDark = LocalThemeIsDark.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إعدادات الملف الشخصي والأمان", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.Main) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveProfile()
                        viewModel.navigateTo(AppScreen.Main)
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "حفظ", tint = GoldPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Image Section
            item {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                ) {
                    if (avatarUrl.isBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "أنا", tint = ObsidianBg, modifier = Modifier.size(48.dp))
                        }
                    } else {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "الصورة الشخصية",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = selfUser?.phone ?: "+961 70 123 456",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Editable profile form fields
            item {
                Text(
                    text = "بيانات الحساب الشخصي",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم العرض") },
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = "الاسم") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface)
                )

                var phone by viewModel.editPhone

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "رقم الهاتف") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("اسم المستخدم @username") },
                    leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = "اسم المستخدم") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface)
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("الحالة الشخصية (Bio)") },
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = "نبذة") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface),
                    maxLines = 2
                )

                OutlinedTextField(
                    value = avatarUrl,
                    onValueChange = { avatarUrl = it },
                    label = { Text("رابط صورة الملف الشخصي") },
                    leadingIcon = { Icon(Icons.Default.Image, contentDescription = "صورة") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface)
                )

                Text(
                    text = "اضغط لاختيار صورة شخصية جاهزة راقية (أو زهور 🌸):",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                val presets = listOf(
                    Pair("زهور كرز 🌸", "https://images.unsplash.com/photo-1522748906645-95d8adfd52c7?auto=format&fit=crop&w=300&q=80"),
                    Pair("جوري أحمر 🌹", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=300&q=80"),
                    Pair("أقحوان ذهبي 🌼", "https://images.unsplash.com/photo-1597848212624-a19eb35e2651?auto=format&fit=crop&w=300&q=80"),
                    Pair("ورد ربيعي 🌺", "https://images.unsplash.com/photo-1550950158-d0d960dff51b?auto=format&fit=crop&w=300&q=80"),
                    Pair("المطور Elie 👨‍💻", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80"),
                    Pair("سيدة راقية 👸", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80"),
                    Pair("رجل أعمال 🧔", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80")
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(presets) { preset ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { avatarUrl = preset.second }
                                .width(74.dp)
                        ) {
                            AsyncImage(
                                model = preset.second,
                                contentDescription = preset.first,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (avatarUrl == preset.second) 2.dp else 1.dp,
                                        color = if (avatarUrl == preset.second) GoldPrimary else Color.Gray.copy(alpha = 0.4f),
                                        shape = CircleShape
                                    ),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preset.first,
                                color = if (avatarUrl == preset.second) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp,
                                fontWeight = if (avatarUrl == preset.second) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Privacy and Security Alerts Section
            item {
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    text = "الحماية والأمان المتقدم",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تنبيهات تسجيل الدخول والأمان", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("استلم تنبيه فوري في حال تم رصد محاولة دخول لحسابك من متصفح أو جهاز غير معروف.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = viewModel.securityAlertEnabled.value,
                                onCheckedChange = { viewModel.securityAlertEnabled.value = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = Color(0xFF2C2415))
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Two Factor verification
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("التحقق بخطوتين (2FA)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("تأمين حسابك بشكل كامل بطلب كلمة سر إضافية من 4 أرقام عند تسجيل الدخول مجدداً.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = selfUser?.isTwoFactorEnabled == true,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        showTwoFactorPinDialog = true
                                    } else {
                                        viewModel.toggle2FA(false, "")
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = Color(0xFF2C2415))
                            )
                        }

                        if (selfUser?.isTwoFactorEnabled == true) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ميزة 2FA مفعلة بنجاح بكلمة سر مشفرة.",
                                color = GoldPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // WhatsApp-like Privacy & Customization Settings
            item {
                Text(
                    text = "إعدادات الخصوصية والسمات (شبيهة بواتساب)",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        
                        // 1. Hide Online Status (إخفاء حالة الاتصال بالإنترنت)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إخفاء حالة الاتصال (آخر ظهور)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("عند تفعيل هذا الخيار، لن يتمكن الآخرون من رؤية حالتك كـ 'متصل حالياً' وسيتم عرضها كـ 'مخفي'.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = viewModel.hideOnlineStatus.value,
                                onCheckedChange = { viewModel.toggleHideOnlineStatus(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = Color(0xFF2C2415))
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // 2. Hide Status Views / Anonymous viewing (إخفاء مشاهدة الحالة)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إخفاء مشاهدة الحالات (مشاهدة خفية)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("تصفح حالات وقصص جهات الاتصال بخصوصية كاملة دون ظهور اسمك في قائمة المشاهدين لديهم.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = viewModel.hideStatusViews.value,
                                onCheckedChange = { viewModel.toggleHideStatusViews(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = Color(0xFF2C2415))
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // 3. Flower Theme / Setting flowers (تفعيل سمة الزهور الفاخرة)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("وضع زهور / تفعيل سمة الزهور 🌸", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("تزيين واجهة الدردشة وخلفيات المحادثات بنقوش الزهور الراقية والبتلات المتساقطة الوردية الفخمة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = viewModel.flowerThemeEnabled.value,
                                onCheckedChange = { viewModel.toggleFlowerTheme(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = Color(0xFF2C2415))
                            )
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))
            }

            // Linked Devices List
            item {
                Text(
                    text = "الأجهزة المرتبطة بالجلسة",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                if (viewModel.linkedDevices.isEmpty()) {
                    Text("لا توجد أجهزة نشطة أخرى.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            viewModel.linkedDevices.forEach { device ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Devices, contentDescription = "أجهزة", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(device, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                    }

                                    IconButton(onClick = { viewModel.unlinkDevice(device) }) {
                                        Icon(Icons.Default.Cancel, contentDescription = "إنهاء", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }

            // Logout & Reset Section
            item {
                Button(
                    onClick = {
                        viewModel.saveProfile()
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "خروج", tint = TextWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل الخروج", color = TextWhite, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Two-Step verification PIN selector dialog
    if (showTwoFactorPinDialog) {
        AlertDialog(
            onDismissRequest = { showTwoFactorPinDialog = false },
            containerColor = ObsidianSurface,
            modifier = Modifier.border(1.dp, GoldPrimary, RoundedCornerShape(16.dp)),
            title = { Text("تعيين كلمة السر لحماية 2FA", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("الرجاء إدخال رمز أمان مكوّن من 4 أرقام لتأمين الحساب:", color = TextWhite, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = pinSetupInput,
                        onValueChange = {
                            if (it.length <= 4) pinSetupInput = it
                        },
                        label = { Text("الرمز السري (4 أرقام)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.toggle2FA(true, pinSetupInput)
                        pinSetupInput = ""
                        showTwoFactorPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                    enabled = pinSetupInput.length == 4
                ) {
                    Text("تأكيد وتفعيل", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTwoFactorPinDialog = false }, colors = ButtonDefaults.textButtonColors(contentColor = GoldPrimary)) {
                    Text("إلغاء")
                }
            }
        )
    }
}
