# 📓 FieldLog: Offline-First Field Visit Tracker

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)

**FieldLog** is an Android application designed for field agents to log shop visits, attach photos, and automatically sync data with a central server seamlessly, even with zero network connectivity.

---

## 📊 App Flow & Architecture
Want to see exactly how the offline-first sync works under the hood?  
👉 **[View the Visual Flowchart Here](app_flow.md)**

*(Note: GitHub will automatically render the flowchart when you click the link!)*

---

## ✨ Features
- 📴 **True Offline-First:** Saves instantly to a local database. No loading spinners when saving!
- 📸 **Smart Image Handling:** Built-in photo compression before saving to preserve device storage.
- 🔄 **Reliable Background Sync:** Uses WorkManager to push data securely when the internet is restored.
- 🎨 **Modern UI:** Built entirely with Jetpack Compose (Material 3).

## 🛠️ Tech Stack
- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose (Material 3)
- **Architecture:** Clean Architecture + MVVM + UDF (Unidirectional Data Flow)
- **Local Storage:** Room Database
- **Background Work:** WorkManager

## 🚀 How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/FieldLog.git
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync and click **Run** (Shift + F10) on an Emulator or physical device (API 24+).
4. *Test the offline feature:* 
   - Turn on Airplane mode.
   - Log a visit (notice it saves instantly as `PENDING`).
   - Turn off Airplane mode.
   - Watch the sync status update automatically to `SYNCED`!
