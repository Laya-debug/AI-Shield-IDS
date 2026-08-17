# AI Shield IDS – AI-Powered Mobile Network Intrusion Detection System

**AI Shield IDS** is a standalone, production-quality Android application built with Java, Material Design 3, Android VpnService, TensorFlow Lite, Room Database, and Firebase Authentication.

The application operates **100% locally on the Android smartphone** without requiring any laptop, desktop computer, Flask server, local Python server, or external backend for core intrusion detection functionality.

---

## 🛡 System Architecture

```text
Android Smartphone
      ↓
VpnService / IDSForegroundService
      ↓
Traffic & Network Flow Capture
      ↓
Feature Extraction Layer (Protocol, Ports, Length, Duration, Packet Rates)
      ↓
On-Device TensorFlow Lite AI Model Inference
      ↓
Threat Classification & Confidence Score Calculation
      ↓
Room Database Storage (Traffic, Threats, Alerts, Statistics)
      ↓
Material 3 SOC Dashboard & Interactive MPAndroidCharts
      ↓
Real-Time Android System Security Notifications
```

---

## 🚀 Key Features

1. **100% Mobile-First & Standalone**:
   - Zero reliance on external Python/Flask servers or desktop machines.
   - On-device TensorFlow Lite neural model inference (`ai_shield_model.tflite`).
   - Pure local operation with full offline support.

2. **Android VpnService Network Monitoring**:
   - Integrated `VpnService` interface to inspect device-level network flows safely.
   - Android 14 compatible `IDSForegroundService` for persistent monitoring.
   - Permission consent dialog explaining VPN monitoring before activation.

3. **Room Database Storage**:
   - Local persistence for traffic records, threat logs, alert center items, and statistics.
   - LiveData reactive bindings connecting database entities directly to the UI.

4. **Real Mode vs. Demo Mode**:
   - **REAL MODE**: Monitors actual network interfaces/flows on the device using VpnService and local TFLite model.
   - **DEMO MODE**: Pre-populates 50 simulated flow records and 20 intrusion logs (DDoS, SQLi, XSS, Port Scanning, Brute Force, Botnet, Malware) for presentations and testing, clearly marked with a yellow warning banner.

5. **Material Design 3 SOC Dashboard**:
   - Dynamic greeting ("Good Morning / Afternoon / Evening, Administrator").
   - Instant Protection Active / Off toggle.
   - Circular progress ring displaying Network Health score (0–100%).
   - Live flow counter, threat counter, critical threat breakdown, and quick action buttons.

6. **Live Traffic Stream**:
   - Real-time flow records (Source IP/Port, Destination IP/Port, Protocol, Size, AI Prediction, Confidence %).
   - Protocol chips (TCP, UDP, HTTP, HTTPS, DNS) and live search filter.

7. **AI Threat Detection Screen**:
   - Detailed model status (Name, Version, Runtime, Input Features, Classes).
   - Visual confidence gauge and feature input breakdown.

8. **Attack Log History & CSV Export**:
   - Complete audit trail of detected security threats.
   - One-tap export to formatted CSV report file via Android Share Intent.

9. **Alert Center & Notifications**:
   - Local Android system notifications for high/critical threats.
   - Mark as read, mark all as read, delete, and deep-linking to alert details.

10. **Reports & Analytics (MPAndroidChart)**:
    - Pie Chart: Safe vs. Malicious traffic.
    - Bar Chart: Attack categories frequency.
    - Line Chart: Threat confidence trends.

11. **Authentication & Profile**:
    - Firebase Auth integration with local guest/admin fallback.
    - Profile cached locally with Firestore synchronization when connected.
    - Secure logout confirmation dialog.

---

## 🛠 Technology Stack

* **Language**: Java 17
* **Android SDK**: Min SDK 26 (Android 8.0) | Target SDK 34 (Android 14)
* **Architecture**: Clean Architecture / MVVM / Repository Pattern
* **Database**: Room Database 2.6.1
* **Machine Learning**: TensorFlow Lite 2.14.0 & TensorFlow Lite Support 0.4.4
* **Networking**: Android `VpnService` & `IDSForegroundService`
* **Authentication**: Firebase Auth 32.7.2 & Local Session Manager
* **Charts**: MPAndroidChart v3.1.0
* **UI**: Material Components 1.11.0, ConstraintLayout 2.1.4, SwipeRefreshLayout 1.1.0

---

## 📂 Project Directory Structure

```text
com.aishield.ids
├── activities
│   ├── SplashActivity.java
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── ForgotPasswordActivity.java
│   └── MainActivity.java
├── adapters
│   ├── TrafficAdapter.java
│   ├── AttackHistoryAdapter.java
│   └── AlertAdapter.java
├── data
│   └── local
│       ├── dao (TrafficDao, ThreatDao, AlertDao, StatisticsDao)
│       ├── database (AppDatabase)
│       └── entities (TrafficEntity, ThreatEntity, AlertEntity, StatisticsEntity)
├── firebase
│   ├── FirebaseAuthManager.java
│   ├── FirebaseFirestoreManager.java
│   ├── FCMService.java
│   └── NotificationHelper.java
├── fragments
│   ├── DashboardFragment.java
│   ├── LiveMonitoringFragment.java
│   ├── AIPredictionFragment.java
│   ├── AttackHistoryFragment.java
│   ├── AlertCenterFragment.java
│   ├── AnalyticsFragment.java
│   └── ProfileFragment.java
├── ml
│   ├── FeatureExtractor.java
│   ├── ModelManager.java
│   ├── PredictionEngine.java
│   └── PredictionResult.java
├── models
│   ├── AttackRecord.java
│   ├── NetworkTraffic.java
│   └── UserProfile.java
├── network
│   └── IDSVpnService.java
├── repository
│   ├── LocalDetectionRepository.java
│   └── UserRepository.java
└── service
    └── IDSForegroundService.java
```

---

## 📱 How to Build & Run

### Prerequisites
1. **Android Studio** (Hedgehog 2023.1.1 or newer).
2. **JDK 17** configured in Android Studio.
3. Android device or emulator running **API 26 (Android 8.0)** or higher.

### Steps
1. Open Android Studio.
2. Select **Open** and choose `C:\Users\krith\.gemini\antigravity\scratch\AIShieldIDS`.
3. Build the project via command line or IDE:
   ```bash
   set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
   set ANDROID_HOME=C:\Users\krith\AppData\Local\Android\Sdk
   gradlew.bat assembleDebug
   ```
4. Output APK location:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 📜 License & Project Designation

This project was engineered for a **Final-Year Engineering Demonstration** as a mobile-first, on-device AI Intrusion Detection System for Android smartphones.
