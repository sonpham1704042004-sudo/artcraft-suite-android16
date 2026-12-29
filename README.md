# ArtCraft Android 16 (API 36) — PhotoCraft Native Wrapper

Dự án Android 16 (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`) bọc trực tiếp **`PhotoCraft` Web/WASM (`v0.24.6`)** thành **app Android cài trực tiếp**, bật **GPU Acceleration (WebGPU / WebGL)** và hỗ trợ mở/lưu file.

## Cấu trúc dự án
- `app/src/main/AndroidManifest.xml` — cấu hình Android 16, `hardwareAccelerated="true"`, quyền mạng nội bộ.
- `app/src/main/java/com/artcraft/photocraft/MainActivity.kt` — WebView/GPU full-screen tải trực tiếp bản WASM cục bộ từ `assets/www/`.
- `app/build.gradle.kts` — cấu hình Gradle cho Android 16 (`API 36`).

## Build APK cài trực tiếp lên điện thoại
Chạy trên **Android Studio**, máy tính Linux/Windows/macOS, hoặc **GitHub Actions CI**:
```bash
# 1. Chép bộ file photocraft-web-0.24.6 vào app/src/main/assets/www/
# 2. Build APK:
./gradlew assembleDebug
# 3. Cài lên máy Android 16:
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
