# Elie - Messaging Application

تطبيق رسائل فورية متكامل مشابه للواتس آب بميزات متقدمة.

## ✨ الميزات

### المصادقة (Authentication)
- ✅ تسجيل عبر رقم الهاتف مع دعم جميع أكواد الدول
- ✅ تسجيل عبر البريد الإلكتروني
- ✅ التحقق بواسطة OTP
- ✅ تسجيل الدخول آمن

### الرسائل (Messaging)
- ✅ رسائل نصية فورية
- ✅ إرسال الصور والملفات
- ✅ إرسال الرسائل الصوتية
- ✅ دعم الرسائل المجموعة
- ✅ تأكيد الاستقبال والقراءة
- ✅ الرد على الرسائل (Reply)
- ✅ تعديل الرسائل
- ✅ حذف الرسائل

### المكالمات (Calls)
- ✅ مكالمات صوتية
- ✅ مكالمات فيديو
- ✅ تقارير المكالمات

### ميزات إضافية
- ✅ آخر ظهور (Last Seen)
- ✅ حالة "يكتب الآن" (Typing Status)
- ✅ كتم الإشعارات
- ✅ تثبيت المحادثات
- ✅ البحث عن المستخدمين
- ✅ ملف شخصي قابل للتخصيص

## 🛠️ التكنولوجيا

- **Language**: Kotlin
- **Architecture**: MVVM + Clean Architecture
- **Database**: Room Database
- **Backend**: Firebase
- **Networking**: Retrofit + OkHttp
- **UI**: Material Design 3
- **Calling**: Agora SDK
- **Dependency Injection**: Hilt
- **Async**: Coroutines & Flow

## 📁 هيكل المشروع

```
app/src/main/
├── java/com/elie/messaging/
│   ├── presentation/      # UI Layers (Activities, Fragments)
│   ├── domain/           # Business Logic & Repositories
│   ├── data/             # Data Layer (Database, API)
│   └── service/          # Background Services
├── res/                  # Resources
└── AndroidManifest.xml
```

## 🚀 البدء

### المتطلبات
- Android Studio Arctic Fox أو أحدث
- SDK 24+
- JDK 17

### الخطوات
1. استنساخ المستودع
2. فتح المشروع في Android Studio
3. إضافة google-services.json (Firebase)
4. تشغيل Sync Gradle
5. تشغيل التطبيق

## 📄 الترخيص

هذا المشروع مرخص تحت MIT License

---

تم الإنشاء بواسطة Aboulaila123 ❤️
