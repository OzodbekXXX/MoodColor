# MoodColor Android Ilovasi

## 🎨 Telegram botingizni Android ilovaga aylantiring!

Bu loyiha MoodColor Telegram botining Android ilova versiyasini o'z ichiga oladi.

---

## 📋 Talablar

- Android Studio Hedgehog (2023.1.1) yoki yangiroq
- Kotlin 1.9.20
- Android SDK 34
- Gemini API kalit (ixtiyoriy)
- Firebase loyihasi (ixtiyoriy)

---

## 🚀 O'rnatish

### 1. Loyihani yuklab oling

```bash
cd MoodColor_Android
```

### 2. Android Studio'da oching

1. Android Studio ni oching
2. File > Open
3. `MoodColor_Android` papkasini tanlang

### 3. Build.gradle kiritng

Android Studio avtomatik ravishda Gradle sync qiladi.

### 4. (Firebase uchun) google-services.json qo'shing

1. [Firebase Console](https://console.firebase.google.com/) da yangi loyiha yarating
2. Android ilovani qo'shing (paket nomi: `com.moodcolor.app`)
3. `google-services.json` faylini yuklab oling
4. Faylni `app/` papkasiga joylashtiring

### 5. (Gemini API uchun) API kalit oling

1. [Google AI Studio](https://aistudio.google.com/) ga kiring
2. API kalit yarating
3. `MoodRepository.kt` faylida `YOUR_GEMINI_API_KEY` ni almashtiring

### 6. Ilovani ishga tushiring

Run > Run 'app'

---

## 📱 Ilova Xususiyatlari

- ✅ Rasm bo'yash interfeysi
- ✅ 12 ta rang tanlash
- ✅ 7 ta rasm qismi
- ✅ AI tahlil (Gemini)
- ✅ Offline tahlil rejimi
- ✅ Natijani baham ko'rish
- ✅ Foydalanuvchi profili

---

## 🏗️ Loyiha Struktura

```
app/src/main/java/com/moodcolor/app/
├── MainActivity.kt           # Asosiy faoliyat
├── data/
│   ├── model/
│   │   └── Models.kt        # Ma'lumot modellari
│   └── repository/
│       └── MoodRepository.kt # AI va tahlil mantig'i
└── ui/
    ├── screens/
    │   ├── MainScreen.kt    # Asosiy ekran + navigatsiya
    │   ├── HomeScreen.kt    # Bosh sahifa
    │   ├── DrawingScreen.kt  # Bo'yash ekrani
    │   ├── ResultScreen.kt  # Natija ekrani
    │   └── ProfileScreen.kt # Profil ekrani
    └── theme/
        ├── Color.kt         # Ranglar
        ├── Theme.kt          # Mavzu
        └── Type.kt          # Tipografiya
```

---

## 🎨 Ekranlar

### Bosh Sahifa
- Ilova logotipi va nomi
- "Boshlash" tugmasi
- Qisqacha qo'llanma

### Bo'yash Ekranni
- 300x300 rasm maydoni
- 7 ta qism tanlash
- 12 ta rang tanlash
- Real-time rang ko'rsatish

### Natija Ekranni
- AI tahlil natijasi
- Ranglar statistikasi
- Qayta boshlash tugmasi

### Profil Ekranni
- Foydalanuvchi ma'lumotlari
- Statistika
- Sozlamalar

---

## 🔧 Texnik detallar

| Jihat | Qiymat |
|-------|--------|
| Til | Kotlin |
| UI Framework | Jetpack Compose |
| Pattern | MVVM |
| AI | Google Gemini |
| Database | Firebase Firestore (ixtiyoriy) |
| Auth | Firebase Auth (ixtiyoriy) |

---

## 📚 O'rganish manbalari

- [Kotlin tutorial](https://developer.android.com/courses/android-basics-compose/course)
- [Jetpack Compose](https://developer.android.com/compose)
- [Gemini API](https://ai.google.dev/docs)
- [Firebase](https://firebase.google.com/docs)

---

## 🤝 Hissa qo'shish

1. Fork qiling
2. Branch yarating (`git checkout -b feature/amazing`)
3. Commit qiling (`git commit -m 'Add amazing feature'`)
4. Push qiling (`git push origin feature/amazing`)
5. Pull Request oching

---

## 📄 Litsenziya

MIT License

---

## 👨‍💻 Mualif

MoodColor Team

---

**Eslatma:** Bu ilova hozircha sinov rejimida. To'liq funksionallik uchun Gemini API va Firebase sozlamalari kerak.
