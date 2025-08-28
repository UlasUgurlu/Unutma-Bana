# Unutma Bana - Uygulamayı Yayınlama Rehberi

## 📱 Önce Bilgisayarında Test Et

### Adım 1: Android Studio Kur
1. [Android Studio'yu indir](https://developer.android.com/studio)
2. Kur ve aç
3. Bu klasörü aç: "Open an Existing Project"

### Adım 2: Çalıştır
1. Yeşil ▶️ butonuna tıkla
2. Emülatör seç (yoksa oluştur)
3. Uygulamayı test et

---

## 🚀 Play Store'a Yüklemek İçin

### 1️⃣ Google'dan Anahtarları Al

**Google Maps:**
1. [console.cloud.google.com](https://console.cloud.google.com) → Yeni proje
2. "APIs & Services" → "Maps SDK for Android" aç
3. "Credentials" → API Key oluştur
4. Android kısıtlaması ekle

**Firebase:**
1. [console.firebase.google.com](https://console.firebase.google.com) → Yeni proje  
2. Android app ekle
3. `google-services.json` indir
4. `app/` klasörüne koy

**Anahtarları Yerleştir:**
`secrets.xml` dosyasını aç → API anahtarını yapıştır

### 2️⃣ İmzala

**Terminal aç, şunu yaz:**
```
keytool -genkey -v -keystore release-key.keystore -alias release -keyalg RSA -keysize 2048 -validity 10000
```

**Şifre sor → `keystore.properties` dosyasına yaz**

#### Şifreleri Gir:
`keystore.properties` dosyasını aç ve doldur:
```properties
storeFile=release-key.keystore
storePassword=YOUR_ACTUAL_STORE_PASSWORD
keyAlias=release
keyPassword=YOUR_ACTUAL_KEY_PASSWORD
```

### 3️⃣ Uygulamayı Hazırla

**Çift tıkla:**
```
build_verification.bat
```

**Bu otomatik yapar:**
- APK oluşturur
- Play Store dosyası hazırlar

---

## 📱 Play Store'a Yükle

### 1. Hazırla
- App simgesi
- 2-3 ekran görüntüsü  
- Açıklama yaz

### 2. Yükle
1. [play.google.com/console](https://play.google.com/console) → "Yeni uygulama"
2. `app-release.aab` dosyasını sürükle
3. Bilgileri doldur
4. "Yayınla" tıkla

---

## ❗ Dikkat

- API anahtarlarını kimseyle paylaşma
- Keystore dosyasını kaybet
- Gerçek telefonda test et

---

## 🔧 Sorun mu Var?

**"non-ASCII characters" hatası:**
- `gradle.properties` dosyasında `android.overridePathCheck=true` var mı kontrol et
- Yoksa ekle ve tekrar dene

**Diğer hatalar:**
1. `gradlew clean` yaz
2. API anahtarlarını kontrol et  
3. Dosyalar doğru yerde mi bak

**Açılmıyorsa:**
- Android Studio'da hata mesajlarına bak
- İzinleri ver
