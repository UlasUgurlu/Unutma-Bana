# Unutma Bana - Üretim Ortamı Gereksinimleri

## 📋 Gerekli Bağımlılıklar ve Konfigürasyonlar

### 1. **Google Services API Keys**
```gradle
// app/build.gradle.kts içine eklenecek:
dependencies {
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")
}
```

### 2. **API Anahtarları ve Konfigürasyon**

#### Google Maps API Key
```xml
<!-- app/src/main/res/values/secrets.xml -->
<resources>
    <string name="google_maps_key">YOUR_GOOGLE_MAPS_API_KEY_HERE</string>
</resources>
```

#### Manifest Güncellemeleri
```xml
<!-- app/src/main/AndroidManifest.xml -->
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<application>
    <meta-data
        android:name="com.google.android.geo.API_KEY"
        android:value="@string/google_maps_key" />
</application>
```

### 3. **Firebase Kurulumu (Gerçek Backend için)**

#### Firebase Dependencies
```gradle
// app/build.gradle.kts
dependencies {
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")
}
```

#### Firebase Configuration
```json
// app/google-services.json (Firebase Console'dan indirilecek)
```

### 4. **Profil Fotoğrafları için Cloud Storage**

#### Image Loading
```gradle
dependencies {
    implementation("io.coil-kt:coil-compose:2.5.0")
}
```

### 5. **Push Notifications (FCM)**

#### FCM Service
```kotlin
// FirebaseMessagingService implementasyonu gerekli
class UnutmaBanaFirebaseMessagingService : FirebaseMessagingService()
```

### 6. **Gerçek Zamanlı Senkronizasyon**

#### Firestore Real-time Updates
```kotlin
// Firestore listeners ile gerçek zamanlı güncellemeler
```

## 🛠️ Kurulum Adımları

### 1. Google Cloud Console
1. Google Cloud Console'a gidip proje oluşturun
2. Maps SDK for Android'i etkinleştirin
3. Places API'yi etkinleştirin
4. API anahtarı oluşturun ve kısıtlamaları ayarlayın

### 2. Firebase Console
1. Firebase Console'da proje oluşturun
2. Android uygulamasını ekleyin
3. Authentication'ı etkinleştirin (Email/Password)
4. Firestore Database oluşturun
5. Cloud Storage bucket'ını oluşturun
6. Cloud Messaging'i etkinleştirin

### 3. Uygulama Konfigürasyonu
1. google-services.json dosyasını app/ klasörüne ekleyin
2. API anahtarlarını secrets.xml'e ekleyin
3. Proguard kurallarını ekleyin

### 4. İzinler ve Güvenlik
```kotlin
// Runtime permission handling için
implementation("com.google.accompanist:accompanist-permissions:0.32.0")
```

## 🔐 Güvenlik Gereksinimleri

### API Key Güvenliği
- API anahtarlarını bundle restriction ile sınırlayın
- Package name ve SHA-1 fingerprint ekleyin

### Firestore Güvenlik Kuralları
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    match /connections/{connectionId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## 📊 Performans Optimizasyonları

### 1. **Veritabanı İndeksleri**
```javascript
// Firestore composite indexes gerekli
// users: email, isCurrentUser
// connections: userId, isAccepted
// reminders: userId, nextTriggerAt
```

### 2. **Image Optimization**
```kotlin
// Coil ile image caching ve compression
implementation("io.coil-kt:coil-gif:2.5.0")
```

### 3. **Background Processing**
```kotlin
// WorkManager ile background sync
implementation("androidx.work:work-runtime-ktx:2.9.0")
```

## 🚀 Deployment Checklist

### Play Store Requirements
- [ ] App signing key oluşturuldu
- [ ] Privacy policy hazırlandı
- [ ] Terms of service hazırlandı
- [ ] App icons (adaptive) hazırlandı
- [ ] Screenshots hazırlandı
- [ ] Store listing metinleri hazırlandı

### Technical Requirements
- [ ] ProGuard/R8 kuralları eklendi
- [ ] Crash reporting (Firebase Crashlytics) eklendi
- [ ] Analytics events tanımlandı
- [ ] Performance monitoring eklendi

## 💰 Maliyet Tahmini (Aylık)

### Google Cloud
- Maps API: $0-200 (kullanıma göre)
- Places API: $0-50 (kullanıma göre)

### Firebase
- Authentication: Ücretsiz (10K kullanıcıya kadar)
- Firestore: $0-25 (read/write operasyonlarına göre)
- Storage: $0-10 (dosya boyutuna göre)
- Cloud Functions: $0-20 (çağrı sayısına göre)

### Toplam Tahmini: $0-305/ay (kullanıcı sayısına göre değişir)

## 📱 Test Gereksinimleri

### Unit Tests
```kotlin
// Repository, UseCase ve ViewModel testleri
testImplementation("junit:junit:4.13.2")
testImplementation("org.mockito:mockito-core:5.7.0")
```

### UI Tests
```kotlin
// Compose UI testleri
androidTestImplementation("androidx.compose.ui:ui-test-junit4:$compose_version")
```

### Integration Tests
```kotlin
// Room database testleri
androidTestImplementation("androidx.room:room-testing:$room_version")
```
