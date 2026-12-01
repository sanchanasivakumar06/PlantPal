# 🌱 PlantPal: Smart Plant Leaf Disease & Pest Scanner

> **24X504 Mobile App Lab — Final Capstone Project**  
> An on-device, offline-first Android application and companion FastAPI web platform that scans plant leaves, identifies diseases or pest damage across 17 Solanaceae classes, and provides organic and chemical remedies with real-time microclimate fungal risk warnings.

---

## 📥 APK & API Download Links

### Direct Android APK Download (v1.0.0)
- **GitHub Direct APK Download:**  
  👉 [**Download PlantPal.apk**](https://github.com/sanchanasivakumar06/PlantPal/raw/main/website/PlantPal.apk)
- **Repository APK File:** [`website/PlantPal.apk`](website/PlantPal.apk)

### Local / LAN API Download Endpoints (when running `website/server.py`)
| Endpoint | Method | Description |
|---|---|---|
| `http://localhost:8080/api/download` | `GET` / `HEAD` | Streams `PlantPal.apk` with `application/vnd.android.package-archive` headers |
| `http://localhost:8080/download` | `GET` / `HEAD` | Alias for APK file download |
| `http://localhost:8080/PlantPal.apk` | `GET` / `HEAD` | Direct APK static path for mobile browsers & QR scanners |
| `http://localhost:8080/api/download-info` | `GET` | Returns JSON with detected LAN IP, phone download URL, API download URL, and QR code URL |

> **Installing on Android (including Samsung One UI / Galaxy S23 Ultra):**
> 1. Download `PlantPal.apk` from the link above or via `/api/download`.
> 2. On Samsung devices running One UI 6+, temporarily disable **Settings → Security and privacy → Auto Blocker** if third-party APK installs are blocked.
> 3. Open the downloaded APK from **My Files → Downloads** (not the browser notification banner) and allow installation from unknown sources when prompted.
> 4. If Google Play Protect shows a prompt for a locally signed debug APK, tap **More details → Install anyway**.

---

## 🏗️ Project Structure

```text
PlantPal/
├── app/
│   ├── build.gradle.kts                  # App module config (minSdk 24, targetSdk 34, compileSdk 34)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml       # Camera, Location, Internet, Notification permissions & FileProvider
│       │   ├── assets/
│       │   │   ├── knowledge_base.json   # Botanical pathology guide (17 classes)
│       │   │   ├── labels.txt            # Softmax class labels
│       │   │   └── plant_detector.tflite # On-device MobileNetV2 TFLite model
│       │   ├── java/com/plantpal/app/
│       │   │   ├── PlantPalApp.kt        # Application class & WorkManager initialization
│       │   │   ├── MainActivity.kt       # Single-activity Jetpack Navigation host
│       │   │   ├── data/                 # Room DB, raw SQLiteOpenHelper, DAOs, models, repositories
│       │   │   ├── ml/                   # PlantClassifier, ImagePreprocessor, ImageQualityChecker
│       │   │   ├── network/              # RetrofitClient, WeatherApi, WeatherResponse
│       │   │   ├── notifications/        # NotificationHelper, ReminderWorker
│       │   │   └── ui/                   # Home, Scan, Result, History, Library, Guide, Onboarding, Settings
│       │   └── res/                      # Material 3 layouts, vector drawables, themes, navigation graph
│       ├── test/                         # Unit tests (LabelParserTest, PlantClassifierTest)
│       └── androidTest/                  # Instrumented tests (DatabaseSeedTest)
├── gradle/
│   ├── libs.versions.toml                # Gradle Version Catalog (AGP 8.3.2, Kotlin 1.9.22, TFLite 2.14.0)
│   └── wrapper/                          # Gradle Wrapper (8.10.2)
├── ml/
│   ├── train_plantpal.py                 # MobileNetV2 transfer learning & Float16 TFLite export script
│   ├── requirements.txt                  # ML training dependencies
│   └── export/                           # Exported TFLite model & labels.txt
├── website/
│   ├── server.py                         # FastAPI web server, diagnosis engine, weather & APK download API
│   ├── index.html                        # Standalone dark-theme web platform & QR APK downloader
│   ├── PlantPal.apk                      # Pre-built Android debug APK for direct/QR distribution
│   ├── plantpal_logo.png                 # Brand logo asset
│   └── requirements.txt                  # Web server dependencies
├── logo/                                 # Source PNG & SVG app logo assets
├── build.gradle.kts                      # Root Gradle Kotlin DSL build script
├── settings.gradle.kts                   # Gradle settings & repository configuration
├── gradle.properties                     # AndroidX & JVM configuration
├── run_website.bat                       # Windows launcher for the FastAPI web & API server
└── test_api.py                           # Automated verification script for REST API endpoints
```

---

## 📋 Syllabus Map (24X504 Mobile App Lab)

| Syllabus Topic | Where & How Implemented in PlantPal |
|---|---|
| **Android SDK Installation & Architecture** | Configured in `build.gradle.kts`, `app/build.gradle.kts`, and `gradle/libs.versions.toml` (`minSdk 24`, `targetSdk 34`, `compileSdk 34`, AGP `8.3.2`, Kotlin `1.9.22`). |
| **GUI Widgets & Modern Layouts** | Material 3 `CardView`, horizontal `ProgressBar` for confidence, `RecyclerView` with `ListAdapter`/`DiffUtil`, `TabLayout`, filter `ChipGroup`, custom `ViewfinderOverlay`. |
| **Resources & Media** | `CameraX` (`1.3.2`) live viewfinder, gallery picker fallback, vector drawables, adaptive launcher icon, `FileProvider`, strings and dimension tokens. |
| **SQLite Database** | Jetpack `Room` (`2.6.1`) database (`PlantDatabase`, `PlantDetailsDao`, `ScanHistoryDao`) pre-seeded from `assets/knowledge_base.json`, plus raw `PlantDatabaseHelper` (`SQLiteOpenHelper`). |
| **Network & REST APIs** | `Retrofit 2` (`2.9.0`) + `Gson` + `OkHttp` (`4.12.0`) logging interceptor querying the corrected Open-Meteo endpoint with zero API keys. |
| **Machine Learning on Device** | `TensorFlow Lite` (`2.14.0`) in `PlantClassifier` running MobileNetV2 (224x224 input, softmax top-3 output, GPU delegate with CPU fallback and Demo Mode). |
| **Notifications & System Services** | High-priority `NotificationChannel` (`contagion_alerts`) for pathogen isolation warnings and default channel (`care_reminders`) for daily crop inspections. |
| **Background Processing** | Jetpack `WorkManager` (`2.9.0`, `ReminderWorker`) scheduling periodic daily reminders. |
| **Jetpack Architecture Components** | `ViewModel`, `LiveData`, `StateFlow`, `Navigation Component` (`2.7.7`) single-activity pattern, `DataStore Preferences` (`1.0.0`). |

---

## 🌿 ML Classes (17 Classes across Solanaceae Crops)

1. **Tomato Early Blight** (*Alternaria solani*) — Disease (Contagious)
2. **Tomato Late Blight** (*Phytophthora infestans*) — Disease (Contagious, Critical)
3. **Tomato Leaf Mold** (*Passalora fulva*) — Disease (Contagious)
4. **Tomato Septoria Leaf Spot** (*Septoria lycopersici*) — Disease (Contagious)
5. **Tomato Bacterial Spot** (*Xanthomonas*) — Disease (Contagious)
6. **Tomato Mosaic Virus** (ToMV) — Disease (Contagious)
7. **Tomato Yellow Leaf Curl Virus** (TYLCV) — Disease (Contagious)
8. **Tomato Spider Mites** (*Tetranychus urticae*) — Pest Damage
9. **Tomato Aphids** (*Macrosiphum euphorbiae*) — Pest Damage
10. **Tomato Whiteflies** (*Bemisia tabaci*) — Pest Damage
11. **Tomato Leaf Miner** (*Liriomyza trifolii*) — Pest Damage
12. **Tomato Healthy** — Normal physiological foliage
13. **Potato Early Blight** (*Alternaria solani*) — Disease (Contagious)
14. **Potato Late Blight** (*Phytophthora infestans*) — Disease (Contagious, Critical)
15. **Potato Healthy** — Normal foliage
16. **Bell Pepper Bacterial Spot** (*Xanthomonas euvesicatoria*) — Disease (Contagious)
17. **Bell Pepper Healthy** — Normal foliage

---

## 🌤️ Weather API: The "After Correction" Explanation

In agricultural epidemiology, relative humidity ($\text{RH} \ge 80\%$) is a critical trigger for fungal spore germination (such as *Phytophthora* and *Alternaria*).

### ❌ Legacy / Uncorrected Open-Meteo Endpoint
```text
https://api.open-meteo.com/v1/forecast?latitude=28.6139&longitude=77.2090&current_weather=true
```
`current_weather=true` returns temperature, wind speed, and weather code, but **omits relative humidity completely**, preventing humidity-based fungal risk alerts from firing.

### ✅ Corrected Open-Meteo Endpoint
```text
https://api.open-meteo.com/v1/forecast?latitude=28.6139&longitude=77.2090&current=temperature_2m,relative_humidity_2m
```
Passing `current=temperature_2m,relative_humidity_2m` (configured in [`WeatherApi.kt`](app/src/main/java/com/plantpal/app/network/WeatherApi.kt) and [`website/server.py`](website/server.py)) returns both ambient temperature and relative humidity. When `relative_humidity_2m >= 80%` and a fungal disease is detected, PlantPal automatically raises a high-humidity fungal risk warning.

---

## 🚀 How to Build and Run the Android App

### Prerequisites
- **Android Studio** Koala (2024.1.1) or newer
- **JDK 17 or JDK 21** configured as the Gradle JDK (the app compiles with `JavaVersion.VERSION_17` bytecode target)
- **Android SDK** (`compileSdk 34`, `minSdk 24`)

### Build via Command Line

```bash
# 1. Clone the repository
git clone https://github.com/sanchanasivakumar06/PlantPal.git
cd PlantPal

# 2. Build Debug APK (Windows PowerShell)
.\gradlew.bat assembleDebug

# Or on macOS / Linux
./gradlew assembleDebug
```

**Output APK locations:**
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Pre-bundled Web Distribution APK: `website/PlantPal.apk`

### Install & Launch via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.plantpal.app.debug/com.plantpal.app.MainActivity
```

---

## 🌐 Running the Companion Web App & REST API

PlantPal includes a FastAPI backend and dark-themed web interface with a live Leaf Scanner, Open-Meteo microclimate tester, botanical knowledge explorer, and QR/API APK distribution.

### 1. Install Python Dependencies
```bash
pip install -r website/requirements.txt
```

### 2. Start the Server
```bash
# Option A: Direct Python / Uvicorn
uvicorn website.server:app --host 0.0.0.0 --port 8080

# Option B: On Windows
run_website.bat
```

### 3. Available Web & REST API Endpoints
- **Web Interface:** [http://localhost:8080](http://localhost:8080)
- **Swagger / OpenAPI Docs:** [http://localhost:8080/docs](http://localhost:8080/docs)
- **Health Check:** `GET http://localhost:8080/api/health`
- **Plant Leaf Diagnosis:** `POST http://localhost:8080/api/diagnose` (multipart image `file`, optional `latitude`, `longitude`)
- **Corrected Microclimate Weather:** `GET http://localhost:8080/api/weather?latitude=28.6139&longitude=77.2090`
- **Corrected Weather API Spec:** `GET http://localhost:8080/api/corrected-weather-api`
- **Knowledge Base Explorer:** `GET http://localhost:8080/api/knowledge-base` (optional `?type=` and `?crop=` filters)
- **APK Download API:** `GET http://localhost:8080/api/download` (or `/PlantPal.apk`)
- **APK Download Metadata & QR Info:** `GET http://localhost:8080/api/download-info`

### 4. Verify Endpoints
```bash
python test_api.py
```

---

## 🧠 Retraining the TFLite Model (Optional)

```bash
pip install -r ml/requirements.txt
python ml/train_plantpal.py
```
Exports `plant_detector.tflite` and `labels.txt` into `ml/export/`. Copy both to `app/src/main/assets/` before rebuilding the APK.

---

## 🎓 Viva Voce Q&A

**Q1: What is the difference between Room and SQLite in Android?**  
*Answer:* Room is an abstraction layer over SQLite providing compile-time SQL verification, observable data streams (`Flow`/`LiveData`), reduced boilerplate, and background thread enforcement, whereas raw `SQLiteOpenHelper` requires manual cursor management and raw SQL strings. PlantPal implements both (`PlantDatabase` and `PlantDatabaseHelper`) to demonstrate the comparison.

**Q2: How does the on-device ML inference pipeline work?**  
*Answer:* The captured image is center-cropped to a 1:1 aspect ratio, resized to 224×224 pixels, and normalized into a Float32 buffer. `PlantClassifier` runs inference through the `TensorFlow Lite Interpreter` using a GPU delegate when supported (falling back to CPU threads or Demo Mode if unavailable) and extracts the top-3 predictions.

**Q3: How does PlantPal handle offline mode?**  
*Answer:* CameraX capture, image quality checks (`ImageQualityChecker`), TFLite inference, and Room knowledge base lookups operate 100% on-device and work in Airplane Mode. Only the Open-Meteo microclimate check uses the network, failing gracefully to ambient fallback values when offline.

**Q4: How are contagion warnings managed?**  
*Answer:* When a disease flagged `contagious = true` is detected with confidence $\ge 75\%$, `NotificationHelper` dispatches a high-priority notification advising immediate plant isolation and tool sanitization.

---

## ✅ Verification Checklist

- [x] Gradle Kotlin DSL setup with version catalog (`gradle/libs.versions.toml`).
- [x] Bundled `plant_detector.tflite`, `labels.txt`, and `knowledge_base.json` in `app/src/main/assets/` plus training script `ml/train_plantpal.py`.
- [x] Graceful failure / Demo Mode fallback in `PlantClassifier` if TFLite initialization fails.
- [x] Core scan, diagnosis, and history workflow runs completely offline.
- [x] Zero API keys required (uses public Open-Meteo forecast API).
- [x] Runtime checks for Camera/Location permissions, image blur/brightness (`ImageQualityChecker`), and low-confidence thresholds.
- [x] Direct APK distribution via GitHub (`website/PlantPal.apk`) and FastAPI (`/api/download`, `/api/download-info`).
